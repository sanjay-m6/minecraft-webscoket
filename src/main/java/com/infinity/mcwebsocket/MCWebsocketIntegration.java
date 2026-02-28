package com.infinity.mcwebsocket;

import com.infinity.mcwebsocket.events.CustomEventHandler;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MCWebsocketIntegration extends JavaPlugin {

    private static EventListenerServer server;
    private static MCWebsocketIntegration instance;

    private static final Queue<String> commandQueue = new ConcurrentLinkedQueue<>();

    private static List<String> bannedCommands = new ArrayList<>();

    public static boolean debug = false;
    public static boolean logFailedAuth = true;
    public static boolean hideCommandOutput = true;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        FileConfiguration conf = getConfig();
        int port = conf.getInt("port", 8887);

        String auth = conf.getString("auth", "");

        debug = conf.getBoolean("debug", false);
        logFailedAuth = conf.getBoolean("log-failed-auth", true);
        hideCommandOutput = conf.getBoolean("silence-command-output", true);

        List<String> blacklistedCommands = conf.getStringList("blacklist");
        if (!blacklistedCommands.isEmpty()) bannedCommands = blacklistedCommands;

        server = new EventListenerServer(new InetSocketAddress(port), auth);

        new BukkitEvents(this);
        new CustomEventHandler(this);

        // 5 milliseconds latency budget per tick for processing commands
        final long MAX_EXECUTION_TIME_NS = 5_000_000;

        getServer().getScheduler().runTaskTimer(this, () -> {
            long startTime = System.nanoTime();
            String cmd;
            
            // Loop until queue is empty or we exceed our time budget for this tick
            while ((cmd = commandQueue.poll()) != null) {
                final String finalCmd = cmd.startsWith("/") ? cmd.substring(1).trim() : cmd.trim();
                
                if (finalCmd.isEmpty()) continue;

                // High-level Java stream usage to filter out banned command prefixes
                boolean isBanned = bannedCommands.stream()
                        .anyMatch(banned -> finalCmd.toLowerCase().startsWith(banned.toLowerCase()));
                        
                if (isBanned) {
                    if (debug) {
                        getLogger().warning("Blocked execution of banned websocket command: " + finalCmd);
                    }
                    continue; // Skip execution
                }

                try {
                    // Execute the command directly via the Console command sender natively
                    boolean success = getServer().dispatchCommand(getServer().getConsoleSender(), finalCmd);
                    
                    if (!success && debug) {
                        getLogger().warning("Command dispatched via websocket but execution returned false: " + finalCmd);
                    }
                } catch (Exception e) {
                    getLogger().severe("Critical exception encountered while executing WebSocket command: " + finalCmd);
                    e.printStackTrace();
                }
                
                // Yield the tick if we are taking too long on the main thread (prevents TPS lag spikes)
                if (System.nanoTime() - startTime > MAX_EXECUTION_TIME_NS) {
                    if (debug) {
                        getLogger().warning("WebSocket command queue processing hit the 5ms latency limit and yielded the server tick.");
                    }
                    break;
                }
            }
        }, 1, 5);
    }

    @Override
    public void onDisable() {
        try {
            server.end();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void addCommand(String command) {
        commandQueue.add(command);
    }

    public static MCWebsocketIntegration getInstance() {
        return instance;
    }
}
