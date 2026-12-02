"""Placeholder pictures for My amazing body, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes scenes/room.webp, art/*.webp and, if none is there yet, the stamp
placeholder content/stamps/body_wonders.png. Drawn three times larger and scaled down for smooth edges.

The explorer is two layers the apps stack in a 400 x 800 box (feet at the bottom edge): char_<kind>_skin (the skin, in
light grey-white, which the apps tint with the chosen skin tone) under char_<kind> (clothes, kufi or hijab, and the
face's eyes, smile and cheeks, see-through where the skin shows). Faces are allowed for the explorer only: simple and cute,
dot eyes, a small smile, rosy cheeks. The apps put markers and the blink at fixed shares of that box, so keep: the eyes at
(0.44, 0.165) and (0.56, 0.165), the ears at (0.30, 0.18), the left hand at (0.14, 0.56), the chest at y 0.36, the tummy at
0.50, the legs below 0.6. The skeleton (char box size) is a friendly cartoon, never realistic; organs (heart, lungs) are
cartoon shapes shown only inside the x-ray bubble. Clothes always stay on.
"""
import math
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
SCENES = os.path.join(HERE, 'scenes')
os.makedirs(ART, exist_ok=True)
os.makedirs(SCENES, exist_ok=True)
SS = 3
INK = (60, 40, 60, 255)
SKIN = (242, 242, 242, 255)
CLEAR = (0, 0, 0, 0)
GOLD = (242, 184, 75, 255)


def make(name, w, h, draw, folder=ART, rgb=False):
    big = Image.new('RGBA', (w * SS, h * SS), CLEAR)
    draw(ImageDraw.Draw(big), SS, w, h, big)
    im = big.resize((w, h), Image.LANCZOS)
    (im.convert('RGB') if rgb else im).save(os.path.join(folder, name + '.webp'), 'WEBP', quality=90)


def E(d, s, x0, y0, x1, y1, **kw):
    d.ellipse([x0 * s, y0 * s, x1 * s, y1 * s], **kw)


def R(d, s, x0, y0, x1, y1, r=0, **kw):
    d.rounded_rectangle([x0 * s, y0 * s, x1 * s, y1 * s], radius=r * s, **kw)


def P(d, s, pts, **kw):
    d.polygon([(x * s, y * s) for x, y in pts], **kw)


def L(d, s, pts, w, fill):
    d.line([(x * s, y * s) for x, y in pts], fill=fill, width=int(w * s), joint='curve')


def sparkle(d, s, x, y, r, fill):
    k = r * 0.3
    P(d, s, [(x, y - r), (x + k, y - k), (x + r, y), (x + k, y + k), (x, y + r), (x - k, y + k), (x - r, y), (x - k, y - k)], fill=fill)


# ---- the explorer, in a 400 x 800 box
HEAD = (200, 136, 78)


def skin_layer(kind):
    def f(d, s, w, h, big):
        cx, cy, r = HEAD
        E(d, s, cx - r, cy - r, cx + r, cy + r, fill=SKIN)
        R(d, s, 182, 200, 218, 236, fill=SKIN)                      # neck
        E(d, s, 36, 428, 76, 468, fill=SKIN)                         # left hand (0.14, 0.56)
        E(d, s, 324, 428, 364, 468, fill=SKIN)                       # right hand
        if kind == 'boy':
            E(d, s, cx - r - 14, cy - 16, cx - r + 14, cy + 22, fill=SKIN)   # ears
            E(d, s, cx + r - 14, cy - 16, cx + r + 14, cy + 22, fill=SKIN)
    return f


def face(d, s):
    for ex in (176, 224):
        E(d, s, ex - 9, 122, ex + 9, 142, fill=(43, 43, 51, 255))
        E(d, s, ex - 3, 125, ex + 2, 131, fill=(255, 255, 255, 255))
    for chx in (154, 246):
        E(d, s, chx - 15, 150, chx + 15, 166, fill=(240, 140, 150, 140))
    d.arc([182 * s, 150 * s, 218 * s, 178 * s], 20, 160, fill=(150, 60, 80, 255), width=5 * s)


