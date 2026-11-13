// Shape of an activity document, activities/{activityId}: its structure and all of its English
// content in one document. The source of truth is content/activities/{activityId}/{activityId}.json;
// the folder name is the activity id.
//
// A journey is a list of stops; a stop is a list of steps the child goes through in order. Both
// apps have to implement each step type, so new ones are added here on purpose.
import { z } from 'zod';

// Activity ids, part ids, stamp ids, sprite and figure names: lowercase words joined by underscores
export const activityId = z.string().regex(/^[a-z][a-z0-9]*(_[a-z0-9]+)*$/, 'use lowercase_with_underscores');
const assetName = activityId;
// Stop, step and item ids use hyphens. Stop ids double as file names: "jamarat-aqabah" -> scenes/jamarat-aqabah.webp
const hyphenId = z.string().regex(/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/, 'use lowercase-with-hyphens');
const text = z.string().trim().min(1);
const order = z.number().int().positive();
const count = z.number().int().positive();
const scenePath = z.string().regex(/^scenes\/[a-z0-9-]+\.webp$/, 'use scenes/{stop id}.webp');

// A position in the scene, as a fraction of its width and height (0,0 is the top-left corner)
const point = z.object({ x: z.number().min(0).max(1), y: z.number().min(0).max(1) }).strict();

export const stepTypes = ['explain', 'explore', 'say', 'stamp', 'trace', 'drag', 'dress', 'sort', 'throw'];

const step = (type, shape) => z.object({ id: hyphenId, type: z.literal(type), ...shape }).strict();

// explain: lines the guide says, one at a time
const explainStep = step('explain', { lines: z.array(text).min(1) });

// explore: glowing spots in the scene; tapping one shows its text. Done when all are seen.
const exploreStep = step('explore', {
  intro: text,
  hotspots: z.array(z.object({ id: hyphenId, label: text, anchor: point, text }).strict()).min(1),
});

// say: phrases the child taps to say, in order
const sayStep = step('say', {
  intro: text,
  phrases: z.array(z.object({ arabic: text, transliteration: text, meaning: text }).strict()).min(1),
  outro: text.optional(),
});

// stamp: awards one of the parts' stamps
const stampStep = step('stamp', { stamp: activityId, text });

// trace: follow a path with a finger. "loop" goes round a place (tawaf), "line" goes between two (sa'i).
const traceStep = step('trace', {
  path: z.enum(['loop', 'line']),
  repeat: count,
  around: hyphenId.optional(),
  direction: z.enum(['anticlockwise', 'clockwise']).optional(),
  start: hyphenId.optional(),
  from: hyphenId.optional(),
  to: hyphenId.optional(),
  // Scene to show for this step, when it isn't the stop's own
  scene: scenePath.optional(),
  intro: text,
  // Shown while the child is partway through
  lapText: text.optional(),
  doneText: text,
});

// drag: carry items to targets
const dragStep = step('drag', {
  intro: text,
  items: z.array(z.object({
    id: hyphenId, label: text, sprite: assetName,
    // How many copies are in the scene. Left out for one.
    count: count.optional(),
    // An item no target takes; dragging it shows its tip
    reject: z.literal(true).optional(),
    tip: text.optional(),
  }).strict()).min(1),
  targets: z.array(z.object({
    id: hyphenId, anchor: point, accepts: z.array(hyphenId).min(1),
    label: text.optional(), figure: assetName.optional(), sprite: assetName.optional(),
    // How many items the target takes before it is full. Left out: one of each item it accepts.
    needed: count.optional(),
    // Shown when the target has what it needs
    text: text.optional(),
  }).strict()).min(1),
  doneText: text,
});

// dress: put the right things on a figure
const dressStep = step('dress', {
  figure: assetName,
  intro: text,
  items: z.array(z.object({
    id: hyphenId, label: text, sprite: assetName, correct: z.boolean(),
    // Where a correct item goes on the figure
    slot: z.enum(['head', 'shoulders', 'body', 'waist', 'feet']).optional(),
    // Shown when a correct item is put on / when a wrong one is tried
    text: text.optional(),
    tip: text.optional(),
  }).strict()).min(1),
  doneText: text,
});

