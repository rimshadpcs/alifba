"""Renders the 28 picture-letters for both apps, and shapes.json (what each looks like, and how much of the letter's numbers
its square covers, so an app can put the letter exactly behind it).

    python3 export.py [10 11]     (needs Chrome, pillow, cwebp; numbers make only those letters)   then   python3 ../build.py
"""
import json, os, subprocess, sys, tempfile
from PIL import Image
from pictures import PIC, L, HERE, svg
CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'
ANDROID = os.path.join(HERE, '../../../app/src/main/res/drawable-nodpi')
IOS = '/Users/rimshad/Documents/iosApp/Alifba/Alifba/Assets.xcassets/WriteArt'
SIZE = 840
T = tempfile.mkdtemp()
def shot(body, box, size, out):
    open(T + '/a.html', 'w').write(f'<style>body{{margin:0}}svg{{width:{size}px;height:{size}px;display:block}}</style>' + svg(body, box))
    subprocess.run([CHROME, '--headless', '--disable-gpu', '--hide-scrollbars', '--default-background-color=00000000', f'--user-data-dir={T}/c', f'--window-size={size},{size}', f'--screenshot={out}', f'file://{T}/a.html'], check=True, capture_output=True)
looks = json.load(open(HERE + '/looks.json')); only = [int(a) for a in sys.argv[1:]]; data = json.load(open(HERE + '/shapes.json')) if only else [None] * len(PIC)
for n in only or PIC:
    a, b, c, d = L[n]['box']; x, y = (a + c) / 2, (b + d) / 2
    shot(PIC[n], f'{x-350} {y-350} 700 700', 700, T + '/b.png')
    l, t, r, u = Image.open(T + '/b.png').getchannel('A').point(lambda v: 255 if v > 8 else 0).getbbox()
    span = 2 * max(350 - l, 350 - t, r - 350, u - 350) + 12          # a square round the letter's middle that holds the picture
    name = f'write_shape_{n:02d}'; shot(PIC[n], f'{x-span/2} {y-span/2} {span} {span}', SIZE, f'{T}/{name}.png')
    folder = f'{IOS}/{name}.imageset'; os.makedirs(folder, exist_ok=True)
    Image.open(f'{T}/{name}.png').quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE).save(f'{folder}/{name}.png', optimize=True)
    json.dump({'images': [{'filename': name + '.png', 'idiom': 'universal'}], 'info': {'author': 'xcode', 'version': 1}}, open(folder + '/Contents.json', 'w'))
    subprocess.run(['cwebp', '-quiet', '-q', '90', '-alpha_q', '100', f'{T}/{name}.png', '-o', f'{ANDROID}/{name}.webp'], check=True)
    reach = [2 * max(350 - l, r - 350), 2 * max(350 - t, u - 350)]     # its real width and height, both ways from the letter's middle
    data[n-1] = {'shape': looks[n-1], 'span': span, 'reach': reach}; print(n, span, looks[n-1])
json.dump(data, open(HERE + '/shapes.json', 'w'), indent=0)
