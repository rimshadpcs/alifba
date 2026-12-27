# Draws the ten pages of "Holy places" into this folder. Each page is in its own file, {page}_page.py, built from
# draw_lib.py and shapes.py. Soft, cute shapes, big enough for small fingers; the sacred colours locked. No people,
# faces or words.
#
#   python3 -B draw.py              every page (needs shapely; -B keeps Python's cache folder out of content/)
#   python3 -B draw.py qiblatayn    just the pages named
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from al_aqsa_page import al_aqsa  # noqa: E402
from blue_mosque_page import blue_mosque  # noqa: E402
from djenne_page import djenne  # noqa: E402
from hassan_ii_page import hassan_ii  # noqa: E402
from kaaba_page import kaaba  # noqa: E402
from madinah_page import madinah  # noqa: E402
from putra_page import putra  # noqa: E402
from qiblatayn_page import qiblatayn  # noqa: E402
from quba_page import quba  # noqa: E402
from sheikh_zayed_page import sheikh_zayed  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
PAGES = {'kaaba': kaaba, 'madinah': madinah, 'al-aqsa': al_aqsa, 'quba': quba, 'qiblatayn': qiblatayn,
         'blue-mosque': blue_mosque, 'djenne': djenne, 'sheikh-zayed': sheikh_zayed, 'putra': putra, 'hassan-ii': hassan_ii}

if __name__ == '__main__':
    for name, draw in PAGES.items():
        if sys.argv[1:] and name not in sys.argv[1:]:
            continue
        with open(os.path.join(HERE, f'{name}.svg'), 'w') as f:
            f.write(draw().svg())
        print('wrote', name)
