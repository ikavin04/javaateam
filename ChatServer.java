import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    private static final int PORT = 5000;
    private static Set<ClientHandler> clientHandlers = ConcurrentHashMap.newKeySet();
    private static int clientIdCounter = 1;
    private ServerSocket serverSocket;
    private volatile boolean running = true;
    private static ChatBot chatBot;

    public void startServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("==========================================");
            System.out.println("       CHAT SERVER STARTED                ");
            System.out.println("==========================================");
            System.out.println("Server is listening on port " + PORT);
            System.out.println("Waiting for clients to connect...\n");

            chatBot = new ChatBot();
            chatBot.start();
            System.out.println("[SERVER] ChatBot initialized and started!\n");

            startServerCommandThread();

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    
                    ClientHandler clientHandler = new ClientHandler(clientSocket, clientIdCounter++);
                    clientHandlers.add(clientHandler);
                    
                    Thread clientThread = new Thread(clientHandler);
                    clientThread.start();
                    
                    System.out.println("[SERVER] New client connected. Total clients: " + clientHandlers.size());
                    
                    if (chatBot != null) {
                        chatBot.announceUserMilestone(clientHandlers.size());
                    }
                    
                } catch (SocketException e) {
                    if (!running) {
                        System.out.println("[SERVER] Server socket closed.");
                        break;
                    }
                } catch (IOException e) {
                    if (running) {
                        System.err.println("[ERROR] Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Could not start server: " + e.getMessage());
        } finally {
            shutdown();
        }
    }

    private void startServerCommandThread() {
        Thread commandThread = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            while (running) {
                String command = scanner.nextLine().trim();
                if (command.equalsIgnoreCase("/shutdown") || command.equalsIgnoreCase("/exit")) {
                    System.out.println("[SERVER] Shutting down server...");
                    running = false;
                    shutdown();
                    break;
                } else if (command.equalsIgnoreCase("/list")) {
                    listClients();
                } else if (command.equalsIgnoreCase("/help")) {
                    displayServerCommands();
                } else if (command.startsWith("/bot ")) {
                    String botMessage = command.substring(5).trim();
                    if (chatBot != null && !botMessage.isEmpty()) {
                        chatBot.sendMessage(botMessage);
                    }
                } else if (command.equalsIgnoreCase("/greet")) {
                    if (chatBot != null) {
                        chatBot.sendTimeBasedGreeting();
                    }
                }
            }
            scanner.close();
        });
        commandThread.setDaemon(true);
        commandThread.start();
        
        displayServerCommands();
    }

    private void displayServerCommands() {
        System.out.println("\n--- Server Commands ---");
        System.out.println("/list           - List all connected clients");
        System.out.println("/shutdown       - Shutdown the server");
        System.out.println("/bot <message>  - Send a custom bot message");
        System.out.println("/greet          - Send time-based greeting");
        System.out.println("/help           - Display this help message");
        System.out.println("---------------------------\n");
    }

    private void listClients() {
        System.out.println("\n--- Connected Clients ---");
        if (clientHandlers.isEmpty()) {
            System.out.println("No clients connected.");
        } else {
            for (ClientHandler handler : clientHandlers) {
                System.out.println("  • " + handler.getUsername() + " (ID: " + handler.getClientId() + ")");
            }
        }
        System.out.println("Total: " + clientHandlers.size() + " client(s)");
        System.out.println("------------------------\n");
    }

    public static void broadcastMessage(String message, ClientHandler sender) {
        for (ClientHandler client : clientHandlers) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    public static void broadcastSystemMessage(String message) {
        for (ClientHandler client : clientHandlers) {
            client.sendMessage(message);
        }
    }

    public static void removeClient(ClientHandler clientHandler) {
        clientHandlers.remove(clientHandler);
        System.out.println("[SERVER] Client removed. Total clients: " + clientHandlers.size());
    }

    private void shutdown() {
        try {
            running = false;
            
            if (chatBot != null) {
                chatBot.stop();
            }
            
            System.out.println("[SERVER] Notifying clients about shutdown...");
            broadcastSystemMessage("[SERVER] Server is shutting down. Goodbye!");
            
            for (ClientHandler handler : new ArrayList<>(clientHandlers)) {
                handler.closeConnection();
            }
            
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            
            System.out.println("[SERVER] Server shutdown complete.");
            System.exit(0);
            
        } catch (IOException e) {
            System.err.println("[ERROR] Error during shutdown: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.startServer();
    }
}
