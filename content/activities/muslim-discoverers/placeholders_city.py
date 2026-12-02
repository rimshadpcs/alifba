"""The city street's placeholders, run from placeholders.py (it shares its helpers).

The street is 6 × as wide as it is tall (city.aspect). Rows, as shares of the height: sky to 0.45, the river 0.50 to 0.60,
the street's baseline at 0.80 (the buildings stand on it), the pavement below. Each building is 600 × 700 (0.48 × 0.56 of
the street's height), standing on its bottom edge; the apps draw each building's "life" at fixed shares of that box
(see docs/activities-style-guide.md, section 22), so keep the lens, the clock bird, the door, the roof and the sign spot
where these placeholders have them.
"""

# ---- the street
CW, CH = 6480, 1080
city = Image.new('RGBA', (CW, CH), (0, 0, 0, 255))
cdraw = ImageDraw.Draw(city)
for y in range(0, int(CH * 0.50)):
    t = y / (CH * 0.5)
    cdraw.line([(0, y), (CW, y)], fill=(int(150 + 80 * t), int(200 + 35 * t), int(240 + 10 * t), 255))
for k in range(14):
    x = k * 520 - 100
    cdraw.chord([x, int(CH * 0.36), x + 900, int(CH * 0.66)], 180, 360, fill=(196, 176, 140, 255))
cdraw.rectangle([0, int(CH * 0.50), CW, int(CH * 0.60)], fill=(110, 175, 220, 255))
for x in range(0, CW, 180):
    cdraw.line([(x, int(CH * 0.55)), (x + 60, int(CH * 0.55))], fill=(200, 230, 250, 255), width=4)
cdraw.rectangle([0, int(CH * 0.60), CW, int(CH * 0.80)], fill=(226, 204, 160, 255))
cdraw.rectangle([0, int(CH * 0.80), CW, CH], fill=(205, 190, 165, 255))
cdraw.line([(0, int(CH * 0.80)), (CW, int(CH * 0.80))], fill=INK, width=6)
for x in range(0, CW, 120):
    cdraw.line([(x, int(CH * 0.80)), (x, CH)], fill=(180, 165, 140, 255), width=3)
cdraw.line([(0, int(CH * 0.90)), (CW, int(CH * 0.90))], fill=(180, 165, 140, 255), width=3)
# Palms in the gaps between the plots
for i in range(12):
    x = int((0.005 + i * 0.09) * CW) if i else int(0.005 * CW)
    x = int((0.095 + (i - 1) * 0.09) * CW) if i else x
    base = int(CH * 0.78)
    cdraw.rectangle([x - 10, base - 220, x + 10, base], fill=(150, 100, 60, 255), outline=INK, width=3)
    for k in range(5):
        a = math.pi + k * math.pi / 4
        cdraw.ellipse([x + 90 * math.cos(a) - 45, base - 220 + 50 * math.sin(a) - 16, x + 90 * math.cos(a) + 45, base - 220 + 50 * math.sin(a) + 16], fill=(80, 160, 80, 255), outline=INK, width=3)
city.convert('RGB').save(os.path.join(SCENES, 'city.webp'), 'WEBP', quality=85)


# ---- shared pieces
part('plot', 500, 220, lambda d, w, h: (
    d.chord([10, 90, w - 10, h + 120], 180, 360, fill=(196, 160, 110, 255), outline=INK, width=6),
    [d.rectangle([x, 150, x + 60, 190], fill=(170, 160, 150, 255), outline=INK, width=4) for x in (60, 140, 300, 380)],
    d.rectangle([w - 90, 20, w - 80, 160], fill=WOOD_DARK),
    d.rectangle([w - 140, 20, w - 30, 80], fill=CREAM, outline=INK, width=5)))


def scaffold(d, w, h):
    for x in range(30, w, 120):
        d.rectangle([x, 20, x + 14, h - 10], fill=WOOD, outline=INK, width=3)
    for y in range(80, h, 130):
        d.rectangle([20, y, w - 20, y + 12], fill=WOOD, outline=INK, width=3)
    for k in range(3):
        y = 80 + k * 130
        d.line([(30, y + 130), (w - 30, y)], fill=WOOD_DARK, width=8)


part('scaffold', 520, 600, scaffold)


def townsfolk(robe, head):
    def f(d, w, h):
        d.polygon([(w * 0.2, h - 10), (w * 0.5, h * 0.32), (w * 0.8, h - 10)], fill=robe, outline=INK)
        d.ellipse([w * 0.3, h * 0.08, w * 0.7, h * 0.36], fill=SKIN, outline=INK, width=4)
        d.chord([w * 0.26, 0, w * 0.74, h * 0.26], 180, 360, fill=head, outline=INK, width=4)
    return f


