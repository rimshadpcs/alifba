# Night sky redraw (December 2026)

- `night.py` draws all 22 pictures (21 of `art/` and `scenes/night-panorama`) with the parts in `kit.py`, `things.py`, `sea.py`
  and `gates.py`. It writes SVGs to `new/svg/` and their sizes to `size.json` under the folder it runs in (make `new/svg/` and
  `png/` first).
- `export.sh name...` takes their pictures with Chrome (`page.mjs`), a few at a time, and makes the WebP files in `new/`.
- To publish: put them in one folder as `art/` and `scenes/`, then `upload-activity-art.mjs night-sky --from <that folder>`
  (without `--from` the panorama is left out), and seed.
- `mock.py` makes phone-size mock-ups with the app's own numbers.
- They replace the drawings of `../placeholders.py`: running that old script brings the old art back.
- What the app counts on: the town's two pictures have the same outline; the panorama is empty between x 2394 and 3366, where
  the app puts the town; the finale's sand starts at 0.40 of the height and the gate's foot is at 0.42; the telescope is open
  inside a radius of 160; the planets stay within 65 of their middle, clear of the names under them; the clock's face is pale,
  as the app draws a dark hand on it.
- No people: the camels carry packs, and nobody is on the ship.
