# How to Fix the Package Name Mismatch

You're encountering this error because there's a mismatch between your package names:

```
F:\app\FACEATTEND-FINAL-PUSH\app\src\main\java\com\hingoli\governmentapp\AddLocationActivity.java:40: error: package R does not exist
        setContentView(R.layout.activity_add_location);
                        ^
```

## The Problem

1. Your build.gradle defines the package as: `com.example.governmentapp`
2. But your Java files use: `com.hingoli.governmentapp`
3. Your AndroidManifest.xml has a mix of both package names

## Solution 1: Change Java Files Package Name (Recommended)

Change all Java files from `com.hingoli.governmentapp` to `com.example.governmentapp`:

1. Open each Java file in the `com.hingoli.governmentapp` directory
2. Change the first line from:
   ```java
   package com.hingoli.governmentapp;
   ```
   to:
   ```java
   package com.example.governmentapp;
   ```

3. Move all Java files from:
   ```
   app/src/main/java/com/hingoli/governmentapp/
   ```
   to:
   ```
   app/src/main/java/com/example/governmentapp/
   ```

## Solution 2: Update build.gradle and AndroidManifest.xml

If you prefer to keep your Java files as `com.hingoli.governmentapp`:

1. Edit `app/build.gradle`:
   ```gradle
   android {
       namespace 'com.hingoli.governmentapp'
       
       defaultConfig {
           applicationId "com.hingoli.governmentapp"
           // rest of config...
       }
   }
   ```

2. Update `app/src/main/AndroidManifest.xml`:
   ```xml
   <manifest xmlns:android="http://schemas.android.com/apk/res/android"
       xmlns:tools="http://schemas.android.com/tools"
       package="com.hingoli.governmentapp">
   ```

3. Fix all activity references in the manifest to use the correct package name consistently

## Fix the Firebase Configuration

After changing the package name, you'll need to update your Firebase configuration:

1. Go to Firebase Console → Project Settings
2. Add a new Android app with the correct package name
3. Download the new `google-services.json` file
4. Replace the old file in your project

## Recommended Approach

Solution 1 is recommended because:
- It's easier to implement
- Your Firebase configuration is already set up for `com.example.governmentapp`
- The error indicates the R class is being generated for `com.example.governmentapp`

## Steps to Implement Solution 1

1. Create the directory structure if it doesn't exist:
   ```
   mkdir -p app/src/main/java/com/example/governmentapp
   ```

2. Copy all Java files from the old location to the new one:
   ```
   cp app/src/main/java/com/hingoli/governmentapp/*.java app/src/main/java/com/example/governmentapp/
   ```

3. Edit each Java file to update the package name
   - Change `package com.hingoli.governmentapp;` to `package com.example.governmentapp;`

4. Fix the AndroidManifest.xml:
   - Change all activity references from `com.hingoli.governmentapp.X` to `com.example.governmentapp.X`
   - Change all activity references from `com.example.com.hingoli.governmentapp.X` to `com.example.governmentapp.X`

5. Clean and rebuild your project:
   ```
   ./gradlew clean build
   ```

## After Making Changes

After making these changes, the R class will be properly generated and accessible from your Java files, resolving the error.