def boy(d, s, w, h, big):
    # Trousers, then the long light-blue shirt with sleeves to the wrists, and a white kufi
    R(d, s, 148, 600, 194, 786, 14, fill=(92, 127, 176, 255), outline=INK, width=4 * s)
    R(d, s, 206, 600, 252, 786, 14, fill=(92, 127, 176, 255), outline=INK, width=4 * s)
    E(d, s, 136, 770, 198, 796, fill=(110, 80, 60, 255))
    E(d, s, 202, 770, 264, 796, fill=(110, 80, 60, 255))
    P(d, s, [(130, 226), (270, 226), (300, 640), (100, 640)], fill=(156, 198, 234, 255), outline=INK)
    L(d, s, [(134, 240), (70, 430)], 50, (156, 198, 234, 255))
    L(d, s, [(266, 240), (330, 430)], 50, (156, 198, 234, 255))
    R(d, s, 186, 226, 214, 300, 4, fill=(130, 176, 220, 255))
    face(d, s)
    cx, cy, r = HEAD
    d.chord([(cx - r + 4) * s, (cy - r - 6) * s, (cx + r - 4) * s, (cy - r + 92) * s], 180, 360, fill=(255, 255, 255, 255), outline=INK, width=4 * s)


def girl(d, s, w, h, big):
    # A long dress to the ankles, sleeves to the wrists, and a soft pink hijab round the face (the face left clear)
    E(d, s, 150, 770, 196, 796, fill=(110, 80, 60, 255))
    E(d, s, 204, 770, 250, 796, fill=(110, 80, 60, 255))
    P(d, s, [(132, 230), (268, 230), (318, 780), (82, 780)], fill=(186, 150, 214, 255), outline=INK)
    L(d, s, [(136, 244), (70, 430)], 50, (186, 150, 214, 255))
    L(d, s, [(264, 244), (330, 430)], 50, (186, 150, 214, 255))
    cx, cy, r = HEAD
    pink = (246, 182, 200, 255)
    E(d, s, cx - r - 20, cy - r - 22, cx + r + 20, cy + r + 30, fill=pink, outline=INK, width=4 * s)
    P(d, s, [(cx - r - 14, cy + 30), (cx + r + 14, cy + 30), (cx + 110, 300), (cx - 110, 300)], fill=pink)
    # The face's opening in the hijab: see-through, so the tinted skin shows
    E(d, s, cx - r + 12, cy - r + 16, cx + r - 12, cy + r - 6, fill=CLEAR)
    face(d, s)


make('char_boy_skin', 400, 800, skin_layer('boy'))
make('char_boy', 400, 800, boy)
make('char_girl_skin', 400, 800, skin_layer('girl'))
make('char_girl', 400, 800, girl)


# ---- the skeleton, a friendly cartoon in the explorer's box, standing still with both arms down (no waving).
# skeleton_2: the first one waved; a changed picture gets a new name, as the apps keep pictures by their address
def skeleton(d, s, w, h, big):
    bone = (250, 246, 232, 255)
    cx, cy, r = HEAD
    E(d, s, cx - r + 6, cy - r + 6, cx + r - 6, cy + r - 6, fill=bone, outline=INK, width=4 * s)
    for ex in (176, 224):
        E(d, s, ex - 14, 118, ex + 14, 146, fill=(70, 80, 120, 255))
    d.arc([182 * s, 150 * s, 218 * s, 178 * s], 20, 160, fill=INK, width=5 * s)
    for y in range(224, 600, 30):
        R(d, s, 192, y, 208, y + 22, 6, fill=bone, outline=INK, width=3 * s)
    for k in range(4):
        y = 270 + k * 44
        d.arc([118 * s, (y - 20) * s, 282 * s, (y + 40) * s], 200, 340, fill=bone, width=12 * s)
    E(d, s, 140, 560, 260, 620, fill=bone, outline=INK, width=4 * s)
    L(d, s, [(150, 250), (80, 430)], 14, bone)                     # left arm down
    E(d, s, 60, 430, 96, 466, fill=bone, outline=INK, width=3 * s)
    L(d, s, [(250, 250), (320, 430)], 14, bone)                    # right arm down, mirroring the left
    E(d, s, 304, 430, 340, 466, fill=bone, outline=INK, width=3 * s)
    L(d, s, [(170, 610), (166, 780)], 16, bone)
    L(d, s, [(230, 610), (234, 780)], 16, bone)


