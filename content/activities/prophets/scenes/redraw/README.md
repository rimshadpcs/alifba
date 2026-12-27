# The Prophets' trail's 25 painted lands (2026-12-25)

What a child sees behind the trail. Bundled in both apps as `land_{land}_{sky|far|front}.webp` (Android `drawable-nodpi`,
iOS `Features/Activities/Journey/Lands`) and drawn by `LandPictures.kt` / `LandPictures.swift`; the app still draws the
track, signposts and walker. The older `scenes/*.svg` and their server copies are not used by the apps (`"view": "diorama"`).

- `ch1.py` to `ch4.py`: one function per land, returning (back, front). `land.py`: the shared shapes.
- `python3 -B go.py ch1` (to ch4) writes `svg/`, `zsh export.sh` renders `png/`, `python3 crop.py 0 25` (Pillow, cwebp) trims
  them into `out/`. Copy `out/*` into both apps.
- Units: the screen is 1920 wide, 0 to 1080 high; tablets see -180 to 1260. Sky: x 0 to 1920, y -200 to 640. Far: x -600 to
  1920, foot at y 600. Front: x -600 to 1920, foot at y 1280, solid ground from y 580 down. These numbers are in both apps' code.
- `phone.py` made the review sheets; it needs `way/` and `now/` (renders of the app's own code), which are not kept here.
