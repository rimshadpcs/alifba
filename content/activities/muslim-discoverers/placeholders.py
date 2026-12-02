"""Placeholder pictures for Muslim discoverers, until the real art arrives.

Run with /usr/bin/python3 (it has Pillow). Writes art/*.webp, scenes/city.webp, card.png and the stamp
(content/stamps/little_discoverer.png). Every name here is one the apps ask for (scripts/content-seed/
activities.schema.mjs, workshopArtList). Faces are allowed for these characters only (facesAllowed): simple cute faces,
dot eyes, a small smile and rosy cheeks. Never prophets, companions or angels. The elephant clock has no human figures.
"""
import math
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ART = os.path.join(HERE, 'art')
SCENES = os.path.join(HERE, 'scenes')
os.makedirs(ART, exist_ok=True)
os.makedirs(SCENES, exist_ok=True)

INK = (43, 43, 51, 255)
SKIN = (233, 190, 150, 255)
SKIN2 = (200, 150, 110, 255)
CHEEK = (240, 140, 140, 150)
GOLD = (232, 176, 60, 255)
WOOD = (176, 122, 70, 255)
WOOD_DARK = (128, 84, 46, 255)
CREAM = (251, 243, 226, 255)


def canvas(w, h):
    return Image.new('RGBA', (w, h), (0, 0, 0, 0))


def save(im, name, folder=ART):
    im.save(os.path.join(folder, name + '.webp'), 'WEBP', quality=88)


def line_w(d, pts, w=6, fill=INK):
    d.line(pts, fill=fill, width=w, joint='curve')


# ---------------------------------------------------------------- characters
def character(name, robe, head, head_col, beard=None, skin=SKIN, prop=None, dress=False):
    W, H = 400, 680
    im = canvas(W, H)
    d = ImageDraw.Draw(im)
    cx = W // 2
    # Body: a long robe or dress, wider at the hem
    hem = 0.98 * H
    top = 0.36 * H
    body = [(cx - 70, top), (cx + 70, top), (cx + (120 if dress else 105), hem), (cx - (120 if dress else 105), hem)]
    d.polygon(body, fill=robe, outline=INK)
    d.line(body + [body[0]], fill=INK, width=6)
    # Feet
    for fx in (cx - 45, cx + 45):
        d.ellipse([fx - 30, hem - 18, fx + 30, hem + 8], fill=(90, 60, 40, 255), outline=INK, width=4)
    # Arms
    for side in (-1, 1):
        x0 = cx + side * 68
        d.line([(x0, top + 20), (x0 + side * 30, top + 170)], fill=robe, width=44)
        d.line([(x0 - side * 18, top + 18), (x0 + side * 12, top + 172)], fill=INK, width=4)
        d.ellipse([x0 + side * 30 - 20, top + 160, x0 + side * 30 + 20, top + 200], fill=skin, outline=INK, width=4)
    hy = 0.22 * H
    r = 78
    if head == 'hijab':
        # A soft hijab round the face, down to the shoulders
        d.ellipse([cx - r - 22, hy - r - 22, cx + r + 22, hy + r + 26], fill=head_col, outline=INK, width=6)
        d.polygon([(cx - r - 18, hy + 10), (cx + r + 18, hy + 10), (cx + 95, top + 70), (cx - 95, top + 70)], fill=head_col)
        d.line([(cx - r - 18, hy + 20), (cx - 95, top + 70), (cx + 95, top + 70), (cx + r + 18, hy + 20)], fill=INK, width=6)
        fr = r - 14
        d.ellipse([cx - fr, hy - fr + 6, cx + fr, hy + fr + 6], fill=skin, outline=INK, width=5)
    else:
        d.ellipse([cx - r, hy - r, cx + r, hy + r], fill=skin, outline=INK, width=6)
        if beard:
            d.chord([cx - r + 6, hy - 10, cx + r - 6, hy + r + 46], 0, 180, fill=beard, outline=INK, width=5)
        if head == 'turban':
            d.ellipse([cx - r - 12, hy - r - 40, cx + r + 12, hy - 8], fill=head_col, outline=INK, width=6)
            for k in range(2):
                y = hy - r - 4 + k * 22
                d.arc([cx - r, y - 20, cx + r, y + 24], 200, 340, fill=INK, width=4)
        elif head == 'cap':
            d.chord([cx - r + 4, hy - r - 18, cx + r - 4, hy + 30], 180, 360, fill=head_col, outline=INK, width=6)
            d.ellipse([cx - 10, hy - r - 30, cx + 10, hy - r - 10], fill=head_col, outline=INK, width=4)
    # The face: dot eyes, a small smile, rosy cheeks
    ey = hy + 2
    for ex in (cx - 26, cx + 26):
        d.ellipse([ex - 8, ey - 9, ex + 8, ey + 9], fill=INK)
        d.ellipse([ex - 2, ey - 6, ex + 3, ey - 1], fill=(255, 255, 255, 255))
    for chx in (cx - 44, cx + 44):
        d.ellipse([chx - 14, ey + 16, chx + 14, ey + 30], fill=CHEEK)
    my = ey + 26 if not (beard and head != 'hijab') else ey + 22
    d.arc([cx - 18, my - 14, cx + 18, my + 10], 20, 160, fill=INK, width=5)
    if prop:
        prop(d, cx, hy, top, W, H)
    save(im, name)


