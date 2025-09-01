# Package Name Change Instructions

## Changing from `com.example.governmentapp` to `com.hingoli.governmentapp`

Follow these steps carefully to change your package name throughout the project:

## 1. Update build.gradle

Edit `app/build.gradle`:

```gradle
android {
    namespace 'com.hingoli.governmentapp'
    compileSdk 34

    defaultConfig {
        applicationId "com.hingoli.governmentapp"
        // rest of config remains the same
    }
    // rest of the file remains the same
}
```

## 2. Fix AndroidManifest.xml

Edit `app/src/main/AndroidManifest.xml`:

1. Update the package declaration:
   ```xml
   <manifest xmlns:android="http://schemas.android.com/apk/res/android"
       xmlns:tools="http://schemas.android.com/tools"
       package="com.hingoli.governmentapp">
   ```

2. Fix the application name:
   ```xml
   <application
       android:name="com.hingoli.governmentapp.GovernmentApp"
       ...
   ```

3. Fix all activity declarations by removing the incorrect prefix:
   Change from:
   ```xml
   android:name="com.example.com.hingoli.governmentapp.ActivityName"
   ```
   to:
   ```xml
   android:name="com.hingoli.governmentapp.ActivityName"
   ```

## 3. Update Firebase Configuration

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Click on Project Settings (gear icon)
4. In the "Your apps" section, click "Add app" → Android
5. Enter the new package name: `com.hingoli.governmentapp`
6. Register the app
7. Download the new `google-services.json` file
8. Replace the existing file in your `app/` directory with this new one

## 4. Move Java Files (If Needed)

If your Java files are already in the correct package structure (`com/hingoli/governmentapp`), you can skip this step.

If not, ensure all Java files are in the correct directory structure:
```
app/src/main/java/com/hingoli/governmentapp/
```

## 5. Update Package Declarations in Java Files

If your Java files already have the correct package declaration (`package com.hingoli.governmentapp;`), you can skip this step.

If not, update the package declaration in each Java file from:
```java
package com.example.governmentapp;
```
to:
```java
package com.hingoli.governmentapp;
```

## 6. Update Import Statements

Search through all Java files for import statements referencing the old package and update them:

Change from:
```java
import com.example.governmentapp.X;
```
to:
```java
import com.hingoli.governmentapp.X;
```

## 7. Update strings.xml (if needed)

If your app name or other strings reference the old package name, update them in:
```
app/src/main/res/values/strings.xml
```

## 8. Clean and Rebuild Project

1. Clean the project:
   ```
   ./gradlew clean
   ```

2. Rebuild:
   ```
   ./gradlew build
   ```

## 9. Test the App

After rebuilding, test the app thoroughly to ensure:
- Login works
- Firebase connections work
- All activities launch correctly
- No crashes occur

## Troubleshooting

### Common Issues:

1. **R cannot be resolved**: 
   - Make sure the package name is consistent in all files
   - Clean and rebuild the project

2. **Activity not found exceptions**:
   - Check AndroidManifest.xml for correct activity declarations

3. **Firebase connection issues**:
   - Verify the new `google-services.json` is correctly configured
   - Ensure you've registered the new package name in Firebase Console

4. **Resource not found**:
   - Check R.java generation (should be in the new package)
   - Verify XML resources are correctly referenced

### If All Else Fails:

If you encounter persistent issues, consider:
1. Creating a new project with the correct package name
2. Copying over your source files and resources
3. Reconfiguring Firebase and other services

## Final Notes

- Update your version control system (git) with all the changes
- If you have a CI/CD pipeline, update the configuration
- If you have published the app before, prepare for a new release with the updated package name
