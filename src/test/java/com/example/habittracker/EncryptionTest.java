package com.example.habittracker;

import com.example.habittracker.service.EncryptionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for encryption functionality.
 */
@SpringBootTest
@ActiveProfiles("test")
public class EncryptionTest {

    @Autowired
    private EncryptionService encryptionService;

    @Test
    public void testEncryptionDecryption() {
        // Test data
        String originalText = "John Doe";
        String originalEmail = "john.doe@example.com";
        String originalPassword = "SecurePassword123!";

        // Encrypt
        String encryptedName = encryptionService.encrypt(originalText);
        String encryptedEmail = encryptionService.encrypt(originalEmail);
        String encryptedPassword = encryptionService.encrypt(originalPassword);

        // Verify encryption worked
        assertNotEquals(originalText, encryptedName);
        assertNotEquals(originalEmail, encryptedEmail);
        assertNotEquals(originalPassword, encryptedPassword);

        // Verify encrypted data is different from original
        assertTrue(encryptedName.length() > originalText.length());
        assertTrue(encryptedEmail.length() > originalEmail.length());
        assertTrue(encryptedPassword.length() > originalPassword.length());

        // Decrypt
        String decryptedName = encryptionService.decrypt(encryptedName);
        String decryptedEmail = encryptionService.decrypt(encryptedEmail);
        String decryptedPassword = encryptionService.decrypt(encryptedPassword);

        // Verify decryption worked
        assertEquals(originalText, decryptedName);
        assertEquals(originalEmail, decryptedEmail);
        assertEquals(originalPassword, decryptedPassword);
    }

    @Test
    public void testIsEncrypted() {
        String plainText = "Hello World";
        String encryptedText = encryptionService.encrypt(plainText);

        assertFalse(encryptionService.isEncrypted(plainText));
        assertTrue(encryptionService.isEncrypted(encryptedText));
    }

    @Test
    public void testNullAndEmptyHandling() {
        assertNull(encryptionService.encrypt(null));
        assertEquals("", encryptionService.encrypt(""));
        
        assertNull(encryptionService.decrypt(null));
        assertEquals("", encryptionService.decrypt(""));
    }
}