def p_lens(d, cx, hy, top, W, H):
    d.line([(cx + 98, top + 180), (cx + 70, hy + 10)], fill=WOOD_DARK, width=10)
    d.ellipse([cx + 40, hy - 30, cx + 100, hy + 30], fill=(200, 235, 255, 200), outline=GOLD, width=7)


def p_wrench(d, cx, hy, top, W, H):
    d.rectangle([cx - 100, top + 150, cx + 100, top + 170], fill=WOOD_DARK)
    d.line([(cx + 40, top + 150), (cx + 70, top + 230)], fill=(150, 150, 160, 255), width=12)
    d.ellipse([cx + 56, top + 220, cx + 86, top + 250], outline=(150, 150, 160, 255), width=8)
    # Rolled-up sleeves
    for side in (-1, 1):
        d.rectangle([cx + side * 98 - 20, top + 120, cx + side * 98 + 20, top + 140], fill=CREAM, outline=INK, width=3)


def p_feathers(d, cx, hy, top, W, H):
    for k, (x, y) in enumerate([(cx - 60, top + 200), (cx - 40, top + 190), (cx + 50, top + 205)]):
        d.ellipse([x - 10, y - 50, x + 10, y + 10], fill=(255, 255, 255, 255), outline=INK, width=3)
        d.line([(x, y - 45), (x, y + 10)], fill=INK, width=2)
    d.rectangle([cx - 75, top + 200, cx - 25, top + 240], fill=(160, 90, 40, 255), outline=INK, width=3)
    d.rectangle([cx + 25, top + 205, cx + 75, top + 245], fill=(160, 90, 40, 255), outline=INK, width=3)


def p_books(d, cx, hy, top, W, H):
    cols = [(200, 70, 70, 255), (70, 120, 200, 255), (230, 180, 60, 255), (90, 160, 90, 255)]
    for k, c in enumerate(cols):
        y = top + 150 - k * 26
        d.rectangle([cx - 60 + k * 4, y, cx + 60 + k * 4, y + 24], fill=c, outline=INK, width=4)


def p_map(d, cx, hy, top, W, H):
    d.rounded_rectangle([cx + 70, top + 110, cx + 150, top + 150], 18, fill=(240, 220, 170, 255), outline=INK, width=4)
    d.line([(cx + 70, top + 130), (cx + 150, top + 130)], fill=(200, 150, 80, 255), width=3)


def p_slate(d, cx, hy, top, W, H):
    d.rectangle([cx - 70, top + 110, cx + 70, top + 210], fill=(60, 70, 70, 255), outline=WOOD, width=10)
    for k, t in enumerate(['1+2', 'x=5']):
        d.text((cx - 40, top + 125 + k * 36), t, fill=(255, 255, 255, 255))


