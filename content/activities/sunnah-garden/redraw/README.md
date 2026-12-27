# Sunnah garden redraw (December 2026)

- `scenes.py` draws the four beds as one joined landscape (trees, vines, herbs, field), `sprites.py` the 30 redrawn
  pictures (8 plants, 9 harvests, 5 sprouts, 5 tools, 3 seeds), with `kit.py` and `things.py`. They write SVGs to
  `new/scenes/` and `new/svg/` under the folder they run in (make both first).
- They replace the same drawings in `scenes/generate.py` and in `sprites/` (`generate.py`, `trees.py`, `plants2.py`):
  running those old scripts brings the old art back. The pictures not in `sprites.py` still come from them.
- `page.mjs` takes the pictures of the SVGs with Chrome: beds 1920 x 1080 (then `cwebp -q 90`, uploaded with
  `upload-activity-art.mjs sunnah-garden --from <folder holding scenes/>`), the rest 384 x 384, see-through.
- The beds must join at their sides, and the ground behind the plants' places stays calm so the plants stand out.
