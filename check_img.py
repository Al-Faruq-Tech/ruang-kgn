from PIL import Image

def check(path):
    img = Image.open(path).convert("RGBA")
    data = img.getdata()
    w, h = img.size
    print(path)
    print(f"(0,0): {data[0]}")
    print(f"(w/2, 0): {data[w//2]}")
    print(f"(0, h/2): {data[(h//2)*w]}")
    print(f"(w/4, h/4): {data[(h//4)*w + w//4]}")
    print(f"(4, 4): {data[4*w + 4]}")
    
check("app/src/main/res/drawable/ic_brand_icon.png")
