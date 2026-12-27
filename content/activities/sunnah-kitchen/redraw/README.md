# Sunnah kitchen redraw (December 2026)

- `scenes.py` draws the four rooms (counter, kitchen-home, street, grandma-room), `sprites.py` the food, dishes and
  recipe cards, both with `kit.py`. They replace the same drawings in `sprites/art.py` and `sprites/scenes*.py`:
  running those old scripts brings the old art back.
- The cat is Rumi, the kitten from the garden (`rumi.mjs` draws both pictures from `garden-mock/art.js`). The two
  `kitchen_cat_*.png` here are what both apps use; the `kitchen_cat_*.svg` in `sprites/` (and the cat in `sprites.py`)
  are the old orange cat, no longer used.
