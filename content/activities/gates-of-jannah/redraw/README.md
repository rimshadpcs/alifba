# Gates of Jannah redraw (December 2026)

**The live pictures are the second look of 2026-12-25.** `gates2.py` draws all 38 (it uses `gates.py` for its parts), then
`gates2_doors.py` draws the 9 closed doors again in each gate's own colour, which is what the owner chose over the pearl doors:
run them in that order. `export.sh name...` turns the SVGs into WebP files in `new/`, a few at a time. The first look, below,
is kept for its measurements and parts.

- `gates.py` draws all 38 pictures of `art/` with `kit.py`, `things.py` and `sea.py`. It writes SVGs to `new/svg/`
  under the folder it runs in (make `new/svg/symbols/` and `new/svg/wudu/` first).
- They replace the drawings of `../placeholders.py`: running that old script brings the old art back.
- `page.mjs` takes the pictures of the SVGs with Chrome at their own sizes: the path 3900 x 900 and the gates
  1200 x 1200 solid; the arch 600 x 840, the signs 300 x 300, the wudu steps 400 x 400 and the star 200 x 200
  see-through (`,t`). Then `cwebp -q 90` into `art/`, and `upload-activity-art.mjs gates-of-jannah`.
- What the app counts on: the doorway of every gate, closed and open, at x 370, y 300, 460 x 700, with a half-round
  top (the app cuts it out and swings its two halves); the doors' feet on the path at 0.86 of its height.
- The wudu steps show only the part being washed, and the face has no features.
