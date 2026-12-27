# Alifba activities: art style guide

Applies to every scene, figure and sprite in the Activities tab, on iOS and Android. Section 7
lists every asset the Hajj journey needs, taken from `content/activities/hajj/hajj.json` (version 3).

## 1. Frame

- Audience: Muslim children aged 5-13. Calm, warm, clear.
- Apps: native SwiftUI and Jetpack Compose, landscape, touch only. No game engine.
- Three kinds of art:

| Kind | Format | Size | Where it lives |
|---|---|---|---|
| Scene | Raster WebP, generated (Gemini) | 1920 x 1080 | Firebase Storage, `activities/hajj/v1/scenes/{stopId}.webp` |
| Figure | SVG | `viewBox="0 0 200 400"` | iOS asset catalog (SVG) and Android VectorDrawable, same name |
| Sprite | SVG | `viewBox="0 0 200 200"` | iOS asset catalog (SVG) and Android VectorDrawable, same name |

## 2. Visual system

| Axis | Rule |
|---|---|
| Shape | Rounded and chunky. Corners are rounded; no sharp spikes, no thin slivers. |
| Outline | None. Shapes are separated by colour and value only. |
| Shading | Flat fills. One lighter and one darker step of a colour is allowed to show form. No gradients, no texture, no noise. |
| Light | From the top-right. Lighter step on the top and right of a form, darker step on the bottom and left. Ground shadows, when used, fall to the bottom-left as one soft flat ellipse. |
| Detail | Low. If a detail disappears at the size it is shown on a small phone, remove it. |
| Text | None. No letters, numbers, calligraphy or signs with writing inside art. All words are native text in the app. |
| Motion | Gentle: eased moves, small pops, soft bounces. No shaking, no flashing. |

### Palette

| Role | Name | Hex |
|---|---|---|
| Ground, desert, warm surfaces | sand | `#F6E7C1` |
| Day sky, calm backgrounds | sky | `#D6ECF8` |
| Night sky, deep shade | night | `#2B3A67` |
| The Kaaba only | Kaaba | `#1F1F24` |
| Interactive and reward items, and the Kaaba's band | gold | `#E8B33A` |
| Plants, grass, fresh things | grass | `#A8D88A` |
| Wooden things, baskets, sandals, the pouch | wood | `#B07A4A` |
| Rock, pillars, pebbles, paving | stone | `#9A958C` |
| Water (deep / light) | water | `#4A7FE0` / `#7FA6EE` |
| Sun and moon | sun/moon | `#F6C445` |
| Ihram cloth, clouds, tents, highlights | white | `#FFFFFF` |

- A lighter or darker step of a palette colour is allowed for form. Any other colour must be
  added to this table before it is used.
- **Gold is only for things the child can touch or earn, and the Kaaba's band.** Figures'
  clothing and scene backgrounds never use gold. The sun and moon use sun/moon, not gold.
- Colour is never the only signal: right, wrong and "touch me" also differ by shape or motion.

## 3. Figures

- Hajj and Umrah's two figures are a boy and a girl with friendly faces (big eyes, brows, a small nose, a smile, rosy
  cheeks), hair, hands and feet, by the owner's request; redrawn on 2026-12-25 by
  `content/activities/hajj/sprites/hajj_kids.py`. The body and each piece of clothing (`hajj_figure_*`, `hajj_wear_*`) are
  separate 320 x 640 pictures of the same box, bundled in both apps. A worn piece must hide all of the everyday clothes
  under it, and the face is drawn the same on the girl and in her headscarf.
- `viewBox="0 0 200 400"`, standing, facing the viewer, feet on the bottom edge, so two figures
  placed side by side line up.
- Figures are generic pilgrims. Prophets, their families and companions are never depicted, in
  any form, including silhouettes, outlines or shadows. Hajar, Ismail and Ibrahim appear in the
  Hajj text; their stories are shown with places and objects only (the well, the hills, the
  Kaaba, the pillars).
- A figure is its own file, never baked into a scene.
- Clothing never uses gold.

**Open: the colour of heads and hands.** The palette has no colour for them. Until one is
chosen, placeholders use a darker step of sand. Decide this before figures are generated.

## 4. Scenes

