# Building Dictus with Cursor Navigation Feature

> A debug APK may not update an existing release installation. Test the updated
> toolbar on your phone before relying on it.

## Prerequisites

1. **Android Studio** (Flamingo or newer)
   - Download from: https://developer.android.com/studio
   
2. **JDK 17** (for Kotlin/Android compilation)
   - Included in Android Studio, or install from: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html

3. **Android SDK**
   - API 34 (or latest stable)
   - Build Tools 34.0.0+
   - Android Studio will prompt to install if missing

4. **Git**
   - Already installed (you have the repo)

## Build Instructions

### Option 1: Android Studio (Recommended for Development & Testing)

1. **Open Project**
   - File → Open → Navigate to `dictus-android` folder
   - Click "Open"

2. **Wait for Gradle Sync**
   - Android Studio will download dependencies automatically
   - This may take 2-5 minutes on first build

3. **Build Debug APK**
   - Menu: Build → Build Bundle(s) / APK(s) → Build APK(s)
   - Or use keyboard shortcut: Ctrl+F9

4. **Install on Device**
   - Plug in Pixel 4 (enable USB debugging in Settings)
   - Menu: Run → Run 'app' (or Shift+F10)
   - Select your device
   - Android Studio will build, sign, and install

### Option 2: Command Line (Gradle Wrapper)

**On Windows PowerShell:**

```powershell
# Navigate to project directory
cd "path\to\dictus-android"

# Clean previous builds
.\gradlew.bat clean

# Build debug APK
.\gradlew.bat assembleDebug

# Output APK location:
# ime/build/outputs/apk/debug/ime-debug.apk
```

**On Windows Command Prompt:**

```cmd
cd path\to\dictus-android
gradlew.bat clean
gradlew.bat assembleDebug
```

**On macOS/Linux:**

```bash
cd ~/Documents/_REPO/dictus-android
./gradlew clean
./gradlew assembleDebug
```

### Option 3: Android Studio + Command Line (Hybrid)

```powershell
# From terminal in Android Studio:
.\gradlew.bat assembleDebug -Pdictus.emulatorAbi=true

# Then in Android Studio:
# Run → Run 'app' → Select emulator
# (Pre-built APK will be used)
```

## APK Output Locations

After successful build, the APK files are located at:

- **Debug APK**: `app/build/outputs/apk/debug/app-debug.apk`
- **IME Debug APK**: `ime/build/outputs/apk/debug/ime-debug.apk`

## Installing APK on Pixel 4

### Method 1: ADB (Advanced)

```powershell
# Ensure device is connected and USB debugging is enabled
adb devices  # Verify device appears

# Install the debug APK
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Or install IME separately:
adb install -r ime/build/outputs/apk/debug/ime-debug.apk
```

### Method 2: Android Studio (Recommended)

