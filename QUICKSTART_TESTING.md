# Next Steps - Building & Testing Your APK

## 📱 What You Need To Do

### Step 1: Build the APK (Choose One Method)

#### **Method A: Android Studio (Easiest)**
1. Install Android Studio from https://developer.android.com/studio
2. Open the `dictus-android` folder in Android Studio
3. Wait for Gradle sync (might take a few minutes)
4. Click **Build → Build APK(s)**
5. When done, APK is at: `app/build/outputs/apk/debug/app-debug.apk`

#### **Method B: Command Line (Windows PowerShell)**
```powershell
cd "path\to\dictus-android"
.\gradlew.bat clean
.\gradlew.bat assembleDebug
# APK at: app/build/outputs/apk/debug/app-debug.apk
```

#### **Method C: Pre-built Option**
If you have Android Studio set up, the fastest is typically:
```
Android Studio → Run → Run 'app' → Select Pixel 4
```
This builds and installs in one go.

---

### Step 2: Install APK on Pixel 4

#### **Option A: Android Studio (Automatic)**
1. Connect Pixel 4 via USB
2. Enable USB Debugging (Settings → Developer Options → USB Debugging)
3. Click **Run → Run 'app'** in Android Studio
4. Select your Pixel 4
5. Click OK - it will build, sign, and install automatically

