# Cursor Navigation Keys Feature

## Overview

Added left/right arrow cursor navigation keys to the Dictus keyboard. These keys allow users to move the text cursor one character at a time in the input field, similar to the navigation keys in AnySoftKeyboard.

## Implementation Details

### New Components

1. **CursorNavigationToolbar.kt** - New composable that displays a toolbar with left/right arrow buttons
   - Positioned at the top of the keyboard (above the main toolbar)
   - Height: 44.dp (similar to other toolbar elements)
   - Uses glass morphism styling consistent with the Dictus design system
   - Includes haptic feedback on key press

2. **KeyType Extensions** - Added two new key types:
   - `KeyType.CURSOR_LEFT` - Move cursor left by one character
   - `KeyType.CURSOR_RIGHT` - Move cursor right by one character

3. **Icons** - Added two new vector drawables:
   - `ic_arrow_left.xml` - Left arrow icon
   - `ic_arrow_right.xml` - Right arrow icon

### Modified Files

- **KeyboardScreen.kt** - Integrated CursorNavigationToolbar at the top of the keyboard layout
- **KeyType.kt** - Added CURSOR_LEFT and CURSOR_RIGHT enum values
- **KeyboardScreen.kt (handleKeyPress)** - Added handling for cursor key presses

### Input Handling

The cursor navigation uses the existing `moveCursorBy()` function in TrackpadCursor.kt, which:
- Uses `ExtractedText` and `setSelection()` for editors that support it
- Falls back to `KEYCODE_DPAD_LEFT` / `KEYCODE_DPAD_RIGHT` for compatibility
- Handles grapheme cluster boundaries correctly (not just UTF-16 code points)
- Respects document boundaries safely

## User Experience

The cursor navigation toolbar:
- Appears on **all keyboard layers** (letters, numbers, symbols)
- Shows two buttons: `←` and `→` for left and right cursor movement
- Uses the same styling as other keyboard buttons (glass morphism, Dictus colors)
- Provides haptic feedback (vibration) on press
- Each press moves the cursor by exactly one character (respecting grapheme boundaries)
- Cannot move beyond document start/end (input method handles boundary checking)

## Associated Risks