part('townsfolk_1', 120, 260, townsfolk((110, 150, 200, 255), (250, 250, 245, 255)))
part('townsfolk_2', 120, 260, townsfolk((200, 120, 90, 255), (230, 210, 170, 255)))
part('townsfolk_3', 120, 260, townsfolk((120, 170, 110, 255), (90, 110, 170, 255)))
part('boat', 320, 200, lambda d, w, h: (d.chord([10, 60, w - 10, h + 40], 0, 180, fill=WOOD, outline=INK, width=6),
                                        d.line([(w * 0.5, 10), (w * 0.5, 130)], fill=WOOD_DARK, width=8),
                                        d.polygon([(w * 0.5, 10), (w * 0.5, 120), (w * 0.88, 120)], fill=CREAM, outline=INK)))


def camel(d, w, h):
    d.ellipse([60, 80, 220, 170], fill=(200, 160, 100, 255), outline=INK, width=5)
    d.ellipse([100, 50, 170, 110], fill=(200, 160, 100, 255), outline=INK, width=5)
    d.line([(210, 110), (250, 40)], fill=(200, 160, 100, 255), width=26)
    d.ellipse([230, 20, 290, 60], fill=(200, 160, 100, 255), outline=INK, width=5)
    for x in (80, 110, 170, 200):
        d.line([(x, 160), (x, h - 10)], fill=(180, 140, 85, 255), width=14)


part('camel', 300, 260, camel)


# ---- the buildings (600 × 700, standing on the bottom edge)
W_, H_ = 600, 700


def building(name, draw):
    im = canvas(W_, H_)
    draw(ImageDraw.Draw(im), W_, H_)
    save(im, name)


def walls(d, x0, y0, x1, y1, fill):
    d.rectangle([x0, y0, x1, y1], fill=fill, outline=INK, width=6)


def arch_door(d, cx, bottom, w, h, fill=WOOD):
    d.rectangle([cx - w / 2, bottom - h + w / 2, cx + w / 2, bottom], fill=fill, outline=INK, width=5)
    d.chord([cx - w / 2, bottom - h, cx + w / 2, bottom - h + w], 180, 360, fill=fill, outline=INK, width=5)


def windows(d, xs, y, w=50, h=70):
    for x in xs:
        d.rectangle([x - w / 2, y, x + w / 2, y + h], fill=(120, 170, 210, 255), outline=INK, width=4)


def b_light(d, w, h):
    walls(d, 200, 90, 400, h - 4, (236, 222, 196, 255))
    d.ellipse([230, 105, 370, 245], fill=(200, 235, 255, 230), outline=GOLD, width=10)
    arch_door(d, 300, h - 4, 90, 150)


def b_clock(d, w, h):
    d.ellipse([110, h - 200, 490, h - 30], fill=(170, 170, 185, 255), outline=INK, width=6)
    for x in (160, 400):
        d.rectangle([x, h - 80, x + 40, h - 4], fill=(170, 170, 185, 255), outline=INK, width=5)
    walls(d, 230, 60, 370, h - 170, (200, 80, 70, 255))
    d.ellipse([245, 120, 355, 230], fill=CREAM, outline=INK, width=5)
    d.line([(300, 175), (300, 135)], fill=INK, width=5)
    d.line([(300, 175), (330, 175)], fill=INK, width=5)
    d.ellipse([265, 10, 335, 70], fill=(80, 150, 200, 255), outline=INK, width=5)


def b_launch(d, w, h):
    d.chord([0, h - 200, w, h + 200], 180, 360, fill=(120, 175, 95, 255), outline=INK, width=6)
    walls(d, 230, 140, 370, h - 120, (220, 200, 160, 255))
    d.rectangle([180, 120, 420, 150], fill=WOOD, outline=INK, width=5)
    d.line([(420, 135), (560, 220)], fill=WOOD, width=16)


def b_qarawiyyin(d, w, h):
    walls(d, 30, 300, 470, h - 4, (240, 228, 200, 255))
    for x in range(40, 470, 40):
        d.polygon([(x, 300), (x + 20, 270), (x + 40, 300)], fill=(60, 140, 100, 255), outline=INK)
    walls(d, 470, 80, 570, h - 4, (240, 228, 200, 255))
    d.rectangle([480, 60, 560, 90], fill=(60, 140, 100, 255), outline=INK, width=4)
    windows(d, [520], 140, 30, 50)
    arch_door(d, 300, h - 4, 120, 220, (60, 140, 100, 255))
    for x in (110, 420):
        d.chord([x - 40, 400, x + 40, 520], 180, 360, outline=INK, width=4)