// sort: put each card in its bin
const sortStep = step('sort', {
  intro: text,
  bins: z.array(z.object({ id: hyphenId, label: text }).strict()).min(2),
  // tip: shown when the card is dropped in the wrong bin
  cards: z.array(z.object({ id: hyphenId, label: text, bin: hyphenId, tip: text }).strict()).min(1),
  doneText: text,
});

// throw: flick pebbles at one or more pillars
const throwStep = step('throw', {
  intro: text,
  // Words that float up with each throw
  callout: text,
  // Targets are done one after another, in the order listed
  sequence: z.literal(true).optional(),
  targets: z.array(z.object({
    id: hyphenId, label: text, anchor: point, sprite: assetName, size: z.enum(['small', 'medium', 'large']), count,
    // Shown when this target is finished, before the next one
    afterText: text.optional(),
  }).strict()).min(1),
  doneText: text,
});

const stepSchema = z.discriminatedUnion('type', [
  explainStep, exploreStep, sayStep, stampStep, traceStep, dragStep, dressStep, sortStep, throwStep,
]);

const partSchema = z.object({
  id: activityId,
  order,
  title: text,
  // Stamp awarded by a "stamp" step in this part
  stamp: activityId,
}).strict();

const stopSchema = z.object({
  id: hyphenId,
  order,
  // Id of the part this stop belongs to
  part: activityId,
  // Day of Dhul Hijjah the stop happens on. Left out for stops not tied to a day.
  day: z.number().int().min(8).max(13).optional(),
  title: text,
  subtitle: text,
  // Scene image, relative to storagePath
  scene: scenePath,
  steps: z.array(stepSchema).min(1),
}).strict();

const duplicates = (values) => [...new Set(values.filter((v, i) => values.indexOf(v) !== i))];

