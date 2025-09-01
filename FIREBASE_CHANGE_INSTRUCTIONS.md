# How to Change Firebase Project

## Step-by-Step Instructions

### 1. Firebase Console Setup
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project OR select existing project you want to use
3. Enable the following services in your Firebase project:
   - **Authentication** (Email/Password provider)
   - **Firestore Database** 
   - **Storage**
   - **Analytics** (optional)

### 2. Configure Android App
1. In Firebase Console, go to Project Settings (⚙️ icon)
2. Under "Your apps", click "Add app" → Android
3. Enter package name: `com.example.governmentapp`
4. Enter app nickname (optional): "Government Attendance App"
5. Download the `google-services.json` file

### 3. Replace Configuration Files

#### Replace google-services.json
```bash
# Replace the existing file with your new one
cp /path/to/your/new/google-services.json app/google-services.json
```

### 4. Update Firestore Security Rules
In Firebase Console → Firestore Database → Rules, use these rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection - users can read/write their own data, admins can read/write all
    match /users/{userId} {
      allow read, write: if request.auth != null && 
        (request.auth.uid == userId || 
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN');
    }
    
    // Locations collection - authenticated users can read, admins can write
    match /locations/{locationId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
    }
    
    // Attendance collection - users can read/write their own records, admins can read/write all
    match /attendance/{attendanceId} {
      allow read, write: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userEmail == request.auth.token.email ||
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN');
      allow create: if request.auth != null && 
        (request.resource.data.userId == request.auth.uid || 
         request.resource.data.userEmail == request.auth.token.email);
    }
    
    // Alternative attendance collections (for compatibility)
    match /user_attendance/{attendanceId} {
      allow read, write: if request.auth != null;
    }
    
    match /app_data/{dataId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 5. Update Storage Security Rules
In Firebase Console → Storage → Rules:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Face images - users can read/write their own, admins can read/write all
    match /faces/{sevarthId}.jpg {
      allow read, write: if request.auth != null && 
        (request.auth.token.email in get(/databases/$(database)/documents/users/$(request.auth.uid)).data.email ||
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN');
    }
    
    // Allow authenticated users to upload face images
    match /faces/{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 6. Set Up Authentication
1. Go to Authentication → Sign-in method
2. Enable "Email/Password" provider
3. Optionally enable "Email link (passwordless sign-in)"

### 7. Create Admin User (Optional)
If you need to create an admin user:

1. Go to Authentication → Users
2. Add user manually with email/password
3. After user is created, go to Firestore Database
4. Find the user document in `users` collection
5. Add field: `role: "ADMIN"`

### 8. Test the Connection
1. Clean and rebuild your project:
   ```bash
   ./gradlew clean
   ./gradlew build
   ```
2. Run the app and test login functionality

### 9. Migration (If Changing from Existing Firebase)
If you're migrating from an existing Firebase project:

1. **Export data** from old Firestore (if needed)
2. **Import data** to new Firestore (if needed)  
3. **Transfer Storage files** (face images in `/faces/` folder)
4. **Update Authentication** - users will need to re-register or you'll need to import users

## Important Notes

- Make sure your package name in Firebase matches: `com.example.governmentapp`
- Keep the old `google-services.json` as backup until you confirm everything works
- Update any hardcoded Firebase URLs in your code (though this app uses the SDK defaults)
- Test thoroughly before deploying to production

## Troubleshooting

**If you get authentication errors:**
- Check that Email/Password is enabled in Firebase Console
- Verify the package name matches exactly
- Ensure the `google-services.json` is in the correct location (`app/google-services.json`)

**If Firestore operations fail:**
- Check Firestore security rules
- Ensure the database is created (go to Firestore Database → Create database)
- Start in test mode initially, then apply the security rules above

**If face images don't upload:**
- Check Storage security rules  
- Ensure Storage is initialized in Firebase Console
- Verify the file path provider configuration in `AndroidManifest.xml`
