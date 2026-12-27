# My amazing body redraw (December 2026)

- `body.py` draws all 31 pictures (30 of `art/` and `scenes/room`); the boy, girl and skeletons are in `kids.py`, shared parts in
  `kit.py`, `things.py`, `sea.py` and `gates.py`. It writes SVGs to `new/svg/` and their sizes to `size.json` under the folder it
  runs in (make `new/svg/` and `png/` first).
- `export.sh name...` takes their pictures with Chrome (`page.mjs`), a few at a time, and makes the WebP files in `new/`.
- To publish: put them in one folder as `art/` and `scenes/`, then `upload-activity-art.mjs my-amazing-body --from <that folder>`
  (without `--from` the room is left out), and seed.
- `mock.py` makes phone-size mock-ups with the app's own numbers.
- They replace the drawings of `../placeholders.py`: running that old script brings the old art back.
- What the app counts on: the explorer's box is 400 x 800 with the eyes at (176, 132) and (224, 132), no bigger than the app's
  eyelids (31 x 20); the skin layer is white, tinted by the app; the skeleton lines up with the explorer; the room's sides are
  plain wall `#FCE9EC` and floor `#F6D3DA` from 80%; the colour scene's things stay on the spots in the app's code; the plate is
  three upright thirds; the pillow's middle is at (0.19, 0.5) of the bed.
- The mouth is a closed smile because the same face sleeps in the bed, and the faint line under each eye is its closed lid.
- `bed` and `skeleton` are older names the app no longer shows, redrawn all the same.
