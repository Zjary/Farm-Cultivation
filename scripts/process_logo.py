from PIL import Image
import os

src = r"C:\Users\Zj310\.cursor\projects\d-develop-java-FarmCultivation\assets\c__Users_Zj310_AppData_Roaming_Cursor_User_workspaceStorage_3f1ea449f6b35c248b53d5c1cf3fc526_images_download-047fe5e7-3c3e-4952-8e5c-6a153097e4d6.png"
out = r"d:\develop\java\FarmCultivation\docs\assets\logo-transparent-square.png"

img = Image.open(src).convert("RGBA")
pixels = img.load()
w, h = img.size
threshold = 245

for y in range(h):
    for x in range(w):
        r, g, b, a = pixels[x, y]
        if r >= threshold and g >= threshold and b >= threshold:
            pixels[x, y] = (r, g, b, 0)
        elif r > 200 and g > 200 and b > 200:
            whiteness = min(r, g, b)
            alpha = int(255 * (255 - whiteness) / (255 - 200))
            pixels[x, y] = (r, g, b, min(a, alpha))

bbox = img.getbbox()
if bbox:
    margin = 8
    left = max(0, bbox[0] - margin)
    top = max(0, bbox[1] - margin)
    right = min(w, bbox[2] + margin)
    bottom = min(h, bbox[3] + margin)
    img = img.crop((left, top, right, bottom))

cw, ch = img.size
side = max(cw, ch)
square = Image.new("RGBA", (side, side), (0, 0, 0, 0))
square.paste(img, ((side - cw) // 2, (side - ch) // 2), img)

os.makedirs(os.path.dirname(out), exist_ok=True)
square.save(out, "PNG")
print(f"Saved: {out}")
print(f"Size: {square.size}")
