# CORRECTED: How to Create Admin User in Firebase

## Understanding the Login System

**IMPORTANT**: This app uses **Sevarth ID** for login, NOT email directly!

### Login Process Flow:
1. User enters **Sevarth ID** and **Password** on login screen
2. App queries Firestore: `users` collection where `sevarthId == entered_sevarth_id`
3. App finds the user document and extracts the **email** field
4. App calls Firebase Auth: `signInWithEmailAndPassword(email, password)`
5. If successful, user is redirected based on selected role (USER/ADMIN)

## Step-by-Step Admin Creation

### Step 1: Create Authentication User
1. Go to Firebase Console → Authentication → Users
2. Click **"Add User"**
3. Enter:
   - **Email**: `admin@yourcompany.com`
   - **Password**: `AdminPass123!` (or your preferred strong password)
4. Click **"Add User"**
5. **Copy the User UID** (you'll need this for Step 2)

### Step 2: Create Firestore User Document
1. Go to Firebase Console → Firestore Database
2. Navigate to **"users"** collection (create if doesn't exist)
3. Click **"Add document"**
4. Set **Document ID** = The User UID from Step 1
5. Add these fields:

```
email: "admin@yourcompany.com"
role: "ADMIN"  
sevarthId: "ADMIN001"
name: "System Administrator"
firstName: "System"
lastName: "Administrator"
phone: "+1234567890"
locations: [] (empty array)
locationIds: [] (empty array)
createdAt: (current timestamp)
```

### Step 3: Test Admin Login
1. Open your app
2. Select **"ADMIN"** role button
3. Enter credentials:
   - **Sevarth ID**: `ADMIN001`
   - **Password**: `AdminPass123!` (the password from Firebase Auth)
4. Tap **Login**

## Critical Points

### The Link Between Sevarth ID and Email
- **Sevarth ID** (`ADMIN001`) → **Email** (`admin@yourcompany.com`) → **Firebase Auth User**
- The app looks up the email using Sevarth ID, then authenticates with email+password
- Users never see or enter the email address during login

### Required Fields for Admin
```javascript
{
  "email": "admin@yourcompany.com",        // Must match Firebase Auth
  "sevarthId": "ADMIN001",                 // What user enters to login
  "role": "ADMIN",                         // Grants admin permissions
  "name": "System Administrator",          // Display name
  "firstName": "System",                   // Required field
  "lastName": "Administrator",             // Required field  
  "phone": "+1234567890",                 // Required field
  "locations": [],                         // Empty for admin
  "locationIds": [],                       // Empty for admin
  "createdAt": "2024-01-15T10:30:00Z"     // Timestamp
}
```

## Login Screen Behavior

### What Users See:
- **Role Selection**: USER or ADMIN buttons
- **Sevarth ID Field**: Where they enter `ADMIN001`
- **Password Field**: Where they enter the Firebase Auth password

### What Happens Behind the Scenes:
1. App queries: `db.collection("users").whereEqualTo("sevarthId", "ADMIN001")`
2. Gets document with email: `admin@yourcompany.com`
3. Calls: `mAuth.signInWithEmailAndPassword("admin@yourcompany.com", "AdminPass123!")`
4. Redirects to Admin Dashboard if role is ADMIN

## Creating Multiple Admins

For additional admin users:

1. **Firebase Auth**: Create user with unique email (`admin2@yourcompany.com`)
2. **Firestore**: Create document with:
   - `sevarthId: "ADMIN002"` (unique Sevarth ID)
   - `email: "admin2@yourcompany.com"` (matches Auth)
   - `role: "ADMIN"`
   - Other required fields

## Troubleshooting

### "No user found with this Sevarth ID"
- Check that `sevarthId` field in Firestore exactly matches what you're entering
- Verify the user document exists in the `users` collection
- Check for typos or extra spaces

### "Authentication failed"
- Verify the password matches what you set in Firebase Authentication
- Check that the email in Firestore matches the email in Firebase Auth
- Ensure the user exists in both Authentication and Firestore

### Admin redirected to user screen
- Verify `role` field is exactly `"ADMIN"` (case-sensitive)
- Make sure you selected the ADMIN role button on login screen
- Check that the user document has all required fields

## Quick Test Checklist

- [ ] User exists in Firebase Authentication with email and password
- [ ] User document exists in Firestore `users` collection
- [ ] Document ID matches the Authentication User UID
- [ ] `sevarthId` field matches what you're entering to login
- [ ] `email` field matches the Authentication email
- [ ] `role` field is set to `"ADMIN"`
- [ ] Selected ADMIN role on login screen
- [ ] Entered correct Sevarth ID and password

## Example Complete Setup

**Firebase Authentication:**
- Email: `admin@govapp.com`
- Password: `SecureAdmin123!`
- UID: `abc123xyz789`

**Firestore Document (users/abc123xyz789):**
```json
{
  "email": "admin@govapp.com",
  "sevarthId": "GOV001",
  "role": "ADMIN",
  "name": "Government Administrator",
  "firstName": "Government", 
  "lastName": "Administrator",
  "phone": "+919876543210",
  "locations": [],
  "locationIds": [],
  "createdAt": "2024-01-15T10:30:00Z"
}
```

**Login Credentials:**
- Select: **ADMIN** role
- Sevarth ID: `GOV001`
- Password: `SecureAdmin123!`
