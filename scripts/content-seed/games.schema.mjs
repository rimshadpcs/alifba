// The Play section's games: content/games/{id}/{id}.json, stored as games/{id}.
//
// type "memory": a memory game. Every open (and every "Play again") the apps build a deck of two cards per pair, shuffle
// it (Fisher–Yates, the system's random generator, never the previous layout, never saved) and lay it face down in a
// grid of grid.columns x grid.rows. Flip two cards: a match stays face up and shows its fact as text; no match flips
// back after about a second. Each pair of flips is one move; no timer, no losing. All pairs found: doneText and 1 to 3
// stars (3 at or under stars.three moves, 2 at or under stars.two, else 1). Progress (users/{uid}/game_progress/{id}):
// bestStars, bestMoves, timesPlayed, updatedAt; nothing mid-game.
//
// Pictures, relative to storagePath: art/{cardBack}.webp and art/{pair.art}.webp. No voice: the apps play only their
// own bundled sound effects (flip, chime, whoosh, fanfare), with a sound on/off toggle saved per user. The optional
// "narration" blocks (narrate-safari.mjs) are kept in the schema for a game that may want voice later; the apps ignore
// them today.
import { z } from 'zod';

const text = z.string().trim().min(1);
const id = z.string().regex(/^[a-z][a-z0-9]*([_-][a-z0-9]+)*$/, 'use lowercase words joined by _ or -');
const artName = z.string().regex(/^[a-z][a-z0-9_]*$/, 'an art name is lowercase_with_underscores (art/{name}.webp)');
const clip = z.object({ tts: text, audio: z.string().regex(/^audio\/[a-z0-9_]+\.mp3$/).optional(), words: z.string().optional() }).strict();

const pair = z.object({
  id,
  name: text,
  // A game may leave out the Arabic name and the fact (then nothing shows in the dialog on a match)
  nameAr: text.optional(),
  art: artName,
  fact: text.optional(),
  narration: z.object({ name: clip, nameAr: clip, fact: clip }).partial().strict().optional(),
}).strict();

export const memorySchema = z.object({
  type: z.literal('memory'),
  version: z.number().int().min(1),
  // Raised each time its pictures are redrawn under the same names (upload-activity-art.mjs does it)
  artVersion: z.number().int().min(1).optional(),
  premium: z.boolean(),
  storagePath: z.string().regex(/^games\/[a-z0-9-]+\/v\d+\/$/, 'games/{id}/v{n}/'),
  cardArt: text,
  title: text,
  // Optional: without it there's no intro line on the first open
  intro: text.optional(),
  cardBack: artName,
  shuffle: z.literal('every-open'),
  grid: z.object({ columns: z.number().int().min(2).max(12), rows: z.number().int().min(1).max(6) }).strict(),
  stars: z.object({ three: z.number().int().min(1), two: z.number().int().min(1) }).strict(),
  pairs: z.array(pair).min(2),
  // Optional: without it the end card shows only the stars and the moves
  doneText: text.optional(),
  narration: z.object({ intro: clip, done: clip }).partial().strict().optional(),
}).strict().superRefine((g, ctx) => {
  if (g.grid.columns * g.grid.rows !== g.pairs.length * 2) {
    ctx.addIssue({ code: 'custom', path: ['grid'], message: `columns x rows (${g.grid.columns} x ${g.grid.rows} = ${g.grid.columns * g.grid.rows}) must equal pairs x 2 (${g.pairs.length * 2})` });
  }
  if (g.stars.three > g.stars.two) ctx.addIssue({ code: 'custom', path: ['stars'], message: 'stars.three (moves for 3 stars) must be at most stars.two' });
  if (g.stars.three < g.pairs.length) ctx.addIssue({ code: 'custom', path: ['stars', 'three'], message: `at least ${g.pairs.length} moves are needed to find ${g.pairs.length} pairs` });
  const dup = (vals) => [...new Set(vals.filter((v, i) => vals.indexOf(v) !== i))];
  for (const d of dup(g.pairs.map((p) => p.id))) ctx.addIssue({ code: 'custom', path: ['pairs'], message: `pair id "${d}" is used twice` });
  for (const d of dup(g.pairs.map((p) => p.art))) ctx.addIssue({ code: 'custom', path: ['pairs'], message: `art "${d}" is used by two pairs` });
  if (g.pairs.some((p) => p.art === g.cardBack)) ctx.addIssue({ code: 'custom', path: ['cardBack'], message: 'the card back must not be a pair\'s art' });
});

