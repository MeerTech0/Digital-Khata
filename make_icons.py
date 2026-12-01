#!/usr/bin/env python3
"""Digital Khata icons — green ledger book + gold coin."""
from PIL import Image, ImageDraw
import os

def composed(size=512):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    # green gradient rounded square
    grad = Image.new("RGBA", (size, size))
    d = ImageDraw.Draw(grad)
    top, bot = (14, 95, 43), (34, 164, 78)  # #0E5F2B -> #22A44E
    for y in range(size):
        t = y / (size - 1)
        c = tuple(int(top[i] + (bot[i] - top[i]) * t) for i in range(3))
        d.line([(0, y), (size, y)], fill=c + (255,))
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size - 1, size - 1], radius=int(size * 0.225), fill=255)
    img.paste(grad, (0, 0), mask)
    d = ImageDraw.Draw(img)
    s = size
    # white ledger book (rounded rect + spine + lines)
    bx0, by0, bx1, by1 = s * 0.26, s * 0.20, s * 0.80, s * 0.86
    d.rounded_rectangle([bx0, by0, bx1, by1], radius=s * 0.05, fill=(255, 255, 255, 255))
    d.rounded_rectangle([bx0, by0, bx0 + s * 0.10, by1], radius=s * 0.03, fill=(255, 214, 150, 255))  # spine
    for i in range(4):
        yy = by0 + s * (0.16 + i * 0.16)
        d.rounded_rectangle([bx0 + s * 0.18, yy, bx1 - s * 0.10, yy + s * 0.045], radius=s * 0.02, fill=(45, 110, 60, 255))
    # gold coin bottom-right
    cx, cy, r = s * 0.74, s * 0.74, s * 0.155
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(255, 190, 60, 255))
    d.ellipse([cx - r * 0.72, cy - r * 0.72, cx + r * 0.72, cy + r * 0.72], outline=(160, 105, 10, 255), width=int(s * 0.02))
    # rupee-like strokes on coin (two horizontal + one vertical hook)
    d.rounded_rectangle([cx - r * 0.38, cy - r * 0.34, cx + r * 0.38, cy - r * 0.18], radius=s * 0.012, fill=(160, 105, 10, 255))
    d.rounded_rectangle([cx - r * 0.38, cy - r * 0.04, cx + r * 0.38, cy + r * 0.12], radius=s * 0.012, fill=(160, 105, 10, 255))
    d.polygon([(cx + r * 0.30, cy - r * 0.34), (cx + r * 0.30, cy + r * 0.36), (cx + r * 0.10, cy + r * 0.36),
               (cx + r * 0.10, cy + r * 0.22), (cx + r * 0.14, cy + r * 0.22), (cx + r * 0.14, cy - r * 0.20),
               (cx + r * 0.10, cy - r * 0.20), (cx + r * 0.10, cy - r * 0.34)], fill=(160, 105, 10, 255))
    return img

def foreground(size=512):
    # adaptive foreground: slightly smaller composed content
    full = composed(size)
    fg = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    inner = full.resize((int(size * 0.68), int(size * 0.68)), Image.LANCZOS)
    off = (size - inner.size[0]) // 2
    fg.paste(inner, (off, off), inner)
    return fg

base = "/home/user/digital-khata/app/src/main/res"
dens = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
full = composed(512)
fg = foreground(512)
for name, px in dens.items():
    dd = f"{base}/mipmap-{name}"
    os.makedirs(dd, exist_ok=True)
    full.resize((px, px), Image.LANCZOS).save(f"{dd}/ic_launcher.png")
    full.resize((px, px), Image.LANCZOS).save(f"{dd}/ic_launcher_round.png")
    fg.save(f"{dd}/ic_launcher_foreground.png")
os.makedirs("/home/user/digital-khata/fastlane/metadata/android/en-US/images", exist_ok=True)
full.save("/home/user/digital-khata/fastlane/metadata/android/en-US/images/icon.png")
print("icons generated")
