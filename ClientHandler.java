import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String username;
    private int clientId;
    private volatile boolean connected = true;

    public ClientHandler(Socket socket, int clientId) {
        this.socket = socket;
        this.clientId = clientId;
        this.username = "User" + clientId;
        
        try {
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.writer = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("[ERROR] Error initializing client handler: " + e.getMessage());
            closeConnection();
        }
    }

    @Override
    public void run() {
        try {
            writer.println("[SERVER] Welcome to the chat! Please enter your username:");
            username = reader.readLine();
            
            if (username == null || username.trim().isEmpty()) {
                username = "User" + clientId;
            }
            username = username.trim();
            
            writer.println("[SERVER] Welcome, " + username + "! You are now connected.");
            writer.println("[SERVER] Type /help for available commands.");
            
            String joinMessage = "[SERVER] " + username + " has joined the chat!";
            System.out.println(joinMessage);
            ChatServer.broadcastSystemMessage(joinMessage);
            
            String message;
            while (connected && (message = reader.readLine()) != null) {
                message = message.trim();
                
                if (message.isEmpty()) {
                    continue;
                }
                
                if (message.startsWith("/")) {
                    handleCommand(message);
                } else {
                    String formattedMessage = formatMessage(username, message);
                    System.out.println(formattedMessage);
                    ChatServer.broadcastMessage(formattedMessage, this);
                    
                    writer.println("[You] " + message);
                }
            }
        } catch (IOException e) {
            if (connected) {
                System.err.println("[ERROR] Error handling client " + username + ": " + e.getMessage());
            }
        } finally {
            closeConnection();
        }
    }

    private void handleCommand(String command) {
        String[] parts = command.split(" ", 2);
        String cmd = parts[0].toLowerCase();
        
        switch (cmd) {
            case "/quit":
            case "/exit":
                writer.println("[SERVER] Goodbye, " + username + "!");
                closeConnection();
                break;
                
            case "/help":
                sendHelpMessage();
                break;
                
            case "/users":
            case "/list":
                writer.println("[SERVER] This command is only available on the server side.");
                break;
                
            case "/whisper":
            case "/pm":
                if (parts.length > 1) {
                    writer.println("[SERVER] Private messaging not implemented in this version.");
                } else {
                    writer.println("[SERVER] Usage: /whisper <username> <message>");
                }
                break;
                
            default:
                writer.println("[SERVER] Unknown command. Type /help for available commands.");
                break;
        }
    }

    private void sendHelpMessage() {
        writer.println("\n--- Available Commands ---");
        writer.println("/help      - Display this help message");
        writer.println("/quit      - Disconnect from the chat");
        writer.println("/exit      - Same as /quit");
        writer.println("-------------------------\n");
    }

    private String formatMessage(String username, String message) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timestamp = now.format(formatter);
        return "[" + timestamp + "] " + username + ": " + message;
    }

    public void sendMessage(String message) {
        if (writer != null && connected) {
            writer.println(message);
        }
    }

    public void closeConnection() {
        if (!connected) {
            return;
        }
        
        connected = false;
        
        try {
            String leaveMessage = "[SERVER] " + username + " has left the chat.";
            System.out.println(leaveMessage);
            ChatServer.broadcastSystemMessage(leaveMessage);
            
            ChatServer.removeClient(this);
            
            if (reader != null) {
                reader.close();
            }
            if (writer != null) {
                writer.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            
        } catch (IOException e) {
            System.err.println("[ERROR] Error closing connection for " + username + ": " + e.getMessage());
        }
    }

    public String getUsername() {
        return username;
    }

    public int getClientId() {
        return clientId;
    }

    public boolean isConnected() {
        return connected;
    }
}
