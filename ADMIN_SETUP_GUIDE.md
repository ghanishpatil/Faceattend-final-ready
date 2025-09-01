# How to Create Admin User Directly in Firebase

## Understanding the Login System

**Important**: This app uses **Sevarth ID** for login, NOT email directly!

### How Login Works:
1. User enters **Sevarth ID** and **Password** 
2. App searches Firestore for user with matching `sevarthId` field
3. App retrieves the **email** linked to that Sevarth ID
4. App uses the **email + password** to authenticate with Firebase Auth
5. User is logged in and redirected based on their role

## Method 1: Create Admin User in Firebase Console (Recommended)

### Step 1: Create User in Authentication
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Click **Authentication** in the left menu
4. Click the **Users** tab
5. Click **Add User** button
6. Enter:
   - **Email**: `admin@yourcompany.com` (or any email you prefer)
   - **Password**: Create a strong password (this will be used for login)
7. Click **Add User**

### Step 2: Create User Document in Firestore
1. Go to **Firestore Database** in the left menu
2. Click **Start collection** (if no collections exist) or navigate to existing collections
3. Create/Navigate to the **users** collection
4. Click **Add document**
5. Set **Document ID** to the **User UID** from Authentication (copy from Authentication → Users → click on the user → copy the User UID)
6. Add the following fields:

```
Field Name: email
Type: string
Value: admin@yourcompany.com

Field Name: role  
Type: string
Value: ADMIN

Field Name: name
Type: string
Value: System Administrator

Field Name: firstName
Type: string
Value: System

Field Name: lastName
Type: string
Value: Administrator

Field Name: sevarthId
Type: string
Value: ADMIN001

Field Name: phone
Type: string
Value: +1234567890

Field Name: createdAt
Type: timestamp
Value: (current timestamp - auto-generated)

Field Name: locations
Type: array
Value: [] (empty array)

Field Name: locationIds
Type: array
Value: [] (empty array)
```

7. Click **Save**

## Method 2: Using Firebase CLI (Advanced)

If you prefer using command line:

### Install Firebase CLI
```bash
npm install -g firebase-tools
```

### Login and Initialize
```bash
firebase login
firebase init firestore
```

### Create Admin Script
Create a file called `create-admin.js`:

```javascript
const admin = require('firebase-admin');
const serviceAccount = require('./path-to-your-service-account-key.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

async function createAdmin() {
  try {
    // Create user in Authentication
    const userRecord = await admin.auth().createUser({
      email: 'admin@yourcompany.com',
      password: 'YourStrongPassword123!',
      displayName: 'System Administrator'
    });

    // Create user document in Firestore
    await admin.firestore().collection('users').doc(userRecord.uid).set({
      email: 'admin@yourcompany.com',
      role: 'ADMIN',
      name: 'System Administrator',
      firstName: 'System',
      lastName: 'Administrator',
      sevarthId: 'ADMIN001',
      phone: '+1234567890',
      createdAt: admin.firestore.Timestamp.now(),
      locations: [],
      locationIds: []
    });

    console.log('Admin user created successfully:', userRecord.uid);
  } catch (error) {
    console.error('Error creating admin:', error);
  }
}

createAdmin();
```

Run the script:
```bash
node create-admin.js
```

## Method 3: Modify Existing User to Admin

If you already have a user account you want to make admin:

1. Go to **Firestore Database**
2. Navigate to **users** collection
3. Find the user document (by email or name)
4. Click on the document
5. Add or edit the **role** field:
   - Field: `role`
   - Type: `string` 
   - Value: `ADMIN`
6. Click **Update**

## Verification Steps

### Test Admin Login
1. Open your app
2. Select **ADMIN** role on login screen
3. Enter login credentials:
   - **Sevarth ID**: `ADMIN001` (or whatever sevarthId you set)
   - **Password**: The password you created in Firebase Authentication
4. You should be redirected to the Admin Dashboard

**Note**: You do NOT enter the email address on the login screen - only the Sevarth ID!

### Verify Admin Permissions
The admin should be able to:
- View all users in the dashboard
- Add new users
- Edit existing users
- Delete users
- Manage locations/offices
- View all reports

## Important Security Notes

### Secure Admin Credentials
- Use a strong, unique password
- Consider using a dedicated admin email domain
- Enable 2FA if available in your Firebase project

### Admin User Structure
Your admin user document should have this structure in Firestore:

```json
{
  "email": "admin@yourcompany.com",
  "role": "ADMIN",
  "name": "System Administrator", 
  "firstName": "System",
  "lastName": "Administrator",
  "sevarthId": "ADMIN001",
  "phone": "+1234567890",
  "createdAt": "2024-01-01T00:00:00Z",
  "locations": [],
  "locationIds": []
}
```

## Troubleshooting

### Admin Login Issues

**Problem**: Admin can't login
- **Solution**: Check that the `role` field is exactly `"ADMIN"` (case-sensitive)
- **Solution**: Verify the user exists in both Authentication and Firestore users collection

**Problem**: Admin redirected to user screen instead of admin dashboard  
- **Solution**: Make sure you selected "ADMIN" role on the login screen
- **Solution**: Check that `role` field in Firestore is set to `"ADMIN"`

**Problem**: Admin can't see all users/data
- **Solution**: Verify Firestore security rules allow admin access
- **Solution**: Check that the admin user document has `role: "ADMIN"`

### Creating Multiple Admins

To create additional admin users, repeat the process with different:
- Email addresses
- Sevarth IDs (ADMIN002, ADMIN003, etc.)
- Names

### Removing Admin Access

To remove admin privileges from a user:
1. Go to Firestore Database → users collection
2. Find the user document  
3. Change `role` from `"ADMIN"` to `"USER"`
4. Click **Update**

## Quick Setup Checklist

- [ ] Create user in Firebase Authentication
- [ ] Copy the User UID
- [ ] Create document in Firestore users collection using the UID
- [ ] Set `role: "ADMIN"`
- [ ] Set other required fields (email, name, sevarthId, etc.)
- [ ] Test login with ADMIN role selected
- [ ] Verify admin dashboard access
- [ ] Test admin functions (add user, manage locations, etc.)

The admin will now be able to login to your app and access all administrative functions!
