// Shape of the Play (Activities) tab content in Firestore:
//
//   activity_hub/{sectionId}                 one document per section
//   activity_hub/{sectionId}/items/{itemId}  one document per card in that section
//
// The source of truth is one file per section, content/activity_hub/{sectionId}.json. The file
// name is the section id, and each entry of its "items" array becomes an item document whose id
// is the entry's "id".
import { z } from 'zod';

// Lowercase words joined by underscores, like the badge ids already in Firestore (barakah_builder)
export const slug = z.string().regex(/^[a-z][a-z0-9]*(_[a-z0-9]+)*$/, 'use lowercase_with_underscores');
// A card's id. A card that opens an activity carries that activity's id, and those use hyphens (memory-masjid)
const itemId = z.string().regex(/^[a-z][a-z0-9]*([_-][a-z0-9]+)*$/, 'use lowercase words joined by _ or -');
const text = z.string().trim().min(1);
const order = z.number().int().positive();
const hexColor = z.string().regex(/^#[0-9A-F]{6}$/, 'use an uppercase hex colour like #4A7FE0');

// A file path inside the Storage bucket: no leading slash, no "..", ending in an image extension.
// (Chapters and stories store full download URLs instead; activity cards store the bare path.)
const storagePath = z.string().regex(
  /^(?!\/)(?!.*\.\.)[A-Za-z0-9_\-]+(\/[A-Za-z0-9_\-.]+)*\.(svg|png|jpg|jpeg|webp)$/,
  'use a Storage path like activities/hajj/card.svg',
);

// Which header icon the apps draw for a section
export const sectionIcons = ['path', 'search', 'book', 'cards', 'paintbrush', 'sparkle'];

export const styleSchema = z.object({
  layout: z.enum(['row', 'grid']),
  cardSize: z.enum(['large', 'medium', 'small']),
  headerColor: hexColor,
  // The section's colour: its lit tab, and the cards' tint when a card has none of its own
  accentColor: hexColor,
  // The pale band behind the section's cards; without one the apps use a pale accentColor
  bandColor: hexColor.optional(),
}).strict();

// Stored as activity_hub/{sectionId}/items/{itemId}
export const itemDocSchema = z.object({
  title: text,
  subtitle: text,
  // Shown next to the gold star, e.g. "14 stops"
  countLabel: text,
  // The card's own colour behind its title, matching its picture; without one the apps use a pale accentColor
  tint: hexColor.optional(),
  // Name of the illustration bundled in both apps, e.g. "journey_hajj"
  cardArt: text,
  // Optional hosted copy of the illustration, for cards added after an app release: a path inside
  // the project's Storage bucket, e.g. "activities/hajj/card.svg"
  cardArtRemote: storagePath.nullable(),
  // Raised by hand each time the picture at cardArtRemote is redrawn, so phones that kept the old one download it again
  cardArtVersion: z.number().int().min(1).optional(),
  badge: z.literal('new').nullable(),
  premium: z.boolean(),
  visible: z.boolean(),
  // With visible: false, builds whose hub format is this number or higher still show the card,
  // so a new card type goes live for new builds only. 2 = builds that open "treasure-room", 3 = builds that open "workshop", 4 = builds that open "sky", 5 = builds that open "body".
  showFrom: z.number().int().min(2).optional(),
  order,
  // "collection": the card opens a chapter screen; activities/{id} is a collection that lists the chapters
  // "collection": opens a chapter screen. "safari": opens a panorama of things to find.
  // "garden": opens beds of plants to grow. "kitchen": opens a recipe book. "voyage": opens a boat voyage.
  // "colouring": opens a colouring book; colouring_books/{id} lists its pages.
  // "book": opens the Bookshelf, every "book" card's books/{id} standing on its shelves.
  // "gates": opens Gates of Jannah's garden path of doors; activities/{id} is its "gates" document.
  // "playground": opens a sky playground (Signs in nature); activities/{id} is its "playground" document.
  // "treasure-room": opens a treasure room of gems (Amazing Quran); activities/{id} is its "treasure-room" document.
  // "memory": opens a memory game; games/{id} is its "memory" document (games.schema.mjs). Builds before the memory
  // engine read the type as plain text and ignore it, so the card simply does nothing there, as before.
  // "match-lines": opens a draw-the-line matching game; games/{id} is its "match-lines" document. Same for older builds.
  // "order-timeline": opens a put-in-order game along a trail; games/{id} is its "order-timeline" document. Same for older builds.
  type: z.enum(['collection', 'safari', 'garden', 'kitchen', 'voyage', 'colouring', 'book', 'gates', 'playground', 'treasure-room', 'workshop', 'sky', 'body', 'memory', 'match-lines', 'order-timeline']).optional(),
}).strict();

// Stored as activity_hub/{sectionId}
export const sectionDocSchema = z.object({
  title: text,
  icon: z.enum(sectionIcons),
  order,
  visible: z.boolean(),
  style: styleSchema,
}).strict();

const duplicates = (values) => [...new Set(values.filter((v, i) => values.indexOf(v) !== i))];

// One content/activity_hub/{sectionId}.json file: the section's fields plus its items
export const sectionFileSchema = sectionDocSchema.extend({
  items: z.array(itemDocSchema.extend({ id: itemId }).strict()),
}).strict().superRefine((section, ctx) => {
  for (const d of duplicates(section.items.map((it) => it.id))) {
    ctx.addIssue({ code: z.ZodIssueCode.custom, path: ['items'], message: `duplicate item id: ${d}` });
  }
  for (const d of duplicates(section.items.map((it) => it.order))) {
    ctx.addIssue({ code: z.ZodIssueCode.custom, path: ['items'], message: `duplicate item order: ${d}` });
  }
});

/** Checks that hold across files. `sections` is [{ id, data }] of already-valid files. */
export function crossSectionIssues(sections) {
  return duplicates(sections.map((s) => s.data.order))
    .map((d) => `two sections share order ${d}: ${sections.filter((s) => s.data.order === d).map((s) => s.id).join(', ')}`);
}
