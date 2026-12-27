# The Prophets' trail's other pictures, redrawn 2026-12-25

`animals.py`, `objects.py` and `places.py` draw the 56 pictures; `parts.py` the 22 loose parts of the eight moving toys;
`stages.py` shows each toy at its start, middle and end. The staff, cradle, Quran, spring and armour come from the stickers
(`../../stickers/redraw`). No person or figure, ever: a loaded donkey and a lamb cross the sea, the cradle is empty, the
basket is covered. `export.sh` makes the PNGs (`out/trail_*.png`).

Bundled in both apps: Android `res/drawable-nodpi/trail_*.png`, iOS `Assets.xcassets/ProphetTrail`. The list of sprites and
how the toys' parts move are in TrailPictures.kt and TrailPictures.swift (the same sums); a missing picture falls back to the
old drawing in JourneySprites.
