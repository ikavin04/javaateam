import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class ChatClientGUI extends JFrame {
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private volatile boolean connected = false;
    
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JButton connectButton;
    private JButton disconnectButton;
    private JTextField serverField;
    private JTextField portField;
    private JTextField usernameField;
    private JLabel statusLabel;
    private JPanel connectionPanel;
    
    private String username;
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);
    private static final Color SECONDARY_COLOR = new Color(243, 244, 246);
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private static final Color ERROR_COLOR = new Color(239, 68, 68);

    public ChatClientGUI() {
        setTitle("Chat Application");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
            }
        });
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);
        
        connectionPanel = createConnectionPanel();
        mainPanel.add(connectionPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = createChatPanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = createMessagePanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }

    private JPanel createConnectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(SECONDARY_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Username:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1;
        usernameField = new JTextField("User" + (int)(Math.random() * 1000), 15);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(usernameField, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(new JLabel("Server:"), gbc);
        
        gbc.gridx = 3; gbc.weightx = 1;
        serverField = new JTextField("localhost", 15);
        serverField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(serverField, gbc);
        
        gbc.gridx = 4; gbc.weightx = 0;
        panel.add(new JLabel("Port:"), gbc);
        
        gbc.gridx = 5; gbc.weightx = 0.5;
        portField = new JTextField("5000", 8);
        portField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(portField, gbc);
        
        gbc.gridx = 6; gbc.weightx = 0;
        connectButton = new JButton("Connect");
        styleButton(connectButton, PRIMARY_COLOR);
        connectButton.addActionListener(e -> connect());
        panel.add(connectButton, gbc);
        
        gbc.gridx = 7;
        disconnectButton = new JButton("Disconnect");
        styleButton(disconnectButton, ERROR_COLOR);
        disconnectButton.setEnabled(false);
        disconnectButton.addActionListener(e -> disconnect());
        panel.add(disconnectButton, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 8;
        statusLabel = new JLabel("Not connected");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(ERROR_COLOR);
        panel.add(statusLabel, gbc);
        
        return panel;
    }

    private JPanel createChatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Chat Messages", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(10, 0, 10, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createMessagePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        messageField = new JTextField();
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setEnabled(false);
        messageField.addActionListener(e -> sendMessage());
        
        sendButton = new JButton("Send");
        sendButton.setEnabled(false);
        styleButton(sendButton, SUCCESS_COLOR);
        sendButton.addActionListener(e -> sendMessage());
        sendButton.setPreferredSize(new Dimension(100, 40));
        
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        
        return panel;
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
    }

    private void connect() {
        String server = serverField.getText().trim();
        String portStr = portField.getText().trim();
        username = usernameField.getText().trim();
        
        if (server.isEmpty() || portStr.isEmpty() || username.isEmpty()) {
            showError("Please fill in all fields!");
            return;
        }
        
        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            showError("Invalid port number!");
            return;
        }
        
        try {
            appendMessage("Connecting to " + server + ":" + port + "...\n", Color.BLUE);
            socket = new Socket(server, port);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            connected = true;
            
            updateConnectionStatus(true);
            appendMessage("Connected successfully!\n", SUCCESS_COLOR);
            
            new Thread(new ReceiveHandler()).start();
            
            String welcomeMsg = reader.readLine();
            if (welcomeMsg != null) {
                appendMessage(welcomeMsg + "\n", Color.GRAY);
            }
            writer.println(username);
            
        } catch (IOException e) {
            showError("Connection failed: " + e.getMessage());
            connected = false;
        }
    }

    private void disconnect() {
        if (!connected) return;
        
        try {
            connected = false;
            if (writer != null) {
                writer.println("/quit");
            }
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null) socket.close();
            
            updateConnectionStatus(false);
            appendMessage("Disconnected from server.\n", ERROR_COLOR);
            
        } catch (IOException e) {
            showError("Error disconnecting: " + e.getMessage());
        }
    }

    private void sendMessage() {
        if (!connected) {
            showError("Not connected to server!");
            return;
        }
        
        String message = messageField.getText().trim();
        if (message.isEmpty()) return;
        
        writer.println(message);
        messageField.setText("");
        
        if (message.equalsIgnoreCase("/quit") || message.equalsIgnoreCase("/exit")) {
            disconnect();
        }
    }

    private void updateConnectionStatus(boolean isConnected) {
        connectButton.setEnabled(!isConnected);
        disconnectButton.setEnabled(isConnected);
        messageField.setEnabled(isConnected);
        sendButton.setEnabled(isConnected);
        serverField.setEnabled(!isConnected);
        portField.setEnabled(!isConnected);
        usernameField.setEnabled(!isConnected);
        
        if (isConnected) {
            statusLabel.setText("Connected as " + username);
            statusLabel.setForeground(SUCCESS_COLOR);
        } else {
            statusLabel.setText("Not connected");
            statusLabel.setForeground(ERROR_COLOR);
        }
    }

    private void appendMessage(String message, Color color) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message);
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private class ReceiveHandler implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while (connected && (message = reader.readLine()) != null) {
                    Color messageColor = Color.BLACK;
                    if (message.startsWith("[SERVER]")) {
                        messageColor = new Color(147, 51, 234);
                    } else if (message.startsWith("[You]")) {
                        messageColor = PRIMARY_COLOR;
                    } else if (message.contains("joined") || message.contains("left")) {
                        messageColor = new Color(234, 179, 8);
                    }
                    
                    appendMessage(message + "\n", messageColor);
                }
            } catch (IOException e) {
                if (connected) {
                    appendMessage("Connection lost: " + e.getMessage() + "\n", ERROR_COLOR);
                    SwingUtilities.invokeLater(() -> updateConnectionStatus(false));
                }
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            ChatClientGUI client = new ChatClientGUI();
            client.setVisible(true);
        });
    }
}
