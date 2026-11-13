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

- Faceless. A rounded head and a rounded body. No eyes, nose, mouth, eyebrows or ears, and no
  shapes that suggest them.
- Simple limbs or none. Hands are mitten shapes at most.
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

## 7. Hajj asset list

### Scenes (14)

All 1920 x 1080 WebP at `activities/hajj/v1/scenes/`. "Must show" positions are the anchors in
hajj.json; the app puts a glowing spot or an object exactly there.

| File | Stop | Must show, and where |
|---|---|---|
| `ihram.webp` | 1 Ihram | The miqat by day. A miqat marker with no writing at (0.20, 0.40); a washing area at (0.50, 0.45); a small masjid at (0.80, 0.38). Clear ground at (0.35, 0.45) and (0.65, 0.45), where the two figures stand. |
| `tawaf.webp` | 2 Tawaf | The courtyard of Masjid al-Haram, the Kaaba centred at (0.50, 0.45), about 20 % of the image height. Black Stone corner at (0.44, 0.50); Maqam Ibrahim at (0.60, 0.58); the low curved wall of Hijr Isma'il at (0.36, 0.40). Open paving all round the Kaaba for the walking track. |
| `zamzam.webp` | 3 Zamzam | A Zamzam drinking fountain at (0.50, 0.45), with room beside it for a cup. |
| `sai.webp` | 4 Sa'i (also shown in stop 12) | The walkway between the hills. Safa at (0.12, 0.50), Marwah at (0.88, 0.50), a straight clear path between them, and the green lights overhead at (0.50, 0.30). |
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
| `man` | ihram-3 (wash), ihram-4 and mina-2 (dress) | A man before ihram, as the base that the izar, rida and sandals go onto. He must not already be wearing a shirt or a cap, because those are the wrong items in the same step. |
| `woman` | ihram-3 (wash), ihram-5 (dress) | A woman before she is dressed for ihram, as the base that the long dress, headscarf and shoes go onto. |
| `man_ihram` | trim-2, shave-1 | A man in ihram: white izar and rida, head uncovered, sandals. |
| `woman_ihram` | trim-2, shave-1 | A woman in ihram: long loose dress (any colour except gold), headscarf, shoes, face and hands uncovered. |

Dress slots (proposal, to confirm when the dress step is built): `head`, `shoulders`, `body`,
`waist`, `feet`. Each wearable sprite is drawn so that it sits on the figure when centred on its
slot.

### Sprites (27)

`viewBox="0 0 200 200"`. Bundled in both apps. All of these are touched or carried, so gold
accents are allowed on them, but ihram clothing stays white.

| Name | Used in | Purpose |
|---|---|---|
| `water_jug` | ihram-3 | Dragged to each figure to wash. |
| `nail_clippers` | ihram-3 | Dragged to each figure to trim nails. |
| `izar` | ihram-4, mina-2 | White cloth for the waist. Correct item. |
| `rida` | ihram-4, mina-2 | White cloth for the shoulders. Correct item. Must look different from the izar at a glance (folded differently, or longer). |
| `ihram_sandals` | ihram-4, mina-2 | Simple sandals, top of the foot uncovered. Correct item. |
| `shirt` | ihram-4, mina-2 | A stitched shirt. Wrong item. |
| `cap` | ihram-4 | A cap. Wrong item. |
| `long_dress` | ihram-5 | Long loose dress. Correct item. |
| `headscarf` | ihram-5 | Headscarf. Correct item. |
| `simple_shoes` | ihram-5 | Comfortable shoes. Correct item. |
| `perfume` | ihram-5 | Perfume bottle. Wrong item. |
| `gloves` | ihram-5 | A pair of gloves. Wrong item. |
| `zamzam_cup` | zamzam-2 | Cup dragged to the fountain. Needs an empty and a full state (two named groups). |
| `scissors` | trim-2, shave-1 | Dragged to each figure. |
| `dua_family` | arafat-5 | "My family": a home with a heart. No people. |
| `dua_heart` | arafat-5 | "Forgiveness": a heart. |
| `dua_door` | arafat-5 | "Jannah": an open door or gate with light. |
| `dua_book` | arafat-5 | "Knowledge": an open book with blank pages. |
| `pebble` | muzdalifah-2 | A small pebble, chickpea-sized. 9 are shown. |
| `rock` | muzdalifah-2 | A big rock, clearly too big next to a pebble. 3 are shown. |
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
| Stamps `umrah_done` and `little_hajji` | trim-4, wada-4 | The same gold star disc for both, drawn in code. Suggested names: `stamp_umrah_done`, `stamp_little_hajji`. |
| The guide (mascot) | Every screen, bottom-left | The app's existing moon character, `moon_progress_thumb`. |
| The pouch | muzdalifah-2, target at (0.80, 0.50) | No sprite name. It reacts when pebbles go in, so it should be a sprite. |
| The Zamzam fountain, the sky | zamzam-2, arafat-5 | No sprite name. Assumed to be part of the scene. |
| Walking marker for tawaf and sa'i | trace steps | Gold footprints, drawn in code. |
| Hotspot spots, ticks, the hint hand | explore steps and hints | Drawn in code. |

### Missing today

Nothing in this list exists yet: 14 scenes, 4 figures, 27 sprites, 2 stamps. Storage holds only
`activities/hajj/card.svg`. Until the art arrives the apps draw placeholders in code: the scenes
(sky, sand, sun or moon, and a Kaaba on the three tawaf stops), the stamp, the four figures, and
every sprite (a simple drawing for some, a plain white tile with a coloured disc for the rest).
