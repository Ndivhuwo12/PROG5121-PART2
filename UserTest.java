package test;

import main.User;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for PROG5121 POE Part 1 — User class.
 * Test data: username kyl_1, password Ch&&sec@ke99!, phone +27838968976
 */
public class UserTest {

    // -----------------------------------------------------------------------
    // checkUserName
    // -----------------------------------------------------------------------
    @Test
    public void testCheckUserName_Success() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertTrue(user.checkUserName());
    }

    @Test
    public void testCheckUserName_TooLong() {
        User user = new User("kyle!1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertFalse(user.checkUserName());
    }

    @Test
    public void testCheckUserName_NoUnderscore() {
        User user = new User("kyl1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertFalse(user.checkUserName());
    }

    // -----------------------------------------------------------------------
    // checkPasswordComplexity
    // -----------------------------------------------------------------------
    @Test
    public void testCheckPasswordComplexity_Success() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertTrue(user.checkPasswordComplexity());
    }

    @Test
    public void testCheckPasswordComplexity_TooShort() {
        User user = new User("kyl_1", "Ch@1", "+27838968976", "Kyle", "Smith");
        assertFalse(user.checkPasswordComplexity());
    }

    @Test
    public void testCheckPasswordComplexity_NoSpecialChar() {
        User user = new User("kyl_1", "Password1", "+27838968976", "Kyle", "Smith");
        assertFalse(user.checkPasswordComplexity());
    }

    @Test
    public void testCheckPasswordComplexity_NoUppercase() {
        User user = new User("kyl_1", "password1!", "+27838968976", "Kyle", "Smith");
        assertFalse(user.checkPasswordComplexity());
    }

    @Test
    public void testCheckPasswordComplexity_NoDigit() {
        User user = new User("kyl_1", "Password!", "+27838968976", "Kyle", "Smith");
        assertFalse(user.checkPasswordComplexity());
    }

    // -----------------------------------------------------------------------
    // checkCellPhoneNumber
    // -----------------------------------------------------------------------
    @Test
    public void testCheckCellPhoneNumber_Success() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertTrue(user.checkCellPhoneNumber());
    }

    @Test
    public void testCheckCellPhoneNumber_NoInternationalCode() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "0838968976", "Kyle", "Smith");
        assertFalse(user.checkCellPhoneNumber());
    }

    @Test
    public void testCheckCellPhoneNumber_TooShort() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+2783896897", "Kyle", "Smith");
        assertFalse(user.checkCellPhoneNumber());
    }

    // -----------------------------------------------------------------------
    // registerUser
    // -----------------------------------------------------------------------
    @Test
    public void testRegisterUser_Success() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertEquals("User successfully registered.", user.registerUser());
    }

    @Test
    public void testRegisterUser_BadUsername() {
        User user = new User("kyle!1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertTrue(user.registerUser().contains("Username is not correctly formatted"));
    }

    @Test
    public void testRegisterUser_BadPassword() {
        User user = new User("kyl_1", "weak", "+27838968976", "Kyle", "Smith");
        assertTrue(user.registerUser().contains("Password is not correctly formatted"));
    }

    @Test
    public void testRegisterUser_BadPhone() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "0838968976", "Kyle", "Smith");
        assertTrue(user.registerUser().contains("Cell number is incorrectly formatted"));
    }

    // -----------------------------------------------------------------------
    // login + returnLoginStatus
    // -----------------------------------------------------------------------
    @Test
    public void testLogin_Success() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertTrue(user.login("kyl_1", "Ch&&sec@ke99!"));
    }

    @Test
    public void testLogin_WrongPassword() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertFalse(user.login("kyl_1", "wrongpass"));
    }

    @Test
    public void testReturnLoginStatus_Success() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertEquals("Welcome Kyle, Smith it is great to see you again.",
                     user.returnLoginStatus(true));
    }

    @Test
    public void testReturnLoginStatus_Failure() {
        User user = new User("kyl_1", "Ch&&sec@ke99!", "+27838968976", "Kyle", "Smith");
        assertEquals("Username or password incorrect, please try again.",
                     user.returnLoginStatus(false));
    }
}