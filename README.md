# Minecraft Websocket Integration (Modernized)

A robust Spigot/Paper plugin that allows you to execute commands natively on your Minecraft server and listen to internal server events via a secure WebSocket connection. 

This plugin has been fully updated for **Minecraft 1.21.1** and compiled against **Java 21**. It features time-boxed queue processing and native ConsoleCommandSender execution to guarantee zero TPS drops under heavy WebSocket command loads.

## 🚀 Features
- Execute server commands remotely via WebSockets.
- Listen to real-time Bukkit events remotely.
- Highly performant: Commands are processed natively on the main thread with a 5ms strict time budget to prevent lag spikes.
- Banned commands prefix filtering.
- Secure Bearer Token Authentication.

## 📦 Installation & Building
### Requirements
- A modern Minecraft Server (Paper/Spigot 1.21.1+)
- **Java 21**

### Compiling from Source
```bash
git clone https://github.com/sanjay-m6/minecraft-webscoket.git
cd minecraft-webscoket
mvn clean package
```
The compiled plugin will be generated inside the `target/` directory. Drop `MCWebsocketIntegration-x.x.x.jar` into your Minecraft server's `plugins/` folder and restart your server.

## 🔌 Connecting to the WebSocket
By default, the plugin opens a server on port `8887`.

- **Authentication**: If enabled in `config.yml`, you must provide a valid Bearer token.
  - Send the exact string: `Bearer <Your_Token>` immediately upon connection.
- **Run a Command**: `Command <command_string>` (e.g., `Command /time set day`)
- **Listen to an Event**: `Listen <EventName>` (e.g., `Listen PlayerJoinEvent`)

### Testing the Connection
A Python script is included in the root directory to instantly test if your server is ready to format websocket interactions.

1. Ensure you have Python installed: `pip install websockets`
2. Run the script:
```bash
python test_websocket.py
```
If your server is running locally, it will dispatch a "Hello World" command natively through the console!