/** Every picture a memory game needs, relative to its storagePath */
export const memoryArtList = (g) => [g.cardBack, ...g.pairs.map((p) => p.art)].map((n) => `art/${n}.webp`);

/** Every clip a memory game's narration points at */
export const memoryClips = (g) => [g.narration?.intro, g.narration?.done, ...g.pairs.flatMap((p) => [p.narration?.name, p.narration?.nameAr, p.narration?.fact])];

// type "match-lines": draw a line from each name on the left to its sign on the right. Every open (and "Play again")
// the apps pick rounds x pairsPerRound pairs at random from the pool, split them into rounds, and shuffle each round's
// left and right columns separately; nothing about the layout is saved. A right join snaps and stays; a wrong one
// shrinks back, no penalty. No timer or score. Voice: the intro once on open, and a pair's clue from the lightbulb, after
// hintAfterSeconds with no joins, or after 2 wrong tries from the same card. Progress: users/{uid}/game_progress/{id}
// { completed: true, updatedAt }.
//
// Pictures: art/{nameCard}.webp (the name cards' soft background) in storagePath. The signs (right.art) are the
// Prophets' trail stickers, which both apps draw in code by name (drawNamedSprite), so they are not files. Name cards
// are text only: no prophet is ever shown. Clips (narrate-safari.mjs): audio/intro.mp3 and audio/{id}_clue.mp3.
const hex = z.string().regex(/^#[0-9A-Fa-f]{6}$/, 'a colour is #RRGGBB');
const sticker = z.string().regex(/^sticker_[a-z0-9_]+$/, 'a sign is one of the trail stickers the apps draw (sticker_…)');
const linePair = z.object({
  id,
  left: z.object({ text: text, textAr: text, colour: hex }).strict(),
  right: z.object({ art: sticker, label: text }).strict(),
  clue: text,
  narration: z.object({ clue: clip }).strict().optional(),
}).strict();

export const matchLinesSchema = z.object({
  type: z.literal('match-lines'),
  version: z.number().int().min(1),
  // Raised each time its pictures are redrawn under the same names (upload-activity-art.mjs does it)
  artVersion: z.number().int().min(1).optional(),
  premium: z.boolean(),
  storagePath: z.string().regex(/^games\/[a-z0-9-]+\/v\d+\/$/, 'games/{id}/v{n}/'),
  cardArt: text,
  title: text,
  intro: text,
  hintAfterSeconds: z.number().int().min(3).max(60),
  rounds: z.number().int().min(1).max(6),
  pairsPerRound: z.number().int().min(2).max(5),
  pick: z.literal('random-every-open'),
  nameCard: artName,
  pairs: z.array(linePair).min(2),
  narration: z.object({ intro: clip }).strict().optional(),
}).strict().superRefine((g, ctx) => {
  if (g.pairs.length < g.rounds * g.pairsPerRound) {
    ctx.addIssue({ code: 'custom', path: ['pairs'], message: `${g.pairs.length} pairs, but rounds x pairsPerRound needs at least ${g.rounds * g.pairsPerRound}` });
  }
  const dup = (vals) => [...new Set(vals.filter((v, i) => vals.indexOf(v) !== i))];
  for (const d of dup(g.pairs.map((p) => p.id))) ctx.addIssue({ code: 'custom', path: ['pairs'], message: `pair id "${d}" is used twice` });
  for (const d of dup(g.pairs.map((p) => p.right.art))) ctx.addIssue({ code: 'custom', path: ['pairs'], message: `sign "${d}" is used by two pairs` });
});

/** Every picture file a match-lines game needs (the stickers are drawn by the apps) */
export const matchLinesArtList = (g) => [`art/${g.nameCard}.webp`];

/** Every clip a match-lines game's narration points at */
export const matchLinesClips = (g) => [g.narration?.intro, ...g.pairs.map((p) => p.narration?.clue)];

// type "order-timeline": put cards in order along a trail of slots, earliest at the left. Every open (and "Play
// again") each round picks cardsPerRound prophets at random, each from a different era (those sharing an era never
// meet in a round), the right order being by era; the tray is shuffled for display, never already in order; nothing
// about the layout is saved. Slots fill left to right only: the earliest remaining card snaps in, anything else slides
// back, no penalty. Voice: the intro once on open; a card's hint ("Next comes …") from the lightbulb, after
// hintAfterSeconds without a right placement, or after 2 wrong tries in a row; doneText at the end. Progress:
// users/{uid}/game_progress/{id} { completed: true, updatedAt }.
//
// No picture files: the cards show the Prophets' trail stickers (art), which both apps draw in code by name, and the
// apps draw the trail and its slots. Text only for the people: no prophet is ever shown. Clips (narrate-safari.mjs):
// audio/intro.mp3, audio/done.mp3 and audio/{id}_hint.mp3.
const prophetCard = z.object({
  id,
  name: text,
  nameAr: text,
  art: sticker,
  era: z.number().int().min(1),
  colour: hex,
  hint: text,
  narration: z.object({ hint: clip }).strict().optional(),
}).strict();

export const orderTimelineSchema = z.object({
  type: z.literal('order-timeline'),
  version: z.number().int().min(1),
  // Raised each time its pictures are redrawn under the same names (upload-activity-art.mjs does it)
  artVersion: z.number().int().min(1).optional(),
  premium: z.boolean(),
  storagePath: z.string().regex(/^games\/[a-z0-9-]+\/v\d+\/$/, 'games/{id}/v{n}/'),
  cardArt: text,
  title: text,
  intro: text,
  hintAfterSeconds: z.number().int().min(3).max(60),
  rounds: z.number().int().min(1).max(10),
  cardsPerRound: z.number().int().min(2).max(6),
  // "in-order": round n is the n-th run of cardsPerRound cards by era (needs hub format 9); otherwise random eras each round
  deal: z.enum(['random', 'in-order']).optional(),
  pick: text,
  note: text.optional(),
  doneText: text,
  prophets: z.array(prophetCard).min(2),
  narration: z.object({ intro: clip, done: clip }).partial().strict().optional(),
}).strict().superRefine((g, ctx) => {
  const eras = new Set(g.prophets.map((p) => p.era));
  if (eras.size < g.cardsPerRound) {
    ctx.addIssue({ code: 'custom', path: ['prophets'], message: `${eras.size} different eras, but each round needs ${g.cardsPerRound} (one card per era)` });
  }
  const dup = (vals) => [...new Set(vals.filter((v, i) => vals.indexOf(v) !== i))];
  if (g.deal === 'in-order') {
    for (const d of dup(g.prophets.map((p) => p.era))) ctx.addIssue({ code: 'custom', path: ['prophets'], message: `in order, every card needs its own era, but era ${d} is shared` });
    if (g.rounds * g.cardsPerRound > g.prophets.length) ctx.addIssue({ code: 'custom', path: ['rounds'], message: `in order, ${g.rounds} rounds of ${g.cardsPerRound} need ${g.rounds * g.cardsPerRound} cards, but there are ${g.prophets.length}` });
  }
  for (const d of dup(g.prophets.map((p) => p.id))) ctx.addIssue({ code: 'custom', path: ['prophets'], message: `id "${d}" is used twice` });
  for (const d of dup(g.prophets.map((p) => p.art))) ctx.addIssue({ code: 'custom', path: ['prophets'], message: `sticker "${d}" is used by two cards` });
});

export const gameSchemas = { memory: memorySchema, 'match-lines': matchLinesSchema, 'order-timeline': orderTimelineSchema };

/** Per type: its pictures, its clips, and a one-line summary for the seed script's report */
export const gameKinds = {
  memory: { art: memoryArtList, clips: memoryClips, summary: (g) => `${g.pairs.length} pairs, ${g.grid.columns} x ${g.grid.rows}` },
  'match-lines': { art: matchLinesArtList, clips: matchLinesClips, summary: (g) => `${g.pairs.length} pairs, ${g.rounds} rounds of ${g.pairsPerRound}` },
  'order-timeline': {
    art: () => [],
    clips: (g) => [g.narration?.intro, g.narration?.done, ...g.prophets.map((p) => p.narration?.hint)],
    summary: (g) => `${g.prophets.length} cards in ${new Set(g.prophets.map((p) => p.era)).size} eras, ${g.rounds} rounds of ${g.cardsPerRound}${g.deal === 'in-order' ? ', in order' : ''}`,
  },
};
