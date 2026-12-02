// Shape of a book, books/{bookId}: a pop-up picture book read in the Bookshelf. The source of truth is
// content/books/{bookId}/{bookId}.json (the folder name is the book id), and its pictures sit beside it in art/.
// They go to Storage under the book's storagePath, which ends in v{version}/ so a new version never overwrites
// pictures an older app still shows.
//
// A page has its picture on the left and its words on the right. A gate page (Gates of Jannah) also has the gate's
// name in English and Arabic, where the name comes from, and a deed to do today. A page may have one interaction.
// Both apps have to implement each interaction type, so new ones are added here on purpose; an app that meets a type
// it doesn't know shows the page without it, so a newer book never breaks an older app.
//
// Interactions:
//   popup          tap the picture and its parts rise up from the page (art/parts/{part}.webp)
//   door           a closed arched door; tap it and it swings open onto artOpen. The page turns once it is open.
//   wudu-then-say  tap the wudu steps in order (art/wudu/{step}.webp), then the words to say, then every door opens
//   slider         drag a handle along a track and the parts move with it (art/slider/{page}/{part}.webp):
//                  orbit  each part goes round its own loop, side by side, never touching (exactly two parts)
//                  arc    the first part (the sun) crosses the sky from sunrise to sunset as the sky colour changes; the
//                         others are whole pictures over the page (the moon, the stars) that fade in once it has set.
//                         The page picture is the land with a clear sky, so the sky drawn behind it shows through.
//   reveal         glowing spots on the picture; tapping one plays its effect and reveals its part
//                  (art/reveal/{reveals}.webp, a whole picture over the page). The page turns once every spot is done.
//                  effect: rain (drops fall from the spot, then the part grows up from the ground), pop (the part
//                  springs out from the spot) or spread (the part spreads out from the spot in a widening circle)
//   say            the words to say, a tap to reveal each line, then the outro. The page turns once that's done.
// A page may also have a title (a heading over its words), an ayah (a soft card under the words: the Arabic, how to
// say it, what it means, and its reference) and lookOutside (a small "Look outside!" box at the bottom).
import { z } from 'zod';

const hyphenId = z.string().regex(/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/, 'use lowercase-with-hyphens');
const partId = z.string().regex(/^[a-z][a-z0-9]*([_-][a-z0-9]+)*$/, 'use lowercase, with underscores or hyphens');
const text = z.string().trim().min(1);
const frac = z.number().min(0).max(1);
const artPath = z.string().regex(/^art\/[a-z0-9_/-]+\.webp$/, 'a picture in art/, as .webp');

const sayLine = z.object({ arabic: text, transliteration: text, meaning: text }).strict();

const popup = z.object({
  type: z.literal('popup'),
  prompt: text,
  /** Each part is art/parts/{part}.webp, drawn over the picture, rising up when the picture is tapped */
  parts: z.array(partId).min(1),
}).strict();

const door = z.object({
  type: z.literal('door'),
  prompt: text,
}).strict();

const wuduThenSay = z.object({
  type: z.literal('wudu-then-say'),
  prompt: text,
  /** In order; each has its icon at art/wudu/{id}.webp */
  wuduSteps: z.array(z.object({ id: hyphenId, label: text }).strict()).min(1),
  /** Revealed a line at a time: the Arabic, how to say it, and what it means */
  say: z.array(sayLine).min(1),
  outro: text,
}).strict();

const slider = z.object({
  type: z.literal('slider'),
  prompt: text,
  track: z.enum(['orbit', 'arc']),
  /** Each is art/slider/{page}/{part}.webp: orbit, every part a 300 x 300 sprite; arc, the first a 300 x 300 sprite and the rest 1200 x 1200 */
  parts: z.array(partId).min(1),
}).strict();

