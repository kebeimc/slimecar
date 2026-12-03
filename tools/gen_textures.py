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

# ---- 模组图标（base64 还原，保证与发布版一致）----
import base64
import os

ICON_B64 = "iVBORw0KGgoAAAANSUhEUgAAAIAAAACACAYAAADDPmHLAAAEiElEQVR4nO2bP0seQRCHx5BesA28WFilSmElltbBjyDai6K2FrZREuwT8hEkdUqxsrCyshAhreAnMEU4uJz3Z293dmZ25/eUr6+3c/N7dvfuPIkAAAAAAAAAAADghSWpgdbPN16lxqqF2+Ob7PlkHQCh85FLBvaDIvT8cMrwjutARAhfCs4+s5iE4PVIXQ2SBQgNf21zNXUodzxcPwZ9L0WCJAGmwkfofEzJECtBtABj4SP4fIyJECNB1EUgwtdjrL8x12KzBUD4+nBKwHYbiPBl4er3LAGG7EL4Ogz1fc4qECwAwrdJqgRJWwDCt0FKDqyPgkF5BAnQt5xg9tuiL4+QbQArgHMggHMmBcDyXw4x2wBWAOdAAOdAAOdAAOdAAOdAAOdAAOdAAOdAAOdAAOdAAOdAAOe81y4gNweLI7Wxvz1dqI0dStUrgGb4pVC1ANqUIGC1ApTQfAtUKYCl8C3V0keVAoBwqhPA4oyzWFNDVQJYbrRVqhHAevhW66tGABBHFQJYnV1dLNZZvAAWm1oSxQtQGtaELVoAa80skWIFKDl8S7UXKwDgoUgBLM2gWKycQ3ECWGlcLRQlQG3hWzifogQA/Ki/E/h89RL0vbP9s8yV6HCwOFJ9d1BNgNDgG04vTzNVYoeV7WXxMVW2gLnhe0GjL+ICIPxxpPsjugX0nVyte/scutvb89WL2HageheA8P+h2QcxAbqzH+H/T7cfUlsBngM4BwI4BwI4BwI4BwI4BwI4BwI4BwI4BwI4BwI4BwI4BwI4BwI4R/2dwBB2tvYGf/bz93fBSuKwXL9ZAcaaNvQ97Wa2ial/8flDrnIGMbkFhDaP6/e4ia3j6dcf5kqmMSdAaojaEqSOLy2BKQG4wtOSgGtcSQnEBOi+5Nh9EZI7NGkJuMeTkkB1BWgkyBWWlAS5xrnbvc9y3DaidwEr28tvXnbMHdLO1l7Wq+vcM/Vu954+/fiY7fjit4F9EoSwf3jy5rPLr184ShLBav0qW8Dcf3roa97Y59awXL/aNcDK9nLQ8jnVpJAm5lqmperPeS1g9kkgUfgM2T88mVxOc/yr1ZQAnPXnwtRzACAPBHAOBHAOBHCOaQFCL4ws3E/3UUL9qgKEPOGaak5I83I9SSu9fiLjK0DDUJOszvwulus3/RygjYVmpWC1fvUVIOfyhuNPoy4Ake4ebXkcifpNCEDEf7JS4ecaT6p+MwIQ8Z20dPjc40rWb0oAovST1wqfa3zp+icFuD2+Wep+9nD9mKWYhtgmaIffoFV/Xy59+bUxexvYbsbY38OthN6llPrNCtBGu0mpWK4/6BpAYxsA84hZ/okMXgQCWZIEwCpgg5QcggUYWk4ggS5D/Q9Z/olmrgCQwBap4RMxXgNAAlm4+j1bgDG7IIEMY32eM/uJIlcASKAHZ/hERLN/oc36+cbr2M/XNldTDg9aTE2smPCJEgUgmpagATLMJ3Q1jQ2fiEEAonAJAD8p4RMxCdAAEeRIDb6B9VEwV1FgHM4+Zw0MKwIfuSaX2IyFDPPBigoAAAAAAAAAgJm/z5+KzqPSv70AAAAASUVORK5CYII="
icon_path = "src/main/resources/assets/slimecar/icon.png"
os.makedirs(os.path.dirname(icon_path), exist_ok=True)
with open(icon_path, "wb") as f:
    f.write(base64.b64decode(ICON_B64))
print("saved icon")