def p_flask(d, cx, hy, top, W, H):
    d.rectangle([cx - 60, top + 40, cx + 60, top + 300], fill=(225, 225, 230, 255), outline=INK, width=4)
    d.polygon([(cx + 100, top + 120), (cx + 120, top + 120), (cx + 140, top + 180), (cx + 80, top + 180)], fill=(180, 230, 200, 220), outline=INK)


def p_bag(d, cx, hy, top, W, H):
    d.rounded_rectangle([cx + 80, top + 170, cx + 160, top + 240], 12, fill=(140, 90, 50, 255), outline=INK, width=4)
    d.arc([cx + 95, top + 145, cx + 145, top + 195], 180, 360, fill=INK, width=5)


def p_open_book(d, cx, hy, top, W, H):
    d.polygon([(cx - 80, top + 130), (cx, top + 145), (cx, top + 205), (cx - 80, top + 190)], fill=CREAM, outline=INK)
    d.polygon([(cx + 80, top + 130), (cx, top + 145), (cx, top + 205), (cx + 80, top + 190)], fill=CREAM, outline=INK)
    for k in range(3):
        d.line([(cx - 65, top + 150 + k * 12), (cx - 15, top + 160 + k * 12)], fill=(150, 150, 150, 255), width=2)


def p_point_up(d, cx, hy, top, W, H):
    d.line([(cx + 100, top + 40), (cx + 150, top - 90)], fill=SKIN, width=34)
    d.ellipse([cx + 135, top - 115, cx + 170, top - 80], fill=SKIN, outline=INK, width=4)
    d.text((cx + 120, top - 160), '*', fill=GOLD)


def p_astrolabe(d, cx, hy, top, W, H):
    d.ellipse([cx - 55, top + 100, cx + 55, top + 210], fill=GOLD, outline=INK, width=5)
    d.ellipse([cx - 32, top + 123, cx + 32, top + 187], outline=(150, 100, 20, 255), width=4)
    d.line([(cx - 45, top + 155), (cx + 45, top + 155)], fill=(150, 100, 20, 255), width=4)


character('char_ibn_al_haytham', (140, 100, 70, 255), 'turban', (250, 250, 245, 255), beard=(190, 190, 190, 255), prop=p_lens)
character('char_al_jazari', (90, 140, 90, 255), 'turban', (230, 210, 170, 255), beard=(120, 80, 40, 255), prop=p_wrench)
character('char_abbas_ibn_firnas', (200, 150, 60, 255), 'cap', (200, 50, 50, 255), beard=(245, 245, 245, 255), prop=p_feathers)
character('char_fatima_al_fihri', (170, 90, 110, 255), 'hijab', (130, 190, 140, 255), prop=p_books, dress=True)
character('char_ibn_battuta', (100, 120, 140, 255), 'turban', (225, 205, 160, 255), beard=(70, 50, 35, 255), skin=SKIN2, prop=p_map)
character('char_al_khwarizmi', (120, 100, 160, 255), 'turban', (70, 110, 200, 255), beard=(50, 40, 30, 255), prop=p_slate)
character('char_jabir_ibn_hayyan', (110, 90, 70, 255), 'turban', (250, 250, 245, 255), beard=(45, 35, 30, 255), skin=SKIN2, prop=p_flask)
character('char_al_razi', (90, 130, 150, 255), 'turban', (240, 228, 200, 255), beard=(175, 175, 175, 255), prop=p_bag)
character('char_ibn_sina', (60, 100, 90, 255), 'turban', (250, 250, 245, 255), beard=(40, 30, 25, 255), prop=p_open_book)
character('char_al_tusi', (130, 110, 80, 255), 'turban', (60, 100, 190, 255), beard=(180, 180, 180, 255), prop=p_point_up)
character('char_mariam_al_astrulabiya', (120, 90, 160, 255), 'hijab', (40, 60, 140, 255), prop=p_astrolabe, dress=True)


def flask_shape(d, x, y, s, liquid):
    d.ellipse([x - 40 * s, y - 60 * s, x + 40 * s, y + 20 * s], fill=liquid, outline=INK, width=5)
    d.rectangle([x - 12 * s, y - 110 * s, x + 12 * s, y - 50 * s], fill=(220, 240, 250, 200), outline=INK, width=4)



