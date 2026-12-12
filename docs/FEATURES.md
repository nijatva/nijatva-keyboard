# What other keyboards do — and where this one stands

Every feature below was checked against a keyboard that already ships it, so the
question "why does this exist" always has an answer. The column on the right is where
the idea came from.

## In 1.1

| Feature | How it works here | Learned from |
| --- | --- | --- |
| Layouts as data | Rows of keys in `Layouts.java`, one view draws any of them | Indic Keyboard (`java/res/xml/kbd_*.xml`) |
| Transliteration in a composing region | Roman letters stay in the region, the word is re-rendered every keystroke | Indic Keyboard, AOSP `LatinIME` |
| Long-press alternatives | Popup strip above the key, drag to pick, release to commit | AOSP `PopupPanel` |
| Number row (optional) | Toggle in settings, adds a digit row with symbol long-presses | AOSP, HeliBoard |
| Emoji board | Five pages of 40, from a key on every letter layout | AOSP, Gboard, HeliBoard |
| Learned-word suggestions | Up to 400 words kept in app preferences, prefix match, most-used first | AOSP `UserHistoryDictionary` |
| Auto-capitalisation | Shift turns on after `. ! ?` and in an empty field | AOSP, every phone keyboard |
| Double-space full stop | Second space inside 600 ms replaces the first with `. ` | Gboard, iOS |
| Word delete | Drag left on ⌫ | Gboard, SwiftKey |
| Delete repeat | Hold ⌫ | AOSP |
| Enter says what it does | Label from `EditorInfo` — Send / Search / Go / Next / Done | AOSP |
| Clipboard actions | Paste, Copy, Select-all on symbol page 2 | HeliBoard clipboard row |
| Landscape key height | Keys shrink to 78% when the screen is wider than tall | AOSP dimension sets |
| No INTERNET permission | The manifest has no permissions at all | FUTO Keyboard's stance, and the rest of the Nijatva suite |
| Appearance / Developer screens | Shared `nijatva-core` kit | nijatva-core |

## What the suite's tooling enforces here

| Check | Runs | Fails on |
| --- | --- | --- |
| `./gradlew checkNoGms` | local and CI, part of `check` | Play Services, Firebase, Play Core, ads, analytics — direct or transitive |
| `tools/TransliteratorCheck` | local and CI | a roman word that stops converting the way the rules say |
| `tools/LayoutCheck` | local and CI | a layout with a broken row, a missing emoji page, a bottom row that cannot reach emoji or enter |
| `njqa.py apk --class utility` | local and CI | a permission outside the utility allow-list, a banned SDK in the dex, `targetSdk < 34`, a missing signature |
| `targetSdk >= 34` | at configuration time | a downgrade copied in from an older project |

## Deliberately not here

- **Gesture (swipe) typing.** It needs a path decoder, a frequency model and a real
  dictionary; `smc/Indic-Keyboard` documents the whole design in `GESTURETYPING.md` and
  it is still the largest thing in that repository. Half of it would be worse than none.
- **Spell correction.** A wrong correction is worse than no correction, and doing it
  honestly needs a word list with frequencies per language — megabytes, per script.
- **Cloud anything.** No sync, no backup, no "improve the model" telemetry. The app has
  no network permission, which is the strongest possible version of this promise.
- **Clipboard history.** Useful, and a privacy hazard on a shared phone. Android's own
  clipboard is one key away on symbol page 2.

## Known gaps worth fixing next

1. **Accessibility.** The keyboard is a custom `View`, so TalkBack sees one big
   unlabelled surface. AOSP solves this with `AccessibilityNodeProvider`; that is the
   next real piece of work, and it is not small.
2. **Subtypes.** Two subtypes are declared (`en_IN`, `hi_IN`) but the app does not yet
   switch layout when the user changes subtype in system settings.
3. **Emoji recents and search.** Every keyboard has them; here it is five fixed pages.
4. **Hindi suggestions.** The strip offers transliteration variants, not dictionary
   words. A Devanagari word list with frequencies would fix that.
5. **One-handed mode.** Left/right shift of the keyboard for large screens.
6. **Per-app memory.** Some keyboards remember the layout per app; this one remembers
   one layout for everything.
