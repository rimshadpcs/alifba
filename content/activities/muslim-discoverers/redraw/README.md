# Muslim discoverers: the redraw of 2026-12-25

All 67 pictures in `art/` and `scenes/city.webp`, same names and sizes as before.

- `people.py`: the 11 discoverers, townsfolk, the traveller, the patients (writes `new/svg`).
- `street.py`: the street, plot, scaffold, boat, camel. `buildings.py`: the 11 buildings. Both drawn by `draw.py`.
- `pieces.py` and `maps.py`: the mini games' pieces and two maps. Both drawn by `draw3.py`.
- `kit.py`, `things.py`, `sea.py`, `gates.py`, `night.py`: shared shapes.
- `export.sh name...` turns an SVG into its webp; `page.mjs` takes the pictures with Chrome.
- `mock2.py`, `mock3.py`: the street and the mini games put together with the apps' own numbers.

To redraw one: make `new/svg`, `new/art`, `new/scenes` and `png` here, run its script, then `export.sh`.
The spots the apps draw on (beam, steam, flag, hooks, map stops, flask beak) are named in the comments.
The near trees on the street stay below 60% of the height, so the app's boat has a clear river.
