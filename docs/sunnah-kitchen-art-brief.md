# Sunnah kitchen: art brief for Grandma's room

One picture: Grandma's room, where the child takes her bowl of talbina. The apps load it from Storage
(`activities/sunnah-kitchen/v1/scenes/grandma-room.webp`), so a new picture shows up without a new app build. A drawn
stand-in is live until a painted one arrives (`content/activities/sunnah-kitchen/room/placeholders.py`). A painted one
goes in with `content/activities/sunnah-kitchen/room/install-art.py <picture>`, which crops it to 16:9 and sizes it,
and is then uploaded with `upload-activity-art.mjs sunnah-kitchen --from content/activities/sunnah-kitchen/room/art`.

## The style

> Children's picture-book illustration, flat soft pastel colours with a gentle dark outline, rounded friendly shapes,
> warm and cosy, clean and simple, no texture noise, no text, no watermark. Matches a calm Islamic children's learning app.

## Grandma's room (16:9, 1920 x 1080)

> [style] A cosy, cheerful room for a grandmother in a Muslim home, seen from the front, with no people in it. Pale peach
> wallpaper with small flowers, a warm wooden floor with a round pink rug. On the left, a window with sage curtains, blue
> sky and three potted flowers on the sill; a small shelf with a Quran on a wooden stand (closed, no writing shown). In
> the middle, a framed picture of a calm garden. On the right, a soft pink armchair with a knitted yellow shawl and a
> lavender cushion, and a standing lamp glowing warmly beside it. In front of the armchair, a small round wooden table
> with her glasses and a cup of tea on a saucer, with a clear space in the middle of the tabletop for a bowl.

Where things must be, so the apps' drop spot lands on the table: the **middle of the tabletop at 60 % across and 55 %
down** the picture, the floor from about **74 % down**, and nothing important in the top 12 % (the progress bar) or the
bottom 20 % (the dialog). No people, faces, hands or animals.