### 1. **Keyboard Height Increase**
- **Risk Level**: Medium
- **Impact**: The keyboard is now 44.dp (cursor toolbar) + 52.dp (main toolbar) + keyboard area = 96.dp + key area
- **Mitigation**: The existing keyboard sizing system (#127) already dynamically allocates space. The app layout must accommodate this height change.
- **User Impact**: Less space in the app for content when keyboard is visible
- **Platform Note**: Android allows IMEs to have variable heights; this follows the documented sizing approach

### 2. **Touch Target Accuracy**
- **Risk Level**: Low
- **Impact**: The cursor navigation buttons are 44.dp tall with 8.dp padding, providing adequate touch targets (Material Design spec: 48dp minimum)
- **Mitigation**: Buttons have proper size and spacing per Material Design 3 guidelines
- **User Impact**: Low risk of accidental presses

### 3. **Cursor Movement Edge Cases**
- **Risk Level**: Medium
- **Impact**: Cursor movement may behave differently in:
  - Text fields with text selection (may lose selection)
  - Editors that don't support `ExtractedText` (falls back to DPAD keys)
  - Multi-grapheme characters (emoji, accents, ligatures)
  - RTL text (Arabic, Hebrew) - moves in logical order, not visual
- **Mitigation**: Uses existing tested `moveCursorBy()` logic from TrackpadCursor
- **Testing**: Needs validation on:
  - Android SDK 29+ (the app's minimum)
  - Different editor types (EditText, WebView, ContentEditable, etc.)
  - Various character sets and languages
  - Both LTR and RTL text

### 4. **Accidental Keyboard Height Changes**
- **Risk Level**: Low
- **Impact**: If cursor toolbar is hidden in some layouts, keyboard height becomes inconsistent
- **Mitigation**: Toolbar is always shown on all layers and states
- **User Impact**: Predictable keyboard behavior

### 5. **Performance Impact**
- **Risk Level**: Low
- **Impact**: Two additional Compose recompositions per frame if the toolbar recomposes
- **Mitigation**: CursorNavigationToolbar is a simple stateless composable with minimal draw calls
- **User Impact**: Negligible (cursor toolbar is much simpler than the full keyboard)

### 6. **Accessibility Issues**
- **Risk Level**: Medium
- **Impact**: 
  - Screen reader users need proper contentDescription (provided)
  - Keyboard navigation order must include cursor buttons
  - Font size and color contrast must meet WCAG AA standards
- **Mitigation**: 
  - Both buttons have descriptive contentDescription strings
  - Uses Dictus color system (high contrast)
  - Follows Material Design 3 button sizing
- **Testing Needed**: Screen reader testing with TalkBack

### 7. **Input Method Compatibility**
- **Risk Level**: Low-Medium
- **Impact**: 
  - Some editors may not support cursor movement (read-only fields, special inputs)
  - Web-based text fields may not receive DPAD events correctly
  - Some apps might intercept cursor keys
- **Mitigation**: 
  - `moveCursorBy()` has two-tier fallback strategy
  - Checks for `ExtractedText` support first
  - Falls back gracefully to DPAD events
- **User Impact**: May not work in all contexts; graceful degradation expected

### 8. **Internationalization**
- **Risk Level**: Low
- **Impact**: 
  - Arrow icons are language-agnostic ✓
  - Button labels are English only currently
- **Mitigation**: Add string resources for French (primary language)
- **Action Item**: Translate button contentDescription to French

### 9. **Testing Surface Area**
- **Risk Level**: Medium
- **Impact**: New feature adds complexity to keyboard testing
- **Testing Needed**:
  - **Emulator**: Tiny model, x86_64 build, verify cursor movement in test apps
  - **Physical Device**: Pixel 4 with real input fields
  - **Editor Types**: EditText, WebView, Gmail, Messages, etc.
  - **Text Types**: ASCII, French accents, emoji, RTL, mixed
  - **Edge Cases**: Empty field, start/end of text, selection, RTL boundaries
  
### 10. **Settings Control (Future)**
- **Risk Level**: Low
- **Impact**: Currently, cursor toolbar is always enabled
- **Future Work**: Add settings toggle to disable if users prefer
- **User Choice**: Users cannot currently hide the toolbar

## Testing Recommendations

### Unit Tests
- Test `handleKeyPress()` with CURSOR_LEFT and CURSOR_RIGHT key types
- Verify cursor movement delta values (-1, +1) are passed correctly

### Integration Tests (Physical Device - Pixel 4)
1. **Basic Functionality**
   - Tap left arrow, verify cursor moves left
   - Tap right arrow, verify cursor moves right
   - Verify haptic feedback works

2. **Text Movement**
   - ASCII text: "hello" → move left/right through each character
   - French: "café" → ensure accents are treated as one grapheme
   - Emoji: "👋🏻" → verify complex graphemes work
   - Mixed: English + French + emoji → combinations

3. **Edge Cases**
   - Empty field: arrows should not crash
   - Start of text: left arrow should stop at document start
   - End of text: right arrow should stop at document end
   - Selection: moving cursor may lose selection (verify expected behavior)

4. **Editor Types**
   - Android EditText
   - Material TextField
   - WebView input
   - Gmail / Messages apps
   - Notes app

5. **Layout Consistency**
   - Verify keyboard height is stable
   - No flickering or height changes
   - Toolbar is visible on all layers

6. **Performance**
   - No jank during cursor movement
   - Haptic feedback is immediate
   - Rapid repeated presses work smoothly

### Manual Testing Checklist
- [ ] Cursor buttons visible and touchable
- [ ] Left/right movement works in EditText
- [ ] Haptic feedback triggers
- [ ] Movement works across different editor types
- [ ] Keyboard height is stable
- [ ] No crashes or exceptions
- [ ] Performance is acceptable

## Implementation Quality

### Code Organization
- ✓ Single Responsibility: CursorNavigationToolbar is a focused, testable component
- ✓ Composable: Stateless, pure function - no side effects
- ✓ Styling: Uses established DictusColors and design tokens
- ✓ Comments: Explains key design decisions

### Consistency with Codebase
- ✓ Follows Dictus naming conventions (CamelCase for composables)
- ✓ Uses Dictus theme and color system
- ✓ Integrates with existing KeyboardScreen architecture
- ✓ Leverages existing TrackpadCursor input handling
- ✓ Haptic feedback via existing HapticHelper

### Potential Issues to Monitor
1. Keyboard height changes should not break app layouts
2. Some editors might not support cursor movement (graceful degradation expected)
3. RTL text needs validation
4. Screen reader support needs testing

## Future Enhancements

1. **Settings Toggle** - Allow users to disable cursor toolbar if desired
2. **Alternative Layouts** - Could be integrated as a keyboard row instead of toolbar
3. **Extended Controls** - Home/End keys for start/end of line
4. **Selection Tools** - Shift+arrows for text selection
5. **Swipe Variants** - Alternative to toolbar buttons

## Migration Notes

This change is **backward compatible**:
- Existing keyboard functionality unchanged
- Cursor toolbar is non-intrusive addition
- No changes to public APIs
- All existing features work as before

## Deployment Checklist

- [ ] Code review completed
- [ ] Tests passing (unit + integration)
- [ ] Physical device testing on Pixel 4
- [ ] Keyboard height verified in various apps
- [ ] Accessibility tested (TalkBack)
- [ ] Different editor types tested
- [ ] Multiple languages tested (French, English, etc.)
- [ ] Performance verified (no jank)
- [ ] Documentation updated
- [ ] Release notes prepared
