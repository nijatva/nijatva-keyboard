# Privacy

Nijatva Keyboard collects nothing, sends nothing, and cannot do either.

## What the app can reach

The APK declares **no permissions at all**. In particular it does not declare
`android.permission.INTERNET`, so the process has no route off the device — there is
no code path that could upload what you type, even if one were added by mistake.

There is no analytics SDK, no crash reporter, no advertising ID, no account and no
remote dictionary download. The keyboard works the same in airplane mode.

## What stays on the device

- **Your typing** — used to draw the word under the cursor and the suggestions above
  it, then handed to the app you are typing into. Never stored by this app.
- **Your settings** — layout, key height, sound, vibration, theme. These live in the
  app's private storage (`SharedPreferences`, file `nijatva_keyboard`) and are
  removed when you uninstall. Android's own backup may include them if you have
  backup turned on for this device.
- **The Hinglish buffer** — the roman letters of the word you are currently typing.
  It exists in memory only, is cleared when the word is committed, and never touches
  the disk.

## What it does not do

- No network access of any kind
- No clipboard reading, no contact access, no location, no microphone
- No "learn from your typing" database: there is no dictionary to grow, so nothing
  accumulates

## Permissions other apps see

`BIND_INPUT_METHOD` appears in the manifest, but that is a permission the *system*
holds over this app, not one the app requests: it is how Android makes sure only the
system can bind to a keyboard.

## Contact

Vasudev Dangaya · [nijatva.github.io](https://nijatva.github.io)
