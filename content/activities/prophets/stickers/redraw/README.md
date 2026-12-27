# The Prophets' trail's 25 stickers, redrawn 2026-12-25

`stickers.py` draws them (symbols, places, animals and objects only: no person or figure, ever; the cradle is empty; the
Quran's pages are plain; the scroll has lines, no letters). `base.py` and the rest are shapes shared with the other
redraws; `lib/` holds approved drawings they reuse. `export.sh` makes the PNGs.

Bundled in both apps under their own names: Android `res/drawable-nodpi/sticker_*.png`, iOS
`Assets.xcassets/ProphetStickers`. The list of 25 names is in `SpriteImages` (KitchenSteps.kt) and `KitchenArt`
(KitchenSteps.swift); if a picture is missing, the app falls back to its old drawing in JourneySprites.