# ---------------------------------------------------------------- mini-game parts and finale items
def part(name, w, h, draw):
    im = canvas(w, h)
    draw(ImageDraw.Draw(im), w, h)
    save(im, name)


def palm(d, w, h):
    d.rectangle([w * 0.46, h * 0.35, w * 0.54, h * 0.98], fill=(150, 100, 60, 255), outline=INK, width=5)
    for k in range(6):
        a = math.pi + k * math.pi / 5
        d.ellipse([w / 2 + 150 * math.cos(a) - 70, h * 0.32 + 90 * math.sin(a) - 25, w / 2 + 150 * math.cos(a) + 70, h * 0.32 + 90 * math.sin(a) + 25], fill=(80, 160, 80, 255), outline=INK, width=4)


part('palm_tree', 512, 512, palm)
part('pinhole_box', 600, 512, lambda d, w, h: (d.rectangle([20, 60, w - 20, h - 40], fill=(50, 45, 55, 255), outline=INK, width=8),
                                               d.rectangle([60, 100, w - 60, h - 80], fill=(30, 28, 36, 255))))


def clock_part(fill, shape):
    def f(d, w, h):
        if shape == 'elephant':
            d.ellipse([40, 120, w - 60, h - 90], fill=fill, outline=INK, width=8)
            d.rectangle([90, h - 130, 150, h - 20], fill=fill, outline=INK, width=6)
            d.rectangle([w - 190, h - 130, w - 130, h - 20], fill=fill, outline=INK, width=6)
            d.line([(w - 70, 200), (w - 20, 330), (w - 50, 400)], fill=fill, width=40)
            d.ellipse([w - 140, 150, w - 110, 180], fill=INK)
        elif shape == 'tank':
            d.rectangle([40, 40, w - 40, h - 40], fill=fill, outline=INK, width=8)
            d.rectangle([60, h * 0.45, w - 60, h - 60], fill=(120, 190, 230, 220))
        elif shape == 'bowl':
            d.chord([30, 0, w - 30, h - 30], 0, 180, fill=fill, outline=INK, width=8)
        elif shape == 'tower':
            d.rectangle([w * 0.3, 40, w * 0.7, h - 20], fill=fill, outline=INK, width=8)
            d.ellipse([w * 0.35, 80, w * 0.65, 80 + w * 0.3], fill=CREAM, outline=INK, width=6)
            d.chord([w * 0.2, 0, w * 0.8, 120], 180, 360, fill=GOLD, outline=INK, width=6)
        elif shape == 'bird':
            d.ellipse([w * 0.2, h * 0.3, w * 0.75, h * 0.8], fill=fill, outline=INK, width=8)
            d.ellipse([w * 0.6, h * 0.15, w * 0.88, h * 0.45], fill=fill, outline=INK, width=8)
            d.polygon([(w * 0.86, h * 0.28), (w * 0.98, h * 0.32), (w * 0.86, h * 0.36)], fill=GOLD)
            d.ellipse([w * 0.72, h * 0.24, w * 0.77, h * 0.29], fill=INK)
    return f


part('elephant', 600, 420, clock_part((170, 170, 185, 255), 'elephant'))
part('water_tank', 400, 300, clock_part((150, 110, 70, 255), 'tank'))
part('float_bowl', 300, 160, clock_part((200, 160, 80, 255), 'bowl'))
part('tower', 300, 420, clock_part((200, 80, 70, 255), 'tower'))
part('clock_bird', 260, 220, clock_part((80, 150, 200, 255), 'bird'))

part('hill', 700, 520, lambda d, w, h: d.chord([-200, 40, w + 100, h * 2], 180, 360, fill=(120, 175, 95, 255), outline=INK, width=8))
part('glider_body', 420, 160, lambda d, w, h: (d.rounded_rectangle([20, 50, w - 20, 110], 30, fill=WOOD, outline=INK, width=8),))