Hajj's 14 scenes and Umrah's 5 night scenes were redrawn on 2026-12-25 by `content/activities/hajj/scenes/redraw/hajj.py`
(layered mountains, date palms, the Haram's pointed arches, the Kaaba from its corner); the placement rules below still hold.

- 1920 x 1080 WebP, drawn edge to edge, in the same flat style as the vector art (no outlines,
  no gradients, no texture, no text). Generated images drift on exactly these points, so each
  one is checked against this guide before upload.
- The app shows a scene as wide as the screen and centred vertically. Phones wider than 16:9
  lose a strip off the top and bottom (up to about 9 % each on today's phones); tablets show the
  whole image with the app's sky above and sand below. So: keep everything that matters between
  10 % and 90 % of the height, and make the top edge plain sky and the bottom edge plain ground.
- **The bottom third (below 67 % of the height) stays calm**: flat ground, no landmarks, nothing
  the child must see. The dialog, mascot and arrow sit over it.
- The top-left and top-right corners sit under the title and the close button: sky only.
- No people in scenes. Figures are separate files; a generated crowd would bring faces with it.
- No gold in scenes, except the Kaaba's band.
- Nothing interactive is drawn into a scene. Anything the child drags, wears, collects or throws
  is a sprite placed by the app.
- Things the content points at must be where the content says. Positions are fractions of the
  image: (x, y) from the top-left corner. Section 7 gives them per scene.

## 5. Sprites

- One object per file, transparent background, filling its viewBox with a small even margin.
- Readable as a silhouette: a child should name it from its shape alone, at 64 pt on a phone.
- Elements allowed: `path`, `rect`, `circle`, `ellipse`, `polygon`, `g`, with inline hex fills.
  Not allowed: `text`, `image`, `use`, `style`/classes, filters, masks, gradients, strokes used
  as outlines. (Both the Xcode asset catalog and Android VectorDrawables need this subset.)
- Parts the app animates are named groups with stable ids.
- File names are lower snake_case, exactly the names in section 7, the same on both platforms.

## 6. Checks before an asset is approved

1. Against this guide: palette only, no outline, no text, no face, gold only where allowed.
2. On a contact sheet at its real on-screen size over its real background.
3. In the running app on both platforms, in landscape, on a small phone and a large one.

Until an asset passes, the apps draw a placeholder in code that follows this guide, and the
asset stays on the missing list at the end of section 7.

### Redrawing a picture that is already live

Phones keep downloaded pictures by their address, so a picture redrawn under the same name needs a new address.
`upload-activity-art.mjs` raises `artVersion` in the activity's file when it replaces a picture; seed that activity
afterwards (`seed-activities.mjs` or `seed-games.mjs`). Both apps put the number on the end of each picture's address
(`PictureVersions`), so it is downloaded once more. Don't raise `version` for this: it downloads every voice clip again.
For a hosted hub card, raise its `cardArtVersion` by hand. Colouring pages refresh on their own.

## 7. Hajj asset list

### Scenes (14)

All 1920 x 1080 WebP at `activities/hajj/v1/scenes/`. "Must show" positions are the anchors in
hajj.json; the app puts a glowing spot or an object exactly there.

| File | Stop | Must show, and where |
|---|---|---|
| `ihram.webp` | 1 Ihram | The miqat by day. A miqat marker with no writing at (0.20, 0.40); a washing area at (0.50, 0.45); a small masjid at (0.80, 0.38). Clear ground at (0.35, 0.45) and (0.65, 0.45), where the two figures stand. |
| `tawaf.webp` | 2 Tawaf | The courtyard of Masjid al-Haram, the Kaaba centred at (0.50, 0.45), about 20 % of the image height. Black Stone corner at (0.44, 0.50); Maqam Ibrahim at (0.60, 0.58); the low curved wall of Hijr Isma'il at (0.36, 0.40). Open paving all round the Kaaba for the walking track. |
| `zamzam.webp` | 3 Zamzam | A Zamzam drinking fountain at (0.50, 0.45), with room beside it for a cup. |
| `sai.webp` | 4 Sa'i (also shown in stop 12) | The walkway between the two hills. Safa and Marwah are small rocky hills (grey stone, not sand dunes): Safa at (0.12, 0.50), Marwah at (0.88, 0.50), each about 18 % of the scene wide, with the path meeting them part-way up. A straight clear path between them, and the green lights overhead at (0.50, 0.30). Until the art arrives the app draws both hills itself during the walking step; once this scene shows them, that drawing is removed. |
| `trim-umrah.webp` | 5 Trim the hair | A calm place just outside the walkway. Clear ground at (0.35, 0.45) and (0.65, 0.45) for the two figures. |
| `mina.webp` | 6 Mina | The valley of white tents by day. Tents at (0.50, 0.45); a prayer area at (0.25, 0.40); a resting place at (0.75, 0.42). |
| `arafat.webp` | 7 Arafat | The plain of Arafat. Jabal ar-Rahmah at (0.50, 0.35); Masjid Namirah at (0.20, 0.42); an open place at (0.78, 0.42). Open sky at (0.50, 0.15), where the duas are dragged to. |
| `muzdalifah.webp` | 8 Muzdalifah | Night: night sky, moon, stars, open stony ground. Clear ground at (0.80, 0.50) for the pouch, and open ground across the middle for pebbles and rocks. |
| `jamarat-aqabah.webp` | 9 The big Jamarah | Open ground with nothing at (0.50, 0.40): the `pillar_large` sprite is drawn there. Clear ground in front for throwing. |
| `sacrifice.webp` | 10 The sacrifice | A calm Eid morning in Mina; no animals being harmed, no people. Clear ground at (0.25, 0.50), (0.50, 0.50) and (0.75, 0.50) for three baskets. |
| `shave-trim.webp` | 11 Shave or trim | A calm place in Mina. Clear ground at (0.35, 0.45) and (0.65, 0.45) for the two figures. |
| `tawaf-ifadah.webp` | 12 Tawaf al-Ifadah | Same layout as `tawaf.webp`: Kaaba at (0.50, 0.45), Black Stone corner at (0.44, 0.50). May differ in time of day. |
| `days-mina.webp` | 13 Days in Mina | Open ground with nothing at (0.20, 0.45), (0.50, 0.42) and (0.80, 0.40): the three pillar sprites are drawn there, small to big, left to right. |
| `tawaf-wada.webp` | 14 Farewell Tawaf | Same layout as `tawaf.webp`. May differ in time of day (evening suits a farewell). |

### Figures (4)

`viewBox="0 0 200 400"`. Bundled in both apps.

| Name | Used in | What it is |
|---|---|---|
| `man` | ihram-3 (wash), ihram-4 and mina-2 (dress) | A man before ihram, as the base that the izar, rida and sandals go onto. Bare-headed and with nothing over the shoulders, so the cloths read clearly when they go on. |
| `woman` | ihram-3 (wash), ihram-5 (dress) | A woman before she is dressed for ihram, as the base that the long dress, headscarf and shoes go onto. |
| `man_ihram` | trim-2, shave-1 | A man in ihram: white izar and rida, head uncovered, sandals. |
| `woman_ihram` | trim-2, shave-1 | A woman in ihram: long loose dress (any colour except gold), headscarf, shoes, face and hands uncovered. |

Dress slots (proposal, to confirm when the dress step is built): `head`, `shoulders`, `body`,
`waist`, `feet`. Each wearable sprite is drawn so that it sits on the figure when centred on its
slot.

### Sprites (40)

`viewBox="0 0 200 200"`. Bundled in both apps. All of these are touched or carried, so gold
accents are allowed on them, but ihram clothing stays white.

| Name | Used in | Purpose |
|---|---|---|
| `water_jug` | ihram-3 | Dragged to each figure to wash. |
| `nail_clippers` | ihram-3 | Dragged to each figure to trim nails. |
| `izar` | ihram-4, mina-2 | White cloth for the waist. Correct item. |
| `rida` | ihram-4, mina-2 | White cloth for the shoulders. Correct item. Must look different from the izar at a glance (folded differently, or longer). |
| `ihram_sandals` | ihram-4, mina-2 | Simple sandals, top of the foot uncovered. Correct item. |
| `long_dress` | ihram-5 | Long loose dress. Correct item. |
| `headscarf` | ihram-5 | Headscarf. Correct item. |
| `simple_shoes` | ihram-5 | Comfortable shoes. Correct item. |
| `zamzam_cup` | zamzam-2, zamzam-4 | The cup held under the tap to fill, then held again to drink. The water level moves smoothly between empty and full, so the art needs the glass and the water as separate named groups. |
| `scissors` | trim-2, shave-1 | Dragged to each figure. |
| `dua_family` | arafat-5 | "My family": a home with a heart. No people. |
| `dua_heart` | arafat-5 | "Forgiveness": a heart. |
| `dua_door` | arafat-5 | "Jannah": an open door or gate with light. |
| `dua_book` | arafat-5 | "Knowledge": an open book with blank pages. |
| `pebble` | muzdalifah-2 | A small pebble, chickpea-sized. 9 are shown. |
| `rock` | muzdalifah-2 | A big rock, clearly too big next to a pebble. 3 are shown. |
| `tent` | mina-4 | A white Mina tent, pitched, with a dark door flap. The app also needs two more states of it, drawn in code today: folded (a white bundle tied to its pole, before the tap) and lit (the same tent with the doorway glowing warm yellow `#F6C445`). |
| `star` | muzdalifah-2 | A five-pointed star, lit, in sun/moon yellow `#F6C445`. The app also draws a dim state (smaller, pale blue-grey) for before the tap. |
| `miqat_marker` | ihram-2 | The miqat: a boundary sign on a post. No words on it. |
| `wash_area` | ihram-2 | A washing place: a wall with two running taps over a trough. |
| `masjid_small` | ihram-2 | A small white masjid with a green dome, one minaret and an arched door. |
| `black_stone` | tawaf-2 | The Black Stone in its silver frame, close up. |
| `maqam_ibrahim` | tawaf-2 | Maqam Ibrahim: the stone inside its gold and glass case, on a stone base. |
| `hijr_ismail` | tawaf-2 | Hijr Isma'il: a low, curved white wall, open at the front. |
| `hill_safa` | sai-2 | Safa: a small grey rocky hill. |
| `hill_marwah` | sai-2 | Marwah: the same kind of hill; it may be the same drawing. |
| `green_lights` | sai-2 | Two green lamps on posts, glowing. |
| `tents` | mina-5 | A cluster of three white tents. |
| `prayer_mats` | mina-5 | Three prayer mats in a row, each with its arch. |
| `rest_place` | mina-5 | A sleeping mat with a pillow and a blanket. |
| `jabal_rahmah` | arafat-2 | Jabal ar-Rahmah: a rocky hill with the white pillar on top. |
| `masjid_namirah` | arafat-2 | Masjid Namirah: a wide white masjid with two minarets and three domes. |
| `sermon_scroll` | arafat-2 | The Farewell Sermon, shown as an open scroll with lines for its words (no writing). Not a pulpit: the sermon was given from camel-back, and the Prophet ﷺ is never drawn. |
| `pillar_small` | daysmina-2 | The small Jamarah: a plain stone pillar, tall and narrow. Drawn in a `viewBox 0 0 200 400` box like a figure, filling its height. Shown at 60 % of the large one's height. |
| `pillar_medium` | daysmina-2 | The middle Jamarah. Same shape, shown at 80 %. |
| `pillar_large` | jamarah-3, daysmina-2 | The big Jamarah. Same shape, shown at full height (at least 120 pt on a phone). |
| `meat_portion` | sacrifice-2 | A wrapped portion of meat. 3 are shown. |
| `basket_house` | sacrifice-2 | Basket for "Family", marked with a house shape. |
| `basket_heart` | sacrifice-2 | Basket for "Friends", marked with a heart shape. |
| `basket_hands` | sacrifice-2 | Basket for "People in need", marked with two open mitten hands. |

### Needed, but not named in hajj.json

The content refers to these without giving an asset name. Each needs a name, or a decision that
it is part of the scene or drawn in code.

| What | Where | Today |
|---|---|---|
| The lantern | every look-around step | A lit lantern hangs at each spot to find; tapping it reveals the spot's sprite. Navy frame, warm yellow glass `#F6C445`, a white flame. Drawn in code. |
| Pilgrims seen from above | tawaf-4, ifadah-2, wada-2 | Fourteen small pilgrims (a white circle with a head) walk round the Kaaba as the child does. Drawn in code. |
| Green lights | sai-4, ifadah-3 | Two green lamps on posts mark the middle stretch of the walk, from 38 % to 62 % of the way; they glow while the marker is between them. Drawn in code. |
| The Zamzam well and spout | zamzam-2, zamzam-4 | The well of Zamzam stands beside the cup: a round stone wall with a dark mouth (no water showing), under a plain wooden frame (no rope or bucket). While filling, a stone spout runs from it to over the cup, with a blue stream while the cup is held. Drawn in code; as art, the well belongs in the `zamzam.webp` scene at about (0.32, 0.45), left of the cup. |
| Tawaf seen from above | tawaf-4, ifadah-2, wada-2 | The three walk-round-the-Kaaba steps look straight down: pale stone floor filling the screen, rings of paving, the Kaaba as a black square with its gold band in the middle, the Black Stone in one corner. Used by the three tawaf steps and by the tawaf look-around (tawaf-2), which also marks Hijr Isma'il as a curved wall and Maqam Ibrahim as a gold dot. Drawn in code today. As art it would be one more scene (for example `tawaf-top.webp`) with the Kaaba dead centre and nothing else on the floor. |
| Stamps `hajj_umrah` and `little_hajji` | trim-4, wada-4 | Real art, done: postage-stamp pictures with a scalloped cream edge on a transparent background, 512 x 512 PNG, kept in `content/stamps/` and published to Storage at `activities/badges/{stampId}.png` by `seed-stamps.mjs`. In Hajj, `hajj_umrah` is the Kaaba at sunset and `little_hajji` is the Kaaba with the tents and Jabal ar-Rahmah by day. (`umrah_done`, the Kaaba at night, belongs to the Umrah journey; see section 8.) The gold star disc drawn in code shows only until the picture has loaded. |
| The guide (mascot) | Every screen, bottom-left | The app's existing moon character, `moon_progress_thumb`. |
| The pouch | muzdalifah-2, target at (0.80, 0.50) | No sprite name. It reacts when pebbles go in, so it should be a sprite. |
| The Zamzam fountain, the sky | zamzam-2, arafat-5 | No sprite name. Assumed to be part of the scene. |
| Walking marker for tawaf and sa'i | trace steps | Gold footprints, drawn in code. |
| Hotspot spots, ticks, the hint hand | explore steps and hints | Drawn in code. |

### Missing today

The two stamps exist. Nothing else in this list does yet: 14 scenes, 4 figures, 40 sprites. Besides the stamps and the narration, Storage holds only
`activities/hajj/card.svg`. Until the art arrives the apps draw placeholders in code: the scenes
(sky, sand, sun or moon, and a Kaaba on the three tawaf stops), the stamp, the four figures, and
every sprite (a simple drawing for some, a plain white tile with a coloured disc for the rest).

## 8. Umrah asset list

The Umrah journey (`content/activities/umrah/umrah.json`) is the five stops it shares with Hajj
(`content/activities/shared/stops/`): Ihram, Tawaf, Zamzam, Sa'i and Trim the hair. It uses the
same figures and sprites as those stops in Hajj, so it needs no new ones. What it adds is a night
version of each scene and its own stamp.

### Night scenes (5)

Files go in Storage at `activities/umrah/v1/scenes/night/{stopId}.webp`, 1920 x 1080 WebP, like
every scene. For all five: **same composition as the day scene, deep navy night sky (`#2B3A67`),
stars, a crescent moon, warm glowing lights on buildings and walkways.** Everything a step places
by anchor must sit exactly where it does in the day scene.

| File | Stop | Day scene it matches |
|---|---|---|
| `night/ihram.webp` | 1 Ihram | `ihram.webp` |
| `night/tawaf.webp` | 2 Tawaf | `tawaf.webp` |
| `night/zamzam.webp` | 3 Zamzam | `zamzam.webp` |
| `night/sai.webp` | 4 Sa'i | `sai.webp` |
| `night/trim-umrah.webp` | 5 Trim the hair | `trim-umrah.webp` |

None of the five exists yet. Until a night scene is uploaded the journey falls back to the day
scene for that stop, and with no scene at all the apps draw their stand-in with a night sky and
moon. The seed script lists the night scenes still missing each time it runs.

### Stamps

| Stamp | Earned in | Picture |
|---|---|---|
| `umrah_done` | the Umrah journey | The Kaaba at night, with a crescent moon and stars |
| `hajj_umrah` | the Umrah part of the Hajj journey | The Kaaba at sunset |

The two are separate achievements: earning one never gives the other.

## 9. Seerah

The Seerah river journey (`content/activities/seerah/seerah.json`) sails through the life of the
Prophet ﷺ in 14 stops. It has its own art rule, stricter than the rest of this guide.

### Strict art rule

**The Prophet ﷺ is never shown in any form: no figure, no faceless figure, no silhouette, no
light, no glow and no hand.** The same applies to his family, his companions and the angel
Jibril. That covers every scene, sprite, card, stamp and animation of this journey.

- Every stop is told through places, objects, animals and the boat only.
- The faceless figures of section 3 are **not used anywhere in this journey**, not even as
  generic townspeople, because a child would read any figure in these scenes as someone from
  the story.
- Nothing stands in for a person: no empty robe, no footprints leading to a speaker's place, no
  beam of light on a spot where someone would be.
- A check before any Seerah asset is approved: could a child point at something in it and say
  "that's him" or "that's her"? If yes, it is redrawn.

### Scenes (14)

Files go in Storage at `activities/seerah/v1/scenes/{stopId}.webp`: raster WebP, 1920 x 1080.
Every scene is a green riverside seen from above the bank: grass, rocks and the place the stop
is about, **with no sky**. In every scene **the river is visible along the scene**, in the upper
half, and **the bottom third is calm** (the
dialog and the dragged pieces sit there). Hotspots and drag targets are placed by the anchors in
`seerah.json`, so what they point at must be where the anchors are.

| File | Stop | What it shows |
|---|---|---|
| `birth.webp` | 1 Born in Makkah | Old Makkah, the Kaaba in the middle |
| `growing-up.webp` | 2 Growing up | Open desert, a Bedouin camp, grazing land |
| `al-amin.webp` | 3 Al-Amin | The market of Makkah, a caravan road |
| `khadijah.webp` | 4 Marrying Khadijah | A fine house in Makkah, trade goods |
| `black-stone.webp` | 5 The Black Stone | The Kaaba being rebuilt, a cloak laid out |
| `hira.webp` | 6 Cave Hira | The mountain and the mouth of the cave, night |
| `dawah.webp` | 7 Inviting to Islam | Mount Safa above the houses of Makkah |
| `abyssinia.webp` | 8 The just king | The sea, a far green shore |
| `taif.webp` | 9 The Year of Sorrow | The road to Ta'if, gardens on a hill |
| `isra-miraj.webp` | 10 Isra and Mi'raj | Night sky, Masjid al-Aqsa on the horizon |
| `hijrah.webp` | 11 The Hijrah | Cave Thawr, the desert road north |
| `madinah.webp` | 12 Arriving in Madinah | Palm groves, the first masjid going up |
| `fath-makkah.webp` | 13 Back to Makkah | The Kaaba, the city open and calm |
| `farewell.webp` | 14 The Farewell Hajj | The plain of Arafah, Jabal ar-Rahmah |

### One river, all the way

The journey must read as a single river, not a new scene each time. The boat is always moored at
the near dock (14 % of the way across). In a sail step the child drags it to the next dock (86 %),
and then **the whole riverside slides left by the gap between the docks (72 % of the width)**, so
that dock becomes the start and the boat carries on down the same river. For that to work,
**every scene paints its river in exactly this place and repeats sideways**:

- The middle of the river is 40 % of the way down the image, swinging 3 % of the image's height
  either side, one bend for every 72 % of the width, and it is 11 % of the height wide.
- The scene tiles sideways every 72 % of its width: what is at the left edge matches what is
  72 % further on, so the slide ends on the same picture it started from.
- Scenes do not paint docks or the boat; the apps draw them.

### The land changes, the river does not

Each stop names the `land` its river runs through, and the apps draw that land's ground, patches,
rocks, tufts and far-bank landmarks. In the sail that opens a stop, the old land lies left of the
point midway between the docks and the new land right of it, blended over 9 % of the width either
side; the slide then leaves the old land behind.

| `land` | Looks like | Stops |
|---|---|---|
| `valley` | Sand, grey rocky hills, flat-roofed houses, a green strip at the water | Born in Makkah, Al-Amin, Marrying Khadijah, The Black Stone, Inviting to Islam, Back to Makkah |
| `night` | The valley under a navy shade | Isra and Mi'raj |
| `desert` | Pale dunes, tents | Growing up, The Hijrah |
| `mountain` | Darker rock, a cave mouth | Cave Hira |
| `green` | Deep grass, round trees, pink flowers | The just king, The Year of Sorrow |
| `oasis` | Date palms, garden patches, a house | Arriving in Madinah |
| `plain` | Sandy plain, a hill, white tents | The Farewell Hajj |
| (none) | Meadow: grass, grey rocks, yellow flowers | any river journey that names no land |

**The 7 lands are painted (2026-12-26).** They are bundled in both apps like the Prophets' trail's, as
`land_{land}_{sky|far|front}.webp`, and drawn by `LandPictures.kt` / `.swift` in every step. In a sail the sky changes in
place, the far bank goes by at half speed and the ground slides, the two lands melting into each other. Each land has a sky
now, with the horizon at y 324 of 1080. The apps draw the river on top (bank, a line of wet sand, three blues, a few white
glints, darker at night), then the docks and the boat. The meadow is still drawn in code, and so is any land whose picture is
missing. Because of this the 14 server scenes above are not needed. Sources: `content/activities/seerah/redraw/`.

### Sprites (18)

| Sprite | Used in | What it is |
|---|---|---|
| `sheep` | Growing up | A woolly sheep, seen from the side |
| `bedouin_tent` | Growing up | A low desert tent with a dark doorway |
| `cloth_bundle` | Al-Amin | A bundle of cloth tied with a band |
| `spice_sack` | Al-Amin | An open sack heaped with spice |
| `date_basket` | Al-Amin | A woven basket of dates |
| `camel_caravan` | Al-Amin | A loaded camel |
| `tribe_banner` | The Black Stone | A banner on a pole |
| `small_boat` | The just king | A small wooden boat with one sail |
| `cloak` | The Black Stone | A plain brown cloak with cream stripes, held taut by its four corners; the picture is stretched to the step's box. **Nothing lies on it: the Black Stone is not drawn.** |
| `masjid_build` | Arriving in Madinah (backdrop) | Makes the drag step a building step. A pale outline of the masjid stands on the near bank, below the river; the mud-brick wall rises half a course per brick, each palm trunk becomes a pillar, the arched windows light when the walls are whole, and the palm-thatch roof goes on when the pillars are up. No dome or minaret: the first masjid had neither. The first target is the walls, the second the pillars. |
| `kaaba` | Born in Makkah (lantern) | The Kaaba from the side: black cube, gold band and door |
| `bird_flock` | Born in Makkah (lantern) | Small birds over a cloud, for the Year of the Elephant. The army is not drawn |
| `makkan_house` | Born in Makkah (lantern) | A flat-roofed house with lit windows, standing for his family |
| `message_light` | Inviting to Islam (lantern) | A light spreading out, for his message |
| `three_lamps` | Inviting to Islam (lantern) | Three oil lamps, one for each of the first Muslims named |
| `cave` | The Hijrah (lantern) | A plain cave mouth. No web, no nest |
| `food_bundle` | The Hijrah (lantern) | A food bundle tied with a torn strip of belt |
| `kind_home` | The Farewell Hajj (lantern) | A heart over a little house |
| `quran_stand` | The Farewell Hajj (lantern) | An open Quran glowing on its stand |
| `mud_brick` | Arriving in Madinah | A mud brick |
| `palm_trunk` | Arriving in Madinah | A palm trunk |
| `prayer_fajr` | Isra and Mi'raj | The sun just rising in a dawn sky |
| `prayer_dhuhr` | Isra and Mi'raj | The sun high in a bright sky |
| `prayer_asr` | Isra and Mi'raj | The sun partway down the afternoon sky |
| `prayer_maghrib` | Isra and Mi'raj | The sun setting in an orange sky |
| `prayer_isha` | Isra and Mi'raj | A crescent and stars in a night sky |
| `river_boat` | every sail step | The boat the child sails: two sails, no one aboard |
| `river_dock` | every sail step | A wooden jetty seen from above, planks on posts |

### Stamp and card

| Asset | Where | Picture |
|---|---|---|
| `seerah_complete` | `activities/badges/seerah_complete.png` | The river running from the Kaaba to the Green Dome, with the boat on it |
| card | `activities/seerah/card.svg` | The river card bundled in both apps as `journey_seerah` |

### Missing today

- Nothing for the lands or the sprites. 17 pictures are bundled as `seerah_{name}` and the masjid that builds up is made of six
  more (`seerah_masjid_{shade|ghost|walls|lit|trunk|roof}`), drawn by `drawMasjidPictures` (`TrailPictures.kt` / `.swift`): each brick
  uncovers its piece of the wall. The masjid's windows have upright bars only, so that they never make a cross. The other sprites are
  the Prophets' trail's and Hajj's pictures. The old code drawings stay as a fallback.
  `kaaba`, `cave`, `three_lamps`, `message_light` and the rest are shared, so they change in every journey that uses them.
- Nothing for the stamp: `seerah_complete` is in `content/stamps/` and seeded. Its picture has small
  faceless pilgrims in it. That is an agreed exception to the rule above, for the stamp only:
  they are generic pilgrims of today at the Kaaba and the Green Dome, not anyone from the story.

## 10. Prophets' trail

A collection of four chapters (`activities/prophets` lists them; each chapter is its own journey,
`activities/prophets-1` … `prophets-4`). The child walks a dotted trail from one prophet to the
next and collects a sticker at every stop. Only Chapter 1 has content so far.

### Strict art rule

**No prophet is ever shown, in any form: no figure, no faceless figure, no silhouette, no light
standing for him, no hand.** The same holds for the angels, Hawwa, Shaytan, and the prophets'
families and peoples. Every stop is told through **symbols, places, animals and objects only**:
a tree for the garden, the ark, a wind, a she-camel, pillars, homes cut in rock.

- No people in any scene, sprite, sticker, badge or card, however small or far away.
- Animals are fine. Buildings, tools, plants, weather and landscape are fine.
- A footprint on the trail is the walker (the child), never a prophet.
- If a moment can't be told without a figure, tell it in words and show the place.

### The 25 stickers (redrawn 2026-12-25)

Every `sticker_*` in the four chapters below is now a bundled picture, 384 × 384, a small scene in a gold ring (Android
`drawable-nodpi`, iOS `ProphetStickers`), no longer drawn in code; "Prophets and their signs" and "Prophets in order"
show the same ones. Sources and a README: `content/activities/prophets/stickers/redraw/`. They count as real art, so
the "Missing" notes below no longer mean them. Read at 44 points: one big object, a sky that stands off from it.

### The trail's other pictures (redrawn 2026-12-25)

Everything dragged, tapped, carrying the child or standing beside the way is now a bundled picture in the stickers' style,
`trail_{name}` (Android `drawable-nodpi`, iOS `ProphetTrail`; 384 × 384, the toys' parts 512 × 512), wherever its sprite is
used, so the lantern, signpost, footsteps, houses, tents, trees and hills change in Seerah and the other journeys too. The
list is `trailPictures` in TrailPictures.kt / .swift; with a picture missing, the old drawing in JourneySprites shows.

The eight toys (`scales`, `chain`, `anthill`, `kaaba_build`, `camel_drink`, `storehouse_fill`, `cup_fill`, `star_rise`) are
put together from loose parts by `drawToyPictures`, moving as they did; new here: as the last ring goes in, Dawud's rings
become part of the finished armour. Still drawn in code: the river, the sea that opens, the flood, the family tree's
branches, glows. Sources: `content/activities/prophets/trail/redraw/`.

### The trail's 25 lands (painted 2026-12-25)

All four chapters are `"view": "diorama"`, so their scene pictures (the "Scenes" sections below, on the server) are not
loaded. Behind the trail is the stop's `land`: a painted picture in three layers, `land_{land}_{sky|far|front}.webp`,
bundled in both apps and drawn by `drawLandPictures` in LandPictures.kt / .swift, called from `drawRiverside`. On a walk the
sky changes in place, the far hills go by at half speed and the ground slides, the two lands melting into each other half-way.
The apps draw the track, signposts and walker on top. With a picture missing, the land is drawn in
code as before. Only the last three lands are kept in memory; the next stop's is unpacked while the child plays this one.

- A land never shows what its stop's steps show or build: no finished ark, she-camel, Kaaba, spring, star, sea or whale.
- 'Isa's land is only date palms, a stream, bushes and low sand hills, with no symbol of any kind. Muhammad's ﷺ is calm
  green country with palms and a soft sunrise: no building and no figure. No people in any land.
- Big things stay clear of the two signposts (x 200 to 330 and 1580 to 1720) and of the title (y 165 to 225 in the middle).
- Sources, sizes and how to make them again: `content/activities/prophets/scenes/redraw/README.md`.

### Scenes (5, Chapter 1)

`activities/prophets-1/v1/scenes/{stopId}.webp`, 16:9. Until a scene is in Storage the apps draw
the trail side described below, in the stop's `land`.

| File | Stop | What it shows | Land drawn meanwhile |
|---|---|---|---|
| `adam.webp` | Adam | A garden: trees, water, a bird, a far mountain | `green` |
| `idris.webp` | Idris | A high, quiet place under a star | `mountain` |
| `nuh.webp` | Nuh | Open land where the ark is built, then water | meadow |
| `hud.webp` | Hud | A desert city of tall pillars and towers | `desert` |
| `salih.webp` | Salih | Rock homes cut into cliffs, a well | `valley` |

### The trail and the walker

A trail journey (`"theme": "trail"`) is the Seerah river on land, and follows the same rules for
where the way runs (section 9, "One river, all the way"): the middle of the trail is 40 % of the
way down the image, with one bend for every 72 % of the width.

- **The trail path**: a sandy track 7.5 % of the image's height wide (`#F4E7C6`, with a soft
  brown edge), and a dotted brown line (`#B07A4A`) down its middle. Drawn in code.
- **`trail_sign`**: a wooden signpost beside the track where each stop is (the river's docks).
- **`footsteps`**: the walker, two sandals on a cream disc with a gold ring. In a
  `walk` step the child drags it along the trail to the next signpost; the walked part turns gold.
  There is no age badge.

### Sprites

| Name | Used in | Notes |
|---|---|---|
| `sticker_tree` | Adam's sticker | The tree in the garden, in a gold ring |
| `sticker_star_mountain` | Idris's sticker | A star over a high place |
| `sticker_ark` | Nuh's sticker | The ark |
| `sticker_wind` | Hud's sticker | The strong wind |
| `sticker_she_camel` | Salih's sticker | The she-camel |
| `wood_plank` | Nuh: build the ark | One plank |
| `ark_frame` | Nuh: build the ark | The hull before its planks, ribs showing |
| `ark` | Nuh: board the animals | The finished ark, a hull with a cabin, no sail |
| `pair_camels`, `pair_sheep`, `pair_lions`, `pair_birds`, `pair_elephants` | Nuh: board the animals | Two of each. The lions are a lioness (no mane) and a lion |
| `water_bucket` | Salih: water for the she-camel | A wooden bucket of water |
| `she_camel` | Salih | A camel with no saddle |
| `trail_sign`, `footsteps` | every walk step | See above |
| `sun`, `pond`, `tall_pillars`, `tower`, `rock_homes` | the look-around steps | What a lantern turns into. `sun` is drawn with the Seerah `message_light` |

Reused from earlier journeys for the lanterns: `round_tree`, `bird_flock`, `hill_safa`,
`tribe_banner`, `zamzam_well`.

### Chapter 2: Ibrahim's family

The same strict rule: no prophet, angel, family member or person in any form. **The guests in
the Ishaq stop are shown only through the table and the food; the brothers in the Yusuf stop only
through the well and the storehouse.** Sarah, Hajar and the king of Egypt are told in words only.

Scenes (6), `activities/prophets-2/v1/scenes/{stopId}.webp`:

| File | Stop | What it shows | Land drawn meanwhile |
|---|---|---|---|
| `ibrahim.webp` | Ibrahim | An open plain under a wide sky | `plain` |
| `lut.webp` | Lut | A town at night and far hills | `night` |
| `ismail.webp` | Ismail | The valley of Makkah | `valley` |
| `ishaq.webp` | Ishaq | A green place, a tent, a table laid | `green` |
| `yaqub.webp` | Ya'qub | A meadow with a great tree | meadow |
| `yusuf.webp` | Yusuf | Desert, a well, Egypt's storehouses | `desert` |

Sprites:

| Name | Used in | Notes |
|---|---|---|
| `sticker_cool_fire` | Ibrahim's sticker | A blue flame: the fire that turned cool |
| `sticker_lantern` | Lut's sticker | A lantern at night |
| `sticker_kaaba` | Ismail's sticker | The Kaaba |
| `sticker_dish` | Ishaq's sticker | A dish for guests |
| `sticker_family_tree` | Ya'qub's sticker | A branching tree |
| `sticker_well` | Yusuf's sticker | The well |
| `kaaba_stone`, `kaaba_frame` | Ismail: build the Kaaba | A grey stone; the pale outline the stones fill |
| `dish_meat`, `dish_bread`, `dish_water`, `guest_table` | Ishaq: welcome the guests | The food and the low table. No guests are drawn |
| `leaf_name` | Ya'qub: the family tree | A wide green leaf. The apps write the item's name on it; a spot that takes a leaf shows the named leaf and drops its own label |
| `family_branches` | Ya'qub: the family tree (backdrop) | Not a picture: the apps join each spot to the nearest spot on its left with a brown branch |
| `grain_sack`, `storehouse` | Yusuf: store the grain | A tied sack; a domed mud storehouse |
| `lantern_marker` | Lut: leave the town | The marker that travels the line in place of footsteps. Drawn with the lantern |
| `moon`, `eleven_stars` | the look-around steps | With `star` and `sun` from earlier journeys |

The Lut line runs from the stop's own `anchors` ("town" at 15 %, 50 %; "hills" at 85 %, 45 %).
A line with a marker is a plain path: no green lights, and each end is drawn as its anchor's
sprite (`makkan_house` for the town, `hill_safa` for the hills).

Missing as real art: the 6 scenes and all 18 sprites above.

### Chapter 3: Patience and power

The same strict rule: no prophet, angel, family member, Pharaoh, army or person in any form.
**Pharaoh's palace is shown only as a building. The army is shown only as distant dust or
banners. The jinn are not shown at all.** The baby in the basket is not drawn: the basket has a
cloth over it. Jalut, Asiyah and the golden calf are told in words only.

Scenes (7), `activities/prophets-3/v1/scenes/{stopId}.webp`. A first set, drawn as flat vector
art from `content/activities/prophets/scenes/generate.py`, is in Storage; painted art replaces
it file for file. Each shows only the land: the apps draw the trail, signposts and walker on top.

| File | Stop | What it shows | Land drawn on the walk |
|---|---|---|---|
| `ayyub.webp` | Ayyub | Soft green country, a tree and a lone tent. No spring: it bursts out in the step | `spring` |
| `shuayb.webp` | Shu'ayb | The market of Madyan: stalls, houses, palms | `madyan` |
| `musa.webp` | Musa | Pale sand, palms, reeds and far pyramids. No river or sea: the steps draw them | `egypt` |
| `harun.webp` | Harun | Brown-grey country under Mount Tur, with tents | `tur` |
| `dhul-kifl.webp` | Dhul-Kifl | Quiet khaki hills, purple flowers | `steppe` |
| `dawud.webp` | Dawud | Green hills, snowy mountains, birds | `highland` |
| `sulayman.webp` | Sulayman | A warm valley dotted with ant hills | `antvalley` |

Sprites:

| Name | Used in | Notes |
|---|---|---|
| `sticker_spring` | Ayyub's sticker | Water welling up |
| `sticker_scales` | Shu'ayb's sticker | A balance |
| `sticker_staff` | Musa's sticker | A wooden staff |
| `sticker_two_stars` | Harun's sticker | Two stars together |
| `sticker_hourglass` | Dhul-Kifl's sticker | An hourglass |
| `sticker_armour` | Dawud's sticker | A mail shirt |
| `sticker_crown` | Sulayman's sticker | A crown |
| `clay_cup` | Ayyub: drink from the spring | A clay cup with a handle |
| `spring` | Ayyub: the ground, once tapped; the cup's target | Water welling up into a pool |
| `scale_weight`, `scale_weight_hollow`, `balance_scale` | Shu'ayb: balance the scales | A solid weight; a pale trick weight with a hole; the balance |
| `basket_marker` | Musa: down the river | The marker that travels the line. A woven basket with a cloth over it; no baby is drawn |
| `palace` | Musa: the end of the river | Two towers and a wide wall. A building only |
| `staff` | Musa: the sea | What the lantern turns into once the sea has split |
| `iron_ring`, `armour_frame` | Dawud: link the rings | One ring; the pale outline the rings fill |
| `ant`, `ant_nest` | Sulayman: the ants | An ant from the side; an ant hill with a dark doorway |
| `mountain`, `bird_flock` | Dawud: the look-around | Drawn with the rock hill and the bird flock from earlier journeys |

Musa's stop carries its own `anchors`: "home" (10 %, 50 %), "palace" (85 %, 45 %), "shore"
(10 %, 55 %) and "far-shore" (90 %, 55 %).

- **The river (musa-3).** A trace line with `"backdrop": "river"`: the apps draw a river from
  one anchor to the other under the line, and the basket travels it. As art, the river belongs
  in a scene of its own for this step.
- **The sea splits (musa-7).** A look-around step with `"effect": "sea_split"`: the sea lies
  across the scene, whole. Tapping the staff opens it over 1.6 seconds, two walls of water
  standing apart with a dry path between, and only then does the text show. Drawn in code as
  flat shapes: deep blue water, a darker band for each wall, foam along its far edge, sand for
  the path.
- **The dry path (musa-8).** A trace line with `"backdrop": "split_sea"`: the same sea, open,
  with the default footsteps walking the path.

**Who crosses the sea (changed 2026-12-25).** In musa-8 the marker that crosses the dry path is `people_marker`: a donkey
loaded with bundles and a small sheep, standing for the travellers. The owner chose them in place of the three robed walkers
of 15 Nov 2026, so no people are drawn anywhere in the trail. (The three walkers are still the fallback drawing in code.)

In musa-7 and musa-8 the sea fills the whole screen, over the land and the sky, with a strip of
shore down each side; the staff and the dry path are in the middle of the screen.

Missing as real art: painted versions of the 7 scenes, and all the sprites above.

### Chapter 4: The last prophets

The same strict rule, with extra care: no prophet, angel, Maryam or any person in any form.
**'Isa's stop is told only through the date palm, the stream, the cradle and the clay bird.
The cradle is empty: a blanket, nobody in it. No cross and no other religious symbol of any kind
in the 'Isa scene. The Muhammad ﷺ stop shows only the open Quran and a calm scene.** The idol
Ba'l is not drawn. Yunus is not drawn inside the whale or on the shore.

Scenes (7), `activities/prophets-4/v1/scenes/{stopId}.webp`. A first set, drawn as flat vector
art from `content/activities/prophets/scenes/generate.py`, is in Storage; painted art replaces
it file for file. Each shows only the land: the apps draw the trail, signposts and walker on top.

| File | Stop | What it shows | Land drawn on the walk |
|---|---|---|---|
| `ilyas.webp` | Ilyas | Tan hill country, houses and trees | `ridge` |
| `al-yasa.webp` | Al-Yasa' | Lavender hills at dusk, gold stars at the top right, where his star joins them | `starfield` |
| `yunus.webp` | Yunus | The sea along the top with a ship, a sandy shore, and a bay in the middle where the whale shows | `coast` |
| `zakariyya.webp` | Zakariyya | A pale stone courtyard, columns, and the arched mihrab with a lamp | `courtyard` |
| `yahya.webp` | Yahya | An olive grove by a stream, white flowers | `olive` |
| `isa.webp` | 'Isa | Date palms, one with dates, and a little stream. Nothing else | `palmgrove` |
| `muhammad.webp` | Muhammad ﷺ | Soft green country, palms and far hills. No building, no figure | `calm` |

Sprites:

| Name | Used in | Notes |
|---|---|---|
| `sticker_lamp` | Ilyas's sticker | A lit oil lamp |
| `sticker_bright_star` | Al-Yasa's sticker | A bright star |
| `sticker_whale` | Yunus's sticker | The whale |
| `sticker_mihrab` | Zakariyya's sticker | An arched niche with a lamp |
| `sticker_scroll` | Yahya's sticker | A scroll |
| `sticker_cradle` | 'Isa's sticker | An empty cradle with a blanket |
| `sticker_quran` | Muhammad's ﷺ sticker | The open Quran on its stand |
| `star_piece` | Al-Yasa': place the star | A gold star. Its target is the `eleven_stars` patch of sky |
| `whale`, `cradle`, `clay_bird` | the look-around steps | Shown from the start, glowing, because the prompt names them ("Tap the whale!") |
| `quran_stand`, `dish_bread` | Muhammad ﷺ and Zakariyya look-arounds | From earlier journeys |

- **Things shown from the start.** A look-around spot with `"shown": true` stands as its own
  sprite, glowing, in place of a lantern.
- **The link button (muhammad-5).** An explain step may carry
  `"link": { "activity", "label" }`: a blue button under the dialog text. It saves the place and
  opens that activity; a premium one opens the paywall for a child without premium. It never
  blocks the arrow.
- **The end of the trail.** The chapter carries `"returnToCollection": true`: after the last
  step it goes straight back to the chapter screen with no completion card. If all four chapter
  badges are earned, the chapter badges fly in from the four corners, meet in a row, then give
  way to the final badge on its card, with twelve gold rays turning behind it.

Missing as real art: painted versions of the 7 scenes, and all the sprites above.

### Badges and card

| File | What |
|---|---|
| `content/stamps/prophets_ch1.png` | Chapter 1, "The first prophets": a tree, the ark and a camel |
| `content/stamps/prophets_ch2.png` | Chapter 2, "Ibrahim's family": the Kaaba and the well of Zamzam. It has small faceless pilgrims in the courtyard, kept as an agreed exception like the Seerah stamp |
| `content/stamps/prophets_ch3.png` | Chapter 3, "Patience and power": a staff, scales and a crown |
| `content/stamps/prophets_ch4.png` | Chapter 4, "The last prophets": a whale, a cradle and the Quran. The cradle has a baby in it; published as it is by the owner's decision (15 Nov 2026), an exception to the art rule above |
| `content/stamps/prophets_complete.png` | Final badge, "Stories of the Prophets" |

### Missing today

Everything above is a drawn placeholder. Still to come as real art:

- 5 scenes: `adam`, `idris`, `nuh`, `hud`, `salih`
- 22 sprites: `sticker_tree`, `sticker_star_mountain`, `sticker_ark`, `sticker_wind`,
  `sticker_she_camel`, `wood_plank`, `ark_frame`, `ark`, `pair_camels`, `pair_sheep`,
  `pair_lions`, `pair_birds`, `pair_elephants`, `water_bucket`, `she_camel`, `trail_sign`,
  `footsteps`, `pond`, `tall_pillars`, `tower`, `rock_homes`, and the trail path itself
- The hub card `activities/prophets/card.svg` has no hosted copy; the apps use the bundled one

## 11. Quran zoo

A safari: five habitats set side by side as one panorama that scrolls sideways, with 22 animals
hidden in it. Content: `content/activities/quran-zoo/quran-zoo.json` (type `safari`).

**Art rules.** No people, figures, faces or hands anywhere, including in what the stories tell:
the prophets, Abraha's army, Adam's sons and the youths of the cave are never shown. Animals
only. The snake is friendly, not scary: round, coiled, with big eyes and no fangs. Insects are
cute and simple.

### Scenes (5)

`activities/quran-zoo/v1/scenes/{habitatId}.webp`, each 16:9 and as tall as the screen. The first set is painted as one continuous landscape and cut into five (`content/activities/quran-zoo/scenes/generate.py`), so there is no seam where habitats meet: a soft sky with no clouds, pale far hills, rolling middle hills and the near ground, with trees, palms, bushes and flowers. They sit
side by side in this order, so the right edge of one should run into the left edge of the next:
the same horizon height (half-way down) and a ground colour that can blend. Until a scene is in
Storage the apps draw its sky, far rises and ground in the habitat's colours, fading into the next
habitat's over the last 14 % of its width.

| File | Habitat | What it shows |
|---|---|---|
| `desert.webp` | Desert | Dunes, rocks and a few palms under a warm sky |
| `farm.webp` | Farm | A field, hay and a fence |
| `garden.webp` | Garden | Flowers, tall grass and leafy branches |
| `sky.webp` | Trees (id `sky`) | Two broad old trees whose crowns hold the hoopoe and the Ababil, more trees behind. No clouds: the birds hide in branches and trees |
| `hills.webp` | Hills | Grey rocky hills, a cave and fallen logs |

Animals are placed by anchors that are fractions of their own habitat's scene, so nothing that
hides an animal should be painted into the scene: covers are their own sprites.

### Sprites

| Kind | Names | Notes |
|---|---|---|
| Animals (22) | `zoo_{id}`: camel, she_camel, elephant, horse, snake, cow, ram, sheep, donkey, bee, ant, spider, fly, gnat, locust, hoopoe, crow, ababil, quail, dog, wolf, termite | Facing right. `zoo_ababil` is a flock of three small birds |
| Album stickers (22) | the content's `sticker` names: `sticker_camel`, `sticker_she_camel_zoo`, `sticker_elephant`, `sticker_horse`, `sticker_snake`, `sticker_cow`, `sticker_ram`, `sticker_sheep`, `sticker_donkey`, `sticker_bee`, `sticker_ant`, `sticker_spider`, `sticker_fly`, `sticker_gnat`, `sticker_locust`, `sticker_hoopoe`, `sticker_crow`, `sticker_ababil`, `sticker_quail`, `sticker_dog`, `sticker_wolf`, `sticker_termite` | The animal in a gold ring |
| Covers (14) | `cover_{hidden}`: dune, rock, palm, hay, fence, bush, flower, grass, branch, leaf, cloud, tree, cave, log | Drawn larger than the animal (28 % of the screen's height against 20 %), so the animal peeks out above it |
| Action props (3) | `zoo_trough`, `ant_nest`, `zoo_letter` | For "water", "march" and "fly" |

In the apps the animal sits behind its cover, raised by 42 % of its own height, with a small
sparkle. Found, the cover slides aside and fades, and the animal stands in the open and bobs.

### Actions

| Action | Animal | What plays in the scene (2.2 s) |
|---|---|---|
| `water` | Camel | A trough appears and the camel dips its head |
| `march` | Ant | Four ants walk across to an ant nest and go in |
| `web` | Spider | A web grows out from a point above the spider |
| `fly` | Hoopoe | The hoopoe flies up and off to the right with a letter, and comes back |
| `dig` | Crow | The crow pecks at the ground and a small dark patch grows |

### Badges

| File | When |
|---|---|
| `content/stamps/zoo_desert.png`, `zoo_farm.png`, `zoo_garden.png`, `zoo_sky.png`, `zoo_hills.png` | Every animal in that habitat is found |
| `content/stamps/quran_zoo_keeper.png` | All 22 are found |

Missing as real art: the 5 scenes, all 61 sprites above, and the 6 badges (stand-ins made from the
placeholder animals).

### Sound

`zoo_ambience.mp3`, bundled in both apps (Android `res/raw`, iOS app bundle): a 40-second seamless
loop of flowing water and bird calls, made in code (`content/activities/quran-zoo/sound/birds.py`
and the ffmpeg steps in its header), so there is no licence to track. It plays while the zoo is
open at a low volume, dips further while a card is open or the intro is showing, and pauses when
the app is in the background.

## 12. Sunnah garden

A garden: four beds set side by side as one panorama, built on the Quran zoo's view, with 14
plants to grow. Content: `content/activities/sunnah-garden/sunnah-garden.json` (type `garden`).
It shares the zoo's top bar (back, bed chips, "N / 14 grown", a harvest basket, start again,
close), album, badges, intro, idle hints, nature sound and the sticker that flies into the album.

**Art rules.** No people, figures, faces or hands: the watering can, seed packet and sun move on
their own. Maryam, Yunus and the Prophet ﷺ in the stories are never shown. The sun has no face.

**Growing.** Each plant starts as an empty plot with its seed packet beside it. Tapping the plot
runs the grow steps, each prompt said in the dialog: drag the seeds from the packet onto the soil;
drag the watering can over the plot until it has watered for 1.2 s (drops fall while it is over the
plot); tap the sun, which shines on the plot for 0.8 s. Then a sprout springs up and gives way to
the grown plant (1.5 s, with a springy overshoot), which stays and sways gently.

**Harvest.** A grown plant with a `harvest` value carries a small icon of it. Tapping it flies it
into the basket in the top bar, and it is kept in progress (`harvest`). Nothing uses it yet: it is
for the Sunnah kitchen, whose pantry stars what was picked here.

**Multiply (wheat).** One grain, then seven stalks fanning out, each ear filling with grains, and a
counter running up to 700, over 3.4 s; then the card shows the action's text.

**The home.** The kitchen's front screen is the room itself, drawn by the apps (a tiled wall over a
wooden floor), not a scene image. Along the floor, spread evenly and shrunk together on narrow
screens: the door, the cupboard, the stove with a pot, the oven, a sleeping cat, the fruit basket
and the bread basket. Each recipe's `place` (`door`, `cupboard`, `stove`, `oven`, `fruit`, `bread`)
says which one it is made from.

The recipes are cooked **in order, one at a time**. Only the next recipe's place works: it wiggles
and twinkles, a white bubble over it shows the dish, and a hand bobs beside it. The other places are
faint; tapping one makes the next place jump and says the invitation again (no error sound). On
coming home the next recipe's `invite` line is said (clip `{recipe}_invite_0`), e.g. "Next, dates
with cucumber. Tap the fruit basket."; a recipe with a `knock` line is introduced by a knock at the
door first (once per visit), then its invite ("Tap the stove to start."). On the wall, a two-row
shelf has a numbered space for every dish (1 to 11): its shadow until cooked, then the dish; the
next space glows gold. Cooked dishes can be tapped to cook them again. Once all 11 are cooked,
every place opens to its recipe cards. Badges decorate the shelf: a lantern (4), a plant (8),
bunting (11). Tapping the cat wakes it for a moment; it is awake while a badge shows. "Start
again" (top bar) empties the shelf and replays the welcome and rules; badges stay.

### Scenes (4)

`activities/sunnah-garden/v1/scenes/{bedId}.webp`, painted as one continuous landscape and cut into
four (`content/activities/sunnah-garden/scenes/generate.py`): `trees.webp` (an orchard),
`vines.webp` (trellis arches along the back), `herbs.webp` (low hedges and a stone path),
`field.webp` (golden strips of wheat). Plants are not painted in: they grow at their anchors.

### Sprites

All 512 x 512, shipped in both apps (Android `drawable-nodpi`, iOS asset catalog `SunnahGarden`),
sources in `content/activities/sunnah-garden/sprites/`.

| Kind | Names |
|---|---|
| Grown plants (14) | `plant_date_palm`, `plant_olive`, `plant_fig`, `plant_pomegranate`, `plant_lote`, `plant_grapes`, `plant_gourd`, `plant_cucumber`, `plant_black_seed`, `plant_mustard`, `plant_ginger`, `plant_basil`, `plant_arak`, `plant_wheat` |
| Seeds (14) | `seed_date`, `seed_olive`, `seed_fig`, `seed_pomegranate`, `seed_lote`, `seed_grape`, `seed_gourd`, `seed_cucumber`, `seed_black`, `seed_mustard`, `seed_ginger`, `seed_basil`, `seed_arak`, `seed_wheat` |
| Sprouts (5) | `sprout_palm`, `sprout_tree`, `sprout_vine`, `sprout_herb`, `sprout_grass` |
| Stickers (14) | the content's `sticker` names (`sticker_date_palm`...). Until they are drawn the album shows the grown plant on a white disc with a gold ring |
| Props (5) | `garden_plot`, `garden_packet`, `garden_can`, `garden_sun`, `garden_basket` |
| Harvest icons (9) | `harvest_dates`, `harvest_olives`, `harvest_figs`, `harvest_pomegranates`, `harvest_grapes`, `harvest_gourd`, `harvest_cucumbers`, `harvest_ginger`, `harvest_wheat` |

Trees grow to 42 % of the screen's height, vines to 32 %, wheat to 30 % and herbs to 26 %.

### Badges

`content/stamps/garden_trees.png`, `garden_vines.png`, `garden_herbs.png`, `garden_field.png` (a bed
is fully grown) and `sunnah_gardener.png` (all 14). Stand-ins made from the plants.

Missing as real art: the 4 scenes, all 61 sprites above, the 14 stickers and the 5 badges.


## 13. Sunnah kitchen

A recipe book of 11 dishes the Prophet ﷺ loved and foods from the Quran. Content:
`content/activities/sunnah-kitchen/sunnah-kitchen.json` (type `kitchen`). Each recipe's steps run in
the journeys' step-runner (same dialog, arrow and layout), then the meal: the dish is served, a tap
takes a bite with "Bismillah", and the after-meal dua is said (in full for the first two recipes
cooked, then "Alhamdulillah" with a "See the full dua" link).

**Art rules.** No people: no faces or hands. In chopping, pouring and stirring the tool moves by itself (the knife, the
jug, the spoon). Grandma is never shown: her room is seen without her (her armchair, shawl, glasses and tea, a window
with flowers, a lamp). The neighbours are doors only. The guests of the guest meal are shown only through the set table.

**Grandma's room** (`scenes/grandma-room.webp`, 1920 x 1080): where the bowl of talbina is taken. Her little round
table's top is at (0.60, 0.55) of the picture, the drop spot's anchor. Drawn by
`content/activities/sunnah-kitchen/room/placeholders.py`; a painted one goes in with `room/install-art.py` (brief:
`docs/sunnah-kitchen-art-brief.md`), then `upload-activity-art.mjs sunnah-kitchen --from
content/activities/sunnah-kitchen/room/art`.

**Kitchen steps.** `wash` (content format 4: an older build shows "Please update Alifba" in place of the kitchen): the
sink, drawn by the apps. A steel basin is set into the counter top against the wall, as wide as the counter's depth
allows (half the screen at most). Behind it a chrome tap stands against the wall, its gooseneck bending over the drain,
with a lever with a blue knob on its column. The item waits on the counter to the left of the sink, with brown spots
of dirt on it, and a folded cream tea towel with blue stripes lies to the right. Three stages, each with its own
line: tap the tap (`intro`) and its lever swings up and the water runs into a little rippling pool round the drain;
drag the item under the water (`scrubText`), which splashes off it and runs down it into the basin. Held there it
comes clean in about 2.6 s, quicker when rubbed to and fro (it rocks as it is rubbed), its dirt fading spot by spot.
Let go too soon and it slides back to the counter. Once clean it sparkles and goes to lie on the towel, and the lever
waits to be tapped down (`offText`: so no water is wasted); the water stops and drains away, then `doneText`. The
cucumber (dates with cucumber) and the gourd (gourd stew) are washed before they are chopped. Apps: `WashStep`,
`SinkLayout`, `drawSink`, `drawTap`, `drawTeaTowel`.

**The basket.** In a drag step at the counter, when everything to drag is an ingredient (a pantry picture,
`food_*`, or the honey dipper), the things wait in a low woven basket standing on the counter at the left, its foot
on the same line as the target beside it. Woven cane in warm tan (#E3B670 with light strips #F2D29A and dark seams
#C08A45), a rolled rim (#B97A36) with twists, a dark inside (#9C6A34) and a little handle at each side. The things
stand in one row inside it, each drawn 84 pt (more on a tall screen) and sunk only by its base, measured from its
picture; with many kinds they huddle closer so the basket keeps 20 pt clear of the target. A thing being dragged
goes over the basket's front. Each kind's name is on a white tag on the front, every other tag lower when the names
are wider than the slots, and it goes once no copy of that kind is left. Finished dishes (Grandma's bowl, the
neighbours' bowls, the guests' roast) are not put in the basket: they wait on **the tray**, a wooden serving tray at
the left (light floor #E2AE6E inside a raised rim #C98A4A, a front edge #A86F3C with a light line, and a tall end wall
at each side with a handle slot). Things stand on it, not in it, with their name tags on the counter just under its
front. At the counter it stands on the target's line; in another room (Grandma's room) on the floor line at the foot
of the free band. A tray that won't fit beside the target is left out, and the things wait as before (the neighbours'
bowls, whose first door is at the left of the street). A step with any finished dish uses the tray. Apps:
`KitchenBasketLayout`, `drawBasketBack`, `drawBasketFront`, `drawTray`.

`chop`: the item on a chopping board lying flat on the counter, cut from its right end leftwards as a
cook slices (the slices move off to the right), with a white dashed line down the food where the next cut goes. A
chef's knife (drawn by the apps, seen from the side: its tip resting on the board left of the cut, the handle up to the
right) waits over it. Dragging down
on the board presses the knife down through the food, following the finger, and a dark cut line grows down the dashed
one; let go too soon and the knife springs back up. At the bottom the cut is made: a crunch, a short buzz, a burst of
bits in the food's colours (green and pale for the cucumber, crumbs for the bread, orange for the gourd, white and
lilac for the onion), and the slice hops away to the right with a little tilt and settles. When the last cut is made,
all the pieces give a hop together (`cuts` pieces, so cuts - 1 drags). `pour`: drag the container's spout (its top
left corner) over the target; it tips 55° and fills it in 1.6 s (honey 3.5 s). **What goes into a pot, bowl, dish or cup.** Nothing goes in whole: dragged to a pot or bowl, a
bottle or jar tips over it and pours (honey in a thin swaying drizzle), a sack tips its grains in
(barley, lentils), and a piece drops in (gourd, meat, onion, bread); the bottle or sack then fades
away. The apps keep what each pot, bowl, dish and cup holds through the recipe and draw it in every
step after (the pour, the stirring, the cooking, a later drag): the first liquid or grains fill it,
a later liquid is a smaller pool on top (the vinegar on the olive oil), water mixes in and lightens
what is there, honey on top is a zigzag drizzle, and pieces sit in it, cut off at the front of the
rim. So the talbina pot shows barley, milk and a honey drizzle while it is stirred and cooked, and
the tharid broth is poured over the bread pieces. Once a soup is cooked (talbina, gourd stew, lentil soup, the neighbours' broth), a pour step
with `"from": "pot"` tips the pot itself over a bowl: the soup pours in its own colour, the pot's
contents go down as the bowl fills, and everything cooked in it (the gourd and meat too) ends up in
the bowl that is then taken to Grandma or the neighbours. This needs content format 3: the kitchen
document carries `"format": 3`, and an older build shows "Please update Alifba" in place of the
kitchen. `cook`: the pot
on the stove (drawn by the apps, with flickering flames) bubbles or the oven window glows for `seconds`, with a gold ring filling. Stirring (`trace` loop
round `pot` with a `marker`): the spoon goes round the pot's mouth either way. A step with its own `scene` (Grandma's room, the neighbours' street) slides in from the right, its things with it, and the counter slides back in from the left after it (0.65 s).

### Scenes (4)

`activities/sunnah-kitchen/v1/scenes/`, 1920 x 1080: `street.webp` (three houses side by side for the neighbours, their doorways at 20 %, 50 % and 80 % across and the ground at 74 % down; the doors are the apps' drop targets), `grandma-room.webp` (Grandma's cosy room, without her: flowered wallpaper, a window with flowers, a framed garden, a Quran on its stand, her pink armchair with a knitted shawl, a glowing lamp, and her little round table with her glasses and tea, its top at 60 % across and 55 % down, where the talbina bowl's drop spot is; the floor at 74 % down) and `hallway.webp` (the hallway to Grandma's room, no longer used); and `kitchen-home.webp` (behind the welcome and the kitchen rules; `kitchen.webp` is the same picture for older builds: patterned tiles, an
arched window showing only sky and sand (no tree), shelves of jars, hanging pans, a wooden counter across the bottom
30 %) and `counter.webp` (the recipes: tiles over a counter that fills the bottom 43 %, where the
board, pot and dishes stand). Sources: `content/activities/sunnah-kitchen/sprites/scenes.py`.

### Sprites

All 512 x 512 with the spout or opening placed as the steps expect (the pot's mouth at 30 % down,
the oven window between 22-78 % across and 38-72 % down, jugs and bottles pouring from the top
left, the knife's blade pointing down, the spoon's bowl at the bottom). Shipped in both apps
(Android `drawable-nodpi`, iOS asset catalog `SunnahKitchen`), sources in
`content/activities/sunnah-kitchen/sprites/` (`art.py`). Kitchen things are stored with a
`kitchen_` prefix (`kitchen_pot`); content names them without it (`pot`).

| Kind | Names |
|---|---|
| Food (20) | `food_dates`, `food_cucumber`, `food_gourd`, `food_olive_oil`, `food_barley`, `food_bread`, `food_milk`, `food_honey`, `food_water`, `food_broth`, `food_meat`, `food_lentils`, `food_onion`, `food_vinegar`, `food_salt`, `food_candy`, and the cut pieces `food_cucumber_slices`, `food_bread_pieces`, `food_gourd_pieces`, `food_onion_chopped` |
| Dishes (12) |  `dish_iftar_dates`, `dish_fresh_dates`, `dish_dates_cucumber`, `dish_talbina`, `dish_tharid`, `dish_gourd_stew`, `dish_oil_vinegar`, `dish_milk`, `dish_honey`, `dish_guest_meal`, `dish_lentil_soup`, `dish_broth` (the soups and porridges have a wooden spoon in the bowl) |
| Recipe cards (11) | `recipe_iftar_dates`, `recipe_dates_cucumber`, `recipe_talbina`, `recipe_tharid`, `recipe_gourd_stew`, `recipe_oil_vinegar`, `recipe_milk`, `recipe_honey`, `recipe_guest_meal`, `recipe_lentil_soup`, `recipe_neighbour_broth` (the dish on a coloured patterned mat) |
| Tableware and tools (11) | `plate`, `pot`, `bowl`, `cup`, `small_dish`, `basket`, `oven`, `guest_table`, `honey_dipper`, `chopping_board`, `knife` |
| Markers and doors (5) | `spoon_marker`, `door_room`, `door_blue`, `door_green`, `door_red` |
| The home (8) | `kitchen_cupboard`, `kitchen_cupboard_open` (the milk, honey, oil and vinegar on its shelves), `kitchen_fruit_basket`, `kitchen_bread_basket`, `kitchen_lantern`, `kitchen_plant`, `kitchen_cat_sleep`, `kitchen_cat_awake` (a ginger cat: an animal, so its face is fine). Sources: `sprites/home_art.py`. The front door is `door_green`. |

### Badges

`content/stamps/little_chef_1.png` (4 recipes), `little_chef_2.png` (8, "Kitchen helper") and
`sunnah_chef.png` (all 11): hand-drawn scalloped stamps with a floating chef's hat, growing from a
plate of dates (4) to a pot with honey (8) to a full table of the dishes (11).

Missing as real art: the 4 scenes and all 69 sprites above (placeholders). The badges are final. `kitchen.webp` is no longer shown by the apps' home (older builds still use it).

## 14. Wonders of water

A boat voyage past 15 wonders of water from the Quran. Content:
`content/activities/wonders-of-water/wonders-of-water.json` (type `voyage`), on the safari's ways
(cards, album, badges, hints, progress at `users/{uid}/activity_progress/wonders-of-water`: `found`,
`boatPosition` 0 to 1, `badges`, `updatedAt`; reopening puts the boat where it was).

**The screen.** Landscape. The route is 14 screen widths long; the six segment scenes are joined end
to end along it, each repeated across its stretch, the next fading in over the last for a third of a
screen. A segment's stretch comes from its wonders: it runs from halfway between its first wonder and
the previous segment's last, to halfway to the next segment's first (the schema checks the wonders
go segment by segment). The waterline is at 45% of the height: sky and shore above, the sea below.
The boat stays 30% of the way across, bobbing and tilting on the waterline, with a little wake while
it moves. Hold the round sail button (bottom right) to sail, easing up to 0.34 screens a second and
easing to a stop when let go; or swipe the water to move either way. The boat can sail back but never
past the start or the end. Top bar: back, the route as a thin line (gold up to the boat) with a dot
for each zone (gold once complete) and the boat on it, the gold "N / 15 found", start again, close.
Bottom: no mascot. The intro sits at the left the first time; "My album" and the sail button at the right. The sail button pulses
when there is nothing left to find on screen. Small fish swim past below the boat all the way.

**Layers.** Each wonder stands at its `position` along the route, its middle at its layer's height
and its size a share of the screen height: sky 22% (24%), shore 36% (24%), far-shore 33% (28%),
horizon 36% (28%), surface 39% (32%), underwater 67% (26%), seabed 85% (22%), deep 74% (26%). An
unfound wonder has a soft gold glow and a gentle pulse, stronger within 0.38 screens of the boat;
whenever the boat is stopped, the next unfound wonder on screen sparkles and a hand taps it (in the
dark, the hand carries the lantern over to it). With nothing left to find on screen, the words "Swipe the
sea, or hold the sail button" show and a hand takes turns of about 3 seconds: swiping the sea from right to
left (a trail of dots ending in an arrow), then pressing and holding the sail button. It shows each visit
until the child sails, then again after `hintAfterSeconds` sitting still.

**Cards and actions.** Tapping a wonder stops the boat and opens its card: the sticker, the title,
"Surah Ar-Rahman · 55:22", the story, the say block (Arabic, transliteration, meaning; tapping it
plays both clips), Listen, the action, and "Add to album" the first time ("Close" after; the sticker
flies into the album). An action plays in the scene, then the card returns with its text:
`tap-bloom` (flowers, a tree, a rabbit and a bird spring up on fresh green), `rain` (grey clouds
gather, rain falls, the land turns green), `springs` (the staff swings down and strikes the rock on
its own; 12 streams pour down to the sea), `tap-flow` (a stream runs from the ground to the sea),
`wind` (swipe: wind lines, the ships lean and glide away), `tap` (a hop with sparkles; the whale
swims a loop and spouts), `split` (swipe: two walls of water rise on the horizon with a dry path
between), `open-shells` (tap 3 shells on the seabed, pearls inside), `two-seas` (the seas are part
of the route itself: around this wonder the sea turns sweet, green-blue, up to a shimmering line of
light with bubbles rising along it, then salty, deep blue, then back to the open sea; the passing
fish never cross the line. `water_two_seas` is just a sweet fish and a salty fish either side of the
line. The action: the line flares and fish from each sea swim up to it and turn back), `follow`
(drag along with the fish; it swims towards the roomier side of the screen and never leaves it, and
only moves on while the finger is with it). Every action that waits for the child has a close button
beside its prompt, back to the card, `lantern` (drag the light to find 3 glowing
creatures in the dark), `ink` (the pen dips into the sea, the sea drains, a page fills with light).

**The deep.** A `dark` segment turns the sea deep navy, almost black (fading in and out over half
a screen at its edges). A lantern hangs from the boat on a rope; dragged about, it lights a circle
20% of the screen height, and only what is inside it can be seen or tapped.

**Art rules.** The fisherman is faceless (a rounded head and body, no eyes, nose or mouth), relaxed,
sitting with his rod over the side; he never catches anything and never reacts. Simple clothes, no
gold. No other people anywhere: Musa, Khidr, Nuh, Yunus, Ayyub and Maryam are never shown. The staff
moves on its own; the sea split shows only water.

### Scenes (6)

`activities/wonders-of-water/v1/scenes/{shore,cliffs,open-sea,reef,deep,sunset}.webp`, 3840 x 1080,
the waterline at 45% (y 486) in every one. Each repeats along its stretch, so its left and right
edges must match: colours change only up and down, and shapes repeat a whole number of times across.
Sources: `content/activities/wonders-of-water/sprites/scenes.py`.

### Sprites

512 x 512, shipped in both apps (Android `drawable-nodpi`, iOS asset catalog `WondersOfWater`),
sources in `content/activities/wonders-of-water/sprites/` (`art.py`).

| Kind | Names |
|---|---|
| The boat (1) | `boat_fisherman` |
| Wonders in the scene (15) | `water_` + the wonder's id: `water_water_life`, `water_rain`, `water_twelve_springs`, `water_maryam_stream`, `water_ayyub_spring`, `water_ships`, `water_ark` (the ark on Mount Judi), `water_sea_split`, `water_fresh_fish`, `water_pearls`, `water_two_seas`, `water_musa_fish`, `water_whale`, `water_deep_dark`, `water_sea_ink` |
| Stickers (15) | `sticker_water_life`, `sticker_rain`, `sticker_twelve_springs`, `sticker_maryam_stream`, `sticker_ayyub_spring`, `sticker_ships`, `sticker_ark_judi`, `sticker_sea_split`, `sticker_fish`, `sticker_pearls`, `sticker_two_seas`, `sticker_musa_fish`, `sticker_whale_water`, `sticker_deep`, `sticker_sea_ink` |
| Props (15) | `water_lantern`, `water_staff`, `water_pen`, `water_page`, `water_shell_closed`, `water_shell_open`, `water_pearl`, `water_ship`, `water_rock`, `water_palm`, `water_ground`, `water_shore`, `water_cloud`, `water_drop`, `water_jelly` |
| Life (8) | `water_fish_1` to `water_fish_4` (ambient fish), `water_flowers`, `water_tree`, `water_rabbit`, `water_bird` |

### Badges

`content/stamps/water_coast.png` (Coast explorer), `water_surface.png` (Sea sailor),
`water_underwater.png` (Reef spotter), `water_deep.png` (Deep sea diver), `water_explorer.png` (all 15).

Missing as real art: the 6 scenes and all the sprites above (placeholders). The 5 badges are the real pictures.

## 15. Cards and pop-ups (every activity)

One card for every find (an animal, a plant, a wonder): `FindCard` on both apps. It is the same card everywhere, in
the activity's colours:

| Activity | Header | Ink | Ring | Album photo |
|---|---|---|---|---|
| Wonders of water | `#CFE8F7` | `#0C447C` | `#9CC9E6` | `#B9DDF3` |
| Sunnah garden | `#DDF0CF` | `#27500A` | `#A9D48A` | `#C6E5B0` |
| Quran zoo | `#F6E3C0` | `#633806` | `#E3C48A` | `#EDCF94` |
| Sunnah kitchen | `#FBE7D3` | `#712B13` | `#EFB98F` | `#F5C3A4` |
| Journeys and Play (the story player) | `#FFF1C7` | `#5C3D00` | `#F2D38A` | `#F5DDA0` |

- The header holds the title and white tags with an icon (a book for the Quran, a quote for a hadith, a star for a
  surah named after it), and a dark round X in the corner.
- The sticker pops out of the top-left corner, tilted -6 degrees, on a white tile with a ring in the activity's colour.
- The story shows a sentence or two at a time (two share a page when together they are at most 150 letters), with
  dots for the pages. A garden tip and a dua each get a page of their own. Tapping the text turns the page.
- The sentence being read is lit up in pale yellow (`#FFEDB8`), and the pages turn with the voice. Each sentence's
  part of the clip follows its length, with a short pause after each.
- A round speaker plays it again from the page shown. There is one big gold button with dark brown words: the action,
  then "Add to album" for a new find. With nothing left to do there is no button, only the X.
- It grows out of what was tapped and shrinks back before it goes.

Pop-ups:
- New badge: the badge at 180 points comes down like a stamp onto soft gold rays turning behind it, its name on a
  white pill, and a gold "Yay!" button.
- Start again: a round picture of what starting again means in the activity's colours (a boat, a leaf, a paw, a
  pan, a turning arrow in the story player), "Keep playing" in blue and "Start again" in warning red (`#E0604A`).
