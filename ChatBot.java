import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class ChatBot {
    private Timer timer;
    private Timer demoUserTimer;
    private Random random;
    private int messageCount = 0;
    
    private static final String[] DEMO_USERNAMES = {
        "Alice", "Bob", "Charlie", "Diana", "Emma", "Frank", 
        "Grace", "Henry", "Ivy", "Jack", "Katie", "Leo"
    };
    
    private static final String[] DEMO_MESSAGES = {
        "Hey everyone! How's it going?",
        "Anyone working on interesting projects?",
        "Just finished debugging my code!",
        "This chat is really cool!",
        "Learning Java multithreading is fun!",
        "Socket programming is awesome!",
        "Has anyone tried the new features?",
        "Great to be here with you all!",
        "What are you all working on today?",
        "Love this community!",
        "Anyone want to discuss design patterns?",
        "Just deployed my application!",
        "Testing the chat system, works great!",
        "Happy coding everyone!",
        "This server is running smoothly!",
        "Real-time messaging is so cool!",
        "Java is my favorite language!",
        "Multithreading makes this possible!",
        "Anyone else online right now?",
        "The architecture of this app is solid!",
        "Client-server model working perfectly!",
        "I'm impressed with the performance!",
        "TCP sockets are reliable!",
        "Concurrent connections handled well!",
        "This is a great learning experience!"
    };
    
    private static final String[] WELCOME_MESSAGES = {
        "Hello everyone! I'm ChatBot, your friendly chat assistant!",
        "ChatBot here! Feel free to chat with me anytime!",
        "Welcome to the chat! I'll be sharing tips and fun facts!"
    };
    
    private static final String[] CHAT_TIPS = {
        "Tip: Use /help to see available commands!",
        "Tip: Be respectful and kind to other users!",
        "Tip: You can use /quit to disconnect from the chat.",
        "Tip: Press Enter to send your messages quickly!",
        "Tip: The chat supports real-time messaging with all connected users!",
        "Tip: Your messages are timestamped for easy tracking!",
        "Tip: Multiple users can chat simultaneously thanks to multithreading!"
    };
    
    private static final String[] FUN_FACTS = {
        "Fun Fact: This chat app uses Java Socket Programming for real-time communication!",
        "Fun Fact: Each client runs on a separate thread for concurrent connections!",
        "Fun Fact: Java was created by James Gosling at Sun Microsystems in 1995!",
        "Fun Fact: The first version of Java was called Oak!",
        "Fun Fact: Multithreading allows multiple users to chat at the same time!",
        "Fun Fact: TCP sockets ensure reliable message delivery!",
        "Fun Fact: This server can handle multiple clients using the thread-per-connection model!"
    };
    
    private static final String[] JOKES = {
        "[JOKE] Why do programmers prefer dark mode? Because light attracts bugs!",
        "[JOKE] Why do Java developers wear glasses? Because they don't C#!",
        "[JOKE] What's a programmer's favorite hangout place? Foo Bar!",
        "[JOKE] Why did the programmer quit his job? Because he didn't get arrays!",
        "[JOKE] How many programmers does it take to change a light bulb? None, that's a hardware problem!",
        "[JOKE] Why do programmers always mix up Halloween and Christmas? Because Oct 31 == Dec 25!",
        "[JOKE] What do you call a programmer from Finland? Nerdic!"
    };
    
    private static final String[] MOTIVATIONAL = {
        "Keep coding, keep learning, keep growing!",
        "Every expert was once a beginner. Keep going!",
        "The best way to predict the future is to code it!",
        "Code is like humor. When you have to explain it, it's bad!",
        "First, solve the problem. Then, write the code!",
        "Talk is cheap. Show me the code! - Linus Torvalds",
        "The only way to learn a new programming language is by writing programs in it!"
    };
    
    private static final String[] INTERACTIVE = {
        "[Q] Question: What's your favorite programming language?",
        "[Q] Question: Are you working on any interesting projects?",
        "[Q] Poll: Who here prefers tabs over spaces?",
        "[Q] Question: What's the most challenging bug you've ever fixed?",
        "[Q] Topic: Let's discuss - What makes clean code?",
        "[Q] Question: Frontend or Backend development?",
        "[Q] Share: What's your favorite coding music?"
    };
    
    private static final String[] EMOJI_MESSAGES = {
        "Great conversation going on here!",
        "The chat is getting lively!",
        "Energy levels: Maximum!",
        "This chat is on fire!",
        "Love seeing active discussions!",
        "Creativity flowing in the chat!",
        "What a wonderful community!"
    };

    public ChatBot() {
        this.random = new Random();
        this.timer = new Timer(true);
        this.demoUserTimer = new Timer(true);
    }

    public void start() {
        sendWelcomeMessage();
        
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                sendRandomMessage();
            }
        }, 120000, 180000);
        
        demoUserTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                sendDemoUserMessage();
            }
        }, 15000, 15000);
    }

    private void sendWelcomeMessage() {
        String message = getRandomMessage(WELCOME_MESSAGES);
        broadcastBotMessage(message);
    }

    private void sendRandomMessage() {
        messageCount++;
        String message;
        
        int messageType = messageCount % 7;
        
        switch (messageType) {
            case 0:
                message = getRandomMessage(CHAT_TIPS);
                break;
            case 1:
                message = getRandomMessage(FUN_FACTS);
                break;
            case 2:
                message = getRandomMessage(JOKES);
                break;
            case 3:
                message = getRandomMessage(MOTIVATIONAL);
                break;
            case 4:
                message = getRandomMessage(INTERACTIVE);
                break;
            case 5:
                message = getRandomMessage(EMOJI_MESSAGES);
                break;
            default:
                message = "ChatBot is here to help! Type your messages to chat with others!";
                break;
        }
        
        broadcastBotMessage(message);
    }

    private String getRandomMessage(String[] messages) {
        return messages[random.nextInt(messages.length)];
    }

    private void sendDemoUserMessage() {
        String username = DEMO_USERNAMES[random.nextInt(DEMO_USERNAMES.length)];
        String message = DEMO_MESSAGES[random.nextInt(DEMO_MESSAGES.length)];
        
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
        String timestamp = now.format(formatter);
        
        String formattedMessage = "[" + timestamp + "] " + username + ": " + message;
        ChatServer.broadcastSystemMessage(formattedMessage);
        System.out.println(formattedMessage);
    }

    private void broadcastBotMessage(String message) {
        String formattedMessage = "[BOT] " + message;
        ChatServer.broadcastSystemMessage(formattedMessage);
        System.out.println(formattedMessage);
    }

    public void sendMessage(String message) {
        broadcastBotMessage(message);
    }

    public void stop() {
        if (timer != null) {
            timer.cancel();
        }
        if (demoUserTimer != null) {
            demoUserTimer.cancel();
        }
        broadcastBotMessage("ChatBot is signing off. Goodbye everyone!");
    }

    public void announceUserMilestone(int userCount) {
        if (userCount == 5) {
            broadcastBotMessage("Wow! We have 5 users in the chat now! Party time!");
        } else if (userCount == 10) {
            broadcastBotMessage("Amazing! 10 users online! This chat is getting popular!");
        } else if (userCount % 10 == 0 && userCount > 0) {
            broadcastBotMessage("Milestone: " + userCount + " users have joined! Keep the conversation going!");
        }
    }

    public void sendTimeBasedGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        String greeting;
        
        if (hour < 12) {
            greeting = "[MORNING] Good morning everyone! Hope you have a productive day!";
        } else if (hour < 18) {
            greeting = "[AFTERNOON] Good afternoon! Keep up the great work!";
        } else {
            greeting = "[EVENING] Good evening! Hope you're having a relaxing time!";
        }
        
        broadcastBotMessage(greeting);
    }
}