part('library_frame', 800, 900, lambda d, w, h: (
    d.polygon([(40, 230), (w / 2, 30), (w - 40, 230)], fill=(220, 180, 120, 255), outline=INK, width=8),
    d.rectangle([60, 230, w - 60, h - 30], fill=(250, 240, 215, 255), outline=INK, width=8),
    [d.rectangle([110, y, w - 110, y + 14], fill=WOOD_DARK) for y in (370, 480)],
    [d.rectangle([90, y, w - 90, y + 4], fill=(225, 205, 170, 255)) for y in range(560, h - 40, 60)]))
part('brick', 200, 100, lambda d, w, h: d.rectangle([6, 6, w - 6, h - 6], fill=(196, 102, 70, 255), outline=INK, width=6))
part('book', 120, 180, lambda d, w, h: (d.rectangle([10, 10, w - 10, h - 10], fill=(70, 120, 200, 255), outline=INK, width=6),
                                        d.rectangle([24, 30, w - 24, 50], fill=GOLD)))

part('world_map', 1600, 900, lambda d, w, h: (
    d.rectangle([0, 0, w, h], fill=(170, 215, 240, 255)),
    d.polygon([(500, 180), (760, 160), (900, 260), (820, 560), (660, 760), (560, 600), (480, 380)], fill=(230, 205, 150, 255), outline=INK),
    d.polygon([(860, 160), (1420, 140), (1500, 380), (1300, 520), (1100, 480), (950, 360)], fill=(210, 190, 130, 255), outline=INK),
    d.polygon([(860, 380), (1000, 420), (980, 560), (880, 520)], fill=(225, 200, 140, 255), outline=INK)))
part('traveller', 200, 260, lambda d, w, h: (d.ellipse([60, 20, 140, 100], fill=SKIN, outline=INK, width=5),
                                             d.chord([50, 0, 150, 70], 180, 360, fill=(225, 205, 160, 255), outline=INK, width=5),
                                             d.polygon([(40, 250), (100, 95), (160, 250)], fill=(100, 120, 140, 255), outline=INK),
                                             d.ellipse([78, 50, 88, 60], fill=INK), d.ellipse([112, 50, 122, 60], fill=INK),
                                             d.arc([88, 60, 112, 80], 20, 160, fill=INK, width=4)))

part('balance_scale', 600, 600, lambda d, w, h: (d.rectangle([w / 2 - 16, 60, w / 2 + 16, h - 60], fill=GOLD, outline=INK, width=6),
                                                d.polygon([(w / 2 - 160, h - 10), (w / 2 + 160, h - 10), (w / 2 + 90, h - 70), (w / 2 - 90, h - 70)], fill=WOOD, outline=INK)))

part('flask_muddy', 400, 520, lambda d, w, h: (d.ellipse([40, 160, w - 40, h - 20], fill=(150, 115, 70, 235), outline=INK, width=8),
                                              d.rectangle([w / 2 - 40, 20, w / 2 + 40, 200], fill=(225, 240, 250, 200), outline=INK, width=8)))
part('burner', 300, 220, lambda d, w, h: (d.rectangle([40, 60, w - 40, h - 20], fill=(110, 110, 120, 255), outline=INK, width=8),
                                         d.rectangle([w / 2 - 30, 20, w / 2 + 30, 70], fill=(80, 80, 90, 255), outline=INK, width=6)))
part('cooling_tube', 800, 200, lambda d, w, h: (d.line([(20, 40), (w - 20, h - 40)], fill=INK, width=40), d.line([(20, 40), (w - 20, h - 40)], fill=(220, 240, 250, 255), width=26)))
part('jar', 300, 420, lambda d, w, h: (d.rounded_rectangle([30, 60, w - 30, h - 20], 40, fill=(235, 245, 250, 110), outline=INK, width=8),
                                      d.rectangle([60, 30, w - 60, 70], fill=(220, 230, 235, 200), outline=INK, width=6)))

