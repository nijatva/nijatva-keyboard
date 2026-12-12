# nijatva-keyboard — your source, with the suite's standards applied

I had written a plain QWERTY input method. Yours is a real keyboard: transliteration, a word
store, layouts, themes, settings, a setup screen, and its own JVM tests. Mine is discarded; this
package is your source with three changes.

## What I changed, and nothing else

| # | Change | Why |
|---|---|---|
| 1 | `allowBackup="true"` → **`false`** | a keyboard learns words, and with backup on those words leave the phone in the system backup. Every other Nijatva app has it off. |
| 2 | **`app/lint.xml`** added | the suite's lint config: hardcoded colours and unnamed icons fail the build instead of accumulating |
| 3 | **`.github/workflows/qa.yml`** added | your `build.yml` assembles and runs `checkNoGms`; this adds the APK check against the app class |

Your code is untouched. No file renamed, no class moved.

## What is already right
- **Zero permissions.** No INTERNET to reach a network with, no dictionary download, nothing to
  audit. That is the strongest privacy claim any app in the suite can make, and this app makes it
  by having nothing to declare.
- `checkNoGms` in CI, with a vendored Gradle check instead of the guard plugin so no token is
  needed at configure time.
- JVM tests for the transliterator and the layouts — the two pieces that can be wrong without
  looking wrong.

## One thing I did not change, and you should decide

`app/libs/signature-release.aar` (30 KB) is a **committed binary**. The suite's own rule is that
no `.aar` goes in git, and this is the only one left.

Two ways out, and they cost different things:

| Option | Cost |
|---|---|
| **Keep it** (today) | builds with no credentials, but a binary in git that cannot be reviewed in a diff |
| **Use the published artifact** `com.nijatva:signature:1.0.0` | no binary in git, but CI needs `read:packages` credentials, and `settings.gradle` needs the GitHub Packages repository |

I left it alone because switching it is a build-credential decision, not a code cleanup. Say which
way and I will do it.

## Push
```powershell
$ErrorActionPreference = "Continue"
$zip = "$HOME\Downloads\nijatva-keyboard.zip"
if (Test-Path "$HOME\Downloads\kbfix") { Remove-Item "$HOME\Downloads\kbfix" -Recurse -Force }
Expand-Archive $zip "$HOME\Downloads\kbfix" -Force
$base = "$HOME\Downloads\kbfix\kbfix"

if (-not (Test-Path "$HOME\nkbd\.git")) { cd $HOME; git clone https://github.com/nijatva/nijatva-keyboard.git nkbd }
cd $HOME\nkbd; git pull --rebase 2>&1 | Out-Null
Copy-Item "$base\*" "$HOME\nkbd\" -Recurse -Force
git status --short
git add -A; git commit -m "keyboard: backup off, the suite lint config, and the APK check"; git push
Write-Host "keyboard pushed" -ForegroundColor Green
```

## Checked before packaging
```
permissions: none
policy (--class utility): 0 problems
qa.yml: valid YAML
```