make('skeleton_2', 400, 800, skeleton)


# ---- markers, stars, the bubble and the glass
def marker(d, s, w, h, big):
    for k in range(20, 0, -1):
        a = int(150 * (1 - k / 20))
        rr = w / 2 * k / 20
        E(d, s, w / 2 - rr, h / 2 - rr, w / 2 + rr, h / 2 + rr, fill=(255, 220, 140, a))
    E(d, s, w / 2 - 22, h / 2 - 22, w / 2 + 22, h / 2 + 22, fill=(255, 248, 225, 255), outline=GOLD, width=5 * s)


make('marker', 160, 160, marker)
make('star_gold', 160, 160, lambda d, s, w, h, big: P(d, s, [(80 + (70 if k % 2 == 0 else 28) * math.cos(math.radians(-90 + k * 36)), 80 + (70 if k % 2 == 0 else 28) * math.sin(math.radians(-90 + k * 36))) for k in range(10)], fill=GOLD, outline=INK))
make('xray_bubble', 500, 500, lambda d, s, w, h, big: (E(d, s, 12, 12, w - 12, h - 12, outline=(160, 214, 250, 255), width=16 * s),
                                                       E(d, s, 12, 12, w - 12, h - 12, outline=INK, width=4 * s),
                                                       d.arc([60 * s, 60 * s, (w - 60) * s, (h - 60) * s], 200, 250, fill=(255, 255, 255, 170), width=10 * s)))
make('xray_glass', 400, 400, lambda d, s, w, h, big: (E(d, s, 14, 14, w - 14, h - 14, outline=(140, 150, 170, 255), width=26 * s),
                                                      E(d, s, 14, 14, w - 14, h - 14, outline=INK, width=4 * s),
                                                      L(d, s, [(w - 70, h - 70), (w - 10, h - 10)], 30, (140, 150, 170, 255)),
                                                      d.arc([70 * s, 70 * s, (w - 70) * s, (h - 70) * s], 200, 250, fill=(255, 255, 255, 170), width=10 * s)))


# ---- cartoon organs
def heart(d, s, w, h, big):
    red = (242, 92, 110, 255)
    E(d, s, 30, 40, 160, 170, fill=red, outline=INK, width=5 * s)
    E(d, s, 140, 40, 270, 170, fill=red, outline=INK, width=5 * s)
    P(d, s, [(36, 120), (264, 120), (150, 270)], fill=red)
    L(d, s, [(36, 122), (150, 270), (264, 122)], 5, INK)
    E(d, s, 70, 70, 110, 100, fill=(255, 200, 210, 200))


make('heart', 300, 300, heart)


def lungs(d, s, w, h, big):
    pink = (247, 160, 175, 255)
    for x0 in (30, 210):
        E(d, s, x0, 80, x0 + 160, 330, fill=pink, outline=INK, width=5 * s)
    L(d, s, [(200, 20), (200, 120)], 22, (230, 230, 240, 255))
    L(d, s, [(200, 110), (120, 170)], 16, (230, 230, 240, 255))
    L(d, s, [(200, 110), (280, 170)], 16, (230, 230, 240, 255))


make('lungs', 400, 360, lungs)
make('fingerprint_pad', 400, 400, lambda d, s, w, h, big: (R(d, s, 30, 30, w - 30, h - 30, 60, fill=(255, 236, 240, 255), outline=(240, 150, 170, 255), width=10 * s),
                                                           R(d, s, 60, 60, w - 60, h - 60, 40, outline=(255, 255, 255, 255), width=4 * s)))


