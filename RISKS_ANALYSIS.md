# Cursor Navigation Feature - Quick Reference & Risks

## ⚡ TL;DR - What Was Changed

Added **left/right arrow keys** to the Dictus keyboard toolbar for cursor navigation.

### Changes
1. **New file**: `CursorNavigationToolbar.kt` - Renders the arrow buttons
2. **New file**: `ic_arrow_left.xml` and `ic_arrow_right.xml` - Icons
3. **Modified**: `KeyType.kt` - Added `CURSOR_LEFT` and `CURSOR_RIGHT` types
4. **Modified**: `KeyboardScreen.kt` - Integrated toolbar and key handling

### Result
- Keyboard now 44dp taller (cursor toolbar added above main toolbar)
- Left arrow `←` and Right arrow `→` buttons appear on all keyboard layers
- Each button press moves cursor by exactly 1 character
- Haptic feedback (vibration) triggers on press

---

## 🎯 Associated Risks - Detailed Analysis

### Risk Priority Levels
- 🔴 **HIGH**: Major issue affecting users
- 🟠 **MEDIUM**: Notable concern needing testing/mitigation
- 🟡 **LOW**: Minor issue or easily mitigated
- 🟢 **MINIMAL**: Negligible impact

---

### 1️⃣ Keyboard Height Increase
**Risk Level**: 🟠 MEDIUM

**What it means**: Keyboard is now 44dp taller, taking up more screen space when typing.

**Before**: ~200-250dp total keyboard height
**After**: ~244-294dp total keyboard height (+44dp)

**Who it affects**: All users when keyboard is visible

**Where it shows up**: Any app with text input (Notes, Messages, Gmail, etc.)

**Potential problems**:
- Less vertical space for content in the app
- Some apps might not have enough space
- May push content off-screen on small phones

**Why it happened**: Cursor toolbar needs 44dp of vertical space (Material Design standard button height)

