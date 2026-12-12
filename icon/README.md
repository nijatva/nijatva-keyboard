# Keyboard icon

The suite's icon set for this app, in the layout `nijatva-design` uses, so it can be
copied there unchanged: `icons/keyboard/icon.svg` plus the four `res/` files.

`nijatva-design` already carries a *green* keyboard set (`#1f5130`). This one is the
navy the maintainer picked (`#252d3f`); to go back to the suite's green, copy the files
from `nijatva-design/icons/keyboard/res/` over `app/src/main/res/` — nothing else changes.

The PNG mipmaps in `app/src/main/res/mipmap-*` are the same drawing rasterised for
Android 5–7, which cannot read an adaptive icon. Regenerate them with
`tools/make_icons.py` if the geometry ever changes.
