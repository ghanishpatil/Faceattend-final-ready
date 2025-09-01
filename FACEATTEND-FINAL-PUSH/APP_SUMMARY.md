# FACEATTEND-FINAL-PUSH App Code Summary

This document provides a high-level overview of the main Java files in the app, organized by feature/module.

---

## Core Activities & Features

### SplashActivity
- Displays the splash screen, animates the logo, and routes the user to either the login or location selection screen based on authentication status.

### LoginActivity
- Handles user and admin login, role selection, and password reset. Integrates with Firebase Auth and Firestore, and uses encrypted preferences for secure storage of login info.

### MainActivity
- Sets up the main layout and handles edge-to-edge display. (Acts as a base activity, not a feature screen.)

---

## User & Admin Management

### AddUserActivity
- Allows admins to add new users, including personal details, assigned locations, and face image capture. Integrates with Firebase Auth, Firestore, and Storage.

### EditUserActivity
- Enables editing of user details and assigned locations. Updates user data in Firestore.

### AdminDashboardActivity
- The main admin interface. Provides tabs for managing users, offices (locations), and viewing reports. Supports adding/editing/deleting users and locations.

---

## Location Management

### AddLocationActivity
- Lets admins add new office locations with name, taluka, coordinates, and radius. Saves location data to Firestore.

### EditLocationActivity
- Allows editing of existing office locations. Updates location data in Firestore.

### LocationSelectionActivity
- For users: displays a list of assigned office locations, shows distance from current location, and allows selection for attendance. Integrates with device location services.

---

## Attendance & Face Recognition

### AttendanceActivity
- Main screen for users to check in/out at a location. Launches face detection, records attendance in Firestore, and provides access to attendance history.

### FaceDetectionActivity
- Handles real-time face detection and verification using ML Kit. Compares captured face with stored reference, and records attendance if verified.

### FaceRegistrationUtil
- Utility for uploading a user's face image to Firebase Storage, linked by their unique ID (sevarthId).

---

## Reporting & History

### AttendanceHistoryActivity
- Shows a user's attendance history, with filtering by type (check-in/out) and summary statistics for today, last 7 days, and this month.

### DailyReportsActivity
- For admins: displays daily attendance summaries and details, with options to email reports.

### LocationReportsActivity
- For admins: generates attendance reports by location and date, with summary and detailed views, and email export.

### UserReportsActivity
- For admins: generates attendance reports for individual users over a date range, with export/email functionality.

---

## Utilities

### EmailReportUtil
- Generates CSV attendance reports and launches email intent to send them as attachments.

### EncryptionUtil
- Provides AES encryption/decryption and secure storage utilities, including encrypted SharedPreferences and key management.

---

## App Initialization

### GovernmentApp
- Custom Application class. Initializes Firebase, ML Kit face detector, and encryption system. Provides global access to encryption and face detection utilities.

---

## Notes
- All data is stored in Firebase (Firestore for structured data, Storage for images).
- Face recognition uses ML Kit and custom logic for verification.
- The app supports both user and admin roles, with different navigation flows.
