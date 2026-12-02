"""Clearer placeholders for the glider (run from placeholders.py): a wooden body, and wings and a tail of brown and
cream feathers on a wooden frame, so they show up against the game's pale panel. Drawn three times larger and
scaled down for smooth edges. The wings attach at their inner bottom corner (the left wing's bottom-right, the right
wing's bottom-left); the tail attaches at its right edge.
"""

FEATHER = [(150, 96, 52, 255), (196, 140, 80, 255), (236, 214, 170, 255)]
FRAME = (120, 78, 40, 255)


def wing(d, s, w, h, mirror):
    """One solid feathered wing: a cream canvas on a wooden spar along its top, a scalloped feather edge underneath"""
    def P(x, y):
        return ((w - x) if mirror else x) * s, y * s
    root, tip = (455, 150), (24, 28)
    lower = [(36, 86), (120, 128), (240, 152), (360, 160)]
    # Pointed flight feathers along the lower edge (their roots hidden under the canvas)
    for (x, y) in [tip] + lower:
        d.polygon([P(x - 16, y - 8), P(x + 16, y - 8), P(x - 10, y + 34)], fill=FEATHER[1], outline=INK)
    # The canvas
    d.polygon([P(*root), P(*tip)] + [P(*q) for q in lower], fill=FEATHER[2], outline=INK)
    # Feather lines from the spar down to the edge
    for k in range(1, 5):
        t = k / 5
        sx, sy = root[0] + (tip[0] - root[0]) * t, root[1] + (tip[1] - root[1]) * t
        ex, ey = lower[min(4 - k, 3)]
        d.line([P(sx, sy), P(ex, ey + 8)], fill=FEATHER[1], width=5 * s)
    # The wooden spar and its pegs
    d.line([P(*root), P(*tip)], fill=INK, width=24 * s)
    d.line([P(*root), P(*tip)], fill=FRAME, width=15 * s)
    for q in (root, tip):
        x, y = P(*q)
        d.ellipse([x - 13 * s, y - 13 * s, x + 13 * s, y + 13 * s], fill=FRAME, outline=INK, width=4 * s)


def make(name, w, h, draw):
    big = Image.new('RGBA', (w * SS, h * SS), (0, 0, 0, 0))
    draw(ImageDraw.Draw(big), SS, w, h)
    big.resize((w, h), Image.LANCZOS).save(os.path.join(ART, name + '.webp'), 'WEBP', quality=90)


make('glider_wing_left', 480, 200, lambda d, s, w, h: wing(d, s, w, h, mirror=False))
make('glider_wing_right', 480, 200, lambda d, s, w, h: wing(d, s, w, h, mirror=True))


def tail(d, s, w, h):
    # A fan of feathers spreading left from a wooden root on the right
    root = (w - 24, h / 2)
    for k, ang in enumerate([-40, -20, 0, 20, 40]):
        a = math.radians(180 + ang)
        L = 150 - abs(ang) * 1.2
        ex, ey = root[0] + L * math.cos(a), root[1] + L * math.sin(a)
        nx, ny = -math.sin(a) * 18, math.cos(a) * 18
        pts = [((root[0] + nx * 0.4) * s, (root[1] + ny * 0.4) * s), ((ex + nx) * s, (ey + ny) * s), ((ex - nx) * s, (ey - ny) * s), ((root[0] - nx * 0.4) * s, (root[1] - ny * 0.4) * s)]
        d.polygon(pts, fill=FEATHER[k % 3], outline=INK)
    d.ellipse([(root[0] - 18) * s, (root[1] - 18) * s, (root[0] + 18) * s, (root[1] + 18) * s], fill=FRAME, outline=INK, width=4 * s)


make('glider_tail', 220, 220, tail)


def body(d, s, w, h):
    # A wooden frame, its nose to the right (it flies right), with a cream stripe and pegs
    d.rounded_rectangle([20 * s, 52 * s, (w - 30) * s, 112 * s], radius=30 * s, fill=(176, 122, 70, 255), outline=INK, width=6 * s)
    d.polygon([((w - 60) * s, 52 * s), ((w - 8) * s, 82 * s), ((w - 60) * s, 112 * s)], fill=(150, 100, 56, 255), outline=INK)
    d.line([(40 * s, 82 * s), ((w - 60) * s, 82 * s)], fill=(236, 214, 170, 255), width=8 * s)
    for x in (90, 180, 270):
        d.ellipse([(x - 9) * s, 73 * s, (x + 9) * s, 91 * s], fill=(120, 78, 40, 255), outline=INK, width=3 * s)


make('glider_body', 420, 160, body)
