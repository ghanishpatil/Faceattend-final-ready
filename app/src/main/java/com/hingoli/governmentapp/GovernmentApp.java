package com.hingoli.governmentapp;

import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

import com.hingoli.governmentapp.utils.EncryptionUtil;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import javax.crypto.SecretKey;

public class GovernmentApp extends Application {
    private static final String TAG = "GovernmentApp";
    
    // Singleton instance
    private static GovernmentApp instance;
    
    // ML Kit Face Detector
    private FaceDetector faceDetector;
    
    // Encryption key
    private SecretKey appSecretKey;
    
    // Encrypted SharedPreferences
    private SharedPreferences encryptedPrefs;
    
    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize Firebase
        if (FirebaseApp.getApps(this).isEmpty()) {
            try {
                FirebaseApp.initializeApp(this);
                Log.d(TAG, "Firebase initialized successfully");
                
                // Initialize Firestore and Storage after Firebase is initialized
                FirebaseFirestore.getInstance();
                FirebaseStorage.getInstance();
                FirebaseAuth.getInstance();
                
                Log.d(TAG, "Firebase Auth, Firestore and Storage initialized");
            } catch (Exception e) {
                Log.e(TAG, "Error initializing Firebase: " + e.getMessage(), e);
            }
        }
        
        // Initialize encryption
        initializeEncryption();
        
        // Initialize ML Kit Face Detector with high accuracy mode
        try {
            FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                    .build();
            
            faceDetector = FaceDetection.getClient(options);
            Log.d(TAG, "ML Kit Face Detector initialized");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing ML Kit Face Detector: " + e.getMessage(), e);
        }
    }
    
    /**
     * Initialize the encryption system
     */
    private void initializeEncryption() {
        try {
            // Initialize encrypted shared preferences
            encryptedPrefs = EncryptionUtil.getEncryptedSharedPreferences(this);
            
            // Generate or retrieve the application's secret key from secure storage
            appSecretKey = EncryptionUtil.getOrCreateKeyStoreKey(this, "gov_app_secret_key");
            
            if (appSecretKey != null) {
                Log.d(TAG, "Encryption system initialized successfully");
            } else {
                Log.e(TAG, "Failed to initialize encryption key");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing encryption: " + e.getMessage(), e);
        }
    }
    
    // Get application instance
    public static GovernmentApp getInstance() {
        return instance;
    }
    
    // Get face detector instance
    public FaceDetector getFaceDetector() {
        return faceDetector;
    }
    
    /**
     * Get the application's secret key for encryption
     * @return SecretKey for AES encryption
     */
    public SecretKey getAppSecretKey() {
        return appSecretKey;
    }
    
    /**
     * Get encrypted shared preferences
     * @return SharedPreferences that are automatically encrypted/decrypted
     */
    public SharedPreferences getEncryptedPrefs() {
        return encryptedPrefs;
    }
    
    /**
     * Encrypt sensitive data
     * @param plainText data to encrypt
     * @return encrypted data in Base64 format
     */
    public String encryptData(String plainText) {
        if (appSecretKey != null && plainText != null) {
            return EncryptionUtil.encrypt(plainText, appSecretKey);
        }
        return null;
    }
    
    /**
     * Decrypt encrypted data
     * @param encryptedData data to decrypt (Base64 format)
     * @return original plaintext data
     */
    public String decryptData(String encryptedData) {
        if (appSecretKey != null && encryptedData != null) {
            return EncryptionUtil.decrypt(encryptedData, appSecretKey);
        }
        return null;
    }
} 
