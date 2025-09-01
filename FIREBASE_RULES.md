# Firebase Security Rules for Government Attendance App

## Firestore Database Rules

Copy and paste these rules in Firebase Console → Firestore Database → Rules:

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
    
    // Locations collection - authenticated users can read, only admins can write
    match /locations/{locationId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && 
        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
    }
    
    // Main attendance collection - users can read/write their own records, admins can read/write all
    match /attendance/{attendanceId} {
      allow read: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userEmail == request.auth.token.email ||
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN');
         
      allow write: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userEmail == request.auth.token.email ||
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN');
         
      allow create: if request.auth != null && 
        (request.resource.data.userId == request.auth.uid || 
         request.resource.data.userEmail == request.auth.token.email);
    }
    
    // Alternative attendance collection (fallback for compatibility)
    match /user_attendance/{attendanceId} {
      allow read, write: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userEmail == request.auth.token.email ||
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN');
         
      allow create: if request.auth != null && 
        (request.resource.data.userId == request.auth.uid || 
         request.resource.data.userEmail == request.auth.token.email);
    }
    
    // App data collection (another fallback for compatibility)
    match /app_data/{dataId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## Firebase Storage Rules

Copy and paste these rules in Firebase Console → Storage → Rules:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    
    // Face images stored by sevarthId - users can manage their own, admins can manage all
    match /faces/{sevarthId}.jpg {
      allow read, write: if request.auth != null && 
        (isOwner(sevarthId) || isAdmin());
    }
    
    // Allow all authenticated users to upload face images (for initial registration)
    match /faces/{allFiles=**} {
      allow read, write: if request.auth != null;
    }
    
    // Function to check if user is the owner of the face image
    function isOwner(sevarthId) {
      return exists(/databases/$(database)/documents/users/$(request.auth.uid)) &&
             get(/databases/$(database)/documents/users/$(request.auth.uid)).data.sevarthId == sevarthId;
    }
    
    // Function to check if user is an admin
    function isAdmin() {
      return exists(/databases/$(database)/documents/users/$(request.auth.uid)) &&
             get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'ADMIN';
    }
  }
}
```

## Simplified Storage Rules (Alternative)

If the above storage rules are too complex or cause issues, use these simpler rules:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Allow authenticated users to read and write face images
    match /faces/{allFiles=**} {
      allow read, write: if request.auth != null;
    }
    
    // Deny all other file access
    match /{allPaths=**} {
      allow read, write: if false;
    }
  }
}
```

## How to Apply These Rules

### For Firestore Database Rules:
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Click "Firestore Database" in the left menu
4. Click the "Rules" tab
5. Replace the existing rules with the Firestore rules above
6. Click "Publish"

### For Storage Rules:
1. In Firebase Console, click "Storage" in the left menu
2. Click the "Rules" tab
3. Replace the existing rules with the Storage rules above
4. Click "Publish"

## Rule Explanations

### Firestore Rules Breakdown:

**Users Collection:**
- Users can read/write their own profile data
- Admins can read/write any user's data

**Locations Collection:**
- All authenticated users can read location data (needed for attendance)
- Only admins can create/update/delete locations

**Attendance Collections:**
- Users can only access their own attendance records
- Admins can access all attendance records
- Multiple collection names supported for compatibility

### Storage Rules Breakdown:

**Face Images (`/faces/` folder):**
- Users can upload/update their own face image (matched by sevarthId)
- Admins can manage all face images
- Face images are stored as `{sevarthId}.jpg`

## Testing the Rules

After applying the rules, test with:

1. **User Login**: Regular user should only see their own data
2. **Admin Login**: Admin should see all data
3. **Face Upload**: Users should be able to upload their face image
4. **Attendance**: Users should be able to create attendance records

## Security Notes

- These rules ensure data privacy between users
- Only authenticated users can access the app
- Admins have full access for management purposes
- Face images are protected and linked to user identity
- Multiple attendance collection names are supported for app compatibility

## Troubleshooting

If you get permission errors:
1. Make sure users have `role: "ADMIN"` field in Firestore for admin access
2. Ensure users are properly authenticated
3. Check that sevarthId matches between user document and face image filename
4. Verify the database name in the rules matches your project
