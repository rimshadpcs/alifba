# Wonders of water redraw (December 2026)

- `scenes.py` draws the six places of the route (3840 x 1080), `sprites.py` the 54 small pictures (512 x 512), with
  `kit.py`, `things.py` and `sea.py` (corals, kelp, shells, cliffs). They write SVGs to `new/scenes/` and `new/svg/`
  under the folder they run in (make both first).
- They replace the drawings of `sprites/scenes.py` and `sprites/art.py`: running those old scripts brings the old art back.
- `page.mjs` takes the pictures of the SVGs with Chrome: places 3840 x 1080 (then `cwebp -q 90`, uploaded with
  `upload-activity-art.mjs wonders-of-water --from <folder holding scenes/>`), the rest 384 x 384, see-through. A small
  picture must sit in a page as an `<img>` 384 wide: opening its SVG straight at 384 x 384 crops it.
- What the app counts on: the waterline at y 486 in every place, and each place repeating without a join. In the small
  pictures the shore things stand at y 470, the springs start at (205,440), fish face right, the boat floats at y 338.
- Open sand is kept in the reef where the pearls land on phones and tablets. The fisherman has no face.