part('city_map', 1600, 900, lambda d, w, h: (
    d.rectangle([0, 0, w, h], fill=(225, 235, 200, 255)),
    d.line([(0, 330), (w, 200)], fill=(120, 180, 230, 255), width=60),
    d.chord([900, 450, 1600, 1100], 180, 360, fill=(160, 200, 120, 255), outline=INK, width=6),
    [d.rectangle([x, y, x + 90, y + 70], fill=(220, 190, 150, 255), outline=INK, width=4) for x, y in [(200, 380), (320, 420), (460, 360), (260, 520), (600, 600), (700, 450)]],
    [d.ellipse([x, y, x + 80, y + 80], fill=(90, 160, 90, 255), outline=INK, width=4) for x, y in [(300, 700), (420, 740), (520, 680)]]))
part('meat_fresh', 200, 220, lambda d, w, h: (d.ellipse([20, 40, w - 20, h - 10], fill=(220, 90, 100, 255), outline=INK, width=6),
                                              d.ellipse([60, 80, 110, 130], fill=(250, 220, 220, 255)), d.line([(w / 2, 0), (w / 2, 45)], fill=INK, width=5)))
part('meat_spoiled', 200, 220, lambda d, w, h: (d.ellipse([20, 40, w - 20, h - 10], fill=(140, 140, 120, 255), outline=INK, width=6),
                                               d.ellipse([60, 80, 110, 130], fill=(110, 120, 90, 255)), d.line([(w / 2, 0), (w / 2, 45)], fill=INK, width=5)))
part('hospital', 400, 360, lambda d, w, h: (d.rectangle([30, 120, w - 30, h - 10], fill=(255, 255, 255, 255), outline=INK, width=8),
                                           d.polygon([(10, 130), (w / 2, 20), (w - 10, 130)], fill=(120, 190, 170, 255), outline=INK),
                                           [d.rectangle([x, 180, x + 60, 240], fill=(170, 215, 245, 255), outline=INK, width=4) for x in (70, 170, 270)],
                                           d.rectangle([w / 2 - 35, h - 100, w / 2 + 35, h - 10], fill=WOOD, outline=INK, width=5)))


def card_icon(name, fill, draw):
    def f(d, w, h):
        d.rounded_rectangle([10, 10, w - 10, h - 10], 40, fill=fill, outline=INK, width=6)
        draw(d, w, h)
    part(name, 300, 300, f)


def face(d, w, h, sad=False):
    d.ellipse([70, 60, w - 70, h - 60], fill=SKIN, outline=INK, width=6)
    for ex in (120, 180):
        d.ellipse([ex - 8, 130, ex + 8, 146], fill=INK)
    d.arc([125, 170 if sad else 150, 175, 200 if sad else 185], 200 if sad else 20, 340 if sad else 160, fill=INK, width=5)


card_icon('patient_1', (210, 220, 245, 255), lambda d, w, h: (face(d, w, h, True), d.text((w - 90, 60), 'z z', fill=INK)))
card_icon('patient_2', (245, 225, 210, 255), lambda d, w, h: (face(d, w, h, True), d.ellipse([w / 2 - 30, h - 110, w / 2 + 30, h - 70], outline=(200, 80, 80, 255), width=6)))
card_icon('patient_3', (240, 235, 210, 255), lambda d, w, h: face(d, w, h, True))
card_icon('patient_4', (220, 240, 225, 255), lambda d, w, h: (face(d, w, h, True), d.ellipse([w / 2 - 12, 150, w / 2 + 12, 175], fill=(240, 150, 150, 255))))
card_icon('habit_1', (200, 210, 245, 255), lambda d, w, h: (d.chord([60, 60, 240, 240], 90, 270, fill=(255, 225, 120, 255)), d.ellipse([110, 60, 250, 240], fill=(200, 210, 245, 255))))
card_icon('habit_2', (205, 235, 250, 255), lambda d, w, h: [d.ellipse([x, y, x + 30, y + 30], fill=(120, 190, 240, 255), outline=INK, width=3) for x, y in [(90, 90), (150, 120), (110, 170), (170, 190)]])
card_icon('habit_3', (230, 245, 215, 255), lambda d, w, h: (d.ellipse([70, 110, 170, 210], fill=(220, 60, 60, 255), outline=INK, width=5), d.polygon([(170, 220), (230, 100), (250, 120)], fill=(240, 140, 40, 255), outline=INK)))
card_icon('habit_4', (215, 240, 250, 255), lambda d, w, h: (d.ellipse([100, 60, 200, 160], fill=(255, 210, 80, 255), outline=INK, width=5), d.chord([40, 180, 260, 320], 180, 360, fill=(120, 180, 100, 255), outline=INK, width=5)))

