# Amazing Quran redraw (December 2026)

- `quran.py` draws all 23 pictures of `art/` with the parts in `kit.py`, `things.py`, `sea.py`, `gates.py` and `signs.py`. It
  writes SVGs to `new/svg/` under the folder it runs in.
- `export.sh name...` takes their pictures with Chrome (`page.mjs`) at their own sizes, a few at a time, and makes the WebP
  files in `new/`. Copy them to `art/`, then `upload-activity-art.mjs amazing-quran` and seed.
- They replace the drawings of `../placeholders.py`: running that old script brings the old art back.
- What the app counts on: every file name and size; the room's edges in the colours of the bands the app paints round it; the
  globe's 13 light points on land and its two side edges meeting, as it turns.