# ---- the colourful scene, its things at the apps' shares
def colour_scene(d, s, w, h, big):
    R(d, s, 0, 0, w, h * 0.7, 0, fill=(200, 232, 250, 255))
    R(d, s, 0, h * 0.7, w, h, 0, fill=(190, 228, 170, 255))

    def at(x, y):
        return x * w, y * h
    r = 0.07 * h
    x, y = at(0.16, 0.62)                                            # red balloon
    E(d, s, x - r * 0.8, y - r, x + r * 0.8, y + r, fill=(230, 60, 60, 255), outline=INK, width=4 * s)
    L(d, s, [(x, y + r), (x + 6, y + r * 2.2)], 3, INK)
    x, y = at(0.32, 0.36)                                            # orange
    E(d, s, x - r, y - r, x + r, y + r, fill=(248, 150, 40, 255), outline=INK, width=4 * s)
    x, y = at(0.52, 0.14)                                            # yellow sun
    E(d, s, x - r, y - r, x + r, y + r, fill=(250, 220, 60, 255), outline=INK, width=4 * s)
    x, y = at(0.72, 0.56)                                            # green tree
    R(d, s, x - 10, y, x + 10, y + r * 1.6, 4, fill=(140, 100, 60, 255))
    E(d, s, x - r * 1.1, y - r * 1.2, x + r * 1.1, y + r * 0.6, fill=(80, 170, 80, 255), outline=INK, width=4 * s)
    x, y = at(0.86, 0.30)                                            # blue bird
    E(d, s, x - r, y - r * 0.6, x + r * 0.6, y + r * 0.6, fill=(70, 130, 220, 255), outline=INK, width=4 * s)
    P(d, s, [(x + r * 0.5, y - 6), (x + r, y), (x + r * 0.5, y + 6)], fill=(250, 190, 60, 255))
    x, y = at(0.42, 0.78)                                            # purple flower
    for k in range(5):
        a = k * 2 * math.pi / 5
        E(d, s, x + r * 0.5 * math.cos(a) - r * 0.4, y + r * 0.5 * math.sin(a) - r * 0.4, x + r * 0.5 * math.cos(a) + r * 0.4, y + r * 0.5 * math.sin(a) + r * 0.4, fill=(150, 90, 200, 255))
    E(d, s, x - 10, y - 10, x + 10, y + 10, fill=(250, 220, 60, 255))
    x, y = at(0.62, 0.80)                                            # pink ball
    E(d, s, x - r * 0.8, y - r * 0.8, x + r * 0.8, y + r * 0.8, fill=(245, 140, 190, 255), outline=INK, width=4 * s)
    x, y = at(0.24, 0.86)                                            # brown box
    R(d, s, x - r, y - r * 0.6, x + r, y + r * 0.6, 8, fill=(150, 100, 60, 255), outline=INK, width=4 * s)


make('colour_scene', 1920, 1080, colour_scene, rgb=True)


# ---- sounds, memory things, cups
make('sound_bird', 300, 300, lambda d, s, w, h, big: (E(d, s, 60, 100, 220, 220, fill=(90, 170, 220, 255), outline=INK, width=5 * s),
                                                     E(d, s, 170, 70, 250, 150, fill=(90, 170, 220, 255), outline=INK, width=5 * s),
                                                     P(d, s, [(246, 104), (286, 112), (246, 122)], fill=GOLD), E(d, s, 212, 96, 226, 110, fill=INK)))
make('sound_bell', 300, 300, lambda d, s, w, h, big: (d.chord([60 * s, 50 * s, 240 * s, 380 * s], 180, 360, fill=GOLD, outline=INK, width=5 * s),
                                                     R(d, s, 50, 210, 250, 232, 8, fill=GOLD, outline=INK, width=5 * s), E(d, s, 134, 230, 166, 262, fill=(200, 140, 40, 255))))
make('sound_drum', 300, 300, lambda d, s, w, h, big: (R(d, s, 50, 120, 250, 250, 20, fill=(220, 80, 70, 255), outline=INK, width=5 * s),
                                                     E(d, s, 50, 90, 250, 150, fill=(250, 240, 220, 255), outline=INK, width=5 * s),
                                                     L(d, s, [(90, 40), (140, 110)], 10, (150, 100, 60, 255)), L(d, s, [(220, 40), (170, 110)], 10, (150, 100, 60, 255))))
