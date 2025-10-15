# Building the Subdomain Finder APK

## Quick Start (Easiest Method)

### Using Android Studio:

1. **Install Android Studio**: Download from https://developer.android.com/studio

2. **Open Project**:
   ```
   File → Open → Select the "subfinder-android" folder
   ```

3. **Wait for Gradle Sync**: Let Android Studio download dependencies (first time takes 5-10 minutes)

4. **Build APK**:
   ```
   Build → Build Bundle(s) / APK(s) → Build APK(s)
   ```

5. **Locate APK**:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

## Alternative: Command Line Build

### Prerequisites:

1. **Install Java JDK 17**:
   - Download: https://adoptium.net/
   - Verify: `java -version`

2. **Set ANDROID_HOME** (if not already set):
   ```bash
   # Linux/Mac
   export ANDROID_HOME=$HOME/Android/Sdk
   export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools

   # Windows
   set ANDROID_HOME=C:\Users\YourName\AppData\Local\Android\Sdk
   set PATH=%PATH%;%ANDROID_HOME%\tools;%ANDROID_HOME%\platform-tools
   ```

### Build Steps:

```bash
# 1. Navigate to project
cd subfinder-android

# 2. Make gradlew executable (Linux/Mac only)
chmod +x gradlew

# 3. Build debug APK
./gradlew assembleDebug

# On Windows, use:
# gradlew.bat assembleDebug

# 4. Find your APK
ls app/build/outputs/apk/debug/app-debug.apk
```

## Building a Release APK (Signed)

For production use, you need to sign the APK:

### 1. Create a Keystore:

```bash
keytool -genkey -v -keystore release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-app-key
```

### 2. Create `keystore.properties` in project root:

```properties
storePassword=YOUR_STORE_PASSWORD
keyPassword=YOUR_KEY_PASSWORD
keyAlias=my-app-key
storeFile=/path/to/release-key.jks
```

### 3. Update `app/build.gradle.kts`:

Add before `android` block:

```kotlin
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}
```

Add inside `android` block:

```kotlin
signingConfigs {
    create("release") {
        keyAlias = keystoreProperties["keyAlias"] as String
        keyPassword = keystoreProperties["keyPassword"] as String
        storeFile = file(keystoreProperties["storeFile"] as String)
        storePassword = keystoreProperties["storePassword"] as String
    }
}

buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = true
        proguardFiles(...)
    }
}
```

### 4. Build Release APK:

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

## Install APK on Device

### Method 1: ADB (Android Debug Bridge)

```bash
# Install ADB (if not installed)
# Linux: sudo apt install adb
# Mac: brew install android-platform-tools
# Windows: Download from https://developer.android.com/tools/releases/platform-tools

# Connect device via USB (enable USB debugging in Developer Options)
adb devices

# Install APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Or install and replace existing
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Method 2: Direct Install on Device

1. Transfer APK to phone (USB/Email/Cloud)
2. Open file manager on phone
3. Tap the APK file
4. Allow "Install from Unknown Sources" when prompted
5. Tap "Install"

## Troubleshooting

### "SDK location not found"

Create `local.properties` in project root:

```properties
sdk.dir=/path/to/Android/Sdk
```

Common paths:
- Linux: `/home/username/Android/Sdk`
- Mac: `/Users/username/Library/Android/sdk`
- Windows: `C:\\Users\\username\\AppData\\Local\\Android\\Sdk`

### "Gradle sync failed"

1. Check internet connection
2. Delete `.gradle` folder in project
3. Run: `./gradlew clean`
4. Try again

### "Java version mismatch"

Ensure JDK 17 is installed:
```bash
java -version  # Should show version 17
```

### Build fails with memory error

Increase Gradle memory in `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
```

## File Size

- Debug APK: ~5-7 MB
- Release APK (minified): ~3-4 MB

## Testing the APK

After installation:

1. Launch "Subdomain Finder"
2. Enter `hackerone.com`
3. Tap "Start Scan"
4. Wait 10-30 seconds
5. Should see 50+ subdomains

## Next Steps

- **Customize**: Modify source code in `app/src/main/kotlin/`
- **Add Sources**: Edit `SubdomainSource.kt` to add more sources
- **Change UI**: Modify layouts in `app/src/main/res/layout/`
- **Update Icon**: Replace icons in `app/src/main/res/mipmap/`

## Resources

- Android Studio: https://developer.android.com/studio
- Kotlin Docs: https://kotlinlang.org/docs/home.html
- Material Design: https://m3.material.io/
- Build Guide: https://developer.android.com/build
