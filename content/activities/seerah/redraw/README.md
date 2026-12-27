# The Seerah's pictures (2026-12-26)

- `seer.py`: the river's 7 lands (valley, night, desert, mountain, green, oasis, plain). Bundled in both apps as
  `land_{land}_{sky|far|front}.webp` beside the Prophets' trail's lands, in the same three layers and units (see
  `../../prophets/scenes/redraw/README.md`), but with the horizon at y 324 so the river (y 400 to 464 at its middle) crosses open ground.
- `seesp.py`: 17 small pictures and the 6 parts of the masjid that builds up. Bundled as `seerah_{name}.png` (Android `drawable-nodpi`,
  iOS `Assets.xcassets/SeerahArt`). 384 x 384; the cloak 760 x 400 (the apps stretch it to its box); masjid cards 800 x 500, its trunk 124 x 656.
- The shared shapes come from the Prophets' trail's and stickers' folders. `zsh build.sh /path/to/new/folder` makes everything again there
  (needs node with Chrome as `page.mjs` does, Pillow and cwebp): `out/*.webp`, `sp/*.png` (add `seerah_` to the names). Copy into both apps.
- The apps draw the river, boat and docks on top: `drawRiverside` in `JourneySail.kt` / `.swift`; the masjid is `drawMasjidPictures` in `TrailPictures.kt` / `.swift`.