make('memory_apple', 300, 300, lambda d, s, w, h, big: (E(d, s, 60, 80, 240, 260, fill=(225, 60, 60, 255), outline=INK, width=5 * s),
                                                       L(d, s, [(150, 90), (160, 40)], 10, (120, 80, 40, 255)), E(d, s, 160, 40, 220, 80, fill=(90, 170, 80, 255))))
make('memory_key', 300, 300, lambda d, s, w, h, big: (E(d, s, 40, 100, 140, 200, outline=GOLD, width=20 * s),
                                                     L(d, s, [(140, 150), (270, 150)], 20, GOLD), L(d, s, [(230, 150), (230, 190)], 16, GOLD), L(d, s, [(260, 150), (260, 185)], 16, GOLD)))
make('memory_ball', 300, 300, lambda d, s, w, h, big: (E(d, s, 50, 50, 250, 250, fill=(70, 130, 220, 255), outline=INK, width=5 * s),
                                                      d.arc([50 * s, 110 * s, 250 * s, 190 * s], 0, 180, fill=(255, 255, 255, 255), width=10 * s)))
make('cup', 300, 320, lambda d, s, w, h, big: (P(d, s, [(60, 40), (240, 40), (280, 300), (20, 300)], fill=(240, 170, 90, 255), outline=INK),
                                              R(d, s, 10, 290, 290, 316, 8, fill=(220, 140, 70, 255), outline=INK, width=4 * s)))


# ---- the plate in three, and the foods
def plate(d, s, w, h, big):
    E(d, s, 10, 10, w - 10, h - 10, fill=(255, 255, 255, 255), outline=INK, width=6 * s)
    E(d, s, 50, 50, w - 50, h - 50, fill=(250, 246, 238, 255))
    for x in (w / 3, 2 * w / 3):
        top = h / 2 - math.sqrt(max((w / 2 - 50) ** 2 - (x - w / 2) ** 2, 0))
        L(d, s, [(x, top), (x, h - top)], 6, (210, 200, 190, 255))


make('plate', 600, 600, plate)
make('food_dates', 240, 240, lambda d, s, w, h, big: [E(d, s, x, y, x + 70, y + 110, fill=(120, 60, 40, 255), outline=INK, width=4 * s) for x, y in ((40, 70), (100, 50), (150, 80))])
make('food_bread', 240, 240, lambda d, s, w, h, big: (E(d, s, 30, 70, 210, 190, fill=(220, 170, 100, 255), outline=INK, width=5 * s),
                                                      [L(d, s, [(x, 100), (x + 30, 150)], 5, (180, 120, 60, 255)) for x in (70, 110, 150)]))
make('food_fruit', 240, 240, lambda d, s, w, h, big: (E(d, s, 40, 60, 200, 220, fill=(250, 150, 40, 255), outline=INK, width=5 * s),
                                                      E(d, s, 110, 40, 160, 80, fill=(90, 170, 80, 255))))
make('food_water', 240, 240, lambda d, s, w, h, big: (P(d, s, [(60, 30), (180, 30), (165, 220), (75, 220)], fill=(210, 236, 250, 255), outline=INK),
                                                      P(d, s, [(68, 90), (172, 90), (165, 214), (75, 214)], fill=(120, 190, 240, 255))))


# ---- bedtime
make('moon', 200, 200, lambda d, s, w, h, big: (E(d, s, 20, 20, 180, 180, fill=(250, 236, 180, 255), outline=INK, width=4 * s),
                                               E(d, s, 60, 10, 200, 150, fill=CLEAR)))
