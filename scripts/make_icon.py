"""Generate icon.png (512x512) - the release icon the Karoo manifest points at.

Draws a simple speedometer: yellow arc, white ticks, red needle, HELLO label.
Run by the release workflow; can also be run locally (needs Pillow).
"""
import math

from PIL import Image, ImageDraw, ImageFont

img = Image.new("RGBA", (512, 512), (18, 18, 22, 255))
d = ImageDraw.Draw(img)

# Speedo arc
d.arc([76, 76, 436, 436], start=120, end=420, fill=(255, 205, 0, 255), width=26)
for ang in range(135, 406, 27):
    a = math.radians(ang)
    x1, y1 = 256 + 150 * math.cos(a), 256 + 150 * math.sin(a)
    x2, y2 = 256 + 168 * math.cos(a), 256 + 168 * math.sin(a)
    d.line([x1, y1, x2, y2], fill=(255, 255, 255, 255), width=8)

# Needle pointing up-right (fast!)
a = math.radians(-35)
d.line([256, 256, 256 + 120 * math.cos(a), 256 + 120 * math.sin(a)], fill=(255, 90, 60, 255), width=14)
d.ellipse([238, 238, 274, 274], fill=(255, 255, 255, 255))

try:
    font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 64)
except Exception:
    font = ImageFont.load_default()
d.text((256, 368), "HELLO", font=font, fill=(255, 255, 255, 255), anchor="mm")

img.save("icon.png")
print("wrote icon.png")
