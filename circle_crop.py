from PIL import Image, ImageDraw

def mask_circle_transparent(input_path, output_path):
    try:
        img = Image.open(input_path).convert("RGBA")
    except Exception as e:
        print(f"Error opening {input_path}: {e}")
        return
        
    w, h = img.size
    
    # Check if the image has already been cropped or made transparent
    # We will just apply a hard circle mask.
    # To handle anti-aliasing smoothly, we draw a larger mask and scale it down.
    mask = Image.new("L", (w * 4, h * 4), 0)
    draw = ImageDraw.Draw(mask)
    # The logo might have a bounding circle slightly smaller than the full width/height
    # Let's use the full width/height for the circle to be safe.
    draw.ellipse((0, 0, w * 4, h * 4), fill=255)
    mask = mask.resize((w, h), Image.Resampling.LANCZOS)
    
    # We must combine the new mask with the existing alpha channel
    # in case the inside of the logo was already made transparent and we want to keep it that way,
    # or just use the new mask for the outside.
    # Actually, we want the outside to be transparent, and the inside to keep its original alpha.
    
    r, g, b, a = img.split()
    # New alpha is the minimum of the existing alpha and our circle mask
    # But wait! My previous script made SOME inside pixels transparent.
    # We want the circle mask to FORCE the outside to be transparent.
    # For the inside, we should just use the new mask (255) so we restore the opacity? 
    # No, we can't restore opacity if the RGB values were lost. But my previous script didn't lose RGB, it just set alpha=0.
    # So we can restore the ORIGINAL image by just ignoring its current alpha!
    # Wait, if we ignore its current alpha, we restore the beige background inside the circle! That's PERFECT!
    
    # Restore original image by treating RGB as is, and ONLY using our new circle mask for alpha.
    img.putalpha(mask)
    img.save(output_path, "PNG")
    print(f"Saved {output_path} with circle mask.")

images = [
    "app/src/main/res/drawable/ic_brand_icon.png",
    "uje-admin/public/kgn-logo.png",
    "uje-admin/src/assets/kgn-logo.png"
]

for p in images:
    mask_circle_transparent(p, p)
