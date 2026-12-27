# Signs in nature redraw (December 2026)

- `signs.py` draws 37 of the 38 pictures of `art/` with `kit.py`, `things.py` and a few helpers from `gates.py`.
  `glow-round.webp` was kept as it was. It writes SVGs to `new/svg/` under the folder it runs in (make
  `new/svg/icons/` and `new/svg/tools/` first).
- They replace the drawings of `../placeholders.py`: running that old script brings the old art back.
- `page.mjs` takes the pictures of the SVGs with Chrome at their own sizes, see-through (`,t`); only `space` is solid.
  Then `cwebp -q 90` into `art/`, `upload-activity-art.mjs signs-in-nature`, and seed the activity.
- What the app counts on: the holes of the garden bed at x 1920, 2088 and 2256, y 948 of the landscape; the mountains
  and their stripes, the grey and the coloured flowers and birds, and the dry and the green field share one shape,
  because the app fades one over the other; the stars keep clear of the mountains, clouds, birds and moon.
- The app stretches the mountains, the plants and the landscape, so judge them at their places on the screen.
