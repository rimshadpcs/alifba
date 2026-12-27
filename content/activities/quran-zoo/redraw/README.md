# Quran zoo redraw (December 2026)

- `scenes.py` draws the five places as one joined landscape (desert, farm, garden, sky, hills), `sprites.py` the 16
  redrawn pictures (13 animals, the palm cover, the trough, the letter), both with `kit.py`. They write SVGs to
  `new/scenes/` and `new/svg/` under the folder they run in (make `new/scenes` and `new/svg` first).
- They replace the same drawings in `scenes/generate.py`, `sprites/generate.py` and `sprites/generate-covers.py`:
  running those old scripts brings the old art back. The animals not in `sprites.py` still come from them.
- `page.mjs` takes the pictures of the SVGs with Chrome: places 1920 x 1080 (then `cwebp -q 90`, uploaded with
  `upload-activity-art.mjs quran-zoo --from <folder holding scenes/>`), animals 384 x 384, see-through.
- The places must join at their sides, and the big trees stand where the branch animals sit (garden x .43,
  sky x .17 and .63).
