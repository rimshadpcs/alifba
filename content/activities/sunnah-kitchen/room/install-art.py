# Puts a painted picture of Grandma's room into art/, ready to upload: made from the prompt in
# docs/sunnah-kitchen-art-brief.md. Cropped to 16:9 from its middle and made 1920 x 1080.
#
#   /usr/bin/python3 install-art.py ~/Downloads/room.png
#   node ../../../../scripts/content-seed/upload-activity-art.mjs sunnah-kitchen --from content/activities/sunnah-kitchen/room/art
#
# The apps load it from Storage, so a new picture shows without a new build.
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))


def room(src):
    im = Image.open(src).convert('RGB')
    target = 16 / 9
    if im.width / im.height > target:
        w = round(im.height * target)
        im = im.crop(((im.width - w) // 2, 0, (im.width - w) // 2 + w, im.height))
    else:
        h = round(im.width / target)
        im = im.crop((0, (im.height - h) // 2, im.width, (im.height - h) // 2 + h))
    path = os.path.join(HERE, 'art', 'scenes', 'grandma-room.webp')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.resize((1920, 1080), Image.LANCZOS).save(path, 'WEBP', quality=88, method=6)
    return path


if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit('Usage: install-art.py <picture>')
    print('wrote', room(sys.argv[1]))
