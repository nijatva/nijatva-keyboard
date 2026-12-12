# What came from where

Four repositories fed into this one. Three of them are keyboards; one is the suite's
shared kit. This file records what each one taught, what was taken, and what was
deliberately left behind — so the next person (or the next app) does not have to
re-derive it.

---

## 1. `smc/Indic-Keyboard` — the architecture to copy

Android's AOSP keyboard, forked and extended by Swathanthra Malayalam Computing into
23 languages and 54 layouts. Apache 2.0. This is the reference implementation of
"Indic keyboard on Android" and the single most useful repository of the four.

**What it does well**

- **Layouts are data, not code.** Each of the 54 layouts is an XML file in
  `java/res/xml/` (`kbd_devanagari_inscript.xml`, `kbd_bengali_probhat.xml`, …) built
  from `<Key>` rows, and one view renders all of them. A new language is a new file,
  never a new class. `kbd_devanagari_inscript.xml` is 30 lines: gaps, letter size,
  touch-position correction, and an `<include>` of the row definitions.
- **Three ways to reach the same script.** *Inscript* (the government standard, keys
  in fixed positions), *phonetic* (keys sound like the letter), *transliteration*
  (type roman, get Devanagari). Same engine, different tables — which is why the app
  can honestly say "54 layouts" without 54 code paths.
- **Transliteration lives in the composing region.** You type roman; the input method
  keeps a buffer, converts it, and writes the result with `setComposingText`, so the
  text under the cursor is always the target script and the word is still one undo
  away from being replaced. This repository does the same thing in
  `NijatvaIme.onText`.
- **A keyboard needs its own test app.** `input-test-app/` is a second APK with
  Compose fields, number pads, rich content and an autofill service, so the keyboard
  can be exercised against every kind of editor without leaving the repo. Worth
  copying when this app grows past a few layouts.
- **Gesture typing is a real project on its own.** `GESTURETYPING.md` documents an
  HMM-style path decoder — touch capture, path sampling, trie traversal, beam search,
  scoring — sitting behind AOSP's existing traversal engine. It also explains why
  swiping needs a *romanised* dictionary on transliteration layouts: the path is over
  Latin keys even when the output is Devanagari.
- **Small things that matter in daily use:** touch-position correction (the key you
  meant is not always the key you hit), per-layout key heights, a popup strip on long
  press, and a settings screen that lists languages and layouts as a tree.

**Taken here**

Layout-as-data (`Layouts.java` instead of 54 XML files), the composing-region
transliteration loop, long-press alternatives, a separate number pad for number
fields, and the "no keyboard is complete without a place to test it" idea — this
repo's `SetupActivity` carries a test field for exactly that reason.

**Left behind**

No AOSP source, no `BinaryDictionary`, no native `.so` files, no emoji pages, no
gesture decoding. Those are megabytes and years of tuning; the point here was a
keyboard small enough to read end to end.

---

## 2. `JovinPJ/Indic-Keyboard` — the older fork, and what time does to a codebase

An earlier branch of the same family, still on the `in.androidtweak.inputmethod`
package name and the pre-AndroidX build (`Android.mk`, `CleanSpec.mk` at the root, no
Gradle module per feature). It is smaller: `java/src` plus dictionaries, no
`input-test-app`, no `ime/` module split.

**What it teaches**

- **Package names are forever.** Renaming `in.androidtweak.inputmethod.indic` to
  `org.smc.inputmethod.indic` meant a new application ID, a new Play listing and a
  settings reset for every user — the README of the newer fork still apologises for
  it ("you'd have to configure your preferred language again"). Pick
  `com.nijatva.keyboard` once and keep it.
- **The build system is the first thing that rots.** AOSP's `Android.mk` inside an
  app repository stops being buildable the moment it leaves the platform tree. Every
  Nijatva app is a self-contained Gradle project for this reason.
- **What a fork actually contains.** Diffing the two shows the real work of an
  Android keyboard is not the drawing code — it is dictionaries, subtypes, the
  settings tree and the per-language tables. Useful as a map of where the effort goes.
- **The docs are worth more than the diff.** Both forks carry the same explanation of
  Inscript vs phonetic vs transliteration, which is the clearest short description of
  Indian keyboard layouts on the open web.

