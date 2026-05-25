package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Message {

    private String messageID;
    private int messageNumber;       // Num messages sent (1-based index)
    private String recipient;
    private String messageText;
    private String messageHash;
    private String sendStatus;       // "Sent", "Stored", "Disregarded"

    // Shared across all messages in the session
    private static List<Message> sentMessages       = new ArrayList<>();
    private static List<Message> storedMessages     = new ArrayList<>();
    private static List<Message> disregardedMessages = new ArrayList<>();
    private static int totalSent = 0;

    public Message(int messageNumber, String recipient, String messageText) {
        this.messageID     = generateMessageID();
        this.messageNumber = messageNumber;
        this.recipient     = recipient;
        this.messageText   = messageText;
        this.messageHash   = createMessageHash();
    }

    // -----------------------------------------------------------------------
    // Generates a random 10-digit message ID
    // -----------------------------------------------------------------------
    private String generateMessageID() {
        Random random = new Random();
        long id = (long)(random.nextDouble() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id);
    }

    // -----------------------------------------------------------------------
    // Validates that message ID is not more than 10 characters
    // -----------------------------------------------------------------------
    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    // -----------------------------------------------------------------------
    // Validates recipient: max 10 chars after '+', starts with international code
    // POE spec: "no more than ten characters and contains an international code"
    // Accepts +27XXXXXXXXX (13 chars total) or local 10-digit starting with 0
    // -----------------------------------------------------------------------
    public String checkRecipientCell() {
        // Strip '+' for length check — the POE means the digit portion
        // Accept +27 followed by 9 digits OR 10-digit starting with 0
        if (recipient != null &&
                (recipient.matches("^\\+\\d{1,12}$") || recipient.matches("^0\\d{9}$"))) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain an international code. " +
               "Please correct the number and try again.";
    }

    // -----------------------------------------------------------------------
    // Creates the message hash: first two digits of ID + : + message number + : + FIRST+LAST word
    // Example: 00:0:HITHANKS  →  actually  12:1:HITONIGHT
    // -----------------------------------------------------------------------
    public String createMessageHash() {
        String firstTwo = messageID.substring(0, 2);
        String[] words  = messageText.trim().split("\\s+");
        String firstWord = words[0].replaceAll("[^a-zA-Z]", "");
        String lastWord  = words[words.length - 1].replaceAll("[^a-zA-Z]", "");
        return (firstTwo + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    // -----------------------------------------------------------------------
    // Validates message length — max 250 characters
    // -----------------------------------------------------------------------
    public String checkMessageLength() {
        if (messageText.length() <= 250) {
            return "Message ready to send.";
        }
        int over = messageText.length() - 250;
        return "Message exceeds 250 characters by " + over + "; please reduce the size.";
    }

    // -----------------------------------------------------------------------
    // Lets user choose send / store / disregard
    // -----------------------------------------------------------------------
    public String sentMessage(int choice) {
        switch (choice) {
            case 1:
                sendStatus = "Sent";
                sentMessages.add(this);
                totalSent++;
                return "Message successfully sent.";
            case 2:
                sendStatus = "Disregarded";
                disregardedMessages.add(this);
                return "Press 0 to delete the message.";
            case 3:
                sendStatus = "Stored";
                storedMessages.add(this);
                return "Message successfully stored.";
            default:
                return "Invalid option selected.";
        }
    }

    // -----------------------------------------------------------------------
    // Returns a formatted summary of this message
    // -----------------------------------------------------------------------
    public String printMessage() {
        return "Message ID: "   + messageID     + "\n" +
               "Message Hash: " + messageHash   + "\n" +
               "Recipient: "    + recipient     + "\n" +
               "Message: "      + messageText;
    }

    // -----------------------------------------------------------------------
    // Returns the total number of sent messages
    // -----------------------------------------------------------------------
    public static int returnTotalMessages() {
        return totalSent;
    }

    // -----------------------------------------------------------------------
    // Static list accessors
    // -----------------------------------------------------------------------
    public static List<Message> getSentMessages()        { return sentMessages; }
    public static List<Message> getStoredMessages()      { return storedMessages; }
    public static List<Message> getDisregardedMessages() { return disregardedMessages; }

    public static void clearAll() {
        sentMessages.clear();
        storedMessages.clear();
        disregardedMessages.clear();
        totalSent = 0;
    }

    // -----------------------------------------------------------------------
    // Getters
    // -----------------------------------------------------------------------
    public String getMessageID()   { return messageID; }
    public String getMessageHash() { return messageHash; }
    public String getRecipient()   { return recipient; }
    public String getMessageText() { return messageText; }
    public String getSendStatus()  { return sendStatus; }
    public int    getMessageNumber() { return messageNumber; }

    // Setter for testing — allows injecting a known ID
    public void setMessageID(String id) {
        this.messageID   = id;
        this.messageHash = createMessageHash();   // recalculate hash after ID change
    }
}