# Play games: the redraw of 2026-12-25

The 55 memory cards (`memory-masjid`, `-hajj`, `-zoo`, `-water`, `-ramadan`) and `match-prophets/art/name_card_bg`,
same names and sizes as before. These took the place of what each game's `placeholders.py` makes: running that again
would overwrite the new pictures.

- `masjid.py`, `hajj.py`, `zoo.py`, `ramadan.py`, `water.py`: the card fronts, one file per game.
- `backs.py`: the five card backs and the name card.
- `base.py`: the tile, and `use()`, which puts in a drawing from `lib/`: ones already approved for the Quran zoo,
  Wonders of water and Sunnah kitchen activities, so the same animal looks the same everywhere.
- The other `.py` files: shapes shared with the other redraws.
- `export.sh`: draws all 56 (in a copy of this folder) into `new/art/`. `sheets.py`: the now-and-new sheets.

Then copy into each game's `art/`, and from `scripts/content-seed`: `upload-activity-art.mjs <game>`, `seed-games.mjs --production`.
