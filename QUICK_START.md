# Quick Start - Build Your APK in 3 Steps

## Option 1: Using Android Studio (Recommended for Beginners)

### Step 1: Install Android Studio
Download and install from: https://developer.android.com/studio

### Step 2: Open Project
1. Launch Android Studio
2. Click "Open" on the welcome screen
3. Navigate to and select the `subfinder-android` folder
4. Click OK and wait for Gradle to sync (takes 5-10 minutes first time)

### Step 3: Build APK
1. Click **Build** menu → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. Wait for build to complete (you'll see a notification)
3. Click "locate" in the notification, or find it at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

**Done!** Your APK is ready to install.

---

## Option 2: Command Line (For Developers)

### Prerequisites
- Java JDK 17 installed
- Android SDK installed (or let gradlew download it)

### One Command Build:

```bash
cd subfinder-android
./gradlew assembleDebug
```

APK location: `app/build/outputs/apk/debug/app-debug.apk`

---

## Installing the APK

### On Android Device:
1. Copy `app-debug.apk` to your phone
2. Open the file
3. Allow installation from unknown sources if prompted
4. Tap Install

### Via USB (ADB):
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## First Test

1. Open the app
2. Enter: `hackerone.com`
3. Tap "Start Scan"
4. Wait 10-30 seconds
5. You should see 50+ subdomains!

---

## Project Structure

```
subfinder-android/
├── app/
│   ├── src/main/
│   │   ├── kotlin/com/subdomainfinder/
│   │   │   ├── MainActivity.kt           # Main UI
│   │   │   ├── SubdomainFinder.kt        # Core engine
│   │   │   ├── SubdomainSource.kt        # API sources
│   │   │   └── SubdomainAdapter.kt       # List display
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml     # Main screen layout
│   │   │   │   └── item_subdomain.xml    # List item layout
│   │   │   └── values/
│   │   │       ├── strings.xml
│   │   │       └── themes.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts                  # App dependencies
├── build.gradle.kts                      # Project config
└── settings.gradle.kts
```

---

## Key Features Implemented

✅ 5 passive subdomain sources (crt.sh, HackerTarget, ThreatCrowd, AlienVault, RapidDNS)
✅ Material Design 3 UI
✅ Parallel queries with Kotlin coroutines
✅ Export results to file
✅ No API keys required
✅ Works on Android 7.0+

---

## Customization Ideas

Want to modify the app? Here are common tasks:

### Add a new source:
Edit `SubdomainSource.kt` and add a new class implementing `SubdomainSource` interface

### Change colors:
Edit `app/src/main/res/values/themes.xml`

### Modify UI:
Edit `app/src/main/res/layout/activity_main.xml`

### Add more features:
Edit `MainActivity.kt` and `SubdomainFinder.kt`

---

## Need Help?

- Full details: See `README.md`
- Build issues: See `BUILD_INSTRUCTIONS.md`
- Android Studio docs: https://developer.android.com/studio/intro
- Kotlin docs: https://kotlinlang.org/docs/home.html

---

**Enjoy your Subdomain Finder app!**
