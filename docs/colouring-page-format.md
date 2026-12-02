# Colouring page format

The contract for every colouring page. Each page is one SVG file at
`content/colouring/{bookId}/{pageId}.svg`. `scripts/content-seed/seed-colouring.mjs` validates every page against
this before it uploads anything (`colouring-format.mjs` holds the checks), and both apps rely on it.

## The canvas

- `viewBox="0 0 1600 900"` (16:9 landscape). No `width` or `height` attributes.

## Fills: `<g id="fills">`

Holds every colourable area. Each child is its own closed shape: `path`, `circle`, `ellipse`, `rect` or `polygon`,
directly inside the group (no nested groups). A path may use M, L, H, V, C, S, Q, T and Z (absolute or relative) but no arcs (A), which
the apps don't draw.

A colourable area has:

- `id="r-<name>"`, unique within the page (for example `r-sky`, `r-cloud-1`, `r-tulip-3`)
- `data-colour="#RRGGBB"`: its reference colour, used for colour by number and the finished preview. It is always
  one of the palette's solid colours (below), so colour by number can name a swatch.
- `fill="#FFFFFF"`: it starts white

A locked area is in the same group, with:

- `id="r-<name>"` as above
- `data-locked="true"`
- `fill` set to its fixed colour (no `data-colour` needed)
- `data-note="…"`: the line shown when a child taps it

Fills are drawn in document order, so later shapes sit on top of earlier ones. A big backdrop (the sky, the
ground) can lie under the things in front of it; a tap fills the topmost shape under the finger, and the parts of
a shape that something covers are simply never seen. This is how neighbouring regions share their edges with no
gaps: nothing white can show between colours.

## Lines: `<g id="lines">`

Holds all the outlines and sits above `fills` (it comes after it in the file).

- `stroke="#2B2B33"`, `stroke-width` 5 to 6, `stroke-linecap="round"`, `stroke-linejoin="round"`, `fill="none"`.
  These may be set once on the group or on each line.
- The apps never let taps hit this group.

## Sizes

- Every colourable area must show at least about 40 by 40 units, so small fingers can tap it. The check measures
  what is actually visible (after whatever sits on top of it): the visible part must span at least 40 by 40 units
  and cover at least 800 square units. Tiny details are either merged into a bigger region or locked.
- Every point of the page must be covered by some fill, so the white of the paper never shows through.

## Not allowed

- `<text>`, `<image>`, `<style>`, `<filter>`, `<mask>`, `<clipPath>`, `<pattern>`, `<use>`, `<foreignObject>`,
  `<script>`, or any `href` (external references).
- People, faces or hands anywhere, except ordinary children in the Kind hearts book (below). Animals may have simple
  faces drawn in the lines (an eye, a nostril, a small smile).
- Words on the page. Duas and messages go in the page's caption.

## Faces (Kind hearts book only)

- Ordinary children may be shown with simple faces, as a picture book draws them: soft eyebrows, almond eyes with
  round pupils (or closed curves, for a child making dua), a small nose, a gentle smile and small rosy cheeks. Girls
  have a small lash at the outer corner of each eye. Face features are drawn in `<g id="lines">`, never as fill
  regions.
- Skin is a fillable region (`r-skin-…`) with a skin colour as its `data-colour`. Hijabs, kufis, clothes and hair are
  separate regions.
- Never draw prophets, companions, angels or any religious figure, in any book. Adults appear only as part of the
  scene (a door, a gate, a house), never as figures.
- Children are dressed modestly: girls in long dresses with a hijab, boys in a thobe or a shirt and trousers, some
  with a kufi.

## Sacred colours

These are always locked, in these colours:

| What | Colour |
|---|---|
| The Kaaba's kiswa | `#1F1F24` |
| The Kaaba's gold band and door | `#E8B33A` |
| Masjid an-Nabawi's green dome | `#6FAF5B` |
| The Dome of the Rock's gold dome | `#E8B33A` |

## The palette's solid colours

`data-colour` values come from these.

| Pastels | | Brights | |
|---|---|---|---|
| baby blue | `#BFDDF2` | sky blue | `#5BA8E0` |
| blush pink | `#F6C6CF` | rose | `#E87A90` |
| lavender | `#D7C8EE` | purple | `#9B7FD1` |
| butter yellow | `#F8E3A0` | sunflower | `#F2C744` |
| mint | `#C9EBD8` | leaf green | `#6FB45A` |
| peach | `#F8D1B0` | orange | `#F29A55` |
| soft green | `#B8DDA0` | brown | `#A6714B` |
| warm cream | `#FBF3E3` | grey | `#9A958C` |
| | | black | `#2B2B33` |
| | | white | `#FFFFFF` |

Skin, after the pastels in the palette, light to deep, so every child can colour someone who looks like them. A
child's skin is a region named `r-skin-…` with one of these as its `data-colour`.

| | | | | | |
|---|---|---|---|---|---|
| skin-1 `#F9DCC4` | skin-2 `#F1C29B` | skin-3 `#D9A06F` | skin-4 `#B5784A` | skin-5 `#8A5634` | skin-6 `#5E3A24` |

More colours:

| | | | |
|---|---|---|---|
| coral | `#F28C7A` | red | `#E05555` |
| bubblegum pink | `#F29CC0` | berry | `#C2508F` |
| turquoise | `#7FD3D0` | teal | `#3FAFA6` |
| navy | `#3A5BA0` | indigo | `#6C63C9` |
| forest green | `#3E8E4F` | lime | `#B5CC52` |
| mustard | `#E0A82E` | sand | `#E3C9A0` |
| light grey | `#D3D0CA` | chocolate | `#6E4A33` |

## What the validator checks

- Both groups exist, `fills` before `lines`, and the `viewBox` is right with no width or height.
- Every fill shape is an allowed shape with a unique `r-` id.
- Unlocked fills have a palette `data-colour` and `fill="#FFFFFF"`.
- Locked fills have `data-locked="true"`, a fill colour and a `data-note`.
- Lines have no fill, the outline colour, a width of 5 to 6, and round caps and joins.
- No disallowed element or reference anywhere.
- No region shows less than the minimum size (it names the region), and no part of the page is left uncovered.

## Where pages live

- In the repo: `content/colouring/{bookId}/book.json` and `content/colouring/{bookId}/{pageId}.svg`. A book may also
  keep the script that draws its pages (`draw.py`, using `content/colouring/draw_lib.py`) and its region list
  (`regions.md`).
- `node scripts/content-seed/seed-colouring.mjs --list` checks every page and lists its regions; `--previews` also
  saves the finished previews in `scripts/content-seed/previews/`; `--dry-run` compares with what's live; with no
  option it publishes.
- Storage: `colouring/{bookId}/{pageId}.svg` and its finished preview `colouring/{bookId}/{pageId}-preview.png`
  (1600 by 900, rendered from the reference colours on white).
- Firestore `colouring_books/{bookId}`: `title`, `subtitle`, `order`, `visible`, `cover` (the first page's preview),
  `version` (goes up whenever the book or a page changes; the apps cache a book's SVGs under it), `contentHash`, and
  `pages`: `id`, `title`, `caption`, `premium`, `order`, `svg`, `preview`, `regions` (how many can be coloured).
- A child's progress: `users/{uid}/colouring/{pageId}`: `fills` (region id to swatch id), `done`, `doneAt`,
  `updatedAt`.
