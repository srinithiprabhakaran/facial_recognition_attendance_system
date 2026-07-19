package security;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Encryption manager for securing face templates and sensitive data
 * Uses AES encryption for data protection
 */
public class EncryptionManager {
    
    private static final Logger logger = LogManager.getLogger(EncryptionManager.class);
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";
    private static final String KEY_FILE = "security.key";
    
    private SecretKey secretKey;
    
    public EncryptionManager() {
        initializeKey();
    }
    
    /**
     * Initialize or load the encryption key
     */
    private void initializeKey() {
        try {
            File keyFile = new File(KEY_FILE);
            
            if (keyFile.exists()) {
                // Load existing key
                loadKey();
                logger.info("Encryption key loaded from file");
            } else {
                // Generate new key
                generateKey();
                saveKey();
                logger.info("New encryption key generated and saved");
            }
            
        } catch (Exception e) {
            logger.error("Failed to initialize encryption key", e);
            throw new RuntimeException("Encryption initialization failed", e);
        }
    }
    
    /**
     * Generate a new AES key
     */
    private void generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(256, new SecureRandom());
        secretKey = keyGenerator.generateKey();
    }
    
    /**
     * Save the key to file
     */
    private void saveKey() throws Exception {
        String encodedKey = Base64.getEncoder().encodeToString(secretKey.getEncoded());
        Files.write(Paths.get(KEY_FILE), encodedKey.getBytes());
    }
    
    /**
     * Load the key from file
     */
    private void loadKey() throws Exception {
        byte[] keyBytes = Files.readAllBytes(Paths.get(KEY_FILE));
        String encodedKey = new String(keyBytes);
        byte[] decodedKey = Base64.getDecoder().decode(encodedKey);
        secretKey = new SecretKeySpec(decodedKey, ALGORITHM);
    }
    
    /**
     * Encrypt a file
     * @param inputFilePath Path to the file to encrypt
     * @param outputFilePath Path for the encrypted file
     * @return true if encryption successful, false otherwise
     */
    public boolean encryptFile(String inputFilePath, String outputFilePath) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            
            byte[] inputBytes = Files.readAllBytes(Paths.get(inputFilePath));
            byte[] encryptedBytes = cipher.doFinal(inputBytes);
            
            Files.write(Paths.get(outputFilePath), encryptedBytes);
            
            logger.debug("File encrypted: {} -> {}", inputFilePath, outputFilePath);
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to encrypt file: {}", inputFilePath, e);
            return false;
        }
    }
    
    /**
     * Decrypt a file
     * @param inputFilePath Path to the encrypted file
     * @param outputFilePath Path for the decrypted file
     * @return true if decryption successful, false otherwise
     */
    public boolean decryptFile(String inputFilePath, String outputFilePath) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            
            byte[] encryptedBytes = Files.readAllBytes(Paths.get(inputFilePath));
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            Files.write(Paths.get(outputFilePath), decryptedBytes);
            
            logger.debug("File decrypted: {} -> {}", inputFilePath, outputFilePath);
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to decrypt file: {}", inputFilePath, e);
            return false;
        }
    }
    
    /**
     * Encrypt data as string
     * @param data Data to encrypt
     * @return Encrypted data as Base64 string, or null if failed
     */
    public String encryptData(String data) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            
            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
            
        } catch (Exception e) {
            logger.error("Failed to encrypt data", e);
            return null;
        }
    }
    
    /**
     * Decrypt data from string
     * @param encryptedData Encrypted data as Base64 string
     * @return Decrypted data, or null if failed
     */
    public String decryptData(String encryptedData) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            return new String(decryptedBytes);
            
        } catch (Exception e) {
            logger.error("Failed to decrypt data", e);
            return null;
        }
    }
    
    /**
     * Encrypt byte array
     * @param data Data to encrypt
     * @return Encrypted data, or null if failed
     */
    public byte[] encryptBytes(byte[] data) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return cipher.doFinal(data);
            
        } catch (Exception e) {
            logger.error("Failed to encrypt bytes", e);
            return null;
        }
    }
    
    /**
     * Decrypt byte array
     * @param encryptedData Encrypted data
     * @return Decrypted data, or null if failed
     */
    public byte[] decryptBytes(byte[] encryptedData) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return cipher.doFinal(encryptedData);
            
        } catch (Exception e) {
            logger.error("Failed to decrypt bytes", e);
            return null;
        }
    }
    
    /**
     * Generate a secure hash for passwords or data validation
     * @param data Data to hash
     * @return Hash as Base64 string
     */
    public String generateHash(String data) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data.getBytes());
            return Base64.getEncoder().encodeToString(hash);
            
        } catch (Exception e) {
            logger.error("Failed to generate hash", e);
            return null;
        }
    }
    
    /**
     * Verify if data matches the hash
     * @param data Original data
     * @param hash Hash to verify against
     * @return true if matches, false otherwise
     */
    public boolean verifyHash(String data, String hash) {
        String computedHash = generateHash(data);
        return computedHash != null && computedHash.equals(hash);
    }
}