def b_caravanserai(d, w, h):
    walls(d, 20, 300, 580, h - 4, (214, 186, 140, 255))
    for x in range(20, 580, 56):
        d.rectangle([x, 270, x + 30, 300], fill=(214, 186, 140, 255), outline=INK, width=4)
    arch_door(d, 300, h - 4, 200, 300, (120, 80, 50, 255))
    windows(d, [100, 500], 360)


def b_wisdom(d, w, h):
    walls(d, 40, 260, 560, h - 4, (236, 222, 196, 255))
    for cx, r in ((150, 70), (300, 110), (450, 70)):
        d.chord([cx - r, 260 - r, cx + r, 260 + r], 180, 360, fill=(70, 120, 190, 255), outline=INK, width=5)
    windows(d, [110, 200, 400, 490], 330)
    windows(d, [110, 200, 400, 490], 470)
    arch_door(d, 300, h - 4, 110, 200)


def b_lab(d, w, h):
    walls(d, 60, 240, 540, h - 4, (200, 210, 220, 255))
    d.rectangle([362, 56, 418, 240], fill=(150, 150, 160, 255), outline=INK, width=5)
    for x, c in ((140, (120, 200, 160, 230)), (240, (200, 120, 200, 230))):
        flask_shape(d, x, 230, 0.8, c)
    windows(d, [150, 450], 330)
    arch_door(d, 300, h - 4, 100, 180)


def b_hospital(d, w, h):
    d.chord([0, h - 160, w, h + 160], 180, 360, fill=(140, 190, 110, 255), outline=INK, width=6)
    walls(d, 60, 220, 540, h - 100, (250, 250, 248, 255))
    d.rectangle([40, 200, 560, 230], fill=(90, 170, 140, 255), outline=INK, width=5)
    d.rectangle([250, 90, 350, 205], fill=(250, 250, 248, 255), outline=INK, width=5)
    d.chord([240, 6, 360, 150], 180, 360, fill=(90, 170, 140, 255), outline=INK, width=5)
    for x in (140, 240, 360, 460):
        d.chord([x - 35, 300, x + 35, 380], 180, 360, fill=(120, 170, 210, 255), outline=INK, width=4)
        d.rectangle([x - 35, 340, x + 35, 400], fill=(120, 170, 210, 255), outline=INK, width=4)
    arch_door(d, 300, h - 100, 100, 170)


def b_medicine(d, w, h):
    walls(d, 60, 250, 540, h - 60, (240, 225, 200, 255))
    d.polygon([(40, 250), (300, 140), (560, 250)], fill=(190, 100, 70, 255), outline=INK)
    windows(d, [150, 450], 320)
    arch_door(d, 300, h - 60, 100, 180)
    d.rectangle([40, h - 60, 560, h - 4], fill=(150, 110, 70, 255), outline=INK, width=5)


def b_observatory(d, w, h):
    walls(d, 140, 180, 460, h - 4, (230, 220, 205, 255))
    d.chord([140, 20, 460, 340], 180, 360, fill=(235, 235, 240, 255), outline=INK, width=6)
    d.rectangle([290, 30, 310, 180], fill=(60, 60, 70, 255))
    windows(d, [220, 380], 340)
    arch_door(d, 300, h - 4, 90, 170)


def b_astrolabe(d, w, h):
    walls(d, 60, 260, 500, h - 4, (236, 214, 180, 255))
    for k in range(6):
        d.polygon([(40 + k * 80, 260), (120 + k * 80, 260), (80 + k * 80, 330)], fill=[(200, 70, 70, 255), (250, 240, 220, 255)][k % 2], outline=INK)
    d.line([(440, 140), (560, 140)], fill=WOOD_DARK, width=8)
    d.line([(492, 140), (492, 182)], fill=(150, 105, 25, 255), width=4)
    arch_door(d, 240, h - 4, 120, 220)
    windows(d, [420], 400)


for n, f in [('building_light_2', b_light), ('building_clock_tower', b_clock), ('building_launch', b_launch), ('building_qarawiyyin_2', b_qarawiyyin),
             ('building_caravanserai', b_caravanserai), ('building_wisdom', b_wisdom), ('building_lab_2', b_lab), ('building_hospital_2', b_hospital),
             ('building_medicine', b_medicine), ('building_observatory_2', b_observatory), ('building_astrolabe_2', b_astrolabe)]:
    building(n, f)