# The bed is two layers in a 1000 x 500 box (2:1), seen from a little above, the headboard at the left, which the apps
# draw 1.0 x 0.5 of the room's height, its bottom on the explorer's feet line. bed_2 (behind the explorer): the frame,
# the sheet and the pillow, centred at (0.19, 0.5), where the lying explorer's head rests. bed_blanket_2 (in front):
# the blanket, from x 0.30 (just below the shoulders, a folded sheet edge there) to 0.985, y 0.12 to 0.92, covering
# the body, arms and feet; everything else see-through. (The first bed, one picture in front of a standing explorer,
# is replaced: the explorer now lies down in it.)
def bed_back(d, s, w, h, big):
    R(d, s, 20, 50, 1000, 470, 40, fill=(168, 118, 82, 255), outline=INK, width=6 * s)       # the frame
    R(d, s, 0, 0, 80, 500, 30, fill=(140, 95, 64, 255), outline=INK, width=6 * s)            # the headboard
    R(d, s, 70, 80, 975, 440, 34, fill=(250, 248, 240, 255), outline=INK, width=5 * s)      # the sheet
    R(d, s, 95, 150, 285, 350, 50, fill=(255, 255, 255, 255), outline=INK, width=5 * s)     # the pillow


def bed_blanket(d, s, w, h, big):
    R(d, s, 300, 60, 985, 460, 34, fill=(140, 180, 230, 255), outline=INK, width=6 * s)
    R(d, s, 300, 60, 352, 460, 20, fill=(255, 255, 255, 255), outline=INK, width=5 * s)     # the sheet folded over
    for x in range(420, 960, 90):
        for y in range(120, 440, 90):
            E(d, s, x - 9, y - 9, x + 9, y + 9, fill=(110, 150, 210, 255))


make('bed_2', 1000, 500, bed_back)
make('bed_blanket_2', 1000, 500, bed_blanket)


# ---- the room: soft and bright, the floor from 80% of the height
def room(d, s, w, h, big):
    R(d, s, 0, 0, w, h * 0.8, 0, fill=(252, 233, 236, 255))
    R(d, s, 0, h * 0.8, w, h, 0, fill=(246, 211, 218, 255))
    L(d, s, [(0, h * 0.8), (w, h * 0.8)], 5, (230, 180, 190, 255))
    R(d, s, 160, 160, 560, 520, 30, fill=(200, 232, 250, 255), outline=(255, 255, 255, 255), width=18 * s)
    L(d, s, [(360, 160), (360, 520)], 12, (255, 255, 255, 255))
    E(d, s, 700, h * 0.82, 1220, h * 0.98, fill=(250, 200, 120, 255))
    R(d, s, 1460, 280, 1760, 300, 6, fill=(220, 170, 130, 255))
    for k, c in enumerate([(240, 120, 120, 255), (120, 170, 230, 255), (250, 200, 90, 255), (140, 200, 140, 255)]):
        R(d, s, 1480 + k * 64, 190, 1530 + k * 64, 280, 6, fill=c)
    for x, y in ((900, 120), (1100, 220), (1300, 110), (800, 300)):
        sparkle(d, s, x, y, 20, (250, 210, 120, 255))


make('room', 1920, 1080, room, folder=SCENES, rgb=True)

stamp = os.path.join(HERE, '..', '..', 'stamps', 'body_wonders.png')
if not os.path.exists(stamp):
    im = Image.new('RGBA', (512 * SS, 512 * SS), CLEAR)
    sd = ImageDraw.Draw(im)
    edge = [((256 + (236 + 8 * math.sin(a * 24)) * math.cos(a)) * SS, (256 + (236 + 8 * math.sin(a * 24)) * math.sin(a)) * SS)
            for a in (k * 2 * math.pi / 160 for k in range(160))]
    sd.polygon(edge, fill=(247, 240, 222, 255), outline=INK)
    sd.rounded_rectangle([70 * SS, 70 * SS, 442 * SS, 442 * SS], 20 * SS, fill=(252, 233, 236, 255), outline=INK, width=6 * SS)
    heart(sd, SS * 1, 300, 300, im) if False else None
    sd.ellipse([186 * SS, 150 * SS, 256 * SS, 220 * SS], fill=(242, 92, 110, 255))
    sd.ellipse([256 * SS, 150 * SS, 326 * SS, 220 * SS], fill=(242, 92, 110, 255))
    sd.polygon([(190 * SS, 200 * SS), (322 * SS, 200 * SS), (256 * SS, 300 * SS)], fill=(242, 92, 110, 255))
    im.resize((512, 512), Image.LANCZOS).save(stamp)
print('made', len(os.listdir(ART)), 'art and', len(os.listdir(SCENES)), 'scene')