export const journeySchema = z.object({
  type: z.literal('journey'),
  version: z.number().int().positive(),
  premium: z.boolean(),
  // Folder in the Storage bucket holding this activity's files: activities/{activityId}/v{n}/
  storagePath: z.string().regex(/^activities\/[a-z0-9_]+\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  // Name of the card illustration bundled in both apps
  cardArt: text,
  // Which form of Hajj the journey follows (Hajj journeys only)
  hajjType: z.enum(['tamattu', 'ifrad', 'qiran']).optional(),
  intro: z.object({ lines: z.array(text).min(1) }).strict(),
  parts: z.array(partSchema).min(1),
  stops: z.array(stopSchema).min(1),
}).strict().superRefine((journey, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  const unique = (path, what, values) => { for (const d of duplicates(values)) issue(path, `duplicate ${what}: ${d}`); };

  for (const [name, list] of [['parts', journey.parts], ['stops', journey.stops]]) {
    unique([name], 'id', list.map((x) => x.id));
    unique([name], 'order', list.map((x) => x.order));
  }
  unique(['parts'], 'stamp', journey.parts.map((p) => p.stamp));
  unique(['stops'], 'step id', journey.stops.flatMap((s) => s.steps.map((st) => st.id)));

  const parts = new Map(journey.parts.map((p) => [p.id, p]));
  const scenes = new Set(journey.stops.map((s) => s.scene));
  const awarded = [];

  journey.stops.forEach((stop, i) => {
    const at = (...path) => ['stops', i, ...path];
    if (!parts.has(stop.part)) issue(at('part'), `"${stop.part}" is not one of the parts`);
    if (stop.scene !== `scenes/${stop.id}.webp`) issue(at('scene'), `expected scenes/${stop.id}.webp`);

    stop.steps.forEach((s, n) => {
      const here = (...path) => at('steps', n, ...path);
      const need = (field, why) => { if (s[field] === undefined) issue(here(field), `needed ${why}`); };
      switch (s.type) {
        case 'explore':
          unique(here('hotspots'), 'id', s.hotspots.map((h) => h.id));
          break;
        case 'stamp':
          awarded.push(s.stamp);
          if (parts.get(stop.part)?.stamp !== s.stamp) issue(here('stamp'), `"${s.stamp}" is not the stamp of part "${stop.part}"`);
          if (n !== stop.steps.length - 1) issue(here(), 'a stamp must be the last step of its stop');
          break;
        case 'trace':
          if (s.path === 'loop') for (const f of ['around', 'direction', 'start']) need(f, 'for a loop');
          else for (const f of ['from', 'to']) need(f, 'for a line');
          if (s.scene && !scenes.has(s.scene)) issue(here('scene'), `no stop has the scene ${s.scene}`);
          break;
        case 'drag': {
          unique(here('items'), 'id', s.items.map((x) => x.id));
          unique(here('targets'), 'id', s.targets.map((x) => x.id));
          const items = new Map(s.items.map((x) => [x.id, x]));
          const taken = new Set(s.targets.flatMap((t) => t.accepts));
          s.targets.forEach((t, k) => t.accepts.forEach((id) => {
            if (!items.has(id)) issue(here('targets', k, 'accepts'), `"${id}" is not one of the items`);
            else if (items.get(id).reject) issue(here('targets', k, 'accepts'), `"${id}" is marked reject`);
          }));
          s.items.forEach((x, k) => {
            if (x.reject && !x.tip) issue(here('items', k, 'tip'), 'a rejected item needs a tip');
            if (!x.reject && !taken.has(x.id)) issue(here('items', k), `no target accepts "${x.id}"`);
          });
          // Enough copies to fill every target
          for (const x of s.items.filter((y) => !y.reject)) {
            const wanted = s.targets.filter((t) => t.accepts.includes(x.id)).reduce((sum, t) => sum + (t.needed ?? 1), 0);
            const have = x.count ?? 1;
            const shared = s.targets.every((t) => t.needed === undefined);
            if (!shared && have < wanted && s.targets.some((t) => t.accepts.length === 1 && t.accepts[0] === x.id)) {
              issue(here('items'), `targets need ${wanted} of "${x.id}" but there ${have === 1 ? 'is' : 'are'} only ${have}`);
            }
          }
          break;
        }
        case 'dress':
          unique(here('items'), 'id', s.items.map((x) => x.id));
          unique(here('items'), 'slot', s.items.filter((x) => x.slot).map((x) => x.slot));
          if (!s.items.some((x) => x.correct)) issue(here('items'), 'needs at least one correct item');
          s.items.forEach((x, k) => {
            if (x.correct && !x.slot) issue(here('items', k, 'slot'), 'a correct item needs a slot');
            if (!x.correct && x.slot) issue(here('items', k, 'slot'), 'only correct items have a slot');
            if (!x.correct && !x.tip) issue(here('items', k, 'tip'), 'a wrong item needs a tip');
          });
          break;
        case 'sort': {
          unique(here('bins'), 'id', s.bins.map((x) => x.id));
          unique(here('cards'), 'id', s.cards.map((x) => x.id));
          const bins = new Set(s.bins.map((b) => b.id));
          s.cards.forEach((c, k) => { if (!bins.has(c.bin)) issue(here('cards', k, 'bin'), `"${c.bin}" is not one of the bins`); });
          break;
        }
        case 'throw':
          unique(here('targets'), 'id', s.targets.map((x) => x.id));
          if (s.targets.length > 1 && !s.sequence) issue(here('sequence'), 'several targets need "sequence": true');
          break;
        default:
      }
    });
  });

  unique(['stops'], 'stamp step for', awarded);
  for (const part of journey.parts) {
    if (!journey.stops.some((s) => s.part === part.id)) issue(['parts'], `part "${part.id}" has no stops`);
    if (!awarded.includes(part.stamp)) issue(['parts'], `no stamp step awards "${part.stamp}" (part "${part.id}")`);
  }
});

/** Checks that need the activity id, which comes from the folder name. */
export function idIssues(id, journey) {
  const prefix = `activities/${id}/v`;
  return journey.storagePath.startsWith(prefix) ? [] : [`storagePath: expected ${prefix}{n}/ for activity "${id}"`];
}

/** Every asset name the content refers to, for the seed report and the art list. */
export function assetNames(journey) {
  const scenes = new Set();
  const figures = new Set();
  const sprites = new Set();
  for (const stop of journey.stops) {
    scenes.add(stop.scene);
    for (const s of stop.steps) {
      if (s.scene) scenes.add(s.scene);
      if (s.type === 'dress') figures.add(s.figure);
      for (const x of s.items ?? []) if (x.sprite) sprites.add(x.sprite);
      if (s.type === 'throw') for (const t of s.targets) sprites.add(t.sprite);
      if (s.type === 'drag') for (const t of s.targets) { if (t.figure) figures.add(t.figure); if (t.sprite) sprites.add(t.sprite); }
    }
  }
  return { scenes: [...scenes].sort(), figures: [...figures].sort(), sprites: [...sprites].sort() };
}