- The kitchen's pantry: the title and its note on the kitchen's band with the dark X, the things on cream tiles ringed
  in the kitchen's colour. It grows in and shrinks away like the cards.

The story player (journeys, the Play games, and cooking a dish in the kitchen) uses the same look in its own
colours: the kitchen's for a recipe, the journeys' gold otherwise.
- The text box at the bottom: white with a 2-point ring in the activity's colour, who is speaking on the coloured band
  at its top, "Tap to continue" with a tapping hand in the band's ink, and a step's link to another activity as the
  big gold button with an arrow. It grows up into place when a stop opens.
- The end card: a gold star on a white tile popping out of the top-left corner with gold rays turning behind it, the
  title on the coloured band with the dark X, what was collected on tags in the activity's colours, then "Play again"
  (white, ringed) and the big gold "Back to activities". It grows in from the middle and shrinks away.

## 16. Albums

`activity_icon_albums` (64 by 64, in the hub icons' style: thick `#2B2622` outline, warm flat colours): a polaroid
with a sunny hill picture and a pink strip of tape over a tilted second photo. It sits on a white "My colouring" pill
just left of the hub's close button, which opens the colouring album straight away (the "My albums" shelf of books
was taken out on 2026-12-25: the garden's gifts are the reward for finishing things).

Three activities with things to find keep an album book: Quran zoo (by habitat), Sunnah garden (by bed) and Wonders
of water (by zone). It opens from the activity's own "My album" button, and tapping a found polaroid opens its card
again. Sunnah kitchen has no album: its wall shelf shows the cooked dishes.

- The book opens flat across the screen, two cream pages (`#FFFBF1`) at a time with a soft shadow down the spine.
  The first page is the title page (the icon, the title, the count and a gold bar of how full the book is). Then
  each group gets pages of six polaroids, three across and two down, starting from the top. If the pages end on
  a left page, a last right page says "More to find!".
- Pages turn with a swipe or the round arrows: the page lifts at the spine and turns over in about half a second,
  showing the next page on its back.
- A polaroid is a white frame with a square picture and the name written under it, tilted a little each way. Found:
  the picture on the activity's album photo colour (section 15), stronger than the cream page so it stands out.
  Not yet: a grey square with a "?".

The colouring album ("My colouring"), in colouring's pink:
- "Add to album" on a colouring page (bottom left, above "next page": the albums' polaroid icon on a white button with
  a small gold plus, faded until something is coloured) keeps a copy of the picture as it is then. The page itself
  carries on, so the child can start it again and keep both. A polaroid of the picture pops up in the middle with
  "Added to your album!" and flies down into the button. The same colours twice in a row say "This picture is already
  in your album."; the album keeps up to 60 pictures.
- Only the colours are kept (users/{uid}/colouring_album/{id}: bookId, pageId, fills, addedAt), and each picture is
  drawn again from its page. A picture taken out offline stays out; one added offline goes up next time.
- The book opens from the hub's "My colouring" button and from the blue "My album" button in each colouring book. It
  counts "N pictures". Its pages hold four wide polaroids, two across, grouped by colouring
  book, oldest first; the title page shows the count with no bar. An empty album's last page says how to fill it.
- A picture can carry a message, typed straight onto its polaroid's white strip ("Tap to write a message", up to 60
  letters, saved a moment after the last change, on the device and in the account as `caption`). The album shows the
  message in place of the page's title, and a picture saved to Photos with a message is a polaroid: a white frame, the
  picture, and the message in the wide strip under it, ready to send as a greeting.
