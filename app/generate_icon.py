from PIL import Image, ImageDraw, ImageFont
import arabic_reshaper
from bidi.algorithm import get_display

# Create a transparent background image
# 108dp * xhdpi (2) = 216px approximately, let's just make it 512x512
img = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

# We need a font that supports arabic. Windows usually has Arial or Tahoma or Segoe UI.
font_path = "C:\\Windows\\Fonts\\arial.ttf"
try:
    font = ImageFont.truetype(font_path, 150)
except:
    font = ImageFont.load_default()

text = "نماز"
reshaped_text = arabic_reshaper.reshape(text)
bidi_text = get_display(reshaped_text)

# Get bounding box to center it
bbox = d.textbbox((0, 0), bidi_text, font=font)
text_width = bbox[2] - bbox[0]
text_height = bbox[3] - bbox[1]

x = (512 - text_width) / 2
y = (512 - text_height) / 2 - bbox[1]

# Draw the text in White
d.text((x, y), bidi_text, font=font, fill=(255, 255, 255, 255))

img.save("ic_launcher_foreground.png")