1. Connect Pixel 4 via USB
2. Enable Developer Options (Settings → About phone → tap Build # 7 times)
3. Enable USB Debugging (Settings → Developer Options → USB Debugging)
4. Android Studio → Run → Run 'app'
5. Select device from popup
6. Click OK

### Method 3: Manual File Transfer

```powershell
# Copy APK to device
adb push app/build/outputs/apk/debug/app-debug.apk /sdcard/Download/

# Then on device:
# 1. Open Files
# 2. Navigate to Download
# 3. Tap app-debug.apk
# 4. Tap Install
```

## Verification

After installation, verify the cursor navigation feature:

### In-App Testing

1. **Open Dictus app** on Pixel 4
2. **Open a text field** (Notes app, Messages, etc.)
3. **Switch to Dictus keyboard** (long-press space → select Dictus)
4. **Look for the cursor arrows** centered in the mic row when the toolbar is idle.
   When suggestions or a notice need room, the arrows sit beside the mic.
   In Dictus → Settings → Keyboard, both **Show cursor arrows** and
   **Show language switch button** can be turned off independently.
   - You should see: `← →` (left and right arrow buttons)
5. **Type some text** to have content to navigate
6. **Tap left arrow** → cursor should move left by one character
7. **Tap right arrow** → cursor should move right by one character
8. **Feel for vibration** → haptic feedback should trigger on each press

### Test Cases

```
Test: Basic Navigation
Input: "hello"
Steps:
  1. Place cursor at end: "hello|"
  2. Tap left arrow 5 times
  3. Expected: cursor at start: "|hello"
  4. Tap right arrow once
  5. Expected: cursor after 'h': "h|ello"

Test: Accented Characters (French)
Input: "café"
Steps:
  1. Place cursor at end: "café|"
  2. Tap left arrow
  3. Expected: cursor before 'é': "caf|é"
     (not "caf|e" - treats 'é' as one character)

Test: Emoji
Input: "Hello 👋"
Steps:
  1. Place cursor at end: "Hello 👋|"
  2. Tap left arrow
  3. Expected: cursor before emoji: "Hello |👋"
     (emoji is one character, not 2 or 4)

Test: Boundary
Input: "text"
Steps:
  1. Place cursor at start: "|text"
  2. Tap left arrow (should not crash)
  3. Expected: cursor stays at start: "|text"
```

## Troubleshooting

### "JAVA_HOME is not set"
- **Solution**: Install JDK 17 or set JAVA_HOME environment variable
  ```powershell
  $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
  ```

### "Gradle sync failed"
- **Solution**: 
  - File → Invalidate Caches → Invalidate and Restart
  - Then: File → Sync Now

### "Build failed: Compilation error"
- **Solution**: 
  - Check that all files were created correctly
  - Verify no syntax errors in new files
  - Run: `.\gradlew.bat clean build --scan` for detailed error report

### "APK Installation Failed"
- A different signing key or a lower version code can prevent an update.
- Do not uninstall the existing app: uninstalling can erase its data and settings.

### "Cursor Navigation Keys Not Visible"
- **Check**:
  1. Keyboard is fully visible
  2. Using Dictus as active IME
  3. App is properly installed
- **Solution**:
  - Uninstall and reinstall APK
  - Restart device
  - Verify build contains the changes

## Performance Optimization

For faster builds:

```powershell
# Skip tests
.\gradlew.bat assembleDebug -x test

# Use parallel builds
.\gradlew.bat assembleDebug --parallel

# Incremental compilation
.\gradlew.bat assembleDebug -i

# Combine all three
.\gradlew.bat assembleDebug -x test --parallel -i
```

## Emulator Testing (Alternative)

If physical device testing is not immediately available:

```powershell
# Build with emulator ABI
.\gradlew.bat assembleDebug -Pdictus.emulatorAbi=true

# In Android Studio:
# Tools → AVD Manager → Create Virtual Device (Pixel 4, API 34)
# Then Run → Run 'app' → Select emulator
```

**Note**: Emulator can test cursor navigation logic but cannot:
- Test real microphone audio
- Properly test haptic feedback vibration
- Reflect exact performance on physical device

## Debugging

Enable detailed Gradle output:

```powershell
# Full verbose output
.\gradlew.bat assembleDebug -d --scan

# Just Android compiler details
.\gradlew.bat assembleDebug -v
```

View real-time logs during testing:

```powershell
# Clear existing logs
adb logcat -c

# View Dictus app logs only
adb logcat | Select-String "Dictus|dictus"

# Full device logs
adb logcat
```

## Common Build Flags

```
-x test               = Skip running tests
--parallel            = Use all CPU cores
--daemon              = Reuse gradle daemon (faster)
-i                    = Incremental (skip unchanged files)
--offline             = Use only cached dependencies
--refresh-dependencies = Download fresh copies
```

## Next Steps After Build

1. ✓ **Install APK** using one of the methods above
2. ✓ **Enable Dictus** as default keyboard in Settings
3. ✓ **Test cursor navigation** in various text fields
4. ✓ **Report issues** if navigation doesn't work as expected
5. ✓ **Collect evidence** (screenshots, videos) of the feature working
6. ✓ **Document findings** in the cursor navigation feature doc

## Support

If you encounter issues:

1. **Check the logs**: `adb logcat | grep Dictus`
2. **Review CURSOR_NAV_FEATURE.md** for known issues
3. **Verify Android SDK version** matches requirements
4. **Ensure device has proper permissions** (USB debugging, etc.)
5. **Try clean build**: `.\gradlew.bat clean assembleDebug`
