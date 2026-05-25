package main;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        User user;
        String registrationStatus = "";

        // ===================================================================
        // PART 1 — REGISTRATION
        // ===================================================================

        // First name & last name — no validation rules, just collect once
        System.out.print("Register: Enter your first name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Register: Enter your last name: ");
        String lastName = scanner.nextLine().trim();

        // Username — loop until valid
        String username;
        while (true) {
            System.out.print("Register: Enter a username (must contain '_' and be no more than 5 characters): ");
            username = scanner.nextLine().trim();
            User tempUser = new User(username, "", "", "", "");
            if (tempUser.checkUserName()) break;
            System.out.println("Username is not correctly formatted; please ensure that your username " +
                               "contains an underscore and is no more than five characters in length.");
        }

        // Password — loop until valid
        String password;
        while (true) {
            System.out.print("Register: Enter a password (8+ chars, uppercase, lowercase, number, special char): ");
            password = scanner.nextLine().trim();
            User tempUser = new User(username, password, "", "", "");
            if (tempUser.checkPasswordComplexity()) break;
            System.out.println("Password is not correctly formatted; please ensure that the password " +
                               "contains at least eight characters, a capital letter, a number, and a special character.");
        }

        // Phone — loop until valid
        String phone;
        while (true) {
            System.out.print("Register: Enter your SA cell number (e.g. +27838968976): ");
            phone = scanner.nextLine().trim();
            User tempUser = new User(username, password, phone, "", "");
            if (tempUser.checkCellPhoneNumber()) break;
            System.out.println("Cell number is incorrectly formatted or does not contain an international code; " +
                               "please correct the number and try again.");
        }

        // All fields valid — register
        user = new User(username, password, phone, firstName, lastName);
        registrationStatus = user.registerUser();   // will always be "User successfully registered."
        System.out.println(registrationStatus);

        // ===================================================================
        // PART 1 — LOGIN
        // ===================================================================
        boolean loggedIn = false;
        while (!loggedIn) {
            System.out.print("Login: Enter your username: ");
            String loginUser = scanner.nextLine();

            System.out.print("Login: Enter your password: ");
            String loginPass = scanner.nextLine();

            loggedIn = user.login(loginUser.trim(), loginPass.trim());
            System.out.println(user.returnLoginStatus(loggedIn));
        }

        // ===================================================================
        // PART 2 — QUICKCHAT MESSAGING
        // ===================================================================
        System.out.println("\nWelcome to QuickChat.");

        System.out.print("How many messages would you like to send? ");
        int maxMessages = 0;
        while (maxMessages <= 0) {
            try {
                maxMessages = Integer.parseInt(scanner.nextLine().trim());
                if (maxMessages <= 0) System.out.print("Please enter a positive number: ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }

        boolean running = true;
        int messageCount = 0;

        while (running) {
            System.out.println("\n--- QuickChat Menu ---");
            System.out.println("1) Send Messages");
            System.out.println("2) Show recently sent messages");
            System.out.println("3) Quit");
            System.out.print("Select an option: ");

            String menuChoice = scanner.nextLine().trim();

            switch (menuChoice) {
                case "1":
                    if (messageCount >= maxMessages) {
                        System.out.println("You have reached your message limit of " + maxMessages + ".");
                        break;
                    }
                    messageCount = sendMessageFlow(scanner, messageCount, maxMessages);
                    break;

                case "2":
                    System.out.println("Coming Soon.");
                    break;

                case "3":
                    running = false;
                    System.out.println("Total messages sent: " + Message.returnTotalMessages());
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1, 2, or 3.");
            }
        }

        scanner.close();
    }

    // -----------------------------------------------------------------------
    // Handles the full send-message flow for one message; returns updated count
    // -----------------------------------------------------------------------
    private static int sendMessageFlow(Scanner scanner, int messageCount, int maxMessages) {

        // Recipient
        String recipient;
        while (true) {
            System.out.print("Enter recipient cell number (e.g. +27718693002): ");
            recipient = scanner.nextLine().trim();
            // Temporary message to validate recipient
            Message tempMsg = new Message(messageCount + 1, recipient, "test");
            String recipientCheck = tempMsg.checkRecipientCell();
            System.out.println(recipientCheck);
            if (recipientCheck.equals("Cell phone number successfully captured.")) break;
        }

        // Message text
        String messageText;
        while (true) {
            System.out.print("Enter message (max 250 characters): ");
            messageText = scanner.nextLine();
            Message tempMsg = new Message(messageCount + 1, recipient, messageText);
            String lengthCheck = tempMsg.checkMessageLength();
            System.out.println(lengthCheck);
            if (lengthCheck.equals("Message ready to send.")) break;
        }

        // Build the real message
        messageCount++;
        Message message = new Message(messageCount, recipient, messageText);

        // Display details
        System.out.println("\n--- Message Details ---");
        System.out.println(message.printMessage());
        System.out.println("Message Hash: " + message.getMessageHash());

        // Send / Discard / Store
        System.out.println("\nWhat would you like to do?");
        System.out.println("1) Send Message");
        System.out.println("2) Disregard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Select an option: ");

        int sendChoice = 0;
        while (sendChoice < 1 || sendChoice > 3) {
            try {
                sendChoice = Integer.parseInt(scanner.nextLine().trim());
                if (sendChoice < 1 || sendChoice > 3) {
                    System.out.print("Please enter 1, 2, or 3: ");
                }
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter 1, 2, or 3: ");
            }
        }

        String result = message.sentMessage(sendChoice);
        System.out.println(result);

        // Show running total if we've hit the limit
        if (messageCount >= maxMessages) {
            System.out.println("\nAll " + maxMessages + " messages have been processed.");
            System.out.println("Total messages sent: " + Message.returnTotalMessages());
        }

        return messageCount;
    }
}

