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
export const sectionIcons = ['path', 'search', 'book', 'cards'];

export const styleSchema = z.object({
  layout: z.enum(['row', 'grid']),
  cardSize: z.enum(['large', 'medium', 'small']),
  headerColor: hexColor,
  accentColor: hexColor,
}).strict();

// Stored as activity_hub/{sectionId}/items/{itemId}
export const itemDocSchema = z.object({
  title: text,
  subtitle: text,
  // Shown next to the gold star, e.g. "14 stops"
  countLabel: text,
  // Name of the illustration bundled in both apps, e.g. "journey_hajj"
  cardArt: text,
  // Optional hosted copy of the illustration, for cards added after an app release: a path inside
  // the project's Storage bucket, e.g. "activities/hajj/card.svg"
  cardArtRemote: storagePath.nullable(),
  badge: z.literal('new').nullable(),
  premium: z.boolean(),
  visible: z.boolean(),
  order,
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
  items: z.array(itemDocSchema.extend({ id: slug }).strict()),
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
