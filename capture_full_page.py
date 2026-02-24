import os
import subprocess
import time
import sys
from PIL import Image, ImageChops, ImageStat

def take_screenshot(filename):
    subprocess.run(["adb", "shell", "screencap", "-p", "/sdcard/screen.png"])
    subprocess.run(["adb", "pull", "/sdcard/screen.png", filename])
    subprocess.run(["adb", "shell", "rm", "/sdcard/screen.png"])

def swipe_up():
    print("Swiping up...")
    subprocess.run(["adb", "shell", "input", "swipe", "540", "1800", "540", "600", "500"])
    time.sleep(1.5)

def get_image_diff(img1, img2):
    diff = ImageChops.difference(img1, img2)
    stat = ImageStat.Stat(diff)
    return sum(stat.sum)

def is_same_screen(img1, img2):
    # Compare center region to avoid clock changing
    r1 = img1.crop((0, 100, img1.width, 2000))
    r2 = img2.crop((0, 100, img2.width, 2000))
    diff = get_image_diff(r1, r2)
    # Average difference per pixel channel
    avg_diff = diff / (r1.width * r1.height * 3)
    return avg_diff < 5.0

def stitch_images(img1, img2):
    width1, height1 = img1.size
    width2, height2 = img2.size
    
    top_bar_h = 300
    bottom_nav_h = 300
    
    content_bottom1 = height1 - bottom_nav_h
    content_bottom2 = height2 - bottom_nav_h
    
    slice_h = 200
    slice_y1 = content_bottom1 - slice_h
    
    templ = img1.crop((0, slice_y1, width1, content_bottom1))
    
    best_y2 = -1
    best_diff = float('inf')
    
    for y2 in range(top_bar_h, content_bottom2 - slice_h, 10):
        region = img2.crop((0, y2, width2, y2 + slice_h))
        err = get_image_diff(templ, region)
        if err < best_diff:
            best_diff = err
            best_y2 = y2
            
    if best_y2 != -1:
        y_start = max(top_bar_h, best_y2 - 10)
        y_end = min(content_bottom2 - slice_h, best_y2 + 10)
        for y2 in range(y_start, y_end):
            region = img2.crop((0, y2, width2, y2 + slice_h))
            err = get_image_diff(templ, region)
            if err < best_diff:
                best_diff = err
                best_y2 = y2
                
    avg_diff = best_diff / (width2 * slice_h * 3)
    if avg_diff < 15.0:
        new_content_start = best_y2 + slice_h
        new_content_h = content_bottom2 - new_content_start
        if new_content_h <= 0:
            return None
            
        new_content = img2.crop((0, new_content_start, width2, content_bottom2))
        
        new_height = content_bottom1 + new_content_h + bottom_nav_h
        res = Image.new('RGB', (width1, new_height))
        res.paste(img1.crop((0, 0, width1, content_bottom1)), (0, 0))
        res.paste(new_content, (0, content_bottom1))
        res.paste(img2.crop((0, content_bottom2, width2, height2)), (0, content_bottom1 + new_content_h))
        return res
    else:
        return None

def main():
    if len(sys.argv) < 2:
        print("Usage: python capture_full_page.py <output_name>")
        return
        
    out_name = sys.argv[1]
    out_dir = "Full_Screenshots"
    os.makedirs(out_dir, exist_ok=True)
    
    final_path = os.path.join(out_dir, out_name + ".png")
    
    print("Taking initial screenshot...")
    take_screenshot("temp1.png")
    current_img = Image.open("temp1.png").convert('RGB')
    last_unstitched = current_img.copy()
    
    parts = 1
    while True:
        swipe_up()
        take_screenshot("temp2.png")
        new_img = Image.open("temp2.png").convert('RGB')
        
        if is_same_screen(last_unstitched, new_img):
            print("Reached bottom (no scroll detected).")
            break
            
        stitched = stitch_images(current_img, new_img)
        if stitched is None:
            print("Could not find overlap. Possible sticky layout or reached bottom.")
            break
            
        current_img = stitched
        last_unstitched = new_img
        parts += 1
        print(f"Stitched part {parts}...")
        
        if parts > 15:
            print("Too many parts, stopping to prevent infinite loop.")
            break
            
    current_img.save(final_path)
    print(f"Saved {final_path}")
    
    # Cleanup
    if os.path.exists("temp1.png"): os.remove("temp1.png")
    if os.path.exists("temp2.png"): os.remove("temp2.png")

if __name__ == "__main__":
    main()