const reveal = z.object({
  type: z.literal('reveal'),
  prompt: text,
  effect: z.enum(['rain', 'pop', 'spread']).default('spread'),
  /** Each spot glows at x, y (fractions of the picture); tapping it reveals art/reveal/{reveals}.webp */
  spots: z.array(z.object({ id: hyphenId, reveals: hyphenId, x: frac, y: frac }).strict()).min(1),
}).strict();

const say = z.object({
  type: z.literal('say'),
  say: z.array(sayLine).min(1),
  outro: text,
}).strict();

export const interaction = z.discriminatedUnion('type', [popup, door, wuduThenSay, slider, reveal, say]);

const page = z.object({
  id: hyphenId,
  order: z.number().int().min(1),
  art: artPath,
  /** The picture once the door (or every door) is open */
  artOpen: artPath.optional(),
  /** A heading over the words */
  title: text.optional(),
  /** Three or four short lines */
  text: z.array(text).min(1).max(4),
  /** A verse, in a soft card under the words: the Arabic large, how to say it, what it means, and a small reference chip */
  ayah: z.object({ arabic: text, transliteration: text, meaning: text, ref: text }).strict().optional(),
  /** A small "Look outside!" box at the bottom of the words, read after the ayah */
  lookOutside: text.optional(),
  gateName: text.optional(),
  gateNameAr: text.optional(),
  /** Where the gate's name comes from: named in hadith, or mentioned by scholars */
  nameSource: z.enum(['hadith', 'scholars']).optional(),
  /** "A deed I can do today" */
  deed: text.optional(),
  /** Shown as a small chip under the text */
  source: text.optional(),
  /**
   * Where each door is in the picture, as fractions of its width and height: the box round the arched doorway (its
   * top is a half circle as wide as the box). A door page has one; the wudu page one for each gate. The app cuts each
   * door out of art and swings it open over artOpen.
   */
  doors: z.array(z.object({ x: frac, y: frac, w: frac, h: frac }).strict()).min(1).optional(),
  interaction: interaction.optional(),
}).strict();

const question = z.object({
  question: text,
  options: z.array(text).min(2).max(4),
  /** The index of the right option */
  answer: z.number().int().min(0),
  explain: text,
}).strict();

export const bookSchema = z.object({
  type: z.literal('book'),
  version: z.number().int().min(1),
  premium: z.boolean(),
  storagePath: z.string().regex(/^books\/[a-z0-9-]+\/v\d+\/$/, 'books/{bookId}/v{version}/'),
  title: text,
  subtitle: text,
  cover: artPath,
  badge: z.object({ id: z.string().regex(/^[a-z][a-z0-9_]*$/), label: text }).strict(),
  pages: z.array(page).min(1),
  quiz: z.array(question).min(1),
  note: text.optional(),
  /**
   * Written by narrate-book.mjs: for each clip ({page}_title, {page}_text, {page}_ayah_arabic, {page}_ayah_meaning,
   * {page}_look, {page}_deed, wudu_{step}, say_{n}_arabic, say_{n}_meaning, outro, quiz_{n}_question,
   * quiz_{n}_explain), the text sent to text-to-speech and, once recorded,
   * the clip and its word timings, relative to storagePath.
   */
  audio: z.record(z.string().regex(/^[a-z0-9_-]+$/), z.object({
    tts: text,
    file: z.string().regex(/^audio\/[a-z0-9_-]+\.mp3$/).optional(),
    words: z.string().regex(/^audio\/[a-z0-9_-]+\.words\.json$/).optional(),
  }).strict()).optional(),
}).strict();

