# -*- coding: utf-8 -*-
"""生成 16 张演示商品封面图（纯色渐变 + 文字排版，不依赖任何外部图片素材）。"""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "backend" / "uploads" / "seed"
OUT.mkdir(parents=True, exist_ok=True)

FONT_CN = r"C:\Windows\Fonts\msyhbd.ttc"
FONT_EN = r"C:\Windows\Fonts\segoeuib.ttf"
FONT_CN_R = r"C:\Windows\Fonts\msyh.ttc"

W, H = 800, 600

ITEMS = [
    ("seed-01-ipad.png", "iPad Air 5", "平板电脑 · 64G", "数码", (30, 58, 138), (59, 130, 246)),
    ("seed-02-mouse.png", "M720", "多设备无线鼠标", "数码", (15, 76, 92), (45, 212, 191)),
    ("seed-03-math.png", "高等数学", "同济第七版 上下册", "图书", (124, 45, 18), (249, 168, 67)),
    ("seed-04-cet.png", "CET-4", "大学英语四级真题", "图书", (113, 63, 18), (245, 158, 11)),
    ("seed-05-lamp.png", "护眼台灯", "米家台灯 Pro", "生活", (133, 77, 14), (253, 224, 71)),
    ("seed-06-badminton.png", "羽毛球拍", "尤尼克斯 4U", "运动", (6, 95, 70), (52, 211, 153)),
    ("seed-07-jacket.png", "冲锋衣", "The North Face · L", "服饰", (30, 41, 59), (100, 116, 139)),
    ("seed-08-fridge.png", "小冰箱", "45L · 宿舍适用", "生活", (12, 74, 110), (56, 189, 248)),
    ("seed-09-projector.png", "Z6X 投影仪", "极米 · 家用", "数码", (49, 46, 129), (129, 140, 248)),
    ("seed-10-yoga.png", "瑜伽垫", "10mm 加厚防滑", "运动", (131, 24, 67), (244, 114, 182)),
    ("seed-11-keyboard.png", "机械键盘", "樱桃红轴 · 87键", "数码", (88, 28, 135), (192, 132, 252)),
    ("seed-12-cooker.png", "电煮锅", "九阳 · 1.5L", "生活", (159, 18, 57), (251, 113, 133)),
    ("seed-13-denim.png", "牛仔外套", "优衣库 · M码", "服饰", (30, 58, 138), (96, 165, 250)),
    ("seed-14-earphone.png", "蓝牙耳机", "全新未拆封", "数码", (8, 51, 68), (34, 211, 238)),
    ("seed-15-network.png", "计算机网络", "自顶向下方法 第8版", "图书", (22, 78, 99), (45, 212, 191)),
    ("seed-16-ropes.png", "计数跳绳", "迪卡侬 · 3米可调", "运动", (20, 83, 45), (74, 222, 128)),
    # 第 17 张：截图演示“发布商品 + 上传图片”时使用的素材，不参与数据库种子
    ("demo-powerbank.png", "充电宝", "小米 · 10000mAh 22.5W", "数码", (30, 58, 138), (99, 102, 241)),
]


def gradient(c1, c2):
    img = Image.new("RGB", (W, H))
    px = img.load()
    for y in range(H):
        for x in range(W):
            t = (x / W * 0.55 + y / H * 0.45)
            px[x, y] = (
                int(c1[0] + (c2[0] - c1[0]) * t),
                int(c1[1] + (c2[1] - c1[1]) * t),
                int(c1[2] + (c2[2] - c1[2]) * t),
            )
    return img


def make(fname, big, sub, tag, c1, c2):
    img = gradient(c1, c2)
    overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)
    # 装饰圆
    d.ellipse([480, -140, 940, 320], fill=(255, 255, 255, 26))
    d.ellipse([-120, 380, 300, 800], fill=(255, 255, 255, 20))
    d.ellipse([600, 420, 760, 580], fill=(255, 255, 255, 18))
    img = Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")
    d = ImageDraw.Draw(img)

    f_brand = ImageFont.truetype(FONT_EN, 22)
    f_big = ImageFont.truetype(FONT_CN, 92 if len(big) <= 5 else 76)
    f_sub = ImageFont.truetype(FONT_CN_R, 34)
    f_tag = ImageFont.truetype(FONT_CN, 24)

    d.text((56, 46), "CAMPUS MARKET", font=f_brand, fill=(255, 255, 255, 190))

    # 大字居中偏左
    bbox = d.textbbox((0, 0), big, font=f_big)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    x = 56
    y = 230
    d.text((x, y), big, font=f_big, fill=(255, 255, 255))
    d.text((x + 4, y + th + 34), sub, font=f_sub, fill=(255, 255, 255, 225))

    # 标签胶囊（半透明底 + 白色文字，画在 RGBA 图层上再合成）
    ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    dd = ImageDraw.Draw(ov)
    tb = dd.textbbox((0, 0), tag, font=f_tag)
    w = tb[2] - tb[0] + 48
    dd.rounded_rectangle([56, 494, 56 + w, 550], radius=28, fill=(255, 255, 255, 52))
    dd.text((56 + 24, 494 + (56 - (tb[3] - tb[1])) // 2 - tb[1]), tag, font=f_tag, fill=(255, 255, 255, 245))
    dd.text((W - 130, H - 62), "二手好物", font=ImageFont.truetype(FONT_CN_R, 22), fill=(255, 255, 255, 200))
    img = Image.alpha_composite(img.convert("RGBA"), ov).convert("RGB")
    img.save(OUT / fname, "PNG")


for item in ITEMS:
    make(*item)
print("generated", len(ITEMS), "covers to", OUT)
