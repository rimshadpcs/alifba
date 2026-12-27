# Hajj and Umrah scenes, redrawn 2026-12-25

`hajj.py` draws the 14 Hajj scenes and Umrah's 5 night scenes (`../../../umrah/scenes/night2/`), 1920 x 1080. The rules for
what each scene must leave clear for the app are in the notes of `../hajj_scenes.py`, the older drawing.

1. In a work folder with `new/svg`, `new/day`, `new/night` and `png`: `python3 hajj.py` writes the SVGs.
2. `bash export.sh day-ihram day-tawaf night-ihram ...` makes the WebP files (a few at a time; Chrome gives up after 90 s).
3. Copy `new/day/*.webp` here and `new/night/*.webp` to Umrah's `night2/`.
4. `node upload-activity-art.mjs hajj --from content/activities/hajj` (and umrah), then `seed-activities.mjs --production --only=hajj` (and umrah).

`bottoms.json` holds each scene's bottom colour, which must stay the ground colour the app paints below it on tablets; the top
edge must stay the sky colour it paints above.