**Taken here**

The package-name discipline, and the insistence on a build that works from a clean
clone with one command.

---

## 3. `nullbitsco/snap` — a hardware keyboard, and a lesson about layers

This one is not an Android app at all: it is a QMK keyboard definition for the Snap
split keyboard — `config.h`, `matrix.c`, `snap.c`, and a `keymaps/` folder holding
`default`, `via`, `oled`, `typehud`, `bongo_reactive` and `iso`.

**Why it is still worth reading**

- **A keymap is data too.** QMK keeps the matrix (which switch is at which row and
  column) separate from the keymap (what each position *does*) — exactly the split
  this app makes between `KeyboardView` (positions) and `Layouts` (what a position
  types). Once you see it on hardware, the software version is obvious.
- **Layers beat more keys.** A 40-ish key board types everything because `MO(layer)`
  switches the meaning of the whole board while a thumb key is held. That is the same
  trade as a phone keyboard's `?123` page: one key that changes what every other key
  means is cheaper than a bigger keyboard. This app has two symbol pages and three
  layouts on one physical set of keys for that reason.
- **`keymaps/via`** shows what happens when a keyboard exposes its own layout editor:
  the keymap becomes a runtime structure, not a compile-time one. A future
  "rearrange your own keys" screen in this app would follow the same shape.
- **`bongo_reactive` and `typehud`** are reminders that the fun layer — OLED art,
  reactive feedback, a HUD — costs nothing in the core and is what people remember.
  Key preview and the long-press strip are this app's version of that.

**Not taken**

Nothing code-wise: QMK is C on a microcontroller, this is Java on Android. What
carried over is the vocabulary (matrix vs keymap, layers, hold-vs-tap) and the
confidence that "one key, many meanings" is the right way to fit a script onto a
phone.

---

## 4. `nijatva/nijatva-core` — the suite's signature

The shared library every Nijatva app carries: `:signature`, plain framework Java, no
AndroidX, no Kotlin, no resources. Two activities — **Appearance** (theme, accent,
dynamic colour) and **Developer** (who made it, the suite, the figures read from the
device) — declared in the *library* manifest, so an app gets them through manifest
merging without touching its own manifest.

**Taken here**

- `Signature.appearance(this)` and `Signature.developer(this)` are wired into both
  screens; the Appearance and Developer rows in `SettingsActivity` and
  `SetupActivity` open them.
- `SignatureTheme.accent(context)` drives the keyboard's accent, so a colour picked in
  the shared Appearance screen shows up on the keys. `Theme.accentOf` falls back to
  saffron when the kit cannot answer.
- The `AAR` is committed at `app/libs/signature-release.aar` (option B in that repo's
  README), so this repository builds on its own. Regenerate it with
  `./gradlew :signature:assembleRelease` in `nijatva-core` and copy the result over.
- Conventions kept: `com.nijatva.*` package, `minSdk 21` / `targetSdk 34`, no
  AndroidX, no third-party libraries, `Apache-2.0`, and the `developer.*` /
  `nijatva.*` `<meta-data>` block in the manifest.

---

## Which features came from which keyboard

[docs/FEATURES.md](FEATURES.md) is the feature-by-feature version of this file: every
thing the keyboard does, matched to the keyboard it was learned from, plus the features
deliberately left out and why.

## What a keyboard app still needs

The honest gap list, in the order it would matter to a user:

1. **A word dictionary.** There is no "did you mean", no next-word prediction, no
   learned words. `smc/Indic-Keyboard` ships binary dictionaries and a
   `BinaryDictionaryFileDumper`; a small frequency list per language would be the
   first step here, and it must stay offline.
2. **Deleting a whole word.** Backspace deletes one character at a time today.
3. **Emoji.** No emoji page yet.
4. **Gestures.** Swipe-to-type is the biggest single feature missing; the decoder
   design is documented in `GESTURETYPING.md`.
5. **More scripts.** Marathi, Bengali, Tamil, Telugu — each is a vowel/consonant table
   in `Transliterator` plus a layout in `Layouts`, which is the whole point of the
   split.
6. **Subtype switching.** The system-level subtype list is declared, but the app does
   not yet react to the user picking a subtype in system settings.