- The parent gate before "Save to Photos" stands upright, as the paywall does; the album turns back to landscape after.
- Tapping a picture shows it big on a slightly tilted polaroid with its page's title, the dark X on its corner,
  "Take out" (white, ringed; asks "Take this picture out?" with "Keep it" and "Take out") and the gold "Save to
  Photos". Saving needs the parent gate first, then the phone's leave to add photos (iOS asks for adding only; Android
  9 and older ask for storage). It saves a 3200 by 1800 PNG (Android: Pictures/Alifba) and says "Saved to Photos".

## 17. Colouring

Pages are made to `docs/colouring-page-format.md`. Calm on purpose: soft colours, a gentle spreading fill, no
timers, and a finished page always looks pretty.

- Hub: a "Colouring" section before "Play: memory & matching", with `activity_icon_colouring` (a paintbrush over a
  splash of colour, in the hub icons' style). One card per colouring book.
- Book screen: the hub's sky, the book's title on a white pill with the icon, "N pages" on a rose pill, the close
  button, and a row of the pages drawn in the child's own colours so far (thicker outlines at that size). A gold tick
  marks a finished page; a lock covers a premium page for a child without premium and opens the paywall.
- Colouring screen: back at the top left with "Start again" under it, a blue "next page" button at the bottom left,
  the page on a warm white card (`#FFFDF7`, 22 corners, soft shadow) as large as fits, and on the right undo and the
  eraser over two columns of round swatches. The chosen swatch is ringed in ink and a little bigger.
- "Start again" is faded until something has been coloured. It asks first with the "Start again?" pop-up in
  colouring's pink (header `#FBE0E6`, ink `#7A2338`, ring `#F2A7B6`) with a paintbrush, "Keep colouring" in blue and
  "Start again" in red. Starting again makes every area white, clears undo, takes off the finished tick and shows the
  whole page, and the account keeps the empty page.
- A tap fills the area under the finger: the new colour spreads from the tap in a circle (0.7 s) with a few soft
  sparkles. The eraser makes an area white again; undo steps back (50 steps). A locked area never changes: the page
  gives a gentle wobble and its note shows in a white bubble at the bottom of the page.
- Pinch to zoom up to 4 times, drag to move; a double-tap shows the whole page again (only while zoomed, so a tap
  always fills at once).

## 18. Bookshelf

Pop-up picture books, read in landscape. A book is `books/{bookId}` in Firestore, made to
`scripts/content-seed/book.schema.mjs` from `content/books/{bookId}/{bookId}.json`, with its pictures in Storage under
its `storagePath` (`books/{bookId}/v{version}/`). Publish with `scripts/content-seed/seed-books.mjs` (`--list`,
`--dry-run`, then no flag). A child's place in a book is `users/{uid}/book_progress/{bookId}`: `lastPage`,
`finished`, `quizResults`, `badge`, `updatedAt`.

The shelf:
- A book card in the hub (type `book`) opens the Bookshelf: the warm wall (`#F6E7D3`), the title pill with the
  bookshelf icon, the close button, and wooden shelves (`#A7744A`, front edge `#7E5232`) with every card of that hub
  section standing on them, cover out, in order. One shelf, or two when there are more than four books on a phone.
- A cover has a darker spine down its left edge and its title on a cream plate edged in gold. A finished book wears a
  gold ribbon (`#E8B33A`) hanging from its top past its bottom, with a V cut in its tail. A premium book shows a small
  white lock to a child without premium, and tapping it opens the paywall. A card that isn't a book yet stands dimmed
  with a "Coming soon" chip and does nothing.
- Tapping a book lifts it into the middle (0.42 s) and swings its cover open on its left edge (0.65 s) onto a cream
  first page, with a soft paper sound; then the reader takes over.

Art rules, for every book:
- No people, faces or hands in book art. Abu Bakr and the Prophet ﷺ are never shown.
- Jannah is shown only through doors, light, gardens, rivers and fruit trees, kept simple and calm. Each gate behind
  its door has its own gentle theme.
- Wudu step tiles use simple icons of water drops and things (a tap, a jug, a cup, a basin), never hands or faces.
- A sign in nature is shown as something to think about, as the Quran describes it, never as "the Quran predicted
  science". Pictures stay true to what we see: the sun and the moon each on their own path, side by side, never the sun
  going round the earth.

Bookshelf → Gates of Jannah is no longer on the shelf: it is now an Explore activity (section 19), made from this
book's words, clips and pictures. The book's document, `books/gates-of-jannah`, and its files stay in Firestore and
Storage for now. Its pictures, which the activity reuses (WebP, in `content/books/gates-of-jannah/art/`; clean
placeholders drawn by `placeholders.py` until the art arrives):

| Picture | File | Size |
|---|---|---|
| Cover: a golden arched gate under stars, the eight small doors in an arc round it | `cover.webp` | 900 × 1200 |
| Intro: a calm garden with a river and fruit trees, warm light over the far hill | `intro.webp` | 1200 × 1200 |
| Abu Bakr page, with no people: the eight gates in a calm arc under a soft sky | `abu-bakr.webp` | 1200 × 1200 |
| Each gate, its door closed, its theme on a plaque over it | `gate-{salah, rayyan, sadaqah, jihad, hajj, kazimin, ayman, dhikr}.webp` | 1200 × 1200 |
| Each gate open: warm light and a little garden with a river behind the door, and its theme | `gate-{…}-open.webp` | 1200 × 1200 |
| All eight gates, closed; and all open, glowing, each with its theme | `all-gates.webp`, `all-gates-open.webp` | 1200 × 1200 |
| Pop-up parts, on a clear background over their page: the row of gates, sparkles, a glow round every gate | `parts/gates_row.webp`, `parts/sparkles.webp`, `parts/gates_glow.webp` | 1200 × 1200 |
| Wudu step icons: a heart with a sparkle (intention), a tap with drops (hands), a cup of water (mouth), three drops (nose), a splash of drops (face), a jug pouring (arms), a wave of drops (head), a basin (feet) | `wudu/{intention, hands, mouth, nose, face, arms, head, feet}.webp` | 400 × 400 |
| The shelf scene: the wall and wooden shelves | drawn in code (`BookshelfScreen`) | |
| The book ribbon | drawn in code (`BookshelfScreen`) | |

Bookshelf → Signs in nature is no longer on the shelf: it is now the Wonder section's sky playground (section 20),
made from this book's words and clips. The book's document, `books/signs-in-nature`, and its files stay in Firestore and
Storage for now. The book's own pictures:

Bookshelf → Signs in nature, pictures (WebP, in `content/books/signs-in-nature/art/`; clean placeholders drawn by
`placeholders.py` until the art arrives). Where things sit has to match the book file (the reveal spots' `x`, `y`) and
the apps (`Tracks`: the orbit loops round (0.29, 0.5) radius 0.18 and (0.74, 0.5) radius 0.15; the arc round
(0.5, 0.8), 0.4 wide and 0.6 tall, with the horizon at about 0.78).

| Picture | File | Size |
|---|---|---|
| Cover: a bright sky with the sun and a cloud, mountains, flowers along the bottom, a few raindrops | `cover.webp` | 900 × 1200 |
| Intro: a soft sky over green land, ready for its parts | `intro.webp` | 1200 × 1200 |
| Intro pop-up parts: the sun (top right), a cloud (top left), a mountain (middle), a row of flowers (front) | `parts/sun.webp`, `parts/cloud.webp`, `parts/mountain.webp`, `parts/flowers.webp` | 1200 × 1200 |
| The sky: a pale sky over the land, a small house with pillars holding its roof, a tree | `sky.webp` | 1200 × 1200 |
| Sky pop-up parts: the sky raised like a great dome over the land, with nothing holding it up; two clouds | `parts/sky_dome.webp`, `parts/clouds.webp` | 1200 × 1200 |
| The sun and the moon: deep blue space with small stars, and room for two loops side by side (the app draws the dashed loops) | `sun-moon.webp` | 1200 × 1200 |
| Orbit sprites: the sun; a crescent moon | `slider/sun-moon/sun.webp`, `slider/sun-moon/moon.webp` | 300 × 300 |
| Night and day: the land only (far hills, a little masjid, trees), with a clear sky so the app's sky colour shows through | `night-day.webp` | 1200 × 1200, clear sky |
| Arc sprite: the sun | `slider/night-day/sun.webp` | 300 × 300 |
| Arc night pictures: a crescent moon high on the right; stars across the sky | `slider/night-day/moon.webp`, `slider/night-day/stars.webp` | 1200 × 1200 |
| Rain: dry, cracked brown ground under three grey clouds (at the spots) | `rain.webp` | 1200 × 1200 |
| Rain reveal parts: grass, a small tree and a flower growing under each cloud | `reveal/plants-left.webp`, `reveal/plants-middle.webp`, `reveal/plants-right.webp` | 1200 × 1200 |
| Clouds: a few small clouds over green land | `clouds.webp` | 1200 × 1200 |
| Clouds pop-up parts: the clouds joined and piled up high; rain falling from them; little balls of hail | `parts/clouds_join.webp`, `parts/rain.webp`, `parts/hail.webp` | 1200 × 1200 |
| Mountains: the earth spread out flat like a bed, a tent held firm by its pegs | `mountains.webp` | 1200 × 1200 |
| Mountains pop-up parts: three mountains rising from the land, left, middle, right | `parts/mountain-1.webp`, `parts/mountain-2.webp`, `parts/mountain-3.webp` | 1200 × 1200 |
| One water: a stream running past a date palm, a lemon tree and a grapevine, none with fruit yet | `one-water.webp` | 1200 × 1200 |
| One water reveal parts: dates on the palm; lemons on the tree; grapes on the vine | `reveal/dates.webp`, `reveal/lemons.webp`, `reveal/grapes.webp` | 1200 × 1200 |
| Colours: the page in plain white and grey: two birds, a striped mountain, a bowl of fruit, flowers | `colours.webp` | 1200 × 1200 |
| Colours reveal parts, each the same thing in full colour in the same place: the fruit; the mountain's white and red stripes; the birds | `reveal/fruit-colours.webp`, `reveal/mountain-stripes.webp`, `reveal/bird-colours.webp` | 1200 × 1200 |
| The dua: an evening sky, the sun setting behind the hills, the first stars | `dua.webp` | 1200 × 1200 |
| The badge "Sign spotter" (`book_signs_nature`) | `content/stamps/book_signs_nature.png` | missing today |

The reader:
- The cover spread: the cover on the left; on the right the title, "Read to me" / "I'll read" (a two-part pill, kept on
  the device) and "Start reading", or "Continue from page N" and "Start again" when the child has read some of it.
- Each spread: the picture square on the left page, the words on the right, on warm paper with a fine speckle and a
  fold down the middle. A gate page's words begin with the gate's name in English and Arabic and a chip, "From hadith"
  (mint) or "Scholars mention" (lavender); a source is a small chip under the words; a deed sits in a soft gold box,
  "A deed I can do today".
- Pages turn with a swipe or a tap on the folded bottom-right corner, curling over at the spine (0.56 s) with a paper
  swoosh. A thin gold bar at the top shows how far through the book the child is, beside the toggle and the close
  button. No mascot: the moon is not shown in the reader.
- A page may have a title (a green heading over its words), an ayah (a soft sage card under the words: the Arabic
  large, how to say it in green italics, what it means, and its reference in a small chip; a tap reads it again) and
  "Look outside!" (a small sky-blue box at the bottom with a sun, something to look for today; a tap reads it).
  A page with an ayah sets its words a little smaller to fit.
- "Read to me" reads the page (its title, its words, the ayah's Arabic then its meaning, "Look outside!", then its
  deed) and lights up each word as it is said (`{clip}.words.json`;
  a line at a time without them); then the corner's arrow pulses gold. "I'll read" stays quiet; a speaker reads the page
  on a tap. An interaction waits until the page has been read.
- popup: a prompt chip and a tapping hand; a tap and the parts rise off the picture from their bottom edge, springy,
  one after another, with a sparkle. Tapping again plays it again.
- door: a prompt chip and a tapping hand on the door; a tap and the door's two halves, cut from the picture at its
  `doors` box, swing open in 3D (1 s) onto artOpen, with a soft chime. The page turns only once it's open.
- wudu-then-say: once the page has been read, its words page becomes the steps: eight tiles, four to a row; the next
  has a gold ring and the hand; a tap fills it with water and reads its step; a wrong one wobbles. Then the shahadah,
  a card per line, tapped to reveal its Arabic, how to say it and what it means. Then every door swings open together,
  with the outro. The page turns once that's done.
- slider, orbit: two dashed loops side by side; the sun sits on the left one in a gold ring (the handle) and the moon
  on the right. Dragging anywhere on the picture turns the sun round its loop after the finger, and the moon goes
  round its own loop twice as fast; they never touch. A sparkle after the first whole turn.
- slider, arc: the sky is drawn behind the land picture, and dragging across the picture moves the sun along an arc
  from sunrise on the left to sunset on the right, setting behind the hills. The sky goes from dawn peach to day blue
  to sunset orange and purple to deep night; as night falls the land dims and the moon and stars fade in, with a soft
  chime.
- reveal: soft gold spots breathe gently on the picture; the prompt chip and hand stay until every spot is tapped. rain:
  drops fall from the cloud, with a water sound, then the plants grow up from the ground (1.8 s). pop: the part
  springs out from its spot with a sparkle. spread: the colour spreads out from its spot in a widening circle (1 s). A
  soft chime once every spot is done; then the page turns.
- say: once the page has been read, its words page shows the words to say, a card per line tapped to reveal its
  Arabic, how to say it and what it means; then the outro. The page turns once that's done.
- After the last page, the quiz: "Question N of M", the question, three big answer buttons. Right: green with a tick,
  then the explanation and "Next question". Wrong: it shakes, "Try again!"; a second wrong shows the right one and the
  explanation, and the quiz goes on. Then, the first time, the badge comes down like a stamp (the usual celebration),
  the book is finished, and its gold ribbon shows on the shelf. Gates of Jannah's badge is "Gate opener"
  (`book_jannah_gates`, the real stamp art in `content/stamps/`).

The gates' themes: salah, a prayer mat; Ar-Rayyan, a crescent and dates; sadaqah, a gift; jihad, a mountain climbed
with a star at its top; Hajj, the Kaaba; Al-Kazimin al-Ghaiz, a calm heart with a leaf; Al-Ayman, a bright star;
dhikr, prayer beads.

Signs in nature's badge is "Sign spotter" (`book_signs_nature`). Its stamp art is still to come: until it is in
`content/stamps/` (with its entry in `stamps.json`) and published with `seed-stamps.mjs`, the badge is still given at
the end of the book, but its celebration shows an empty stamp.

## 19. Explore → Gates of Jannah

Redrawn a second time on 2026-12-25 (`content/activities/gates-of-jannah/redraw/gates2.py`, then `gates2_doors.py`): a sunrise
garden, each door in its own solid colour with one big picture across both halves, ringed signs. Keep the doors' solid colours:
a shared pearl leaf was tried and made the gates harder to tell apart.

The Gates of Jannah book turned into an Explore activity: `activities/gates-of-jannah`, type `gates`, made to
`gatesSchema` in `scripts/content-seed/activities.schema.mjs` from `content/activities/gates-of-jannah/gates-of-jannah.json`.
Its words are the book's, word for word, and so are its clips: they keep the book's names (`intro_text`,
`{gate}_text`, `{gate}_deed`, `wudu_text`, `wudu_{step}`, `say_{n}_arabic`, `say_{n}_meaning`, `outro`,
`quiz_{n}_question`, `quiz_{n}_explain`) and were copied in Storage with their word timings. Everything now lives under
`activities/gates-of-jannah/v2/` (v1 holds the first version's files). The one line the book never said aloud, the
finale's prompt, is `finale_prompt`. Pictures go up with `scripts/content-seed/upload-activity-art.mjs`; clips with
`narrate-safari.mjs`; the document with `seed-activities.mjs --production` (its dry run checks every picture and clip
is in Storage). A child's progress is `users/{uid}/activity_progress/gates-of-jannah`: `opened` (gate ids, and the
quiz gate's `quiz` once it is open), `deedStars` (by gate, the days its deed was done), `finaleDone`, `badge`,
`quizDone`, `quizResults` (right the first time, per question), `wuduBadge` (the finale's badge, once given),
`updatedAt`. A child who finished the book starts with
every door open, the quiz and the finale done.

Art rules: as the Bookshelf's. No people, faces or hands. Jannah is shown only through light, gardens, rivers and
fruit trees, kept calm. The doors are cream with gold frames, each a little different. The one exception is the wudu
step pictures: simple outlines of just the part being washed (a hand, lips, a nose, a face with no eyes or features,
a forearm to the elbow, the top of a head with its ears, a foot), with water drops; never a whole person. The
intention is a glowing heart.

The scene:
- One wide garden scene (3900 × 900, so it scrolls sideways when the doors don't fit) with a softly glowing path. The
  eight doors stand on it, their feet at 0.86 of the height, at 0.06, 0.148 … 0.676 of the width, then the finale arch
  at 0.79 and the quiz gate at the very end, 0.92; each door is 0.50 of the screen's height tall, the arch 0.64. A door is its doorway cut from the gate's closed picture (`doors` box), in a gold frame with a
  cream line inside, drawn in code; a small sign stands over each arch.
- A fixed top bar: "Start again" (a round white button), "N / 8 opened" (gold) and the close button. No mascot: the
  dialog sits at the bottom left on its own.
- "Start again" asks first ("All the doors will close again. Your stars and your badge are safe."), then closes every
  door (the quiz gate too), takes the arch away, scrolls back to the start and plays the intro again. The deed stars and the badge
  stay, so finishing again doesn't stamp the badge twice. A child who finished the book is given all the doors open
  only the first time, so starting again sticks.
- The first time, the dialog says the intro (the book's intro and Abu Bakr pages, a part at a time, each word lit up
  as it is said); a tap moves it on. After 8 seconds without a touch the next closed door glows warm gold (brought on
  screen if it isn't); once all are open, the arch glows, then the quiz gate.
- Tapping a closed door: its two halves swing open in 3D (1 s) with a soft chime onto the gate's open scene, warm with
  light, and it stays open. Then the gate's card opens (the shared card, in cream and gold): its name in English and
  Arabic, "From hadith" or "Scholars mention", its lines read aloud, Listen, and the gold box "A deed I can do today".
  Its button, "Done!", puts a gold star over the door, springing in, once a day for each gate (three stars, then a
  count); it is optional and never blocks anything. Tapping an open door opens its card again.
- Once all eight doors are open, the larger arch rises after them, glowing gently. Tapping it runs the finale (below),
  and its end gives the "Wudu ready" stamp (`jannah_wudu`, a jug pouring into a basin under a crescent) the first time.
- The quiz gate stands at the very end of the path with a "?" over it, faded until the finale is done (tapped before
  then, it shakes and what comes first glows: the next closed door, or the arch). Once it is, it glows; tapped, it
  swings open and the quiz opens in a panel: the book's three questions, one at a time, each read out, three big answer buttons in a shuffled order. A
  right answer goes green with its explanation; a wrong one shakes, then can be tried once more, then the right one
  is shown, so it never blocks. Tapping the open quiz gate asks the questions again. The end of the quiz gives the
  "Gate opener" badge (`book_jannah_gates`, the same one the book gave) the first time.
- The finale, from the arch: the finale's lines in the dialog, then a panel with the wudu step tiles (in order, each
  filling with water and read out) and the shahadah; then the panel goes, every door glows brighter at once as the
  path pans across them and the outro plays. Then the "Wudu ready" stamp, the first time, and the quiz gate glows.

Explore → Gates of Jannah, pictures (WebP, in `content/activities/gates-of-jannah/art/`; the new ones are clean
placeholders drawn by `placeholders.py` until the art arrives):

| Picture | File | Size |
|---|---|---|
| The wide garden scene: a soft sky with light, far hills, a calm river, fruit trees between the doors' places, a softly glowing path, flowers along the front; no doors (the app draws them) | `garden-path.webp` | 3900 × 900 |
| The quiz gate, closed (a "?" on its plaque) and open (warm light and a garden behind), drawn like the gates with its doorway in the same box | `gate-quiz.webp`, `gate-quiz-open.webp` | 1200 × 1200 |
| The sign over the quiz gate: a "?" on a soft gold circle | `symbols/quiz.webp` | 300 × 300, clear background |
| The finale arch: large, cream with a gold frame, warm light inside, a small star at its top | `finale-arch.webp` | 600 × 840, clear background |
| The sign over each door: a prayer mat (salah), a crescent (Ar-Rayyan), a gift (sadaqah), a rising sun (jihad), the Kaaba (Hajj), two hearts (Al-Kazimin al-Ghaiz), a garden path (Al-Ayman), a tasbih (dhikr) | `symbols/{salah, rayyan, sadaqah, jihad, hajj, kazimin, ayman, dhikr}.webp` | 300 × 300, clear background |
| The gold deed star | `deed-star.webp` | 200 × 200, clear background |
| Each gate, closed and open (the book's, reused; its doorway is cut out at the `door` box) | `gate-{…}.webp`, `gate-{…}-open.webp` | 1200 × 1200 |
| Wudu step pictures: a glowing heart (intention), an open hand with water falling on it, lips, a nose from the side, a round face with no features, a forearm lying across from the round elbow to the hand with water running along it, the top of a head with its ears, a foot to the ankle; each with water drops | `wudu/{intention, hands, mouth, nose, face, arms, head, feet}.webp` | 400 × 400, clear background |
| The "Wudu ready" stamp: a jug pouring water into a basin under a crescent (the user's art) | `content/stamps/jannah_wudu.png` | 512 × 512, clear background |
| The hub card | bundled (`activity_read_gates`) | |

## 20. Wonder → Signs in nature

The Signs in nature book turned into a sky playground, the first card of the Wonder section (its header icon a gold
sparkle, `sparkle`). `activities/signs-in-nature`, type `playground`, made to `playgroundSchema` in
`scripts/content-seed/activities.schema.mjs` from `content/activities/signs-in-nature/signs-in-nature.json`. Its words
are the book's, word for word, and so are its clips: they keep the book's names (`intro_text`, `{sign}_title`,
`{sign}_text`, `{sign}_ayah_arabic`, `{sign}_ayah_meaning`, `{sign}_look`, `dua_text`, `say_1_arabic`,
`say_1_meaning`, `outro`) and were copied in Storage to `activities/signs-in-nature/v1/audio/` with their word timings.
The only new lines are each sign's prompt, `{sign}_prompt`. Pictures go up with `upload-activity-art.mjs`, clips with
`narrate-safari.mjs`, the document with `seed-activities.mjs --production`. A child's progress is
`users/{uid}/activity_progress/signs-in-nature`: `found` (sign ids), `finaleDone`, `badge`, `updatedAt`. A child who
finished the book starts with every sign found and the finale done (the first time only, so starting again sticks).

Rules: no people, faces or hands; the tools move on their own. Each sign is something to think about, as the Quran
describes it, never "the Quran predicted science". No mascot.

The scene (landscape, one screen, every piece placed as a share of the screen, so it fits any phone or tablet):
- A big sky drawn in code, its colour following the sun; the sky dome (bottom on the horizon at 0.56 of the height,
  0.30 of it tall); the sun on its arc (round (0.5, 0.56), 0.42 of the width across and 0.46 of the height up, 0.14
  of the height wide); four small clouds at (0.36, 0.13), (0.52, 0.09), (0.68, 0.15) and (0.84, 0.10).
- Three mountain bumps at 0.40, 0.52 and 0.64 of the width, their feet at 0.58, low at first (0.45 of their full
  0.40 of the height), behind the land so they rise from behind the hills.
- The land (`landscape.webp`, its sky clear, with the garden bed); the dry field from 0.03 to 0.28 across and 0.60 to
  0.80 down; the tent at 0.735, its feet at 0.66; grey flowers round (0.46, 0.72); three sprouts in the bed at 0.80,
  0.87 and 0.94, their feet at 0.80; grey birds round (0.11, 0.37).
- Top left, a round space button (a globe) that opens the space view, and a light bulb ("What to do next") that shows
  the guided sign again. Top right: start again, the gold "N / 8 signs found" chip with a slot for every sign under it
  (its round icon once found, a tap opens its card again; a faint "?" until then), and close.
- Bottom centre, the tool tray: five big round white buttons, each with its name under it (Sun, Cloud, Wind, Water,
  Paint). The tool in hand has a gold ring; tapping it again puts it down.
- The dialog sits top centre, under the bar, clear of the tray: the intro the first time, then how to play (as the
  tray bounces), the guided sign's prompt, the finale's lines and the outro, each word lit up as it is said. Tapping
  the guided prompt says it again.
- Guidance, one sign at a time, in an easy order (the sky, night and day, rain, one water, the mountains, colours, the
  clouds, then the sun and the moon in the space view): its prompt is said and stays in the dialog until it is found.
  If its tool isn't in hand, the tool's button pulses with a gold ring and a hand taps it; once it is, a soft glow
  shows the place and a white hand shows the very drag, over and over, along a dotted trail with an arrow (up the sky;
  along the sun's arc to sunset; a cloud onto the field; across the three plants; up the mountains; over the flowers,
  the mountains and the birds; across the clouds). The next sign is guided once a card closes, and after 8 quiet
  seconds if nothing is.
- Every sign can be found with a drag: the mountains can be pulled up (any tool but the paintbrush; let go early and
  they settle back), and the paintbrush colours whatever it is dragged over. Taps still work as before.
- The space view: what to do at the top ("Drag the sun all the way round its path, then drag the moon round its own
  path."), said when it opens, and a hand going round the sun's loop, then the moon's; once its sign is found, "Tap the
  Earth button to go back to the land.", with the button ringed and a hand on it.
- Lines of their own: how to play (`guide_howto`), and the space view's two (`guide_space`, `guide_spaceback`).

The signs, each found by its trigger; then a soft glow pulses where it happened and its card opens:
- sky (push-sky): with the bare finger (or the can or brush), drag up on the sky; the dome stretches up to 0.50 of the
  height, with nothing under it.
- sun-moon (orbit): tap the space button; in deep space the sun and the moon each go round their own dashed loop,
  side by side, never touching; drag the sun round, then the moon (each most of a full turn). The globe brings you back.
- night-day (sun-arc): with the sun tool, drag across the sky; the sun follows its arc from sunrise to sunset as the sky
  goes from dawn to day to sunset; at sunset the land dims and the moon and the stars fade in.
- rain (rain-field): with the cloud tool, drag a cloud over the dry field; it rains, and after a moment the field turns
  green with grass and flowers.
- clouds (wind-join): with the wind, swipe across the sky; the clouds the gust passes are pushed along; three close
  together join into one big cloud, and rain and a little hail fall. Another gust blows them apart again.
- mountains (raise): tap the mountains or the ground under them (with any tool but the paintbrush); they rise up tall,
  and the tent shows its pegs holding it firm.
- one-water (water-three): with the watering can, tap or drag over each plant; it grows into a date palm, a lemon tree
  or a grapevine.
- colours (paint): with the paintbrush, tap the flowers, the birds and the mountains; each fills with colour (the
  mountains get white and red stripes). Found once all three are coloured.
- The wrong tool for a spot only wobbles it and shows that sign's hint; never an error.

The card (the shared card, in sky blue): the sign's title, its ayah's reference as a chip, its lines, the ayah (Arabic,
how to say it, what it means; a tap plays it) and a gold "Look outside!" box. Listen, and "Add to my signs" the first
time (or "Close"). It reads the title, the lines, the Arabic, the meaning and "Look outside!".

Once all eight are found: the scene glows softly, the dialog says the dua's lines, then a panel shows the words to say
(a tap reveals the Arabic, how to say it and what it means), then the outro, and the "Sign spotter" badge
(`book_signs_nature`, the same one the book gave) comes down like a stamp the first time. After that it stays a sandbox:
every tool keeps working and nothing resets. "Start again" asks first, then puts the land back as it was and plays the
intro again; the badge stays.

Wonder → Signs in nature, pictures (WebP, in `content/activities/signs-in-nature/art/`; redrawn December 2026 by
`redraw/signs.py`, which replaces `placeholders.py`). The keys are the document's `art`:

| Picture | Key and file | Size |
|---|---|---|
| The land in its starting state: far hills, the green ground, the garden bed with three planting holes; a clear sky | `landscape`, `landscape.webp` | 2400 × 1200 |
| The sky dome: a great pale blue arc from one side to the other | `skyDome`, `sky-dome.webp` | 2400 × 700 |
| The field, dry and cracked; and green with grass and flowers | `fieldDry`, `fieldGreen`: `field-dry.webp`, `field-green.webp` | 900 × 360 |
| A mountain (drawn low by the app, then tall); its white and red stripes over the same shape | `mountain`, `mountainStripes`: `mountain.webp`, `mountain-stripes.webp` | 600 × 500 |
| The tent; its ropes and pegs | `tent`, `tentPegs`: `tent.webp`, `tent-pegs.webp` | 400 × 300 |
| A young plant; and grown: a date palm with dates, a lemon tree with lemons, a grapevine on its frame | `sprout` (`sprout.webp`, 300 × 300); `datePalm`, `lemonTree`, `grapevine` (`date-palm.webp`, `lemon-tree.webp`, `grapevine.webp`) | 400 × 500 |
| The flowers, grey; and coloured | `flowersGrey`, `flowersColour`: `flowers-grey.webp`, `flowers-colour.webp` | 700 × 300 |
| Two birds, grey; and coloured | `birdsGrey`, `birdsColour`: `birds-grey.webp`, `birds-colour.webp` | 600 × 300 |
| The space view: deep space with stars (the app draws the two dashed paths) | `space`, `space.webp` | 1600 × 900 |
| The sun; the crescent moon | `sun`, `moon`: `sun.webp`, `moon.webp` | 300 × 300 |
| The stars over the night sky | `stars`, `stars.webp` | 2400 × 700 |
| A small cloud; the big joined cloud | `cloud` (`cloud.webp`, 400 × 240); `cloudBig` (`cloud-big.webp`, 900 × 450) | |
| Rain; hail | `rain`, `hail`: `rain.webp`, `hail.webp` | 600 × 500 |
| The soft glow | `glow`, `glow.webp` | 600 × 600 |
| The five tools: the sun, a cloud, the wind, a watering can, a paintbrush | `toolSun`, `toolCloud`, `toolWind`, `toolCan`, `toolBrush`: `tools/{sun, cloud, wind, can, brush}.webp` | 300 × 300 |
| Each sign's small round icon, in the row of signs found and on its card | `icons/{sky, sun-moon, night-day, rain, clouds, mountains, one-water, colours}.webp` | 300 × 300 |
| The section icon, a gold sparkle; the hub card | drawn as `activity_icon_wonder`; bundled `activity_read_nature` | |


## 21. Wonder → Amazing Quran

A treasure room, the second card of the Wonder section ("Amazing Quran", "Fun facts about Allah's book", "15 facts").
Content: `content/activities/amazing-quran/amazing-quran.json` (type `treasure-room`, `treasureRoomSchema`). A calm,
softly lit room; in the middle a large closed Mushaf resting on a wooden rehal, raised on a small table, in an arched
niche with a soft glow. The Mushaf is never on the floor. Round it, a small glowing gem floats at each of fifteen
spots, gently bobbing; tapping one plays its interaction in a panel under the dialog (its prompt in the dialog,
tappable to hear again), then its fact card opens (the green-and-gold `TREASURE` card theme: title, the fact's lines,
a ref chip if there is one, the words to say if there are, Listen, and "Add to my facts" the first time or "Close").
The gem then turns gold and stays on its spot. Top right: "N / 15 facts" and close. Bottom right: "My facts", a grid
of all fifteen cards (a gold gem and the title once found, a grey "?" until then; a found one opens its card). No
mascot. The intro is said the first time. With no tap for `hintAfterSeconds` (8), the gem not found yet nearest the
last gem tapped (the middle of the room, before any) pulses brighter, with a tapping hand. Once all fifteen are found:
the room fills with a soft, even warm light, the finale's lines, then the words to say ("Rabbi zidni 'ilma") in their
panel, the outro, and the badge `quran_facts` "Quran treasure keeper". If the words' panel is closed, a gold "Say the
dua" button at the bottom brings it back. Progress: `users/{uid}/activity_progress/amazing-quran` (found, finaleDone,
badge, updatedAt), kept like Signs in nature's.

**The room's picture** (`art/room.webp`, 1920 x 1080) is fitted to the screen, and the wall and floor colours carry on
past its edges (wall #F6EAD6 above its floor line at 76.8 % down, floor #CD9E6C below), so its edges must stay plain
wall and floor. The gems float at these places (shares of the picture), each just above its piece of furniture:

| Spot | Where | Furniture under it |
|---|---|---|
| `shelf-left-1`, `-2`, `-3` | (0.11, 0.26), (0.11, 0.43), (0.11, 0.60) | three wall shelves of books, a gap in the middle of each |
| `floor-left` | (0.11, 0.84) | a round cushion on the floor |
| `window` | (0.28, 0.29) | an arched window |
| `vase` | (0.28, 0.60) | a vase on a little stand under the window |
| `prayer-mat` | (0.29, 0.86) | a prayer mat on the floor |
| `ceiling` | (0.50, 0.12) | a lantern hanging above the Mushaf |
| `drawer` | (0.62, 0.76) | a low chest of drawers |
| `table` | (0.76, 0.60) | a side table |
| `lamp` | (0.76, 0.27) | a wall lamp above it |
| `globe` | (0.89, 0.76) | a globe on its stand |
| `shelf-right-1`, `-2` | (0.89, 0.26), (0.89, 0.43) | two wall shelves of books |
| `scroll-case` | (0.89, 0.60) | a scroll case lying on a third shelf |

Keep the top right (the count and close) and the bottom right ("My facts") clear of anything that matters.

**The interactions** (drawn by the apps; their pictures below): `tap-glow` (tap the target: it glows, and the reveal
appears over it: the banner with "Iqra" over the cave, a bright star in the night sky, a soft light from the lamp, the
rose opening its petals), `timeline` (drag the marker along the path from Makkah to Madinah, the years counting up to
23), `counter` (each tap fills the shelf with books, the sky with stars, or gathers sparkles round the staff, the
count running up quickly in six taps; with steps, each prayer tapped adds its rak'ahs, a dot for each; `displayText`
shown at the end), `slice` (three swipes across the circle, then it falls into 30 equal slices), `compare` (pull each
scroll open; its length matches its value: 286 against 3), `fill` (three taps fill the jar with light), `find-card`
(five cards, all decorated but one plain one: tap it; a wrong card wobbles), `find-hidden` (tap the wax seal: the
letter opens on a glowing decoration), `world-lights` (spin the globe one full turn: lights appear across every
continent).

**Pictures** (WebP, in `content/activities/amazing-quran/art/`; drawn by
`content/activities/amazing-quran/redraw/quran.py` since 2026-12-25, in place of `placeholders.py`; uploaded with `upload-activity-art.mjs
amazing-quran`). No people, faces or hands. No lettering of any kind, Arabic or Quran text above all: decorative
shapes stand in for it (an eight-point star rosette on the Mushaf, curved strokes and dots on the cards and the letter).

| Picture | Size | What |
|---|---|---|
| `room` | 1920 x 1080 | the room with its furniture, as above, no gems and no Mushaf (both are drawn over it) |
| `mushaf` | 720 x 900, clear | the closed Mushaf on its rehal on a small table, a soft glow behind; its foot at the bottom |
| `gem`, `gem_gold` | 200 x 200, clear | a glowing pale blue gem (not found), and the same in gold (found) |
| `cave_hira` | 800 x 600, clear | a rocky mountain with the dark mouth of a cave |
| `word_iqra` | 700 x 260, clear | a glowing gold banner, blank: the apps write "Iqra" on it |
| `night_sky` | 800 x 600 | a night sky in a rounded frame, a crescent and small stars |
| `bright_star` | 300 x 300, clear | one big glowing star |
| `shelf_books` | 900 x 600, clear | an empty bookcase with three shelves (inside 8.5 % to 91.5 % across; shelves 10–35 %, 38–63 %, 67–92 % down); the apps fill it |
| `stars` | 120 x 120, clear | one small glowing star, used over and over |
| `five_prayers` | 1000 x 300, clear | five panels of the sky from dawn to night, the sun (or moon) in each |
| `light_jar` | 400 x 600, clear | an empty glass jar, see-through, its inside 20–80 % across and 32–90 % down (the light is drawn there) |
| `lamp`, `soft_light` | 400 x 600, 600 x 600, clear | an unlit lamp; the soft round light that comes from it |
| `cards` | 300 x 420, clear | a card with a decoration standing for Bismillah (no lettering) |
| `letter_seal`, `letter_open` | 700 x 500, clear | a folded letter with a red wax seal in the middle; the letter open, a glowing decoration at its top |
| `rose`, `petals_open` | 400 x 500, clear | a rosebud on its stem; the rose with its petals open, the stem in the same place |
| `staff_sparkles` | 300 x 700, clear | a wooden staff with a curved top (the sparkles are drawn by the apps) |
| `globe_lights` | 1200 x 600 | a flat world map strip (sea and green continents) that the globe turns; it must join up at its left and right edges |
| `scroll` | 200 x 300, clear | a scroll's rolled end, upright (the paper is drawn by the apps) |
| `timeline_path` | 1000 x 500 | sandy ground with a winding dotted path from Makkah (bottom left, a dark cube) to Madinah (right, a green dome), on the curve (0.10, 0.78) → (0.40, 1.00) → (0.55, 0.05) → (0.90, 0.34) |

The hub card is drawn by `content/activities/amazing-quran/card.py` (`activity_wonder_quran` in both apps; `card.png`
is the hosted copy older builds show). The stamp `quran_facts.png` (512 x 512, `content/stamps/`) is a stand-in until
its art comes.

## 22. Wonder → Muslim discoverers

The third card of the Wonder section ("Muslim discoverers", "Inventors who wondered about Allah's world", "11 discoverers").
Content: `content/activities/muslim-discoverers/muslim-discoverers.json` (type `workshop`, hub format 3, so older builds
don't show it). **One long city street that grows**, deliberately unlike Amazing Quran's room: the child starts with an
empty plain by a river, with 11 dusty plots along the street and a discoverer waiting by each. The street is 6 times as
wide as it is tall (`city.aspect`) and pans sideways. Tapping a plot plays that discoverer's mini-game; winning it raises
their building (scaffold, dust, the building rising from the ground), then their card opens. Finished buildings come
alive, townsfolk walk the pavement and boats sail the river as the city fills. Once all 11 stand, the **night tour**:
night falls, and for each building the child drags the right name onto it to light its lanterns; then the outro and the
stamp `little_discoverer` ("Little discoverer"). Progress: `users/{uid}/activity_progress/muslim-discoverers` (`done`,
`finaleDone`, `badge`, `updatedAt`). No moon mascot (no Activities screen shows it).

**Faces are allowed for these discoverers only** (`facesAllowed: true`): friendly, respectful, simple cute faces (dot
or curved eyes, a small smile, rosy cheeks), clothing of their time, drawn from each one's `look`. Fatima al-Fihri and
Mariam al-Astrulabiya wear long modest dresses and a hijab. The townsfolk are tiny and faceless. Never draw prophets,
companions or angels, in this or any activity, and no caricatures. The elephant clock has no human figures on it.

**The street** (`scenes/city.webp`, 6480 × 1080): sky to 45% of the height, the river from 50% to 60% (boats sail on it),
the **baseline at 80%** (every building stands on it), the pavement below (discoverers and townsfolk walk there). No
buildings in the picture itself: the plots are at `building.x` along it (0.05, 0.14 … 0.95), so keep those spots clear;
palms and hills between them are fine.

**A building** is 600 × 700 (0.48 × 0.56 of the street's height), transparent, standing on its bottom edge with its door
at the bottom centre. The apps draw its "life" at these shares of the box ((0,0) top-left), so put those features there:

| Discoverer | Picture | Building | Life drawn by the apps, and where |
|---|---|---|---|
| Ibn al-Haytham | `building_light_2` | House of Light, a tower with a big lens | a light beam from the lens at (0.5, 0.25) |
| Al-Jazari | `building_clock_tower` | Clock tower on the elephant clock | a music note from the bird at (0.5, 0.05) |
| Abbas ibn Firnas | `building_launch` | Launch tower on a hill | a glider circling above the top |
| Fatima al-Fihri | `building_qarawiyyin_2` | al-Qarawiyyin, a masjid and its courtyard | students walking out of the door (0.5, 1.0) |
| Ibn Battuta | `building_caravanserai` | Caravanserai with a big arched gate | a camel arriving at the gate |
| Al-Khwarizmi | `building_wisdom` | House of Wisdom, a library with domes | a warm glow in its windows |
| Jabir ibn Hayyan | `building_lab_2` | Chemistry lab, flasks and a chimney on the roof | steam from (0.65, 0.08) |
| Al-Razi | `building_hospital_2` | Hospital on a clean-air hill | a flag on the roof at (0.5, 0.0) |
| Ibn Sina | `building_medicine` | School of medicine with a herb garden | herbs swaying along the base |
| Al-Tusi | `building_observatory_2` | Observatory with a dome | the telescope slit at (0.5, 0.12) sweeping |
| Mariam al-Astrulabiya | `building_astrolabe_2` | Astrolabe workshop with a hanging sign | a brass astrolabe turning at (0.82, 0.30) |

All pictures live in Storage under `activities/muslim-discoverers/v1/`; placeholders until the art arrives:
`content/activities/muslim-discoverers/placeholders.py` and `placeholders_city.py` (run with `/usr/bin/python3`).

| Asset | Names | Size |
|---|---|---|
| The street | `scenes/city.webp` | 6480 × 1080 |
| Buildings (11) | the table above | 600 × 700 |
| Plot (shared) | `art/plot`: a dusty foundation and a little blank signpost | 500 × 220 |
| Scaffold (shared) | `art/scaffold`: wooden poles and planks, see-through between | 520 × 600 |
| Townsfolk (3) | `art/townsfolk_1` … `townsfolk_3`: tiny faceless figures facing right | 120 × 260 |
| River and road | `art/boat` (facing right), `art/camel` (facing right) | 320 × 200, 300 × 260 |
| Discoverers (11), standing, feet at the bottom edge | `art/char_ibn_al_haytham`, `char_al_jazari`, `char_abbas_ibn_firnas`, `char_fatima_al_fihri`, `char_ibn_battuta`, `char_al_khwarizmi`, `char_jabir_ibn_hayyan`, `char_al_razi`, `char_ibn_sina`, `char_al_tusi`, `char_mariam_al_astrulabiya` | 400 × 680 |
| Pinhole | `art/pinhole_box`, `art/palm_tree` | ~600 × 512 |
| Elephant clock (assemble), bottom-up | `art/elephant`, `water_tank`, `float_bowl`, `tower`, `clock_bird` | each its own size |
| Glider | `art/hill`, `glider_body`, `wing_left`, `wing_right`, `tail` | each its own size |
| Library (build) | `art/library_frame`, `brick`, `book` | 800 × 900, 200 × 100, 120 × 180 |
| Route | `art/world_map` (Tangier, Cairo, Makkah, Delhi, China at the shares in the app), `traveller` | 1600 × 900, 200 × 260 |
| Balance | `art/balance_scale` (the stand; beam and pans drawn by the apps) | 600 × 600 |
| Distill | `art/flask_muddy`, `burner`, `cooling_tube`, `jar` (glass see-through; the apps draw the water) | each its own size |
| Site test | `art/city_map` (market, river, garden, hill), `meat_fresh`, `meat_spoiled`, `hospital` | 1600 × 900, small parts |
| Doctor match | `art/patient_1` … `patient_4`, `habit_1` … `habit_4`, in the order of the pairs | 300 × 300 |
| Astrolabe (rotate) | `art/astrolabe_base`, `astrolabe_ring_1` (outer), `astrolabe_ring_2`, `bright_star` | 600, 540, 400, 200 square |
| Tusi couple | drawn by the apps | — |
| Stamp | `content/stamps/little_discoverer.png` (the night city by the river) | 512 × 512 |
| Hub card | `activity_read_discoverers` (bundled) until a card of its own | — |

Redrawn 2026-12-25 (67 pictures and `scenes/city`, same names and sizes; scripts in `content/activities/muslim-discoverers/redraw/`). Both apps place these pieces from the picture **as drawn (fitted)**, not from the panel's width, so they line up on a phone's long, low panel too (iOS `fitted`, Android `fittedWidth` in WorkshopGames). A new picture must keep these spots, as shares of the picture:

- `pinhole_box` (600 × 512): front wall at 2% across, back wall at 96%; the upside-down object sits at 67%.
- `library_frame` (800 × 900): two rows of three shelves from 8% to 50% down, the wall for the bricks from 50% to 92%, both from 5% to 95% across.
- `balance_scale` (600 × 600): the pole's top at the picture's top, in the middle; drawn 62% of the panel's height so it meets the beam.
- `flask_muddy` (400 × 520): the beak at (90%, 9%), where `cooling_tube` starts. The tube is stretched to fit: its middle line runs from 20% of the height on the left to 80% on the right.
- `hill` (700 × 520): the stand at 342 of 700 across, on the top; the glider waits over it.

Card colours (`CardTheme.WORKSHOP`): header `#FBE3C4`, ink `#6A3A12`, ring `#E8B57C`, photo `#F2CDA0`. The card adds a
"Try at home" page: numbered steps, and a yellow safety box (`#FFF4C2`, border `#F2C94C`, text `#7A5A00`) when the
safety line isn't empty.

## 23. Wonder → The night sky

The fourth card of the Wonder section ("The night sky", "Stars, planets and finding the way", "9 wonders"). Content:
`content/activities/night-sky/night-sky.json` (type `sky`, hub format 4, so older builds don't show it). A night
panorama three screens wide that the child pans across; each of the nine wonders is a soft twinkling glow in the sky.
Tapping one dims the sky and plays its little interaction right there on the sky (no white panel); then its card opens
(title, lines, the ayah). Found wonders become small gold stars. Once all nine are found, "Help the caravan" opens the
finale, a scene of its own: find the Pole Star, lead the caravan north to the town gate, dawn breaks, SubhanAllah, the
outro, then the stamp `star_guide` ("Star guide"). Progress: `users/{uid}/activity_progress/night-sky` (`found`,
`finaleDone`, `badge`, `updatedAt`). No moon mascot, and **no people**: the caravan's camels carry packs, without
riders, and the ship has no crew. The camels have faces.

**The panorama** (`scenes/night-panorama.webp`, 5760 × 1080, three screens): sky to 72% of the height, full of faint stars
(the apps add twinkling stars over it); the horizon from left to right: desert dunes with a small sleeping caravan camp,
open ground in the middle (the apps draw the town there: `art/town_lights_on`, 0.9 × 0.3 of the height, its bottom at 80%,
centred at half the width, so leave that spot empty), and a calm sea with a sailing ship on the right. The wonders' glows
sit in the sky at their `position` across it.

All pictures live in Storage under `activities/night-sky/v1/`; drawn since 2026-12-25 by
`content/activities/night-sky/redraw/night.py`, in place of `placeholders.py` (see its README). Transparent WebP except the panorama and the
finale desert.

| Asset | Names | Size |
|---|---|---|
| Panorama | `scenes/night-panorama` | 5760 × 1080 |
| Wonder glow, found star | `art/glow` (soft light, a small four-point star in the middle), `art/star_gold` | 300, 200 square |
| Moon, sun, Earth (reveal-moon) | `art/moon`, `art/sun`, `art/earth` (the apps draw the light beams) | 300, 320, 240 square |
| Clock dial (time-spin) | `art/clock_dial` (a pale face; no hand: the apps draw a dark one) | 300 square |
| Bright star (Pole Star, labelled stars, guiding stars) | `art/star_bright` | 160 square |
| Telescope lens, planets | `art/telescope_lens` (a ring, see-through middle); `art/planet_venus`, `planet_mars` (red), `planet_jupiter` (stripes), `planet_saturn` (rings) | 400; 240 square |
| Shooting star | `art/shooting_star` (its head at the right end) | 500 × 100 |
| The town, lights on and off | `art/town_lights_on`, `art/town_lights_off` (the same buildings; windows lit or dark) | 972 × 324 |
| Milky Way | `art/milky_way` (a soft band of stars, see-through round it) | 1600 × 500 |
| Horizon targets | `art/ship`, `art/caravan_camp` | 300 × 260, 320 × 260 |
| The finale | `art/finale_desert` (night dunes looking north, horizon at 40% of the height), `art/caravan` (camels with packs, facing right), `art/town_gate` | 1920 × 1080, 360 × 200, 300 square |
| Stamp | `content/stamps/star_guide.png` | 512 × 512 |
| Hub card | `activity_read_nature` (bundled) until a card of its own | — |

The three star shapes (the Plough, three stars in a row, Ath-Thurayya) and their numbered points are drawn by the apps.
Card colours (`CardTheme.NIGHT`): header `#DCE3F5`, ink `#1E2A55`, ring `#9FB0E0`, photo `#C3CEEE`.

## 24. Wonder → My amazing body

The fifth card of the Wonder section ("My amazing body", "Discover the wonders inside you", "9 wonders"). Content:
`content/activities/my-amazing-body/my-amazing-body.json` (type `body`, hub format 5, so older builds don't show it).
First open: the intro and its ayah card, then "Choose your explorer" (a boy or a girl, then one of six skin tones; kept
in progress, with a small button to change it). The explorer stands in a soft, bright room, blinking and swaying, with a
glowing marker at each of nine spots. Tapping a marker plays that part's game; then its card (title, lines, the ayah,
"Try it now"). Found markers become gold stars. Once all nine are found: the explorer waves, the finale's lines, its ayah,
the dua, the outro, then the stamp `body_wonders` ("Body explorer"). Progress:
`users/{uid}/activity_progress/my-amazing-body` (`character {kind, skinTone}`, `found`, `finaleDone`, `badge`,
`updatedAt`). No moon mascot.

**Faces are allowed for the child explorer only** (`facesAllowed: true`): a cheerful seven-year-old with a simple cute face
(dot eyes, a small smile, rosy cheeks); the boy in a long light-blue shirt, trousers and a small white kufi, the girl in a
long dress and a soft pink hijab. **Modesty:** organs and bones appear only inside a round, friendly x-ray bubble (or the
x-ray glass) over the clothes, cartoon-style, never realistic. Clothes always stay on.

**The explorer is two layers** in a 400 × 800 box (feet on the bottom edge): `char_<kind>_skin` (only the skin: face,
neck, hands, the boy's ears; in light grey-white, which the apps tint with the chosen skin tone) under `char_<kind>`
(clothes, kufi or hijab, and the face's eyes, smile and cheeks, see-through where the skin shows). The apps place markers
and the blink at fixed shares of that box, so keep: the eyes at (0.44, 0.165) and (0.56, 0.165), the ears at (0.30, 0.18),
the head's top near 0.05, the left hand at (0.14, 0.56), the chest at 0.36 high, the tummy at 0.50, the legs below 0.6.
The skeleton is drawn in the same box and pose, so it lines up under the x-ray glass.

All pictures live in Storage under `activities/my-amazing-body/v1/`. They were redrawn in December 2026:
`content/activities/my-amazing-body/redraw/` has the scripts and a README with what the apps count on (the old
`placeholders.py` brings the old art back). Transparent WebP except the room and the colour scene.

| Asset | Names | Size |
|---|---|---|
| Room | `scenes/room` (soft and bright, the floor from 80% of the height) | 1920 × 1080 |
| Explorers | `art/char_boy`, `art/char_boy_skin`, `art/char_girl`, `art/char_girl_skin` | 400 × 800 |
| Markers | `art/marker` (a soft glow), `art/star_gold` | 160 square |
| X-ray | `art/xray_bubble` (a round ring, see-through middle), `art/xray_glass` (a magnifier ring), `art/skeleton_2` (the explorer's box, standing still with both arms down; it doesn't wave) | 500, 400 square; 400 × 800 |
| Heart, lungs | `art/heart`, `art/lungs` (cartoon) | 300 square, 400 × 360 |
| Fingerprint | `art/fingerprint_pad` (the apps draw the print) | 400 square |
| Colour scene | `art/colour_scene`: a red balloon (0.16, 0.62), an orange kite (0.32, 0.36), a yellow sun (0.52, 0.14), a green tree (0.72, 0.56), a blue bird (0.86, 0.30), a purple flower (0.42, 0.78), a pink ball (0.62, 0.80), a brown box (0.24, 0.86), at those shares | 1920 × 1080 |
| Sounds | `art/sound_bird`, `sound_bell`, `sound_drum` (pictures); `audio/sfx_bird.mp3`, `sfx_bell.mp3`, `sfx_drum.mp3` (the sounds, mono; the apps play them left or right) | 300 square |
| Memory | `art/memory_apple`, `memory_key`, `memory_ball`, `art/cup` | 300 square, 300 × 320 |
| Plate | `art/plate` (a round plate in three, left food, middle drink, right air), `art/food_dates`, `food_bread`, `food_fruit`, `food_water` | 600 square, 240 square |
| Bedtime | `art/moon`; the bed in two layers, seen from a little above with the headboard at the left: `art/bed_2` (behind the explorer: frame, sheet, and the pillow centred at (0.19, 0.5)) and `art/bed_blanket_2` (in front: the blanket from x 0.30 to 0.985, y 0.12 to 0.92, a folded sheet edge at its left; the rest see-through). The explorer lies down in it, head on the pillow. | 200 square; 1000 × 500 each |
| Stamp | `content/stamps/body_wonders.png` | 512 × 512 |
| Hub card | `activity_wonder_body` (bundled; source `content/activities/my-amazing-body/card.py`) | 300 × 200 |

Card colours (`CardTheme.BODY`): header `#FDE2E4`, ink `#7A2E3B`, ring `#F4A9B8`, photo `#F9C9D2`.

## 25. Play → Memory: Masjid treasures

Redrawn 2026-12-25, with the other four memory games and the name card (section 26): same names and sizes; scripts and a
README in `content/games/redraw/`, in place of each `placeholders.py` and `journey_sprites.py`. Every front is now a full
tile with a soft light disc, a ground (carpet, sand, grass, sea or night) and the object on it. Every back has a pattern
to the edges, a double frame and a medallion on an eight-point star.

The first card of the Play section ("Memory: Masjid treasures", "Lanterns, mats, domes and more", "20 cards"). Content:
`content/games/memory-masjid/memory-masjid.json` (type `memory`, stored as `games/memory-masjid`), played by the memory
game engine that the other memory games (Hajj journey, Quran zoo, Wonders of water, Ramadan nights) will share with
their own content files. Twenty cards (10 pairs) in two rows of ten (big enough to read on a phone), all the same size, shuffled fresh every open and on
"Play again". Flip two: a match glows gold, stays face up and shows its fact as text; otherwise both flip back after a
second. No voice: only four sound effects bundled in the apps (a card flip, a match chime, a soft whoosh back, a finish
fanfare), with a sound on/off button in the top bar saved per user. No timer, no losing; 1 to 3 stars at the end by moves (3 at 14 or fewer, 2 at
20 or fewer). Progress: `users/{uid}/game_progress/memory-masjid` (`bestStars`, `bestMoves`, `timesPlayed`,
`updatedAt`); the best stars show on the hub card. In the story player's colours (section 15). No moon mascot.

**No people, faces or hands** on any card. The Quran on its rehal has no legible text (plain pages). Each front is one
clear object, big and centred on a soft background tile, readable at small-phone card size (about 75 points wide). The apps load every picture before dealing, so a card is
never blank when it turns.

All pictures live in Storage under `games/memory-masjid/v1/`; placeholders until the art arrives:
`content/games/memory-masjid/placeholders.py` (run with `/usr/bin/python3`). WebP; the card back has see-through
rounded corners.

| Asset | Names | Size |
|---|---|---|
| Card back | `art/card_back_masjid`: a soft Islamic geometric pattern (eight-point stars) in water blue with small gold centres, a cream inner frame, a gold star in the middle; cropped to fill each card, so keep the pattern going to the edges | 600 × 800 (3:4) |
| Card fronts | `art/card_lantern` (a lit lantern), `card_prayer_mat` (a prayer mat with an arch, fringed), `card_tasbih` (a loop of beads with a tassel), `card_quran_stand` (the Quran open on its rehal, plain pages), `card_minaret` (a minaret with a balcony and a crescent), `card_dome` (a green dome on a building), `card_mihrab` (the arched niche in the qibla wall), `card_minbar` (steps up to a seat under a small canopy), `card_wudu` (a row of taps over a basin, water falling), `card_shoe_rack` (a rack with pairs of shoes) | 512 × 512 each |
| Hub card | `memory-masjid` (bundled), hosted copy `activities/memory-masjid/card.svg` | as the other Play cards |

## 26. Play → Prophets and their signs

The name card background was redrawn 2026-12-25 (`content/games/redraw/backs.py`): the left stays clear for the name.

The second card of the Play section ("Prophets and their signs", "Match each prophet to his story", "12 pairs").
Content: `content/games/match-prophets/match-prophets.json` (type `match-lines`, stored as `games/match-prophets`),
played by the draw-the-line engine that other matching games (Months and moments) will share with their own content.
Each open picks 12 of the 13 pairs at random, in three rounds of four; each round shows four name cards on the left and
four sign cards on the right, each column shuffled on its own. Drag a line from a name to its sign (or back): a right
join snaps and stays, both cards glowing softly; a wrong one shrinks back, no penalty. No timer, score or facts. The
intro is said once on open; a lightbulb (or a wait, or two wrong tries from one card) plays a clue and makes that
prophet's name card glow, never the sign. Progress: `users/{uid}/game_progress/match-prophets` (`completed`,
`updatedAt`), shown as a tick on the hub card. In the story player's colours (section 15). No moon mascot.

**Never show any prophet.** Name cards are text only: the name in English, the Arabic below it smaller, on the name
card background with a coloured border from the pair's colour.

The signs are the Prophets' trail stickers (`sticker_tree`, `sticker_ark`, `sticker_she_camel`, `sticker_cool_fire`,
`sticker_kaaba`, `sticker_well`, `sticker_spring`, `sticker_staff`, `sticker_armour`, `sticker_crown`, `sticker_whale`,
`sticker_cradle`, `sticker_quran`; see section 10), which both apps draw in code by name, so they are reused exactly
and need no files.

The one picture lives in Storage under `games/match-prophets/v1/`; a placeholder until the art arrives:
`content/games/match-prophets/placeholders.py` (run with `/usr/bin/python3`).

| Asset | Name | Size |
|---|---|---|
| Name card background | `art/name_card_bg`: soft cream, a faint eight-point star pattern towards the right so the name on the left stays clear, no outline (the apps draw the coloured border); stretched to each card | 600 × 240 (2.5:1) |
| Hub card | `match-prophets` (bundled), hosted copy `activities/match-prophets/card.svg` | as the other Play cards |

Sounds are bundled in the apps: a line snapping, a wrong line shrinking back, a round complete, and the finish (the
memory game's fanfare).

## 27. Play → Prophets in order

The fourth card of the Play section ("Prophets in order", "5 rounds"). Content:
`content/games/order-prophets/order-prophets.json` (type `order-timeline`, stored as `games/order-prophets`), played by
the put-in-order engine. Five rounds of four cards; each round picks four prophets from four different eras at random
(prophets who lived at the same time share an era and never meet in a round), favouring ones not seen yet in the game.
Drag each card onto the trail: the slots fill left to right ("First" to "Last"), only the earliest remaining prophet
snaps in, anything else slides back, no penalty. The intro is said once on open; the lightbulb (or a wait, or two wrong
tries in a row) makes the next card glow and says "Next comes …". At the end, the done line and "Play again" / "Back".
Progress: `users/{uid}/game_progress/order-prophets` (`completed`, `updatedAt`), shown as a tick on the hub card. In the
story player's colours (section 15). No moon mascot. Left out, as scholars differ on their order: Idris, Ayyub,
Shu'ayb, Dhul-Kifl, Ilyas, Al-Yasa', Yunus.

**Never show any prophet.** Each card is the prophet's trail sticker, the name in English and the Arabic below it, with
a border in the card's colour. The stickers (section 10; this game also uses `sticker_wind`, `sticker_lantern`,
`sticker_dish`, `sticker_family_tree`, `sticker_two_stars`, `sticker_mihrab`, `sticker_scroll`) are drawn by the apps
by name, and the apps draw the trail (a gentle dotted path in `#F2D38A`) and its slots (dashed rounded outlines), so
this game has no picture files. Sounds are the matching game's (snap, slide back, round complete) and the memory
game's fanfare, bundled in the apps.

## 28. Play → Memory: Hajj journey

Redrawn 2026-12-25 (`content/games/redraw/hajj.py`): the same things as below, drawn anew and no longer taken from the journey's sprites.

A memory game on the memory engine (section 25): `content/games/memory-hajj/memory-hajj.json` (type `memory`, stored
as `games/memory-hajj`), "20 cards": 10 pairs in two rows of ten. No intro, facts or done line: a match just glows and
stays up, and the end card shows the stars (3 at 14 moves or fewer, 2 at 20 or fewer) and the moves. No voice.

**No people, faces or hands.** Every card front reuses a Hajj journey sprite, drawn from the journey's own shapes
(`content/games/journey_sprites.py` reads them from `JourneySprites.kt`), so the cards look exactly like the journey:

| Asset | Name | Made from |
|---|---|---|
| Card back | `art/card_back_hajj`: soft sand, rows of small gold arches, the Kaaba in a gold frame in the middle; 600 × 800 (3:4), cropped to fill | the Kaaba sprite |
| Kaaba | `art/card_kaaba` | `Kaaba` |
| Ihram cloths | `art/card_ihram` | `Cloth` (izar) and `Rida` |
| Zamzam cup | `art/card_zamzam` | `ZamzamCup` |
| Safa and Marwah | `art/card_safa_marwah` | two `RockHill` with a path between |
| Mina tents | `art/card_mina_tents` | `Tents` |
| Mount Arafat | `art/card_arafat` | `JabalRahmah` |
| Pebbles | `art/card_pebbles` | several `Pebble` |
| Jamarat | `art/card_jamarat` | three `Pillar`, small to large |
| Sheep | `art/card_sheep` | `Sheep` |
| Scissors | `art/card_scissors` | `Scissors` |

Card fronts are 512 × 512, each sprite big and centred on a soft sand, sky or grass tile. All in Storage under
`games/memory-hajj/v1/art/`; placeholders from `content/games/memory-hajj/placeholders.py` until the art arrives.

## 29. Play → Memory: Ramadan nights

Redrawn 2026-12-25 (`content/games/redraw/ramadan.py`). The soup is the Sunnah kitchen's broth.

A memory game on the memory engine (section 25): `content/games/memory-ramadan/memory-ramadan.json` (type `memory`,
stored as `games/memory-ramadan`), "20 cards": 10 pairs in two rows of ten. No intro, facts or done line; stars as in
Hajj journey. No voice.

**No people, faces or hands.** Warm night colours: each object big and centred on a deep navy tile (`#2B3A67`, a
darker step along the bottom-left) with a soft amber glow behind it and a few small gold stars.

| Asset | Name | Notes |
|---|---|---|
| Card back | `art/card_back_ramadan`: deep navy, small gold stars, a big crescent with a star in the middle; 600 × 800 (3:4), cropped to fill | |
| Crescent moon | `art/card_crescent` | the crescent and a star |
| Lantern | `art/card_lantern` | the journeys' `Lantern` sprite |
| Dates | `art/card_dates` | a wooden bowl of dates |
| Glass of water | `art/card_water` | |
| Bowl of soup | `art/card_soup` | with a spoon and steam |
| Suhur alarm | `art/card_suhur_clock` | a two-bell alarm clock, marks only, no numbers |
| Charity box | `art/card_charity_box` | a coin going in, a heart on the front, no writing |
| Moon telescope | `art/card_telescope` | on a tripod, pointing at a crescent |
| Masjid at night | `art/card_night_masjid` | the journeys' `MasjidSmall` sprite and a crescent |
| Fruit bowl | `art/card_fruit` | |

Card fronts are 512 × 512. All in Storage under `games/memory-ramadan/v1/art/`; placeholders from
`content/games/memory-ramadan/placeholders.py` until the art arrives.