**Mitigation**:
- Height increase is consistent and predictable
- Existing keyboard sizing system (#127) handles dynamic heights
- Apps already handle keyboard height changes

**Testing needed**:
- Verify acceptable space allocation in common apps
- Check if any critical content gets hidden

**User impact**: Users will see less content when keyboard is open (expected tradeoff)

**Recommendation**: 
- ✓ Acceptable tradeoff for convenience of cursor navigation
- Test on various apps to confirm space is adequate

---

### 2️⃣ Text Editor Compatibility
**Risk Level**: 🟠 MEDIUM

**What it means**: Not all text editors might support cursor movement.

**Examples of potential issues**:
- Some custom fields might not handle DPAD_LEFT/RIGHT
- WebView-based inputs might not work
- Special input fields (search, URL bar) might not cooperate
- Read-only fields can't have cursor moved

**How it works currently**:
1. Try using `ExtractedText` + `setSelection()` (modern, preferred)
2. Fall back to sending `KEYCODE_DPAD_LEFT` / `KEYCODE_DPAD_RIGHT` (compatible, fallback)
3. If neither works, button press does nothing (safe)

**Who it affects**: Users of incompatible editors

**Where it shows up**: Only in editors that don't support cursor movement

**Potential problems**:
- Buttons appear to do nothing in some apps
- Inconsistent experience across different editors
- Frustration if primary editor doesn't support it

**Mitigation**:
- Two-tier fallback strategy ensures safe behavior
- If one method fails, another method is tried
- Worst case: button does nothing (not harmful)

**Testing needed**:
- Test on Android EditText ✓ (expected to work)
- Test on Material TextField ✓ (expected to work)
- Test on Gmail compose (might work)
- Test on Messages/Messenger (might work)
- Test on WebView inputs (might not work)
- Test on custom apps (unknown)

**User impact**: Feature may not work in all editors; graceful degradation expected

**Recommendation**:
- ✓ Document which editors are known to work/fail
- Collect feedback from users about problematic editors
- Consider feature flags if specific editor detection is needed

---

### 3️⃣ RTL (Right-to-Left) Text Handling
**Risk Level**: 🟠 MEDIUM-HIGH

**What it means**: Text in Arabic, Hebrew, etc. might not behave as expected.

**Examples of languages affected**:
- Arabic 🇸🇦
- Hebrew 🇮🇱
- Farsi 🇮🇷
- Urdu 🇵🇰

**Technical issue**:
- In RTL text, logical order ≠ visual order
- "Left" might mean different things depending on context
- Cursor movement in mixed LTR/RTL might be ambiguous

**How cursor movement works**:
- Uses Unicode BreakIterator (should respect language rules)
- Moves in logical order (not visual order)
- Behavior depends on editor implementation

**Who it affects**: Users typing in RTL languages

**Where it shows up**: Primarily when composing in Arabic, Hebrew, Farsi, etc.

**Potential problems**:
- Cursor movement direction might feel backwards
- Complex text with mixing (Arabic + English) might behave unexpectedly
- RTL/LTR boundaries might not work correctly

**Mitigation**:
- Uses established `moveCursorBy()` logic from TrackpadCursor
- Relies on Android's Unicode support (generally reliable)

**Testing needed**:
- Pure Arabic text
- Pure Hebrew text
- Mixed LTR/RTL (e.g., "Hello مرحبا")
- RTL at document boundaries
- Verification with native speakers

**User impact**: RTL users might experience awkward cursor behavior

**Recommendation**:
- ⚠️ **This needs testing before release**
- If RTL doesn't work well, consider disabling cursor toolbar for RTL-only fields
- Collect feedback from Arabic/Hebrew users

---

### 4️⃣ Complex Grapheme Handling
**Risk Level**: 🟠 MEDIUM

**What it means**: Special characters (emoji, accents) might not move correctly.

**Examples of complex characters**:
- Emoji with skin tones: 👨‍👩‍👧‍👦 (looks like 1 person, is actually 7 characters)
- Accented letters: "é" (might be 1 or 2 characters depending on encoding)
- Ligatures: "ﬁ" (fi as single character in some fonts)
- Zero-width characters: (invisible but present)

**How it works currently**:
- Uses Unicode BreakIterator to find grapheme boundaries
- Should treat complex characters as single units
- E.g., pressing left arrow once on "👨‍👩‍👧‍👦|" moves to "|👨‍👩‍👧‍👦"

**Who it affects**: Users typing with special characters

**Where it shows up**: French text (accents), emoji, creative writing

**Potential problems**:
- Emoji might move unexpectedly
- Some accent combinations might not work
- Very complex graphemes might not be recognized

**Mitigation**:
- Uses Android's built-in Unicode support (well-tested)
- Based on existing TrackpadCursor logic (already in use)

**Testing needed**:
- French accents: "café", "château", "naïve"
- Emoji: "👋", "👨‍👩‍👧‍👦", "🏳️‍🌈"
- Mixed: "Hello 👋 café"
- Verify no extra spaces or characters added

**User impact**: Most users won't notice; special character users might experience odd movement

**Recommendation**:
- ✓ Test with French text before release (primary language)
- Include emoji and special characters in test cases
- Document any known limitations

---

### 5️⃣ Selection Loss
**Risk Level**: 🟡 LOW-MEDIUM

**What it means**: When you move the cursor, any selected text becomes deselected.

**Example**:
- User selects "hello" in "hello world"
- User presses left arrow
- Result: Cursor moves to position, text is no longer selected

**Is this a problem?**
- Expected behavior (most keyboards work this way)
- User can re-select after navigation if needed
- Not a bug, just how cursor movement works

**Who it affects**: Users who select text then try to navigate

**Where it shows up**: Text selection workflows

**Potential problems**:
- Users might be surprised selection is lost
- Could interrupt editing workflow
- Some users might expect Shift+arrows (which we don't have yet)

**Mitigation**:
- Document this behavior
- Future version could add Shift+arrows for selection

**Testing needed**:
- Verify selection is cleared on cursor movement (expected)
- Confirm no accidental re-selection happens

**User impact**: Low - this is expected behavior

**Recommendation**:
- ✓ Document in release notes
- Mention Shift+arrows as future feature if requested

---

### 6️⃣ Accessibility (Screen Readers)
**Risk Level**: 🟠 MEDIUM

**What it means**: Blind users using TalkBack might not get proper feedback.

**Potential issues**:
- Buttons might not announce their purpose
- No feedback when cursor movement succeeds/fails
- Touch targets might not be clear for screen reader

**What's implemented**:
- ✓ ContentDescription provided for buttons
- ✓ Proper button sizing (44x44dp > Material minimum 48dp)
- ✓ Glass morphism styling from Dictus (accessible colors)

**What's missing**:
- VerboseStateDescription (doesn't announce cursor position)
- No feedback if cursor movement failed
- No indication of document boundaries

**Who it affects**: Blind and low-vision users (TalkBack users)

**Where it shows up**: Any blind user trying to use cursor navigation

**Potential problems**:
- User might not know if button press worked
- Difficult to know when at document boundaries
- State feedback is missing

**Testing needed**:
- TalkBack testing with cursor buttons
- Verify buttons announce correctly
- Test navigation feedback
- Verify no crashes with accessibility features

**User impact**: Blind users might not be able to use feature properly

**Recommendation**:
- ⚠️ **Need TalkBack testing before release**
- Add VerboseStateDescription if possible
- Document accessibility limitations
- Prioritize fixing if issues found

---

### 7️⃣ Keyboard Height Consistency
**Risk Level**: 🟡 LOW

**What it means**: Keyboard height should stay the same in all states.

**Current implementation**: Cursor toolbar is always shown (even in emoji picker, recording, etc.)

**Potential issues**:
- If toolbar wasn't shown in some state, keyboard height would change
- Could cause UI flickering or unexpected layout shifts

**Mitigation**:
- Toolbar is shown on all layers and all states
- Keyboard height is now consistently 44dp higher

**Testing needed**:
- Verify consistent height across all states
- No flickering or layout jumps

**User impact**: Minimal - users expect consistent keyboard

**Recommendation**:
- ✓ Straightforward, low risk

---

### 8️⃣ Performance Impact
**Risk Level**: 🟡 LOW

**What it means**: Does the cursor toolbar slow down the keyboard?

**What's happening**:
- CursorNavigationToolbar is a simple stateless composable
- Two buttons, minimal draw operations
- Runs in GPU-accelerated Compose (very fast)

**Potential issues**:
- Recomposition overhead (minimal)
- Rendering overhead (minimal)
- Memory usage (minimal)

**Testing needed**:
- Rapid repeated presses (100+ in quick succession)
- Monitor for jank (frame drops)
- Check battery impact
- Memory usage comparison

**User impact**: Negligible - toolbar is very lightweight

**Recommendation**:
- ✓ Performance should be excellent

---

### 9️⃣ Localization (Language Support)
**Risk Level**: 🟡 LOW-MEDIUM

**What it means**: Button labels are currently English only.

**Current implementation**:
- ✓ Icons are language-neutral (arrows)
- ✗ ContentDescription is English
- ✗ No French translations yet

**Who it affects**: French users (and any non-English locale)

**Where it shows up**: Screen reader announcements

**Potential problems**:
- French users hear English labels via TalkBack
- Inconsistent with French UI of Dictus

**Mitigation**:
- Add French string resources
- Buttons are intuitive (arrows are universal)

**Testing needed**:
- Verify French translations work
- TalkBack announces French correctly

**User impact**: Low - arrows are intuitive without labels

**Recommendation**:
- Add French translations:
  ```xml
  <string name="cursor_left_description">Déplacer le curseur vers la gauche</string>
  <string name="cursor_right_description">Déplacer le curseur vers la droite</string>
  ```

---

### 🔟 Code Quality & Maintainability
**Risk Level**: 🟢 MINIMAL

**What it means**: Is the code clean, testable, and maintainable?

**What's good**:
- ✓ Single Responsibility Principle (CursorNavigationToolbar is focused)
- ✓ Stateless composable (pure function, no side effects)
- ✓ Leverages existing TrackpadCursor logic
- ✓ Uses established design system (colors, sizing)
- ✓ Clear comments explaining decisions
- ✓ Follows Dictus conventions (naming, structure)

**Potential concerns**:
- New key types (CURSOR_LEFT, CURSOR_RIGHT) in enum
- Added parameter to handleKeyPress() function

**Testing needed**:
- Verify no regressions in existing keyboard functionality
- Existing key types still work correctly
- handleKeyPress() changes don't break other keys

**User impact**: None directly - code quality affects maintainability

**Recommendation**:
- ✓ Code quality is good, should be easy to maintain

---

## 📋 Risk Summary Table

| Risk | Level | Mitigation | Testing | Priority |
|------|-------|-----------|---------|----------|
| Height increase | 🟠 | Expected tradeoff | Various apps | P1 |
| Editor compatibility | 🟠 | Fallback strategy | Multiple editors | P1 |
| RTL text handling | 🟠 | Needs testing | Arabic, Hebrew | P1 |
| Complex graphemes | 🟠 | Unicode support | French, emoji | P2 |
| Selection loss | 🟡 | Document behavior | Manual check | P2 |
| Accessibility | 🟠 | TalkBack testing | Screen reader | P1 |
| Height consistency | 🟡 | Always shown | Visual check | P2 |
| Performance | 🟡 | Lightweight code | Rapid presses | P3 |
| Localization | 🟡 | Add translations | French text | P2 |
| Code quality | 🟢 | Good structure | Regression test | P3 |

---

## ✅ Pre-Release Checklist

### Must Test (Blocking)
- [ ] Physical device testing (Pixel 4)
- [ ] Basic cursor movement (left and right)
- [ ] Common text editors (EditText, Gmail, Messages)
- [ ] French text with accents
- [ ] No crashes during use

### Should Test (Strongly Recommended)
- [ ] Multiple text types (ASCII, emoji, mixed)
- [ ] All keyboard layers (LETTERS, NUMBERS, SYMBOLS)
- [ ] TalkBack accessibility
- [ ] Keyboard height impact
- [ ] Performance (no jank)

### Nice to Test (Optional)
- [ ] RTL text (Arabic, Hebrew)
- [ ] Very long documents
- [ ] Emulator testing (if no device)
- [ ] Various Android versions

---

## 🚀 Deployment Risk Assessment

**Overall Risk**: 🟠 **MEDIUM** (needs testing before release)

**Can ship if**:
- ✓ Physical device testing passes (Pixel 4)
- ✓ No crashes found
- ✓ Cursor movement works in common editors
- ✓ Keyboard height is acceptable

**Should fix before shipping**:
- ⚠️ RTL text testing (if used in Arabic-speaking regions)
- ⚠️ TalkBack testing (if supporting accessibility)
- ⚠️ French translations (for French market)

**Can ship with known limitations**:
- Some editors might not support cursor movement (documented)
- RTL text might have edge cases (future fix)
- Keyboard is 44dp taller (expected tradeoff)

---

## 📞 Support Contact

For issues or questions:
1. See BUILD_INSTRUCTIONS.md for build help
2. See CURSOR_NAV_FEATURE.md for detailed docs
3. See IMPLEMENTATION_SUMMARY.md for complete changes
4. Check GitHub issues for similar problems
