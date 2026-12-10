#!/usr/bin/env python3
"""Derives Android icon resources from the supplied Macha artwork.

The source is the authoritative brand asset: brand/macha-icon-original-1254.png (never edited).
Requires Pillow (pip install pillow). Run from the repository root:

    python3 tools/brand/make_icons.py

Outputs (all resampled with LANCZOS, no filters or recolouring of the artwork):
  app/src/main/res/mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher.png        square artwork, 48-192 px
  app/src/main/res/mipmap-{...}/ic_launcher_round.png                  circular crop, 48-192 px
  app/src/main/res/drawable-nodpi/ic_launcher_foreground.png           432 px adaptive foreground
  docs/evidence/milestone-c/icon/*.png                                 previews rendered from the above

Adaptive layout (108 dp canvas, 66 dp safe circle, 72 dp visible circle): the artwork is 56 dp square,
centred. Its rounded corners stay inside the 72 dp visible circle, so no launcher mask clips them.
The background layer is the artwork's own edge colour, #656D37, sampled by median (see the report).
"""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SRC = os.path.join(ROOT, "brand", "macha-icon-original-1254.png")
RES = os.path.join(ROOT, "app", "src", "main", "res")
PREVIEW = os.path.join(ROOT, "docs", "evidence", "milestone-c", "icon")
BACKGROUND = (0x65, 0x6D, 0x37)  # median edge colour of the artwork

DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
FOREGROUND_PX = 432  # 108 dp at xxxhdpi
ART_DP = 56
CANVAS_DP = 108


def load_source():
    src = Image.open(SRC).convert("RGBA")
    assert src.size == (1254, 1254), src.size
    return src


def circle_crop(img):
    side = img.size[0]
    mask = Image.new("L", (side, side), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, side - 1, side - 1), fill=255)
    out = img.copy()
    out.putalpha(mask)
    return out


def write_legacy(src):
    for name, px in DENSITIES.items():
        d = os.path.join(RES, f"mipmap-{name}")
        os.makedirs(d, exist_ok=True)
        square = src.resize((px, px), Image.LANCZOS)
        square.save(os.path.join(d, "ic_launcher.png"), optimize=True)
        circle_crop(src).resize((px, px), Image.LANCZOS).save(
            os.path.join(d, "ic_launcher_round.png"), optimize=True)


def adaptive_foreground(src):
    d = os.path.join(RES, "drawable-nodpi")
    os.makedirs(d, exist_ok=True)
    canvas = Image.new("RGBA", (FOREGROUND_PX, FOREGROUND_PX), (0, 0, 0, 0))
    art_px = round(FOREGROUND_PX * ART_DP / CANVAS_DP)
    art = src.resize((art_px, art_px), Image.LANCZOS)
    off = (FOREGROUND_PX - art_px) // 2
    canvas.alpha_composite(art, (off, off))
    canvas.save(os.path.join(d, "ic_launcher_foreground.png"), optimize=True)
    return canvas


def previews(src, foreground):
    os.makedirs(PREVIEW, exist_ok=True)
    src.resize((512, 512), Image.LANCZOS).save(os.path.join(PREVIEW, "00-original-square-512.png"))
    bg = Image.new("RGBA", (432, 432), BACKGROUND + (255,))
    composed = bg.copy()
    composed.alpha_composite(foreground)
    composed = composed.resize((432, 432), Image.LANCZOS)
    masks = {
        "circle": lambda s: ellipse_mask(s),
        "squircle": lambda s: superellipse_mask(s, 4.0),
        "rounded-square": lambda s: rounded_mask(s, 0.22),
    }
    for label, make in masks.items():
        m = make(432)
        out = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
        out.paste(composed, (0, 0), m)
        out.save(os.path.join(PREVIEW, f"mask-{label}-432.png"))
    # Launcher-scale strip: the same circle mask at 48, 72 and 108 px, on a neutral page.
    strip = Image.new("RGBA", (420, 140), (24, 24, 28, 255))
    x = 16
    for px in (48, 72, 108):
        icon = Image.new("RGBA", (px, px), (0, 0, 0, 0))
        small = composed.resize((px, px), Image.LANCZOS)
        icon.paste(small, (0, 0), ellipse_mask(px))
        strip.alpha_composite(icon, (x, (140 - px) // 2))
        x += px + 32
    strip.save(os.path.join(PREVIEW, "launcher-scale-48-72-108.png"))


def ellipse_mask(s):
    m = Image.new("L", (s, s), 0)
    ImageDraw.Draw(m).ellipse((0, 0, s - 1, s - 1), fill=255)
    return m


def rounded_mask(s, r):
    m = Image.new("L", (s, s), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, s - 1, s - 1), radius=int(s * r), fill=255)
    return m


def superellipse_mask(s, n):
    m = Image.new("L", (s, s), 0)
    px = m.load()
    half = (s - 1) / 2
    for y in range(s):
        for x in range(s):
            u = abs((x - half) / half) ** n + abs((y - half) / half) ** n
            px[x, y] = 255 if u <= 1.0 else 0
    return m


def launch_artwork(src):
    """Pre-Android 12 window background. A PNG, not @mipmap/ic_launcher: mipmap-anydpi-v26 also
    matches API 26-30, where the mipmap resolves to an adaptive XML that <bitmap> cannot load
    (that broke launch on API 29 and 30 in run 48587155951)."""
    d = os.path.join(RES, "drawable-nodpi")
    os.makedirs(d, exist_ok=True)
    src.resize((384, 384), Image.LANCZOS).save(os.path.join(d, "luna_launch_artwork.png"), optimize=True)


def main():
    src = load_source()
    write_legacy(src)
    launch_artwork(src)
    fg = adaptive_foreground(src)
    previews(src, fg)
    print("icon resources written; background", "#%02X%02X%02X" % BACKGROUND)


if __name__ == "__main__":
    main()
