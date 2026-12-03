#!/usr/bin/env python3
# 生成 slimecar 模组的 16x16 像素风物品贴图
from PIL import Image, ImageDraw

OUT = "src/main/resources/assets/slimecar/textures/item/"


def new_img():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(img, name):
    img.save(OUT + name + ".png")
    print("saved", name)


# 轮胎
img = new_img()
d = ImageDraw.Draw(img)
d.ellipse([1, 1, 14, 14], fill=(25, 25, 30, 255))
d.ellipse([3, 3, 12, 12], fill=(70, 70, 78, 255))
d.ellipse([5, 5, 10, 10], fill=(160, 160, 170, 255))
d.ellipse([7, 7, 8, 8], fill=(40, 40, 45, 255))
d.point([(3, 3), (4, 3), (3, 4)], fill=(150, 150, 160, 255))
save(img, "tire")

# 引擎
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([2, 4, 13, 13], fill=(120, 122, 128, 255))
d.rectangle([2, 4, 13, 6], fill=(90, 92, 98, 255))
d.rectangle([6, 1, 9, 4], fill=(150, 152, 158, 255))
d.rectangle([6, 7, 9, 10], fill=(200, 60, 40, 255))
d.rectangle([3, 11, 5, 12], fill=(60, 60, 66, 255))
d.rectangle([10, 11, 12, 12], fill=(60, 60, 66, 255))
d.point([(3, 5), (12, 5), (3, 10), (12, 10)], fill=(230, 230, 235, 255))
save(img, "engine")

# 变速箱
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([2, 3, 13, 13], fill=(95, 97, 105, 255))
d.rectangle([2, 3, 13, 5], fill=(70, 72, 80, 255))
d.ellipse([4, 6, 8, 10], fill=(230, 190, 60, 255))
d.ellipse([5, 7, 7, 9], fill=(95, 97, 105, 255))
d.ellipse([9, 7, 12, 11], fill=(230, 190, 60, 255))
d.ellipse([10, 8, 11, 10], fill=(95, 97, 105, 255))
d.rectangle([7, 12, 9, 13], fill=(60, 62, 70, 255))
save(img, "gearbox")

# 特殊的线
img = new_img()
d = ImageDraw.Draw(img)
for y in (3, 7, 11):
    for x in range(1, 15):
        c = (220, 60, 60, 255) if (x + y) % 4 < 2 else (60, 200, 220, 255)
        d.point([(x, y), (x, y + 1)], fill=c)
d.rectangle([1, 2, 2, 13], fill=(200, 200, 210, 255))
d.rectangle([13, 2, 14, 13], fill=(200, 200, 210, 255))
save(img, "special_wire")

# 座位
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([3, 1, 12, 8], fill=(150, 45, 55, 255))
d.rectangle([3, 1, 12, 2], fill=(190, 70, 80, 255))
d.rectangle([2, 9, 13, 12], fill=(120, 35, 45, 255))
d.rectangle([2, 13, 4, 14], fill=(90, 90, 96, 255))
d.rectangle([11, 13, 13, 14], fill=(90, 90, 96, 255))
save(img, "seat")

# 燃油
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([3, 4, 12, 14], fill=(200, 55, 45, 255))
d.rectangle([3, 4, 12, 6], fill=(230, 85, 70, 255))
d.rectangle([6, 1, 10, 4], fill=(70, 70, 78, 255))
d.rectangle([10, 2, 13, 4], fill=(70, 70, 78, 255))
d.rectangle([6, 8, 9, 11], fill=(250, 205, 60, 255))
d.rectangle([7, 7, 8, 12], fill=(250, 205, 60, 255))
save(img, "fuel_can")