part('astrolabe_base', 600, 600, lambda d, w, h: (d.ellipse([20, 20, w - 20, h - 20], fill=(205, 160, 60, 255), outline=INK, width=10),
                                                 d.ellipse([w / 2 - 20, 0, w / 2 + 20, 40], fill=GOLD, outline=INK, width=6)))


def ring(n):
    def f(d, w, h):
        d.ellipse([10, 10, w - 10, h - 10], outline=(150, 105, 25, 255), width=46)
        d.ellipse([10, 10, w - 10, h - 10], outline=INK, width=4)
        d.ellipse([56, 56, w - 56, h - 56], outline=INK, width=4)
        for k in range(12):
            a = k * math.pi / 6
            r1, r2 = w / 2 - 14, w / 2 - 48
            d.line([(w / 2 + r1 * math.cos(a), h / 2 + r1 * math.sin(a)), (w / 2 + r2 * math.cos(a), h / 2 + r2 * math.sin(a))], fill=(255, 225, 140, 255), width=4)
    return f


part('astrolabe_ring_1', 540, 540, ring(1))
part('astrolabe_ring_2', 400, 400, ring(2))


def star(d, w, h, fill=(255, 225, 90, 255)):
    pts = []
    for k in range(10):
        r = (w / 2 - 10) if k % 2 == 0 else (w / 5)
        a = -math.pi / 2 + k * math.pi / 5
        pts.append((w / 2 + r * math.cos(a), h / 2 + r * math.sin(a)))
    d.polygon(pts, fill=fill, outline=INK)


part('bright_star', 200, 200, star)

# ---------------------------------------------------------------- the hub card and the stamp
card = Image.new('RGBA', (600, 400), (251, 227, 196, 255))
cd = ImageDraw.Draw(card)
for k, n in enumerate(['char_al_jazari', 'char_fatima_al_fihri', 'char_ibn_sina']):
    c = Image.open(os.path.join(ART, n + '.webp')).resize((180, 306))
    card.alpha_composite(c, (30 + k * 190, 70))
card.save(os.path.join(HERE, 'card.png'))

stamp = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
sd = ImageDraw.Draw(stamp)
# A wavy stamp edge, a warm workshop inside, gears and a star
edge = []
for k in range(160):
    a = k * 2 * math.pi / 160
    r = 236 + 8 * math.sin(a * 24)
    edge.append((256 + r * math.cos(a) * 0.98, 256 + r * math.sin(a) * 0.98))
sd.polygon(edge, fill=(247, 240, 222, 255), outline=INK)
sd.rounded_rectangle([70, 70, 442, 442], 20, fill=(233, 196, 140, 255), outline=INK, width=6)
for (x, y, r) in [(200, 280, 70), (320, 210, 48)]:
    for k in range(10):
        a = k * math.pi / 5
        sd.line([(x, y), (x + (r + 16) * math.cos(a), y + (r + 16) * math.sin(a))], fill=(150, 150, 165, 255), width=18)
    sd.ellipse([x - r, y - r, x + r, y + r], fill=(185, 185, 195, 255), outline=INK, width=5)
    sd.ellipse([x - 14, y - 14, x + 14, y + 14], fill=INK)
star_im = canvas(140, 140)
star(ImageDraw.Draw(star_im), 140, 140)
stamp.alpha_composite(star_im, (300, 300))
# The real stamp (content/stamps/little_discoverer.png) is the artist's picture; this placeholder is no longer written
pass
exec(open(os.path.join(HERE, 'placeholders_city.py')).read())
exec(open(os.path.join(HERE, 'placeholders_clock.py')).read())
exec(open(os.path.join(HERE, 'placeholders_glider.py')).read())
print('made', len(os.listdir(ART)), 'art,', len(os.listdir(SCENES)), 'scenes, card.png and the stamp')