#### **Option B: ADB Command Line**
```powershell
adb devices  # Verify your Pixel 4 appears

# Install the APK
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

If installation fails, do not uninstall the existing app: this can erase its data.
The debug APK may have a different signing key or a lower version code.

#### **Option C: Manual (Files App)**
1. Connect Pixel 4 to computer via USB
2. Copy `app/build/outputs/apk/debug/app-debug.apk` to phone
3. Open Files app on phone
4. Find the APK file
5. Tap it and select "Install"

---

### Step 3: Enable Dictus as Default Keyboard

1. Open Settings on Pixel 4
2. Go to **System → Input method** (or search "keyboard")
3. Select **Dictus Keyboard** as default
4. Confirm dialog

---

### Step 4: Test the Cursor Navigation Feature

#### **Quick Test (1 minute)**

1. Open any text app (Notes, Messages, Gmail)
2. Tap a text field to open keyboard
3. **Look for this at the top**: 
   ```
   ← →
   ```
   (Two arrow buttons above the main keyboard)

4. **Type some text**: `hello world`

5. **Test left arrow**:
   - Tap the `←` button
   - Cursor should move left by 1 character
   - Repeat to move cursor left multiple positions

6. **Test right arrow**:
   - Tap the `→` button  
   - Cursor should move right by 1 character
   - Repeat to move cursor right multiple positions

7. **Feel for vibration**: Each button press should give haptic feedback (vibration)

#### **Detailed Test (5 minutes)**

**Test Cases**:

1. **ASCII Text**
   - Text: "hello"
   - Move cursor through each letter using arrows
   - Verify: Each press moves exactly 1 character

2. **French Text**
   - Text: "café"
   - Move cursor at the accent: "caf|é"
   - Verify: "é" is treated as 1 character, not 2

3. **Emoji**
   - Text: "Hello 👋"
   - Move cursor over emoji: "Hello |👋"
   - Verify: Emoji is treated as 1 character

4. **Boundaries**
   - Text: "text"
   - Move cursor to start: "|text"
   - Tap left arrow again (should not move)
   - Move cursor to end: "text|"
   - Tap right arrow again (should not move)

5. **Multiple Apps**
   - Test in Notes app ✓
   - Test in Messages app ✓
   - Test in Gmail ✓
   - Test in any other text app

---

## 📊 Expected Results

### ✅ Working Correctly
- Cursor toolbar appears at top of keyboard
- Left/right arrow buttons are visible and tappable
- Pressing left arrow moves cursor left by 1 character
- Pressing right arrow moves cursor right by 1 character
- Haptic feedback (vibration) triggers on each press
- The arrows share the microphone row; there is no extra row.
- In Dictus → Settings → Keyboard, hide the language button or the arrows independently.

### ⚠️ Known Limitations
- Suggestions have less horizontal space when the arrows are visible.
- In some apps, cursor movement might not work (graceful degradation)
- RTL text (Arabic, Hebrew) has not been fully tested
- Text selection is lost when moving cursor (expected behavior)

---

## 🐛 If Something Doesn't Work

### Problem: "Cursor buttons not visible"
**Solutions**:
1. Make sure you built the latest code
2. Check that the update installed successfully without uninstalling the app
3. Rebuild and reinstall
4. Restart phone
5. Make sure Dictus is selected as default keyboard

### Problem: "Buttons don't move cursor"
**Solutions**:
1. Try different text editor (Gmail, Notes, Messages)
2. Make sure you have text in the field
3. Try tapping the button multiple times rapidly
4. Check if the app supports cursor movement
   - Some custom fields might not work
   - WebView-based fields might not work

### Problem: "No haptic feedback (vibration)"
**Solutions**:
1. Check if haptics are enabled: Settings → Sound & vibration → Haptics
2. Might be disabled in some situations
3. Try in a different app

### Problem: "Keyboard height seems wrong"
**Expected behavior**: The arrows no longer add height to the keyboard.
- This is by design
- Provides room for cursor navigation buttons
- Should be acceptable on Pixel 4

### Problem: "Build failed"
See **BUILD_INSTRUCTIONS.md** for detailed troubleshooting

---

## 📸 Capturing Evidence

Once the feature is working, take screenshots/videos to show:

1. **Screenshot 1**: Keyboard with cursor navigation toolbar visible
   - Shows the ← → buttons at top
   - Shows regular keyboard below

2. **Screenshot 2**: Cursor movement in action
   - Text field with cursor
   - Text visible for reference

3. **Video**: (Optional) Record cursor movement
   - Type text
   - Use left/right arrows
   - Show cursor moving correctly

---

## 📝 Documentation Files

After testing, check these docs:

1. **BUILD_INSTRUCTIONS.md** - How to build/install APK
2. **CURSOR_NAV_FEATURE.md** - Feature details and testing
3. **IMPLEMENTATION_SUMMARY.md** - What changed in the code
4. **RISKS_ANALYSIS.md** - Risk assessment and testing priority
5. **This file** - Quick start guide

---

## ✅ Testing Checklist

- [ ] APK built successfully
- [ ] APK installed on Pixel 4
- [ ] Dictus set as default keyboard
- [ ] Cursor toolbar visible at top of keyboard
- [ ] Left arrow button works
- [ ] Right arrow button works
- [ ] Haptic feedback triggers
- [ ] Text navigation works in multiple apps
- [ ] No crashes observed
- [ ] Screenshots/evidence captured

---

## 🎉 Success Criteria

You'll know it's working when:

✓ Cursor toolbar is visible (← → buttons at top)
✓ Left arrow moves cursor left 1 character  
✓ Right arrow moves cursor right 1 character  
✓ Buttons vibrate when pressed  
✓ Works in common apps (Notes, Messages, Gmail)  
✓ No crashes

---

## 🤔 Questions?

1. **Build issues?** See BUILD_INSTRUCTIONS.md
2. **Feature details?** See CURSOR_NAV_FEATURE.md  
3. **What changed in code?** See IMPLEMENTATION_SUMMARY.md
4. **Risk assessment?** See RISKS_ANALYSIS.md
5. **Build failed?** Check Java/JDK setup and SDK versions

---

## ⏱️ Time Estimates

- **Build APK**: 2-5 minutes (first time), 30-60 seconds (subsequent)
- **Install APK**: 30 seconds to 2 minutes
- **Quick Test**: 1 minute
- **Detailed Test**: 5-10 minutes
- **Full Test Suite**: 15-30 minutes

**Total**: ~30-60 minutes for complete test cycle

---

## 📦 What's in the Build

The cursor navigation feature includes:

1. **CursorNavigationToolbar.kt** (~100 lines)
   - Renders left/right arrow buttons
   - Handles cursor movement
   - Provides haptic feedback

2. **ic_arrow_left.xml** and **ic_arrow_right.xml**
   - Arrow icons for buttons

3. **KeyType.kt** (modifications)
   - Added CURSOR_LEFT and CURSOR_RIGHT key types

4. **KeyboardScreen.kt** (modifications)
   - Integrated cursor toolbar
   - Added key handling

**No breaking changes** - all existing functionality preserved

---

## 🚀 Next Steps After Testing

1. If testing successful:
   - Document any issues found
   - Take screenshots/videos
   - Report back with results

2. If issues found:
   - Try different apps/scenarios
   - Provide error messages (if any)
   - Follow troubleshooting guide

3. Ready for release:
   - Review risk analysis
   - Verify accessibility (TalkBack)
   - Prepare release notes
   - Create PR with changes

---

## 💡 Tips

- **Build stuck?** Try `Ctrl+C` to stop, then `.\gradlew.bat clean` and try again
- **Keyboard not switching?** Long-press space in any app, select Dictus from list
- **Fast rebuild?** Only use `.\gradlew.bat assembleDebug` (skips testing)
- **Logs?** Use `adb logcat | Select-String Dictus` to see debug output
