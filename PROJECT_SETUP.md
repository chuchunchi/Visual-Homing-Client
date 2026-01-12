# VisualHomingClient - Project Setup Guide

This document describes the DJI SDK migration from the old project and setup instructions.

## What Was Migrated

### 1. Dependencies (app/build.gradle)
- **DJI SDK**: `com.dji:dji-sdk:4.16` and `com.dji:dji-sdk-provided:4.16`
- **WebSocket**: `org.java-websocket:Java-WebSocket:1.5.4` (NEW)
- **JSON**: `org.json:json:20231013` (NEW)
- **AndroidX libraries**: AppCompat, Material, ConstraintLayout, Activity
- **Testing libraries**: JUnit, Espresso

### 2. Critical PackagingOptions
The following native library packaging options are **CRITICAL** for DJI SDK to work:
```gradle
packagingOptions {
    doNotStrip "*/*/libdjivideo.so"
    doNotStrip "*/*/libSDKRelativeJNI.so"
    doNotStrip "*/*/libFlyForbid.so"
    // ... and 9 more libraries
    exclude 'META-INF/rxjava.properties'
}
```
**Warning**: Without these options, the DJI SDK will crash at runtime!

### 3. AndroidManifest.xml
Migrated permissions and features:
- **Permissions**: Bluetooth, Internet, WiFi, Location, USB, Storage, Audio
- **Hardware Features**: Camera, USB Host/Accessory
- **DJI Components**:
  - `DJIAoaControllerActivity` - USB accessory handler
  - `DJIGlobalService` - DJI background service
  - DJI API Key metadata (⚠️ Replace with your own key!)

### 4. Core DJI Registration Code

#### MApplication.java
- Extends `Application`
- Calls `Helper.install()` in `attachBaseContext()`
- Required for DJI SDK initialization

#### ConnectionActivity.java
- Main launcher activity
- Registers DJI SDK via `DJISDKManager.getInstance().registerApp()`
- Displays SDK registration status
- Shows device connection/disconnection events
- Simple UI with status TextView and Open button

### 5. Configuration Files
- **gradle.properties**: Includes `android.useAndroidX=true` and `android.enableJetifier=true`
- **accessory_filter.xml**: USB accessory filter for DJI devices

## What Was NOT Migrated (Intentionally Excluded)

- ❌ Video processing code (MediaCodec, YuvConverter)
- ❌ RTMP and LiveStream classes
- ❌ Complex UI layouts from MainActivity
- ❌ Any non-connection related activities

## Setup Instructions

### 1. Install Android Studio
Download and install Android Studio (latest stable version recommended)

### 2. Configure SDK Path
Create a `local.properties` file in the project root:
```properties
sdk.dir=/path/to/your/Android/sdk
```
Example paths:
- macOS: `/Users/USERNAME/Library/Android/sdk`
- Windows: `C:\\Users\\USERNAME\\AppData\\Local\\Android\\sdk`
- Linux: `/home/USERNAME/Android/Sdk`

### 3. Update DJI API Key
⚠️ **IMPORTANT**: Replace the API key in `AndroidManifest.xml`:
```xml
<meta-data
    android:name="com.dji.sdk.API_KEY"
    android:value="YOUR_ACTUAL_DJI_API_KEY_HERE" />
```
Get your API key from: https://developer.dji.com/user/apps

### 4. Sync and Build
1. Open the project in Android Studio
2. Click "Sync Project with Gradle Files"
3. Wait for dependencies to download
4. Click "Build" > "Make Project"

### 5. Test with DJI Device
1. Connect a DJI drone/device to your Android device via USB
2. Run the app on your Android device (not emulator)
3. You should see:
   - "DJI SDK Registered Successfully"
   - "DJI Device Connected: [Device Model]"

## Expected Behavior

When the app launches successfully:
1. `MApplication.attachBaseContext()` installs DJI Helper
2. `ConnectionActivity.onCreate()` initializes DJI SDK
3. SDK registration callback shows "DJI SDK Registered Successfully"
4. When drone connects, shows device model name
5. Click "Open" button to verify connection status

## Common Issues

### Build Errors
- **Missing SDK path**: Create `local.properties` file
- **Gradle sync fails**: Check internet connection, verify Gradle version
- **Dependency download fails**: Check repositories in `settings.gradle`

### Runtime Errors
- **SDK registration fails**: Verify API key is correct and activated
- **Native library crash**: Ensure `packagingOptions` are present in `app/build.gradle`
- **Device not detected**: Check USB permissions, try USB debugging mode

### Permission Issues
- If you see permission denied errors, make sure to:
  1. Enable USB debugging on Android device
  2. Allow USB debugging when prompted
  3. Grant location permissions (required for DJI SDK)

## Next Steps

Now that DJI SDK registration is working, you can:
1. Implement WebSocket client according to `ANDROID_CLIENT_SPEC.md`
2. Add camera/gimbal control functionality
3. Integrate the WebSocket spec with DJI SDK controls

## File Structure
```
Visual-Homing-Client/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/visualhomingclient/
│   │   │   ├── MApplication.java          # DJI SDK initialization
│   │   │   └── ConnectionActivity.java    # Main registration screen
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_connection.xml
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   └── xml/
│   │   │       └── accessory_filter.xml   # DJI USB filter
│   │   └── AndroidManifest.xml
│   ├── build.gradle                        # App dependencies
│   └── proguard-rules.pro
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle                            # Project build config
├── settings.gradle                         # Module settings
├── gradle.properties                       # Gradle configuration
└── local.properties.template               # Template for local config
```

## Package Structure
- **Old package**: `com.dji.a0117videotest`
- **New package**: `com.example.visualhomingclient`

All Java files have been updated with the new package name.
