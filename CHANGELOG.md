# Changelog

## 1.2 — the suite's tooling

- **nijatva-guard** is applied: `gradle/no-gms-check.gradle` fails the build if Play
  Services, Firebase, Play Core or an ad/analytics SDK reaches a runtime classpath,
  transitively included. Same banned groups as the published plugin, no token needed.
- **nijatva-qa** passes on the built APK — `njqa.py apk --class utility`: 0 permissions,
  no banned SDKs, targetSdk 34, signed, 0.1 MB.
- **nijatva-templates**: the guard runs on `check`, njqa runs in CI, and the build now
  asserts `targetSdk >= 34` at configuration time.
- **nijatva-design**: section headings are sentence case. `wording.md` bans ALL CAPS,
  and the settings screen was shouting them.
- CI is one workflow (`.github/workflows/build.yml`): assemble, guard, both JVM checks,
  njqa, and the APK as an artifact.

## 1.1 — features, fixes, and the suite

**Suite**

- Links, the developer card and the manifest now point at the `nijatva` organisation.
- The icon is a vector set in `nijatva-design`'s layout (`icon/`), so it can be copied
  there unchanged: navy tile, white keyboard glyph, adaptive and monochrome layers, and
  PNGs only for Android 5-7.
- `settings.gradle` includes `no-gms-check` as a build when it is checked out next door,
  and `.github/workflows/no-gms-check.yml` fails a push if Play Services or Firebase
  appears anywhere in the dependency graph. The plugin itself is not applied by default:
  it cannot be applied conditionally (see README), and applying it unconditionally would
  break a plain clone.


**Fixed**

- Switching to symbols, emoji or another layout used to leave the Hinglish word in the
  composing region, so the next character replaced it. Every layout switch now finishes
  the word first.
- If the app took the composing region away — or the user tapped elsewhere in the field
  — the roman buffer is dropped instead of being written into the wrong place.
- A pending long-press could fire after the layout changed or the view was detached.
  Both now cancel their timers.
- Shift was a three-state cycle (off → shift → caps → off), which surprised everyone.
  Tap toggles shift; holding it locks caps.
- The setup screen rebuilt itself on every resume, wiping whatever had been typed in the
  test field.
- Keys were full height in landscape, covering half the screen.

**Added**

- Emoji board: five pages of 40, from a key on every letter layout
- Learned-word suggestions in English (up to 400 words, prefix match, most-used first),
  with a "Learn words" switch and a one-tap clear
- Auto-capitalisation, double-space full stop, space-after-suggestion
- Word delete by dragging left on ⌫
- Enter key labelled from the editor: Send / Search / Go / Next / Done
- Paste, Copy and Select-all on symbol page 2
- Landscape key heights


## 1.0 — first release

- Three layouts: English, Hinglish (roman → Devanagari as you type), हिन्दी (direct
  Devanagari with matras on long press)
- Transliteration engine: inherent vowel, virama, anusvara assimilation, capitals for
  ट ड ण ष ड़, suggestion strip with the alternate readings
- QWERTY with shift and caps lock, two-page symbol board, number pad for number
  fields, phone pad
- Long-press extras on every layout, key preview, repeating delete
- Settings: layout, number row, key preview, sound, vibration, key height, theme
- Appearance and Developer screens from the shared Nijatva signature kit
- Launcher icon: the navy tile with the white keyboard line drawing, adaptive on
  Android 8+ (background gradient, foreground, monochrome) and plain PNGs below that
- No permissions; no internet permission in particular
