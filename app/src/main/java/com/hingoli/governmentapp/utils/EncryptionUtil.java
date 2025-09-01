package com.hingoli.governmentapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Utility class for encryption and decryption operations
 */
public class EncryptionUtil {
    private static final String TAG = "EncryptionUtil";
    
    // Constants for AES encryption
    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String AES_ALGORITHM = "AES";
    private static final int GCM_TAG_LENGTH = 128;
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final String MASTER_KEY_ALIAS = "gov_app_master_key";
    private static final String ENCRYPTED_PREFS_FILE = "encrypted_user_prefs";
    
    /**
     * Encrypt data using AES/GCM/NoPadding
     * @param plainText text to encrypt
     * @return Encrypted string with IV prepended, encoded in Base64
     */
    public static String encrypt(String plainText, SecretKey secretKey) {
        try {
            // Generate a random IV
            byte[] iv = new byte[12]; // GCM recommended IV size
            new SecureRandom().nextBytes(iv);
            
            // Encrypt
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);
            
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            
            // Combine IV and encrypted data and encode
            byte[] combined = new byte[iv.length + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);
            
            return Base64.encodeToString(combined, Base64.DEFAULT);
            
        } catch (Exception e) {
            Log.e(TAG, "Encryption error: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Decrypt data encrypted with AES/GCM/NoPadding
     * @param encryptedData Base64 encoded string containing IV + encrypted data
     * @return Original plaintext or null if decryption failed
     */
    public static String decrypt(String encryptedData, SecretKey secretKey) {
        try {
            // Decode from Base64
            byte[] combined = Base64.decode(encryptedData, Base64.DEFAULT);
            
            // Extract IV and encrypted data
            byte[] iv = new byte[12]; // GCM IV size
            byte[] encrypted = new byte[combined.length - iv.length];
            
            System.arraycopy(combined, 0, iv, 0, iv.length);
            System.arraycopy(combined, iv.length, encrypted, 0, encrypted.length);
            
            // Decrypt
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);
            
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            Log.e(TAG, "Decryption error: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Generate a secure AES key
     * @return SecretKey for AES encryption
     */
    public static SecretKey generateAESKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(AES_ALGORITHM);
            keyGenerator.init(256); // 256-bit key
            return keyGenerator.generateKey();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Key generation error: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Generate and store a key in the Android Keystore
     * @param context Application context
     * @param keyAlias Key alias name
     * @return SecretKey from the keystore
     */
    public static SecretKey getOrCreateKeyStoreKey(Context context, String keyAlias) {
        try {
            KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
            keyStore.load(null);
            
            if (!keyStore.containsAlias(keyAlias)) {
                KeyGenerator keyGenerator = KeyGenerator.getInstance(
                        KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE);
                
                KeyGenParameterSpec keySpec = new KeyGenParameterSpec.Builder(
                        keyAlias,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .setRandomizedEncryptionRequired(true)
                        .build();
                
                keyGenerator.init(keySpec);
                return keyGenerator.generateKey();
            } else {
                return ((KeyStore.SecretKeyEntry) keyStore.getEntry(keyAlias, null)).getSecretKey();
            }
        } catch (Exception e) {
            Log.e(TAG, "Keystore key error: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Create or get encrypted shared preferences
     * @param context Application context
     * @return EncryptedSharedPreferences instance
     */
    public static SharedPreferences getEncryptedSharedPreferences(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context, MASTER_KEY_ALIAS)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            
            return EncryptedSharedPreferences.create(
                    context,
                    ENCRYPTED_PREFS_FILE,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            Log.e(TAG, "Encrypted SharedPreferences error: " + e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Convert a secret key to a Base64 encoded string for storage
     */
    public static String secretKeyToString(SecretKey secretKey) {
        return Base64.encodeToString(secretKey.getEncoded(), Base64.DEFAULT);
    }
    
    /**
     * Convert a Base64 encoded string back to a SecretKey
     */
    public static SecretKey stringToSecretKey(String encodedKey) {
        byte[] decodedKey = Base64.decode(encodedKey, Base64.DEFAULT);
        return new SecretKeySpec(decodedKey, 0, decodedKey.length, AES_ALGORITHM);
    }
} 
