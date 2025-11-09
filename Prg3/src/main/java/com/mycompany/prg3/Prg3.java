/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.prg3;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JOptionPane;

/**
 *
 * @author Dhunraj-Home
 */
public class Prg3 {
// Registered user info
    static String registeredUsername;
    static String registeredPassword;
    static String registeredPhone;
 
    // Cunts messages stored or sent
    static int totalMessagesSent = 0;
    static int messageNumber = 0;
 
    // === Message Data Storage (from Part3MessageManager) ===
    static ArrayList<String> sentMessages = new ArrayList<>();
    static ArrayList<String> disregardedMessages = new ArrayList<>();
    static ArrayList<String> storedMessages = new ArrayList<>();
    static ArrayList<String> recipients = new ArrayList<>();
    static ArrayList<String> messageIDs = new ArrayList<>();
    static ArrayList<String> messageHashes = new ArrayList<>();
    
public static void main(String[] args){
    JOptionPane.showMessageDialog(null, "Welcome to QuickChat!");
        registerUser();//begin registration process
        //If credentials are correct, continue to login
 
        if (loginUser()) {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:blue\">Login successful. Redirecting to QuickChat...</b></html>");
            runMainMenu();
        } else {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\"Login failed. Exiting app.</b></html>");
        }
    }
 
    public static void registerUser() {
        boolean valid = false;
        while (!valid) {
            //Validates username
            registeredUsername = JOptionPane.showInputDialog("Create a username (must contain _ and max 5 chars):");
            if (!(registeredUsername != null && registeredUsername.contains("_") && registeredUsername.length() <= 5)) {
                JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Username invalid.</b></html>");
                continue;
            }
            //Validates password
            registeredPassword = JOptionPane.showInputDialog("Create password (8+ chars, 1 capital, 1 number, 1 special):");
            if (!(registeredPassword != null && registeredPassword.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$"))) {
                JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Password invalid.</b></html>");
                continue;
            }
            //Validates cellphone number
            registeredPhone = JOptionPane.showInputDialog("Enter phone number (+27xxxxxxxxx):");
            if (!(registeredPhone != null && registeredPhone.matches("^\\+27[6-8]\\d{8}$"))) {
                JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Phone number invalid.</b></html>");
                continue;
            }
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:green\">Registration successful!</b></html>");
            valid = true;
        }
    }
 
    public static boolean loginUser() {
        //Checks login details against the registered ones
        String user = JOptionPane.showInputDialog("Login - Enter your username:");
        String pass = JOptionPane.showInputDialog("Enter your specific password:");
        return user != null && pass != null && user.equals(registeredUsername) && pass.equals(registeredPassword);
    }
 
    // Main menu with message system + message manager options
    public static void runMainMenu() {
        //Display the main menu for the QuickChat
        boolean keepRunning = true;
 
        while (keepRunning) {
            String[] options = {
                "Send Messages",  
                "Message Manager",
                "Quit"
            };
            int choice = JOptionPane.showOptionDialog(null, "Choose an option:", "Main Menu",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
 
            switch (choice) {
                case 0 -> sendMessages();
                case 1 -> messageManagerMenu();
                case 2, JOptionPane.CLOSED_OPTION -> {
                    keepRunning = false;
                    JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Goodbye! You have exited the program.</b></html>");
                }
                default -> JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Invalid choice!</b></html>");
            }
        }
    }
 
    // Send messages interface (from Code 1), now also stores in arrays (Code 2)
    //Allow multiple messages to be sent and managed by the user
    public static void sendMessages() {
        String inputCount = JOptionPane.showInputDialog("How many messages would you like to send?");
        if (inputCount == null) return;
        int count;
        try {
            count = Integer.parseInt(inputCount);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Invalid number.</b></html>");
            return;
        }
 
        for (int i = 0; i < count; i++) {
            messageNumber++;
            String messageID = generateMessageID();
             //VAlidates recipient's South African number
 
            String recipient = JOptionPane.showInputDialog("Enter recipient number (+27xxxxxxxxx):");
            if (recipient == null || !recipient.matches("^\\+27\\d{9}$")) {
                JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Invalid cell number format!</b></html>");
                i--;
                continue;
            }
            //Limits message to 250 characters
            String message = JOptionPane.showInputDialog("Enter message (max 250 characters):");
            if (message == null) {
                i--;
                continue;
            }
            if (message.length() > 250) {
                JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Message is too long by</b></html> " + (message.length() - 250) + " characters!");
                i--;
                continue;
            }
            //Allows the user to choose what to do with the message
            String hash = generateMessageHash(messageID, messageNumber, message);
 
            String[] actions = {"Send", "Disregard", "Store"};
            int action = JOptionPane.showOptionDialog(null, "What do you want to do?", "Message Options",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, actions, actions[0]);
 
            switch (action) {
                case 0 -> {
                    totalMessagesSent++;
                    // Add to sent message arrays
                    sentMessages.add(message);
                    recipients.add(recipient);
                    //Generates a random 10-digit message ID
                    messageIDs.add(messageID);
                    //Creates a simple hash for each message
                    messageHashes.add(hash);
                    
                    //Displays the details of messages sent 
                    displayMessageDetails(messageID, hash, recipient, message);
                    JOptionPane.showMessageDialog(null, "<html><b style=\"color:green\">Message successfully sent.</b></html>");
                }
                case 1 -> {
                    disregardedMessages.add(message);
                    JOptionPane.showMessageDialog(null, "<html><b style=\"color:orange\">Message disregarded.</b></html>");
                }
                case 2 -> {
                    storedMessages.add("Recipient: " + recipient + " | Message: " + message);
                    writeMessageToJSON(messageID, hash, recipient, message);
                    JOptionPane.showMessageDialog(null, "<html><b style=\"color:green\">Message stored.</b></html>");
                }
                default -> {
                    JOptionPane.showMessageDialog(null, "<html><b style=\"color:orange\">No action taken.</b></html>");
                    i--;
                }
            }
        }
        JOptionPane.showMessageDialog(null, "Total messages sent: " + totalMessagesSent);
    }
 
    // === Message Manager menu with GUI equivalents methods ===
    public static void messageManagerMenu() {
        boolean running = true;
        while (running) {
            String[] options = {
                "Display all messages sent",
                "Display longest message sent",
                "Search via Message ID",
                "Search messages to certain recipient",
                "Delete message by hash",
                "Show full report",
                "Back to Main Menu"
            };
            int choice = JOptionPane.showOptionDialog(null, "Message Manager Options:", "Message Manager",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
 
            switch (choice) {
                case 0 -> displaySendersAndRecipients();
                case 1 -> displayLongestMessage();
                case 2 -> {
                    String id = JOptionPane.showInputDialog("Enter Message ID:");
                    if (id != null) searchByMessageID(id);
                }
                case 3 -> {
                    String recipient = JOptionPane.showInputDialog("Enter Recipient Number:");
                    if (recipient != null) searchByRecipient(recipient);
                }
                case 4 -> {
                    String hash = JOptionPane.showInputDialog("Enter Message Hash:");
                    if (hash != null) deleteByMessageHash(hash);
                }
                case 5 -> displayReport();
                case 6, JOptionPane.CLOSED_OPTION -> running = false;
                default -> JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Invalid choice.</b></html>");
            }
        }
    }
 
    // methods to manage messages
    public static void displaySendersAndRecipients() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:orange\">No sent messages to display.</b></html>");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sentMessages.size(); i++) {
            sb.append("Recipient: ").append(recipients.get(i)).append("\n");
            sb.append("Message: ").append(sentMessages.get(i)).append("\n");
            sb.append("Hash: ").append(messageHashes.get(i)).append("\n");
            sb.append("ID: ").append(messageIDs.get(i)).append("\n");
            sb.append("---------------------------\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString(), "Sent Messages", JOptionPane.INFORMATION_MESSAGE);
    }
 // shows message with most characters
    public static void displayLongestMessage() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:orange\">No sent messages.</b></html>");
            return;
        }
        String longest = "";
        for (String msg : sentMessages) {
            if (msg.length() > longest.length()) {
                longest = msg;
            }
        }
        JOptionPane.showMessageDialog(null, "Longest Sent Message:\n" + longest);
    }
 //if message ID is on hand it can be used to find particular messages
    public static void searchByMessageID(String id) {
        for (int i = 0; i < messageIDs.size(); i++) {
            if (messageIDs.get(i).equals(id)) {
                String msgDetails = "Recipient: " + recipients.get(i) + "\nMessage: " + sentMessages.get(i);
                JOptionPane.showMessageDialog(null, msgDetails, "Search Result", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Message ID not found.</b></html>");
    }
 //shows messages to specific recipients
    public static void searchByRecipient(String recipientNumber) {
        StringBuilder sb = new StringBuilder("Messages to " + recipientNumber + ":\n");
        boolean found = false;
        for (int i = 0; i < recipients.size(); i++) {
            if (recipients.get(i).equals(recipientNumber)) {
                sb.append(sentMessages.get(i)).append("\n");
                found = true;
            }
        }
        //shows stored messages by user
        for (String stored : storedMessages) {
            if (stored.contains(recipientNumber)) {
                sb.append(stored).append("\n");
                found = true;
            }
        }
        if (!found) {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">No messages found for recipient:</b></html> " + recipientNumber);
        } else {
            JOptionPane.showMessageDialog(null, sb.toString(), "Messages by Recipient", JOptionPane.INFORMATION_MESSAGE);
        }
    }
 //deletes messages selected by user
    public static void deleteByMessageHash(String hash) {
        for (int i = 0; i < messageHashes.size(); i++) {
            if (messageHashes.get(i).equals(hash)) {
                String msg = sentMessages.get(i);
                sentMessages.remove(i);
                recipients.remove(i);
                messageIDs.remove(i);
                messageHashes.remove(i);
                JOptionPane.showMessageDialog(null, "<html><b style=\"color:orange\">Deleted message:\n</b></html>" + msg);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "<html><b style=\"color:red\">Message hash not found.</b></html>");
    }
 
    public static void displayReport() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "<html><b style=\"color:orange\">No sent messages to report.</b></html>");
            return;
        }
        StringBuilder sb = new StringBuilder("~~~~~ REPORT OF SENT MESSAGES ~~~~~\n");
        for (int i = 0; i < sentMessages.size(); i++) {
            sb.append("Message ID: ").append(messageIDs.get(i)).append("\n");
            sb.append("Message Hash: ").append(messageHashes.get(i)).append("\n");
            sb.append("Recipient: ").append(recipients.get(i)).append("\n");
            sb.append("Message: ").append(sentMessages.get(i)).append("\n");
            sb.append("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString(), "Message Report", JOptionPane.INFORMATION_MESSAGE);
    }
 
    //Helper methods from Code 1
    public static String generateMessageID() {
        return String.format("%010d", new Random().nextInt(1_000_000_000));
    }
 
    public static String generateMessageHash(String id, int num, String msg) {
        String[] words = msg.trim().split(" ");
        String first = words.length > 0 ? words[0] : "";
        String last = words.length > 1 ? words[words.length - 1] : "";
        return (id.substring(0, 2) + ":" + num + ":" + first + last).toUpperCase();
    }
 //DISPLAYS ALL INFO OF THE MESSAGE
    public static void displayMessageDetails(String id, String hash, String recipient, String message) {
        JOptionPane.showMessageDialog(null,
                "Message ID: " + id +
                        "\nHash: " + hash +
                        "\nRecipient: " + recipient +
                        "\nMessage: " + message);
    }
 // Simulates JSON writing without external libraries
    public static void writeMessageToJSON(String messageID, String hash, String recipient, String message) {
        StringBuilder jsonEntry = new StringBuilder();
        jsonEntry.append("{\n");
        jsonEntry.append("  \"MessageID\": \"").append(messageID).append("\",\n");
        jsonEntry.append("  \"MessageHash\": \"").append(hash).append("\",\n");
        jsonEntry.append("  \"Recipient\": \"").append(recipient).append("\",\n");
        jsonEntry.append("  \"Message\": \"").append(message.replace("\"", "\\\"")).append("\"\n");
        jsonEntry.append("},\n");
 
        try (FileWriter file = new FileWriter("Jsonnew.json", true)) { // append mode
            file.write(jsonEntry.toString());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error writing file: " + e.getMessage());
        }
    }
}
