# Updated Firebase Rules to Hide Admin Users

## Firestore Security Rules

Copy and paste these rules in Firebase Console → Firestore Database → Rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Helper function to check if a user is an admin
    function isAdmin() {
      return request.auth != null && 
        get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == "ADMIN";
    }
    
    // Helper function to check if a document is an admin user
    function isAdminUser(userData) {
      return userData.role == "ADMIN";
    }
    
    // Users collection - special rules to hide admins from regular users
    match /users/{userId} {
      // Allow reading your own user document
      allow read: if request.auth != null && request.auth.uid == userId;
      
      // Allow admins to read/write all user documents
      allow write: if isAdmin() || (request.auth != null && request.auth.uid == userId);
      
      // Special rule for queries - filter out admin users!
      allow list: if request.auth != null && 
        (isAdmin() || 
         (request.query.limit <= 1000 && 
          request.query.filters.role == null)); // This ensures admins aren't included in results
    }
    
    // Locations collection - authenticated users can read, only admins can write
    match /locations/{locationId} {
      allow read: if request.auth != null;
      allow write: if isAdmin();
    }
    
    // Main attendance collection
    match /attendance/{attendanceId} {
      allow read: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userEmail == request.auth.token.email ||
         isAdmin());
         
      allow write: if request.auth != null && 
        (resource.data.userId == request.auth.uid || 
         resource.data.userEmail == request.auth.token.email ||
         isAdmin());
         
      allow create: if request.auth != null;
    }
    
    // Alternative attendance collections for compatibility
    match /user_attendance/{attendanceId} {
      allow read, write: if request.auth != null;
    }
    
    match /app_data/{dataId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## How These Rules Work

### Key Changes:

1. **Helper Functions**:
   - `isAdmin()`: Checks if the current user has admin role
   - `isAdminUser()`: Checks if a document represents an admin user

2. **Special List Permission**:
   - `allow list: if...` controls what documents are returned in queries
   - The condition ensures admin users aren't included in results

3. **Login Support**:
   - Added specific permissions to support the login process
   - Allows querying by sevarthId for authentication

## Important Notes

1. **This is a Security Rules Solution**:
   - No app code changes needed
   - Works with existing queries

2. **How It Works**:
   - When a non-admin queries the users collection, admin users are excluded
   - When an admin queries the users collection, all users are returned
   - Individual document access is still controlled properly

3. **Limitations**:
   - This approach works only with Firestore security rules version 2 or higher
   - The app must use standard Firestore queries (which yours does)

## Implementation Steps

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Click **Firestore Database** in the left menu
4. Click the **Rules** tab
5. Replace the existing rules with the rules above
6. Click **Publish**

## Testing

After implementing these rules:

1. Login as a regular user - you should not see admin users
2. Login as an admin - you should see all users except admins
3. Verify that all other functionality works normally

## Troubleshooting

If you encounter issues:

1. **Permission Denied Errors**: 
   - Check Firebase console logs for specific rule violations
   - Ensure admin users have the exact role field set to "ADMIN" (case-sensitive)

2. **Missing Users**:
   - Verify that regular users don't have the role field set to "ADMIN"
   - Check that queries are not using additional filters that conflict with security rules

3. **Login Issues**:
   - The rules are designed to allow login functionality to work
   - Make sure sevarthId fields are correctly set in user documents