# 组合车身
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([1, 6, 14, 11], fill=(120, 190, 90, 230))
d.rectangle([2, 5, 13, 6], fill=(150, 215, 115, 230))
d.rectangle([1, 11, 14, 12], fill=(90, 92, 98, 255))
d.ellipse([2, 12, 5, 15], fill=(35, 35, 40, 255))
d.ellipse([10, 12, 13, 15], fill=(35, 35, 40, 255))
d.rectangle([6, 7, 9, 10], fill=(225, 80, 60, 255))
save(img, "car_body")

# 粘液汽车
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([1, 7, 14, 11], fill=(110, 200, 95, 255))
d.rectangle([4, 4, 11, 7], fill=(140, 220, 125, 255))
d.rectangle([5, 5, 7, 6], fill=(170, 225, 250, 255))
d.rectangle([8, 5, 10, 6], fill=(170, 225, 250, 255))
d.ellipse([2, 11, 5, 14], fill=(35, 35, 40, 255))
d.ellipse([10, 11, 13, 14], fill=(35, 35, 40, 255))
d.point([(1, 10), (14, 10)], fill=(80, 160, 70, 255))
save(img, "car")

# ---- 补充：石油桶（物品贴图）----
OUT = "src/main/resources/assets/slimecar/textures/item/"
img = new_img()
d = ImageDraw.Draw(img)
d.rectangle([3, 4, 12, 14], fill=(198, 200, 205, 255), outline=(120, 122, 128, 255))
d.rectangle([4, 6, 11, 10], fill=(22, 20, 28, 255))
d.rectangle([2, 3, 13, 5], fill=(170, 172, 178, 255), outline=(110, 112, 118, 255))
d.rectangle([6, 1, 9, 3], fill=(150, 152, 158, 255))
save(img, "oil_bucket")

# ---- 方块贴图（block/）----
OUT = "src/main/resources/assets/slimecar/textures/block/"

# 石油块
img = Image.new("RGBA", (16, 16), (18, 16, 22, 255))
d = ImageDraw.Draw(img)
for x, y, w, h, c in [(2, 2, 5, 3, (42, 40, 52, 255)), (9, 4, 5, 2, (34, 52, 38, 255)),
                      (3, 8, 4, 3, (30, 28, 38, 255)), (8, 10, 6, 3, (46, 44, 58, 255)),
                      (1, 12, 3, 2, (34, 52, 38, 255)), (11, 1, 3, 2, (52, 50, 64, 255))]:
    d.rectangle([x, y, x + w - 1, y + h - 1], fill=c)
save(img, "oil_block")

# 粘液块马路：绿色粘液底 + 黄色虚线中线
img = Image.new("RGBA", (16, 16), (110, 190, 90, 255))
for x in range(16):
    for y in range(16):
        if (x + y) % 7 == 0:
            img.putpixel((x, y), (96, 172, 78, 255))
for x in [2, 3, 6, 7, 10, 11, 14, 15]:
    for y in range(0, 16, 4):
        for yy in range(y, min(y + 2, 16)):
            img.putpixel((x, yy), (240, 210, 60, 255))
for x in range(16):
    img.putpixel((x, 0), (140, 210, 120, 255))
    img.putpixel((x, 15), (140, 210, 120, 255))
save(img, "slime_road")

# 粘液块公路：绿色 + 两侧白色实线 + 中央白色虚线（终极汽车式标线）
img = Image.new("RGBA", (16, 16), (110, 190, 90, 255))
for x in range(16):
    for y in range(16):
        if (x * 3 + y * 5) % 11 == 0:
            img.putpixel((x, y), (92, 168, 74, 255))
        if (x * 7 + y * 3) % 17 == 0:
            img.putpixel((x, y), (128, 205, 106, 255))
for y in range(16):
    img.putpixel((0, y), (245, 245, 245, 255))
    img.putpixel((15, y), (245, 245, 245, 255))
for y in range(16):
    if y % 8 < 4:
        img.putpixel((7, y), (245, 245, 245, 255))
        img.putpixel((8, y), (245, 245, 245, 255))
save(img, "slime_highway")

print("all textures done")