/** What the schema can't say: ids and orders, what each page type needs, and where the pictures are */
export function bookIssues(id, book) {
  const issues = [];
  if (book.storagePath !== `books/${id}/v${book.version}/`) issues.push(`storagePath must be books/${id}/v${book.version}/ (the folder name and the version)`);
  const ids = new Set();
  book.pages.forEach((p, i) => {
    if (ids.has(p.id)) issues.push(`page ${p.id}: listed twice`);
    ids.add(p.id);
    if (p.order !== i + 1) issues.push(`page ${p.id}: order ${p.order}, but it is page ${i + 1} (pages go in order, from 1)`);
    const gate = [p.gateName, p.gateNameAr, p.nameSource, p.deed];
    if (gate.some((v) => v !== undefined) && gate.some((v) => v === undefined)) issues.push(`page ${p.id}: a gate page needs gateName, gateNameAr, nameSource and deed together`);
    const kind = p.interaction?.type;
    if ((kind === 'door' || kind === 'wudu-then-say') && !p.artOpen) issues.push(`page ${p.id}: a ${kind} page needs artOpen, the picture once it is open`);
    if (p.artOpen && kind !== 'door' && kind !== 'wudu-then-say') issues.push(`page ${p.id}: artOpen is only shown by a door or wudu-then-say page`);
    if (kind === 'door' && p.doors?.length !== 1) issues.push(`page ${p.id}: a door page needs doors, with its one door`);
    if (kind === 'wudu-then-say' && !p.doors?.length) issues.push(`page ${p.id}: a wudu-then-say page needs doors, every door that swings open at its end`);
    if (p.doors && kind !== 'door' && kind !== 'wudu-then-say') issues.push(`page ${p.id}: doors are only used by a door or wudu-then-say page`);
    for (const d of p.doors ?? []) if (d.x + d.w > 1.0001 || d.y + d.h > 1.0001) issues.push(`page ${p.id}: a door reaches past the picture's edge`);
    const it = p.interaction;
    if (it?.type === 'slider' && it.track === 'orbit' && it.parts.length !== 2) issues.push(`page ${p.id}: an orbit slider has exactly two parts, each on its own loop`);
    if (it?.type === 'slider' && new Set(it.parts).size !== it.parts.length) issues.push(`page ${p.id}: a slider part is listed twice`);
    if (it?.type === 'reveal') {
      if (new Set(it.spots.map((x) => x.id)).size !== it.spots.length) issues.push(`page ${p.id}: two spots share an id`);
      if (new Set(it.spots.map((x) => x.reveals)).size !== it.spots.length) issues.push(`page ${p.id}: two spots reveal the same part`);
    }
  });
  // Every book-wide clip name (say_{n}_…, outro) must come from one page
  const sayPages = book.pages.filter((p) => p.interaction?.type === 'say' || p.interaction?.type === 'wudu-then-say');
  if (sayPages.length > 1) issues.push(`pages ${sayPages.map((p) => p.id).join(', ')}: only one page in a book may have words to say (their clips are named say_{n} and outro)`);
  const reveals = book.pages.flatMap((p) => (p.interaction?.type === 'reveal' ? p.interaction.spots.map((x) => x.reveals) : []));
  if (new Set(reveals).size !== reveals.length) issues.push('two reveal spots in the book reveal parts with the same name (they share art/reveal/)');
  book.quiz.forEach((q, i) => {
    if (q.answer >= q.options.length) issues.push(`quiz ${i + 1}: answer ${q.answer} is not one of its ${q.options.length} options`);
  });
  return issues;
}

/** Every picture the book shows, relative to its folder */
export function bookArt(book) {
  const art = new Set([book.cover]);
  for (const p of book.pages) {
    art.add(p.art);
    if (p.artOpen) art.add(p.artOpen);
    const it = p.interaction;
    if (it?.type === 'popup') for (const part of it.parts) art.add(`art/parts/${part}.webp`);
    if (it?.type === 'wudu-then-say') for (const s of it.wuduSteps) art.add(`art/wudu/${s.id}.webp`);
    if (it?.type === 'slider') for (const part of it.parts) art.add(`art/slider/${p.id}/${part}.webp`);
    if (it?.type === 'reveal') for (const spot of it.spots) art.add(`art/reveal/${spot.reveals}.webp`);
  }
  return [...art];
}
