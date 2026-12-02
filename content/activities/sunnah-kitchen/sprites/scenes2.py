# The neighbours' street and the hallway to Grandma's room, 1920x1080. Doors are not painted: the apps draw
# them as drop targets, standing on the ground line at 74 % down. No people.
import math
exec(open('art.py').read().split("A = {}")[0])
W, H = 1920, 1080
G = int(H * 0.74)
def house(cx, w, top, wall, trim, plant):
    s = rr(cx - w / 2, top, w, G - top, 0, wall) + rr(cx - w / 2 - 14, top - 26, w + 28, 34, 6, trim)
    for k in range(int(w // 60)): s += rr(cx - w / 2 + 10 + k * 60, top - 50, 30, 26, 4, trim)
    for dx in (-w * 0.32, w * 0.32):
        s += rr(cx + dx - 46, top + 90, 92, 120, 46, '#2E4A6E') + rr(cx + dx - 46, top + 150, 92, 6, 2, trim) + rr(cx + dx - 56, top + 206, 112, 16, 6, trim)
        s += ''.join(el(cx + dx - 36 + j * 24, top + 198, 16, 12, plant) for j in range(4))
    # The doorway's frame and step, where the door will stand
    s += rr(cx - 120, G - 330, 240, 330, 20, trim, .55) + rr(cx - 150, G - 10, 300, 22, 6, '#B8A48A')
    return s
sky = rr(0, 0, W, H, 0, '#BFE0F2') + el(1600, 160, 90, 90, '#FFE9A8') + ''.join(el(x, y, 120, 30, '#FFFFFF', 0, .7) for x, y in ((300, 140), (900, 90), (1350, 200)))
street = sky + house(384, 560, 230, '#F2D9B8', '#D9B48A', '#5EA654') + house(960, 600, 170, '#E8C9A8', '#C99A6A', '#4E9A52') + house(1536, 560, 230, '#F4E2C8', '#D9B48A', '#62B060')
street += rr(0, G, W, H - G, 0, '#C9B8A0') + rr(0, G, W, 18, 0, '#A89880')
for y in range(G + 60, H, 70):
    for x in range((y // 70 % 2) * 60, W, 120): street += rr(x, y, 110, 60, 10, '#BDAA90')
street += ''.join(ln(f'M{x} {G} L{x} {G-140}', '#7A5A36', 10) + el(x, G - 170, 60, 50, '#5EA654') for x in (672, 1248))
open('svg/scene_street.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{street}</svg>')
hall = rr(0, 0, W, G, 0, '#F2E6D4')
for x in range(0, W, 120): hall += rr(x + 54, 0, 12, G, 0, '#EADBC4')
hall += rr(0, G - 120, W, 120, 0, '#D9C4A4') + rr(0, G - 128, W, 10, 0, '#B8986E')
hall += rr(0, G, W, H - G, 0, '#B98545') + ''.join(ln(f'M0 {y} L{W} {y}', '#A8743A', 4, .5) for y in range(G + 50, H, 55))
hall += pa(f'M300 {H} L700 {G + 40} L1300 {G + 40} L1500 {H} Z', '#C9503F') + pa(f'M380 {H} L730 {G + 60} L1270 {G + 60} L1420 {H} Z', '#E3B04A', .5)
hall += rr(240, 260, 220, 170, 10, '#B98545') + rr(256, 276, 188, 138, 6, '#BFE0F2') + pa('M256 414 L330 330 L380 380 L420 340 L444 414 Z', '#7FAE5A')
hall += rr(760, 230, 160, 200, 10, '#B98545') + rr(776, 246, 128, 168, 6, '#FBE7B5') + ci(840, 330, 40, '#E8843A')
hall += rr(160, G - 200, 260, 24, 6, '#8A5A34') + rr(180, G - 176, 18, 176, 4, '#8A5A34') + rr(382, G - 176, 18, 176, 4, '#8A5A34') + rr(250, G - 290, 80, 90, 20, '#5E8AD9') + ''.join(el(290 + dx, G - 310, 22, 16, c) for dx, c in ((-24, '#E86A7A'), (0, '#F2B93A'), (24, '#E86A7A')))
hall += ln('M1200 0 L1200 120', '#8A5A34', 4) + pa('M1150 120 L1250 120 L1230 190 L1170 190 Z', '#F2B93A') + el(1200, 200, 30, 10, '#FFF4D6', 0, .8)
open('svg/scene_hallway.svg', 'w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{hall}</svg>')
print('ok')
