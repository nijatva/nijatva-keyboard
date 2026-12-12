"""Rasterises the launcher icon for Android 5-7, which cannot read an adaptive icon.

The vector set in `app/src/main/res/drawable/` is the real icon; these PNGs are the
same drawing at five densities, drawn here so the two can never drift. Geometry is in
the 108-unit space the vectors use.

    python3 tools/make_icons.py
"""
from PIL import Image, ImageDraw
import os

RES = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                   "app", "src", "main", "res")
NAVY = (0x25, 0x2D, 0x3F)
DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def draw_glyph(size):
    """The keyboard glyph on a transparent canvas of `size` px (108 units wide)."""
    u = size / 108.0
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    width = max(1, int(round(4.5 * u)))
    d.rounded_rectangle([23 * u, 33 * u, 73 * u, 63 * u], radius=6 * u,
                        outline=(255, 255, 255, 255), width=width)
    radius = 2.2 * u
    for row_y in (42, 50):
        for i in range(6):
            x = (30 + i * 8) * u
            d.ellipse([x - radius, row_y * u - radius, x + radius, row_y * u + radius],
                      fill=(255, 255, 255, 255))
    d.rounded_rectangle([33 * u, 56.5 * u, 57 * u, 58.5 * u], radius=1 * u,
                        fill=(255, 255, 255, 255))
    return img


def tile(size, round_icon=False):
    big = size * 2
    img = Image.new("RGBA", (big, big), NAVY + (255,))
    img.alpha_composite(draw_glyph(big))
    mask = Image.new("L", (big * 4, big * 4), 0)
    draw = ImageDraw.Draw(mask)
    if round_icon:
        draw.ellipse([0, 0, big * 4 - 1, big * 4 - 1], fill=255)
    else:
        draw.rounded_rectangle([0, 0, big * 4 - 1, big * 4 - 1],
                               radius=int(big * 4 * 0.225), fill=255)
    img.putalpha(mask.resize((big, big), Image.LANCZOS))
    return img.resize((size, size), Image.LANCZOS)


for name, size in DENSITIES.items():
    folder = os.path.join(RES, "mipmap-" + name)
    os.makedirs(folder, exist_ok=True)
    tile(size).save(os.path.join(folder, "ic_launcher.png"), optimize=True)
    tile(size, True).save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)

print("wrote %d PNG icons" % (len(DENSITIES) * 2))
