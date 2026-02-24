from PIL import Image
import sys
import math

def remove_background(input_path, output_path, tolerance=20):
    try:
        img = Image.open(input_path).convert("RGBA")
    except Exception as e:
        print(f"Failed to open {input_path}: {e}")
        return

    data = img.getdata()
    # Assume the top-left pixel is the background color
    bg_color = data[0]

    # For a beige background (like #F2EBE1), replacing nearby colors
    new_data = []
    for item in data:
        r, g, b, a = item
        # Calculate color distance
        distance = math.sqrt((r - bg_color[0])**2 + (g - bg_color[1])**2 + (b - bg_color[2])**2)
        if distance <= tolerance:
            # Change all matching pixels to transparent
            new_data.append((r, g, b, 0))
        else:
            new_data.append(item)

    img.putdata(new_data)
    img.save(output_path, "PNG")
    print(f"Saved {output_path}")

images = [
    "uje-admin/public/kgn-logo.png",
    "uje-admin/src/assets/kgn-logo.png",
    "app/src/main/res/drawable/ic_brand_icon.png"
]

for img in images:
    remove_background(img, img, tolerance=30)
