# Nijatva Keyboard

A small, offline keyboard for Android that types English, Hinglish and Hindi — and
never asks for the internet.

![minSdk](https://img.shields.io/badge/minSdk-21-blue) ![targetSdk](https://img.shields.io/badge/targetSdk-34-green) ![license](https://img.shields.io/badge/license-Apache--2.0-orange)

Package `com.nijatva.keyboard` · part of the [Nijatva suite](https://nijatva.github.io).

## What it does

Three layouts, one engine:

| Layout | Key labels | What it types |
| --- | --- | --- |
| **English** | QWERTY | Latin text |
| **Hinglish** | QWERTY | Devanagari, converted live — `namaste` becomes नमस्ते |
| **हिन्दी** | Devanagari | Devanagari directly; the vowel keys carry their matras on long press |

The अ / A key on the bottom row cycles the three; hold it for the system keyboard
picker.

### Hinglish, in practice

The roman letters stay in a composing region and the whole word is re-rendered on
every keystroke, so what sits under the cursor is always the Hindi you meant.

- `namaste` → नमस्ते · `bharat` → भरत · `dhanyavaad` → धन्यवाद
- an `a` after a consonant is the inherent vowel: `ram` → रम, `raam` → राम
- two consonants take a virama: `namaste`, never नमसते
- a nasal before a stop becomes anusvara: `hindi` → हिंदी, `chandra` → चंद्र
- capitals reach the letters Latin does not have — `T` ट, `D` ड, `N` ण, `S` ष, `R` ड़ —
  and the Hinglish keys carry them on long press, so the scheme is discoverable
  without a manual
- the strip above the keys offers the other readings (`mera` → मेर | **मेरा**,
  `main` → मैन | **मैं**) plus the roman word itself

The whole engine is one pass over a string in `Transliterator.java`: no dictionary, no
network, no per-language data files.

## Everything else

- Long press for accented Latin, matras, nukta forms and the alternate roman spellings
- Shift (hold it for caps lock), a two-page symbol board, a number pad for number fields
- **Emoji board** — five pages of 40, one key away from every layout
- **Learned-word suggestions** in English: up to 400 words kept in the app's own
  preferences, prefix-matched, most-used first. Switch off with "Learn words"
- **Auto-capitalisation** after a full stop and at the start of an empty field
- **Double-space full stop**, **word delete** (drag left on ⌫), delete repeat on hold
- **Enter says what it does** — Send, Search, Go, Next, Done, straight from the editor
- **Paste / Copy / Select-all** on symbol page 2
- Keys shrink in landscape; keys preview above the finger
- Key height, number row, sound, vibration, key preview, theme — all in settings
- Theme and accent come from the shared Nijatva **Appearance** screen; **Developer**
  shows who made it
- No permissions at all. No internet permission, no ads, no analytics, no accounts
- Pure framework Java — no AndroidX, no Compose, no third-party libraries. The APK is
  about 99 KB

## The site

`docs/` is the GitHub Pages folder, plain files with no build step:

```
docs/index.html      the download page (one file, CSS inline)
docs/keyboard/       the web app: index.html, styles.css, app.js,
                     manifest.webmanifest, sw.js, two icons
```

`docs/keyboard/` is the same transliteration engine as
`Transliterator.java`, ported to JavaScript, running as a keyboard you can click or
type into. Enable Pages for `main` / `/docs` and it serves from the repository root,
with the demo at `/keyboard/`.

There is no `web/` source copy next to it on purpose: with plain files, a second copy
is only a second thing to forget to update.

## The suite

Nijatva is a set of small Android apps on seven foundation repositories. This is what
this app actually takes from each — and where it does not, why not.

| Repository | Here |
| --- | --- |
| [nijatva-core](https://github.com/nijatva/nijatva-core) | **Used.** `:signature` — the Appearance and Developer screens, and the accent the keys follow. The built AAR is committed in `app/libs/`, so this repository builds on its own |
| [nijatva-design](https://github.com/nijatva/nijatva-design) | **Used.** The icon set is in `icon/`, in the same layout, ready to be contributed back; the screens follow `wording.md` (sentence case, no ALL CAPS, buttons are verbs) |
| [nijatva-guard](https://github.com/nijatva/nijatva-guard) | **Used, by copy.** Its plugin publishes to GitHub Packages and needs a token at configure time, so `gradle/no-gms-check.gradle` runs the same check over the runtime classpaths with the same banned groups — `./gradlew checkNoGms`, and therefore `./gradlew build`, fails on Play Services, Firebase, ads or analytics |
| [nijatva-qa](https://github.com/nijatva/nijatva-qa) | **Used.** `python3 njqa.py apk app-debug.apk --class utility` passes: 0 permissions, no banned SDKs, targetSdk 34, signed. The same command runs in CI |
| [nijatva-templates](https://github.com/nijatva/nijatva-templates) | **Partly.** The app predates the generator, so it was not scaffolded by it; three of its guarantees are adopted here — the guard on `check`, njqa on the built APK in CI, and a configuration-time assertion that `targetSdk >= 34`. Signing CI and the pinned-dependency lockfile are still to do |
| [nijatva-suite](https://github.com/nijatva/nijatva-suite) | **No code needed.** The index is generated from releases; this app appears in it once it has a release and a repository |
| [nijatva-interop-tests](https://github.com/nijatva/nijatva-interop-tests) | **Not applicable.** It proves the `nijatva-core/INTEROP.md` intent contracts (dial, send, view media, insert contact). A keyboard is an input method: it serves no intent and is not a handoff target |

### Checks

```sh
./gradlew :app:assembleDebug :app:checkNoGms      # build + the suite's guard

# roman → Devanagari, 30-odd cases
javac -d /tmp/tc app/src/main/java/com/nijatva/keyboard/Transliterator.java \
      tools/TransliteratorCheck.java && java -cp /tmp/tc com.nijatva.keyboard.TransliteratorCheck

# the layout tables: rows, emoji pages, reachability
javac -d /tmp/tc app/src/main/java/com/nijatva/keyboard/Key.java \
      app/src/main/java/com/nijatva/keyboard/KeyboardDef.java \
      app/src/main/java/com/nijatva/keyboard/Layouts.java tools/LayoutCheck.java
java -cp /tmp/tc com.nijatva.keyboard.LayoutCheck

# the suite's no-device APK check
git clone --depth 1 https://github.com/nijatva/nijatva-qa.git /tmp/nijatva-qa
pip install -r /tmp/nijatva-qa/requirements-qa.txt
python3 /tmp/nijatva-qa/njqa.py apk app/build/outputs/apk/debug/app-debug.apk --class utility
```

## Install

Grab the APK from the [Releases](../../releases) page, open it, then:

1. **Enable Nijatva Keyboard** — the app's first button opens the system list
2. **Choose Nijatva Keyboard** — the second opens the keyboard picker

Android does not let an app switch itself on, which is why those two taps are yours.

## Build

Pure framework Java, one dependency (the Nijatva signature AAR, committed in
`app/libs/`).

```sh
./gradlew assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease   # signing configuration intentionally omitted
```

The transliterator has no Android dependencies, so it can be checked on the JVM
without a device:

```sh
# roman → Devanagari, 30-odd cases
javac -d /tmp/tc app/src/main/java/com/nijatva/keyboard/Transliterator.java \
      tools/TransliteratorCheck.java
java -cp /tmp/tc com.nijatva.keyboard.TransliteratorCheck

# the layout tables: row counts, emoji pages, every bottom row reachable
javac -d /tmp/tc app/src/main/java/com/nijatva/keyboard/Key.java \
      app/src/main/java/com/nijatva/keyboard/KeyboardDef.java \
      app/src/main/java/com/nijatva/keyboard/Layouts.java tools/LayoutCheck.java
java -cp /tmp/tc com.nijatva.keyboard.LayoutCheck
```

## Where the code is

```
app/src/main/java/com/nijatva/keyboard/
├── NijatvaIme.java         InputMethodService: state, text insertion, the Hinglish buffer
├── KeyboardView.java       draws a KeyboardDef and turns touches into keys
├── Layouts.java            every layout, as data
├── Key.java                one key: label, output, hint, long-press extras, weight
├── KeyboardDef.java        rows of keys plus the flags the service needs
├── Transliterator.java     roman → Devanagari
├── Theme.java              two palettes and the suite's accent
├── Prefs.java              everything the keyboard remembers
├── SetupActivity.java      enable, choose, try it
├── SettingsActivity.java   settings, plus Appearance and Developer
└── Ui.java                 the view builders the two screens share
```

Adding a language means adding a table of keys in `Layouts.java` — nothing in the
view or the service knows what a layout is called.

## What it borrows

[docs/FEATURES.md](docs/FEATURES.md) lists every feature against the keyboard it came
from — and the ones deliberately left out, with the reason.

The architecture follows [Indic Keyboard](https://github.com/smc/Indic-Keyboard)
(Apache 2.0): layouts as data, transliteration written into a composing region,
long press for the letter you cannot see. No AOSP code, dictionaries or native
libraries were copied — the code here is written fresh and is far smaller. Notes on
what came from where, including the two other repositories that fed into this, are in
[docs/LEARNINGS.md](docs/LEARNINGS.md).

## Privacy

See [PRIVACY.md](PRIVACY.md). Short version: nothing typed here leaves the device,
because the app has no way to send it.

## License

Apache License 2.0 — see [LICENSE](LICENSE).
