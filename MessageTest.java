package test;

import main.Message;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for PROG5121 POE Part 2 — Message class.
 *
 * Test data supplied by POE:
 *  Message 1: Recipient +27718693002,  "Hi Mike, can you join us for dinner tonight?",  Send
 *  Message 2: Recipient 08575975889,   "Hi Keegan, did you receive the payment?",        Discard
 */
public class MessageTest {

    private Message msg1;   // Test data message 1 — Send
    private Message msg2;   // Test data message 2 — Discard

    @Before
    public void setUp() {
        Message.clearAll();

        msg1 = new Message(1, "+27718693002", "Hi Mike, can you join us for dinner tonight?");
        // Force a deterministic ID so hash is predictable for Test Case 1
        msg1.setMessageID("0012345678");   // first two digits = "00"

        msg2 = new Message(2, "08575975889", "Hi Keegan, did you receive the payment?");
    }

    @After
    public void tearDown() {
        Message.clearAll();
    }

    // -----------------------------------------------------------------------
    // MESSAGE LENGTH TESTS
    // -----------------------------------------------------------------------

    @Test
    public void testMessageLength_Success() {
        // Message under 250 chars
        assertEquals("Message ready to send.", msg1.checkMessageLength());
    }

    @Test
    public void testMessageLength_Failure() {
        // Build a message that is exactly 251 characters long
        String longText = "A".repeat(251);
        Message longMsg = new Message(3, "+27718693002", longText);
        String result = longMsg.checkMessageLength();
        assertTrue("Should report failure",
                result.startsWith("Message exceeds 250 characters by"));
        assertTrue("Should state 1 character over",
                result.contains("by 1"));
    }

    // -----------------------------------------------------------------------
    // RECIPIENT CELL NUMBER TESTS
    // -----------------------------------------------------------------------

    @Test
    public void testRecipientCell_Success() {
        // +27718693002 is a valid international number
        assertEquals("Cell phone number successfully captured.", msg1.checkRecipientCell());
    }

    @Test
    public void testRecipientCell_Failure() {
        // 08575975889 — 11 digits, no international code → should FAIL per POE spec
        assertEquals(
            "Cell phone number is incorrectly formatted or does not contain an " +
            "international code. Please correct the number and try again.",
            msg2.checkRecipientCell()
        );
    }

    // -----------------------------------------------------------------------
    // MESSAGE HASH TEST (Test Case 1)
    // POE expected hash for Message 1: 00:1:HITONIGHT
    // -----------------------------------------------------------------------

    @Test
    public void testMessageHash_TestCase1() {
        // msg1 has forced ID starting with "00" and messageNumber=1
        // Message: "Hi Mike, can you join us for dinner tonight?"
        // First word: "Hi", Last word: "tonight?" → stripped → "tonight"
        // Expected: 00:1:HITONIGHT
        assertEquals("00:1:HITONIGHT", msg1.getMessageHash());
    }

    @Test
    public void testMessageHash_Loop() {
        // Test hashes for both messages in a loop
        String[] expectedFirstTwo = {"00", msg2.getMessageID().substring(0, 2)};
        int[] expectedNums        = {1, 2};
        String[] expectedFirstWords = {"HI", "HI"};
        String[] expectedLastWords  = {"TONIGHT", "PAYMENT"};
        Message[] messages = {msg1, msg2};

        for (int i = 0; i < messages.length; i++) {
            String hash = messages[i].getMessageHash();
            String[] parts = hash.split(":");
            assertEquals("First two digits", expectedFirstTwo[i], parts[0]);
            assertEquals("Message number",   String.valueOf(expectedNums[i]), parts[1]);
            assertTrue("First word in hash",  parts[2].startsWith(expectedFirstWords[i]));
            assertTrue("Last word in hash",   parts[2].endsWith(expectedLastWords[i]));
        }
    }

    // -----------------------------------------------------------------------
    // MESSAGE ID TEST
    // -----------------------------------------------------------------------

    @Test
    public void testMessageID_Generated() {
        // Auto-generated ID should be 10 digits
        Message auto = new Message(1, "+27718693002", "Hello there");
        assertTrue("ID should be <= 10 chars", auto.checkMessageID());
        assertEquals("ID should be exactly 10 chars", 10, auto.getMessageID().length());
        String result = "Message ID generated: " + auto.getMessageID();
        assertTrue(result.startsWith("Message ID generated:"));
    }

    // -----------------------------------------------------------------------
    // SEND / DISREGARD / STORE TESTS
    // -----------------------------------------------------------------------

    @Test
    public void testSentMessage_Send() {
        assertEquals("Message successfully sent.", msg1.sentMessage(1));
        assertEquals(1, Message.returnTotalMessages());
    }

    @Test
    public void testSentMessage_Disregard() {
        assertEquals("Press 0 to delete the message.", msg2.sentMessage(2));
        // Disregarded messages don't increment the sent counter
        assertEquals(0, Message.returnTotalMessages());
    }

    @Test
    public void testSentMessage_Store() {
        Message storeMsg = new Message(3, "+27718693002", "Store me for later");
        assertEquals("Message successfully stored.", storeMsg.sentMessage(3));
        assertEquals(0, Message.returnTotalMessages());
    }
}