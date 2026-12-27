// Shape of an activity document, activities/{activityId}: its structure and all of its English
// content in one document. The source of truth is content/activities/{activityId}/{activityId}.json;
// the folder name is the activity id.
//
// A journey is a list of stops; a stop is a list of steps the child goes through in order. Both
// apps have to implement each step type, so new ones are added here on purpose.
import { z } from 'zod';

/**
 * The newest content format the apps understand. Keep it the same as JOURNEY_FORMAT (Android, JourneyModels.kt) and
 * journeyFormat (iOS, JourneyModels.swift).
 * 2: the side view ("view"), travel modes on walk and sail steps, toys and effects, link buttons, things shown at spots.
 * 3: the kitchen pours a cooked pot into a bowl (a pour "from": "pot").
 */
export const CONTENT_FORMAT = 4;

// Activity ids, part ids, stamp ids, sprite and figure names: lowercase words joined by underscores
export const activityId = z.string().regex(/^[a-z][a-z0-9]*(_[a-z0-9]+)*$/, 'use lowercase_with_underscores');
const assetName = activityId;
// A document id in activities/: an activity id, or a chapter of a collection, "{collection id}-{n}" (prophets-1)
export const documentId = z.string().regex(/^[a-z][a-z0-9]*([_-][a-z0-9]+)*$/, 'use lowercase words joined by _ or -, with -{n} for a chapter');
// Stop, step and item ids use hyphens. Stop ids double as file names: "jamarat-aqabah" -> scenes/jamarat-aqabah.webp
const hyphenId = z.string().regex(/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/, 'use lowercase-with-hyphens');
const text = z.string().trim().min(1);
const order = z.number().int().positive();
const count = z.number().int().positive();
// A journey with a scene variant keeps its scenes one folder down: scenes/night/{stop id}.webp
const scenePath = z.string().regex(/^scenes\/([a-z0-9]+\/)?[a-z0-9-]+\.webp$/, 'use scenes/{stop id}.webp');

// A position in the scene, as a fraction of its width and height (0,0 is the top-left corner)
// Raised each time an activity's pictures are redrawn under the same names (upload-activity-art.mjs does it), so phones
// that kept the old ones download them again. `version` would download every voice clip again too.
const artVersion = z.number().int().min(1).optional();
const point = z.object({ x: z.number().min(0).max(1), y: z.number().min(0).max(1) }).strict();

export const stepTypes = ['explain', 'explore', 'say', 'stamp', 'trace', 'drag', 'dress', 'sort', 'throw', 'tap', 'hold', 'sail', 'walk', 'chop', 'wash', 'pour', 'cook'];

// Narration, written by narrate.mjs: for each line a child hears, keyed "{field}_{index}", the text
// sent to text-to-speech and, once generated, the clip's path relative to storagePath.
const narration = z.record(
  z.string().regex(/^[A-Za-z]+_\d+$/, 'a narration key looks like "lines_0"'),
  // A journey's own clip is given relative to its storagePath; a shared stop's by its full path
  z.object({ tts: text, audio: z.string().regex(/^(audio|activities\/shared\/audio)\/[A-Za-z0-9_-]+\.mp3$/).optional() }).strict(),
).optional();

const step = (type, shape) => z.object({ id: hyphenId, type: z.literal(type), narration, ...shape }).strict();

// explain: lines the guide says, one at a time
const explainStep = step('explain', {
  lines: z.array(text).min(1),
  // A button under the dialog text that opens another activity ("Open the Seerah river"). It never blocks the arrow.
  link: z.object({ activity: documentId, label: text }).strict().optional(),
});

// explore: glowing spots in the scene; tapping one shows its text. Done when all are seen.
const exploreStep = step('explore', {
  intro: text,
  // "top": the scene is seen from above (the floor round the Kaaba) instead of from the side
  view: z.enum(['top']).optional(),
  // "sea_split": the sea lies across the scene; tapping the spot splits it apart, and its text shows once it is open
  // "fly_away": once tapped, the thing at the spot flies up and away (the clay bird)
  // "wash": once tapped, water falls on the thing at the spot and it sparkles clean (the cucumber in the Sunnah kitchen)
  effect: z.enum(['sea_split', 'fly_away', 'wash']).optional(),
  // sprite: what the spot turns into when its lantern is tapped
  // shown: the thing itself stands at the spot from the start, glowing, in place of a lantern (for "Tap the whale!")
  hotspots: z.array(z.object({ id: hyphenId, label: text, sprite: assetName.optional(), shown: z.literal(true).optional(), anchor: point, text }).strict()).min(1),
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
  // line: a sprite that travels the line in place of the footsteps (a lantern). With one, the line is a plain path:
  // no green lights, and each end is drawn as its place's own sprite.
  // loop: the sprite the finger moves round in place of the pilgrim (the wooden spoon round the pot)
  marker: assetName.optional(),
  // line only: what the line runs along, drawn under it. "river": a river between the two places; "split_sea": a dry
  // path through the sea. With one, the line is a plain path too.
  backdrop: z.enum(['river', 'split_sea']).optional(),
  repeat: count,
  around: hyphenId.optional(),
  // "any": a lap counts whichever way round it goes (stirring)
  direction: z.enum(['anticlockwise', 'clockwise', 'any']).optional(),
  start: hyphenId.optional(),
  from: hyphenId.optional(),
  to: hyphenId.optional(),
  // Scene to show for this step, when it isn't the stop's own
  scene: scenePath.optional(),
  intro: text,
  // Shown while the child is partway through
  lapText: text.optional(),
  // Left out: the intro stays up once it is done
  doneText: text.optional(),
});

// drag: carry items to targets
const dragStep = step('drag', {
  intro: text,
  // A sprite drawn behind the targets, stretched from the first target to the last (a cloak held by its corners)
  backdrop: assetName.optional(),
  // "rows": the targets stand in one row (by their anchors' x) with the pieces in a row beneath them.
  // For putting things in order. Every item must be a single copy.
  layout: z.enum(['rows']).optional(),
  // Scene to show for this step, when it isn't the stop's own (the neighbours' street in the Sunnah kitchen)
  scene: scenePath.optional(),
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
  // Left out: the intro stays up once it is done
  doneText: text.optional(),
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

// tap: things in the scene that change when tapped (tents go up, stars light). Done when all have been.
const tapStep = step('tap', {
  intro: text,
  // What is drawn at each spot, before and after its tap: "tent" or "star"
  sprite: assetName,
  spots: z.array(z.object({ id: hyphenId, anchor: point }).strict()).min(1),
  doneText: text,
});

// hold: press and hold one thing until it is done. "fill" fills the cup, "drink" empties it.
const holdStep = step('hold', {
  intro: text,
  action: z.enum(['fill', 'drink']),
  sprite: assetName,
  anchor: point,
  doneText: text,
});

// sail: drag the boat along the river to the next dock, while the age on it counts from one to the other
const age = z.number().int().min(0).max(120);
// mode: the stretch is travelled another way (see the walk step). With one, the two ages may be the same.
const sailStep = step('sail', { fromAge: age, toAge: age, intro: text.optional(), mode: z.enum(['ark', 'basket', 'whale', 'wind', 'star', 'birds', 'lantern', 'caravan']).optional() });

// walk: the sail step on land (a trail journey): drag the footsteps along the dotted trail to the next stop. No age.
// mode: how the child travels, in place of walking. "ark", "basket" and "whale" go by water (the track becomes water);
// "wind", "star" and "birds" go through the sky above the track; "lantern" and "caravan" keep to the track.
const walkStep = step('walk', { intro: text.optional(), mode: z.enum(['ark', 'basket', 'whale', 'wind', 'star', 'birds', 'lantern', 'caravan']).optional() });

// chop: the item lies on a chopping board; each swipe across it is one cut, until it is in `cuts` pieces.
// The item is a pantry id (the kitchen): its sprite is drawn whole, then in pieces.
const chopStep = step('chop', { item: hyphenId, cuts: z.number().int().min(2).max(8), intro: text, doneText: text.optional() });

// wash (format 4): the item is washed at the sink. The child turns the tap on (intro), rubs the item under the running
// water until its dirt is gone (scrubText), then turns the tap off so no water is wasted (offText). The item is a
// pantry id (the kitchen).
const washStep = step('wash', { item: hyphenId, intro: text, scrubText: text, offText: text, doneText: text.optional() });

// pour: drag the `from` container over the `to` target and tilt it until the target is full.
// from: a pantry id (water, milk, broth, olive-oil, vinegar, honey). to: what is poured into.
export const POUR_TARGETS = ['cup', 'bowl', 'pot', 'dish', 'bread'];
const pourStep = step('pour', { from: hyphenId, to: z.enum(POUR_TARGETS), intro: text, doneText: text.optional() });

// cook: the pot or oven bubbles or glows for `seconds`, with a small ring filling. It can't be skipped.
const cookStep = step('cook', { seconds: z.number().int().min(1).max(10), intro: text, doneText: text.optional() });

const stepSchema = z.discriminatedUnion('type', [
  explainStep, exploreStep, sayStep, stampStep, traceStep, dragStep, dressStep, sortStep, throwStep, tapStep, holdStep, sailStep, walkStep,
  chopStep, washStep, pourStep, cookStep,
]);

// A part's id: lowercase words joined by underscores or hyphens
const partId = z.string().regex(/^[a-z][a-z0-9]*([_-][a-z0-9]+)*$/, 'use lowercase words joined by _ or -');
const partSchema = z.object({
  id: partId,
  order,
  title: text,
  // Stamp awarded by a "stamp" step in this part. Left out in a journey with one "finalStamp" instead.
  stamp: activityId.optional(),
}).strict();

const stopSchema = z.object({
  id: hyphenId,
  order,
  // Id of the part this stop belongs to
  part: partId,
  // Day of Dhul Hijjah the stop happens on. Left out for stops not tied to a day.
  day: z.number().int().min(8).max(13).optional(),
  // How old the Prophet ﷺ is at this stop (the Seerah journey)
  age: age.optional(),
  // The quality the child collects by finishing the stop
  virtue: z.object({ id: hyphenId, label: text }).strict().optional(),
  // The sticker the child collects by finishing the stop (the Prophets' trail): shown over the scene, kept in progress
  sticker: z.object({ id: hyphenId, label: text, sprite: assetName }).strict().optional(),
  // The land the river runs through at this stop (a river journey); the apps draw a meadow when it is left out
  // The time of day over a stop of a journey with no river or trail (Hajj): the colour of its sky and where its sun is
  sky: z.enum(['dawn', 'day', 'sunset', 'night']).optional(),
  land: z.enum(['valley', 'night', 'desert', 'mountain', 'green', 'oasis', 'plain',
    // The Prophets' trail: one land for each stop
    'garden', 'heights', 'shore', 'dunes', 'rocks', 'city', 'dusk', 'makkah', 'pasture', 'homestead', 'nile',
    'spring', 'madyan', 'egypt', 'tur', 'steppe', 'highland', 'antvalley',
    'ridge', 'starfield', 'coast', 'courtyard', 'olive', 'palmgrove', 'calm']).optional(),
  // Named places in the scene that no explore step gives: where a trace line starts and ends. A place may have a
  // sprite, drawn at that end of a line that has a marker.
  anchors: z.array(z.object({ id: hyphenId, label: text, sprite: assetName.optional(), anchor: point }).strict()).optional(),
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
  artVersion,
  // What the content needs from the app. Raise CONTENT_FORMAT, and the apps' own number with it, whenever a change to the
  // content would not work in a build that has not got the matching code. A build older than a journey's format
  // tells the child to update the app, where an unmarked change would just fail. Left out: 1.
  format: z.number().int().min(1).max(CONTENT_FORMAT).optional(),
  premium: z.boolean(),
  // A collection's last chapter: when it is finished the apps go straight back to the chapter screen (where the
  // collection's celebration plays) instead of showing the journey's own completion card
  returnToCollection: z.literal(true).optional(),
  // Folder in the Storage bucket holding this activity's files: activities/{activityId}/v{n}/
  storagePath: z.string().regex(/^activities\/[a-z0-9_]+(-\d+)?\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  // Name of the card illustration bundled in both apps
  cardArt: text,
  // A chapter of a collection: the collection's id, which chapter this is, and the badge its last stop's "stamp" step awards
  collection: activityId.optional(),
  chapter: z.number().int().positive().optional(),
  chapterBadge: activityId.optional(),
  // Which form of Hajj the journey follows (Hajj journeys only)
  hajjType: z.enum(['tamattu', 'ifrad', 'qiran']).optional(),
  // The places the journey moves between, in the order they lie on the ground, and where and when each stop is. With
  // one, the apps show the places as a strip in place of the progress bar, and each stop's day as a tag by its title.
  route: z.object({
    places: z.array(z.object({ id: hyphenId, label: text }).strict()).min(2),
    stops: z.record(hyphenId, z.object({ place: hyphenId, day: text.optional() }).strict()),
  }).strict().superRefine((r, ctx) => {
    const known = new Set(r.places.map((p) => p.id));
    for (const [stop, at] of Object.entries(r.stops)) {
      if (!known.has(at.place)) ctx.addIssue({ code: z.ZodIssueCode.custom, path: ['stops', stop, 'place'], message: `no place "${at.place}"` });
    }
  }).optional(),
  // Which set of scenes the journey uses, when not the usual daytime ones. The apps also draw
  // their placeholder scenes to match.
  sceneVariant: z.enum(['night']).optional(),
  // The folder the variant's scenes are in, when not the variant's name: redrawn scenes go in a new folder (night2),
  // because the apps cache pictures by address. Used by the seed scripts only.
  sceneFolder: z.string().regex(/^[a-z0-9]+$/).optional(),
  // "diorama": a trail journey seen from the side, in layers, with a sky: the apps draw it and show no scene images
  view: z.enum(['diorama']).optional(),
  // How the journey is drawn: "river" has a river through every scene and a boat that sails between stops
  // "trail" is the same on land: a dotted trail, and footsteps that walk it
  theme: z.enum(['river', 'trail']).optional(),
  // One stamp for the whole journey, awarded by its last stop's "stamp" step, when the parts have none
  finalStamp: activityId.optional(),
  intro: z.object({ narration, lines: z.array(text).min(1) }).strict(),
  parts: z.array(partSchema).min(1),
  stops: z.array(stopSchema).min(1),
}).strict().superRefine((journey, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  const unique = (path, what, values) => { for (const d of duplicates(values)) issue(path, `duplicate ${what}: ${d}`); };

  for (const [name, list] of [['parts', journey.parts], ['stops', journey.stops]]) {
    unique([name], 'id', list.map((x) => x.id));
    unique([name], 'order', list.map((x) => x.order));
  }
  unique(['parts'], 'stamp', journey.parts.map((p) => p.stamp).filter(Boolean));
  unique(['stops'], 'virtue id', journey.stops.map((s) => s.virtue?.id).filter(Boolean));
  unique(['stops'], 'sticker id', journey.stops.map((s) => s.sticker?.id).filter(Boolean));
  // The last stamp of the journey: its finalStamp, or a chapter's badge
  const lastStamp = journey.finalStamp ?? journey.chapterBadge;
  for (const f of ['collection', 'chapter', 'chapterBadge']) {
    if ((journey[f] === undefined) !== (journey.collection === undefined)) issue([f], 'a chapter needs collection, chapter and chapterBadge together');
  }
  if (journey.finalStamp && journey.chapterBadge) issue(['chapterBadge'], 'a journey has a finalStamp or a chapterBadge, not both');
  unique(['stops'], 'step id', journey.stops.flatMap((s) => s.steps.map((st) => st.id)));

  const parts = new Map(journey.parts.map((p) => [p.id, p]));
  const scenes = new Set(journey.stops.map((s) => s.scene));
  const awarded = [];

  journey.stops.forEach((stop, i) => {
    const at = (...path) => ['stops', i, ...path];
    if (!parts.has(stop.part)) issue(at('part'), `"${stop.part}" is not one of the parts`);
    // The plain scene, or the journey's variant of it once that file is in Storage (resolve-activity.mjs)
    const allowed = [`scenes/${stop.id}.webp`];
    if (journey.sceneVariant) allowed.push(`scenes/${journey.sceneFolder ?? journey.sceneVariant}/${stop.id}.webp`);
    if (!allowed.includes(stop.scene)) issue(at('scene'), `expected ${allowed.join(' or ')}`);

    stop.steps.forEach((s, n) => {
      const here = (...path) => at('steps', n, ...path);
      const need = (field, why) => { if (s[field] === undefined) issue(here(field), `needed ${why}`); };
      switch (s.type) {
        case 'explore':
          unique(here('hotspots'), 'id', s.hotspots.map((h) => h.id));
          break;
        case 'stamp':
          awarded.push(s.stamp);
          if (s.stamp === lastStamp) {
            if (i !== journey.stops.length - 1) issue(here('stamp'), 'the final stamp belongs to the last stop');
          } else if (parts.get(stop.part)?.stamp !== s.stamp) issue(here('stamp'), `"${s.stamp}" is not the stamp of part "${stop.part}"`);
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
          if (s.layout === 'rows' && s.items.some((x) => (x.count ?? 1) > 1)) issue(here('layout'), 'rows needs every item to be a single copy');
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
        case 'sail':
          if (s.toAge < s.fromAge || (s.toAge === s.fromAge && !s.mode)) issue(here('toAge'), 'must be more than fromAge');
          break;
        case 'tap':
          unique(here('spots'), 'id', s.spots.map((x) => x.id));
          break;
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
    if (part.stamp && !awarded.includes(part.stamp)) issue(['parts'], `no stamp step awards "${part.stamp}" (part "${part.id}")`);
    if (!part.stamp && !lastStamp) issue(['parts'], `part "${part.id}" has no stamp, and the journey has no finalStamp or chapterBadge`);
  }
  if (lastStamp && !awarded.includes(lastStamp)) issue([journey.finalStamp ? 'finalStamp' : 'chapterBadge'], `no stamp step awards "${lastStamp}"`);
});

// A collection: journeys ("chapters") played in order, each giving a badge, with one final badge
// for them all. activities/{collectionId}; each chapter is its own journey at activities/{chapter id}.
const badge = z.object({ id: activityId, label: text }).strict();
export const collectionSchema = z.object({
  type: z.literal('collection'),
  version: z.number().int().positive(),
  artVersion,
  storagePath: z.string().regex(/^activities\/[a-z0-9_]+\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // One line shown at the top of the chapter screen
  intro: text,
  // What a chapter's count is a count of, e.g. "prophets". The apps say "stops" when it is left out.
  countLabel: text.optional(),
  // "sequential": a chapter opens when the one before it is done
  unlock: z.enum(['sequential']),
  // Awarded when every chapter's badge has been earned
  finalBadge: badge,
  chapters: z.array(z.object({
    id: documentId, order, title: text, subtitle: text, count, premium: z.boolean(), badge,
    // The picture on the chapter's card: a file in the Storage bucket, 3:2
    cardArt: z.string().regex(/^activities\/[a-z0-9_]+\/cards\/[a-z0-9_-]+\.(svg|png|webp)$/, 'use activities/{collection id}/cards/{name}.svg').optional(),
  }).strict()).min(1),
}).strict().superRefine((c, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const [what, values] of [['id', c.chapters.map((x) => x.id)], ['order', c.chapters.map((x) => x.order)], ['badge', [...c.chapters.map((x) => x.badge.id), c.finalBadge.id]]]) {
    for (const d of duplicates(values)) issue(['chapters'], `duplicate ${what}: ${d}`);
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
      if (stop.sticker) sprites.add(stop.sticker.sprite);
      for (const p of stop.anchors ?? []) if (p.sprite) sprites.add(p.sprite);
      if (s.marker) sprites.add(s.marker);
      if (s.type === 'dress') figures.add(s.figure);
      for (const x of s.items ?? []) if (x.sprite) sprites.add(x.sprite);
      if (s.backdrop) sprites.add(s.backdrop);
      if (s.type === 'throw') for (const t of s.targets) sprites.add(t.sprite);
      if (s.type === 'tap' || s.type === 'hold') sprites.add(s.sprite);
      for (const h of s.hotspots ?? []) if (h.sprite) sprites.add(h.sprite);
      if (s.type === 'drag') for (const t of s.targets) { if (t.figure) figures.add(t.figure); if (t.sprite) sprites.add(t.sprite); }
    }
  }
  return { scenes: [...scenes].sort(), figures: [...figures].sort(), sprites: [...sprites].sort() };
}

// A safari: one wide panorama of habitats set side by side, with animals hidden in it to find. activities/{id}.
// Anchors are fractions of the animal's own habitat scene (0,0 is its top-left corner).
export const SAFARI_COVERS = ['dune', 'rock', 'palm', 'hay', 'fence', 'bush', 'flower', 'grass', 'branch', 'leaf', 'cloud', 'tree', 'cave', 'log'];
export const SAFARI_ACTIONS = ['water', 'march', 'web', 'fly', 'dig'];
// What the voice reads and, once recorded, the clip's path relative to storagePath
const safariClip = z.object({ tts: z.string(), audio: z.string().optional() }).strict();
export const safariSchema = z.object({
  type: z.literal('safari'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Said in the dialog the first time the safari is opened. narration: one clip for each line, "lines_{n}"
  intro: z.object({ lines: z.array(text).min(1), narration: z.record(safariClip).optional() }).strict(),
  // With no tap for this long, the nearest hidden animal on screen sparkles brighter and wiggles
  hintAfterSeconds: z.number().int().min(1).max(120),
  // Awarded when every animal has been found
  finalBadge: badge,
  // Side by side in this order. A habitat's badge is awarded when all its animals are found.
  habitats: z.array(z.object({ id: hyphenId, order, title: text, scene: scenePath, badge }).strict()).min(1),
  animals: z.array(z.object({
    id: hyphenId,
    habitat: hyphenId,
    anchor: point,
    // What it hides behind until it is tapped
    hidden: z.enum(SAFARI_COVERS),
    nameEn: text,
    nameAr: text,
    // "Al-Fil" and "105:1–5": shown on the card as "Surah Al-Fil · 105:1–5"
    surah: text,
    ref: text,
    // The surah is named after this animal: the card says so
    surahNamed: z.boolean(),
    story: z.array(text).min(1),
    // The picture in the album
    sticker: assetName,
    // A button on the card that plays a short animation in the scene, then shows its text
    action: z.object({ type: z.enum(SAFARI_ACTIONS), prompt: text, text }).strict().optional(),
    // One clip for the whole story, and one for the action's text
    narration: z.object({ story: safariClip.optional(), action: safariClip.optional() }).strict().optional(),
  }).strict()).min(1),
  anchorsRelativeTo: z.literal('habitat').optional(),
}).strict().superRefine((s, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(s.habitats.map((h) => h.id))) issue(['habitats'], `duplicate id: ${d}`);
  for (const d of duplicates(s.habitats.map((h) => h.order))) issue(['habitats'], `duplicate order: ${d}`);
  for (const d of duplicates(s.animals.map((a) => a.id))) issue(['animals'], `duplicate id: ${d}`);
  for (const d of duplicates([...s.habitats.map((h) => h.badge.id), s.finalBadge.id])) issue(['habitats'], `duplicate badge: ${d}`);
  const known = new Set(s.habitats.map((h) => h.id));
  s.animals.forEach((a, i) => { if (!known.has(a.habitat)) issue(['animals', i, 'habitat'], `no habitat "${a.habitat}"`); });
  for (const h of s.habitats) if (!s.animals.some((a) => a.habitat === h.id)) issue(['habitats'], `habitat "${h.id}" has no animals`);
});

// A garden (the Sunnah garden): beds set side by side as one panorama, like a safari, with plants
// to grow in them. Each plant starts as an empty plot; tapping it runs growSteps (seed, water, sun),
// then it grows. activities/{id}. Anchors are fractions of the plant's own bed scene.
export const GARDEN_STEPS = ['seed', 'water', 'sun'];
export const GARDEN_ACTIONS = ['multiply'];
const gardenClip = z.object({ tts: z.string(), audio: z.string().optional() }).strict();
// ---- A voyage (Wonders of water): a boat sails one long route of joined scenes, past wonders to find ----

// Where a wonder sits on the screen: in the sky, on the near or far shore, on the horizon, on the water's surface,
// in the water, on the seabed, or in the deep (seen only by the lantern's light)
export const VOYAGE_LAYERS = ['sky', 'shore', 'far-shore', 'horizon', 'surface', 'underwater', 'seabed', 'deep'];
// What a wonder's action button plays in the scene before its text shows
export const VOYAGE_ACTIONS = ['tap-bloom', 'rain', 'springs', 'tap-flow', 'wind', 'tap', 'split', 'open-shells', 'two-seas', 'follow', 'lantern', 'ink'];
const voyageClip = z.object({ tts: z.string(), audio: z.string().optional() }).strict();

export const voyageSchema = z.object({
  type: z.literal('voyage'),
  version: z.number().int().positive(),
  artVersion,
  format: z.number().int().min(1).max(CONTENT_FORMAT).optional(),
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Said the first time the voyage is opened. narration: one clip for each line, "lines_{n}"
  intro: z.object({ lines: z.array(text).min(1), narration: z.record(voyageClip).optional() }).strict(),
  // The boat and its fisherman (faceless; he never catches anything)
  boat: z.object({ sprite: assetName, note: text.optional() }).strict(),
  // With no tap for this long, the next unfound wonder on screen sparkles
  hintAfterSeconds: z.number().int().min(1).max(120),
  // Awarded when every wonder has been found
  finalBadge: badge,
  // A zone's badge is awarded when all its wonders are found
  zones: z.array(z.object({ id: hyphenId, order, title: text, badge }).strict()).min(1),
  // The scenes, joined left to right into one route; a dark one turns the water deep navy (the lantern lights it)
  segments: z.array(z.object({ id: hyphenId, order, title: text, scene: scenePath, dark: z.boolean().optional() }).strict()).min(1),
  wonders: z.array(z.object({
    id: hyphenId,
    zone: hyphenId,
    segment: hyphenId,
    // Where it is along the whole route, 0 (the start) to 1 (the end); it must fall inside its segment
    position: z.number().min(0).max(1),
    layer: z.enum(VOYAGE_LAYERS),
    title: text,
    // "Ar-Rahman" and "55:22": shown on the card as "Surah Ar-Rahman · 55:22"
    surah: text,
    ref: text,
    story: z.array(text).min(1),
    // A dua or phrase shown on the card (Arabic, transliteration, meaning)
    say: z.object({ arabic: text, transliteration: text, meaning: text }).strict().optional(),
    action: z.object({ type: z.enum(VOYAGE_ACTIONS), prompt: text, text }).strict(),
    // The picture in the album
    sticker: assetName,
    // One clip for the whole story, one for the action's text, and the say block's Arabic and meaning
    narration: z.object({ story: voyageClip.optional(), action: voyageClip.optional(), sayArabic: voyageClip.optional(), sayMeaning: voyageClip.optional() }).strict().optional(),
  }).strict()).min(1),
}).strict().superRefine((v, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(v.zones.map((z) => z.id))) issue(['zones'], `duplicate id: ${d}`);
  for (const d of duplicates(v.segments.map((s) => s.id))) issue(['segments'], `duplicate id: ${d}`);
  for (const d of duplicates(v.segments.map((s) => s.order))) issue(['segments'], `duplicate order: ${d}`);
  for (const d of duplicates(v.wonders.map((w) => w.id))) issue(['wonders'], `duplicate id: ${d}`);
  for (const d of duplicates([...v.zones.map((z) => z.badge.id), v.finalBadge.id])) issue(['zones'], `duplicate badge: ${d}`);
  const zones = new Set(v.zones.map((z) => z.id));
  const ordered = [...v.segments].sort((a, b) => a.order - b.order);
  // Each segment's length along the route comes from its wonders: it runs from halfway between its first wonder and
  // the previous segment's last, to halfway to the next segment's first (the apps work it out the same way). So along
  // the route the wonders must go segment by segment, in order, and every segment needs one.
  const byPosition = [...v.wonders].sort((a, b) => a.position - b.position);
  let last = -1;
  byPosition.forEach((w) => {
    const at = ordered.findIndex((s) => s.id === w.segment);
    if (at >= 0 && at < last) issue(['wonders'], `"${w.id}" at ${w.position} is in segment "${w.segment}", which comes before a wonder further back`);
    if (at >= 0) last = Math.max(last, at);
  });
  for (const s of ordered) if (!v.wonders.some((w) => w.segment === s.id)) issue(['segments'], `segment "${s.id}" has no wonders: its length along the route comes from them`);
  for (const d of duplicates(v.wonders.map((w) => w.position))) issue(['wonders'], `two wonders at ${d}`);
  v.wonders.forEach((w, i) => {
    if (!zones.has(w.zone)) issue(['wonders', i, 'zone'], `no zone "${w.zone}"`);
    const at = ordered.findIndex((s) => s.id === w.segment);
    if (at < 0) { issue(['wonders', i, 'segment'], `no segment "${w.segment}"`); return; }
    if (w.layer === 'deep' && !ordered[at].dark) issue(['wonders', i, 'layer'], 'a "deep" wonder belongs in a dark segment');
    if (w.action.type === 'lantern' && !ordered[at].dark) issue(['wonders', i, 'action'], 'the lantern is for a dark segment');
  });
  for (const z of v.zones) if (!v.wonders.some((w) => w.zone === z.id)) issue(['zones'], `zone "${z.id}" has no wonders`);
});

export const gardenSchema = z.object({
  type: z.literal('garden'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  intro: z.object({ lines: z.array(text).min(1), narration: z.record(gardenClip).optional() }).strict(),
  // The steps every plant goes through, in order; each prompt is said in the dialog
  growSteps: z.array(z.object({ id: z.enum(GARDEN_STEPS), prompt: text, narration: gardenClip.optional() }).strict()).min(1),
  hintAfterSeconds: z.number().int().min(1).max(120),
  anchorsRelativeTo: z.literal('bed').optional(),
  finalBadge: badge,
  beds: z.array(z.object({ id: hyphenId, order, title: text, scene: scenePath, badge }).strict()).min(1),
  plants: z.array(z.object({
    id: hyphenId,
    bed: hyphenId,
    anchor: point,
    nameEn: text,
    nameAr: text,
    // Where it is named: shown on the card as "Quran · At-Tin 95:1" or "Hadith · Sahih al-Bukhari"
    source: z.enum(['quran', 'hadith']),
    ref: text,
    story: z.array(text).min(1),
    // A gold box on the card: something the Prophet ﷺ did or said about it
    sunnahTip: text.optional(),
    action: z.object({ type: z.enum(GARDEN_ACTIONS), prompt: text, text }).strict().optional(),
    sprites: z.object({ seed: assetName, sprout: assetName, grown: assetName }).strict(),
    // What can be picked from it once it has grown: kept in progress for a future Sunnah kitchen
    harvest: activityId.optional(),
    sticker: assetName,
    narration: z.object({ story: gardenClip.optional(), tip: gardenClip.optional(), action: gardenClip.optional() }).strict().optional(),
  }).strict()).min(1),
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(g.beds.map((b) => b.id))) issue(['beds'], `duplicate id: ${d}`);
  for (const d of duplicates(g.beds.map((b) => b.order))) issue(['beds'], `duplicate order: ${d}`);
  for (const d of duplicates(g.plants.map((p) => p.id))) issue(['plants'], `duplicate id: ${d}`);
  for (const d of duplicates([...g.beds.map((b) => b.badge.id), g.finalBadge.id])) issue(['beds'], `duplicate badge: ${d}`);
  for (const d of duplicates(g.growSteps.map((s) => s.id))) issue(['growSteps'], `duplicate step: ${d}`);
  const known = new Set(g.beds.map((b) => b.id));
  g.plants.forEach((p, i) => { if (!known.has(p.bed)) issue(['plants', i, 'bed'], `no bed "${p.bed}"`); });
  for (const b of g.beds) if (!g.plants.some((p) => p.bed === b.id)) issue(['beds'], `bed "${b.id}" has no plants`);
});

// A kitchen (the Sunnah kitchen): a recipe book. Each recipe is a list of steps run by the journeys'
// step-runner, then the dish is served, a bite is taken with Bismillah, and the after-meal dua is said.
// activities/{id}. Anchors are fractions of the counter scene.
// What a kitchen pour pours from; "pot" pours what was cooked in the pot into a bowl (format 3)
export const KITCHEN_POUR_FROM = ['water', 'milk', 'broth', 'olive-oil', 'vinegar', 'honey', 'pot'];
const kitchenClip = z.object({ tts: z.string(), audio: z.string().optional() }).strict();
// The things in the kitchen home a recipe can be found in
export const KITCHEN_PLACES = ['fruit', 'stove', 'bread', 'cupboard', 'oven', 'door'];

export const kitchenSchema = z.object({
  type: z.literal('kitchen'),
  version: z.number().int().positive(),
  artVersion,
  // As a journey's: a build older than this shows "Please update Alifba" in place of the kitchen
  format: z.number().int().min(1).max(CONTENT_FORMAT).optional(),
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Said the first time the kitchen is opened, before the rules
  intro: z.object({ lines: z.array(text).min(1), narration: z.record(kitchenClip).optional() }).strict(),
  // The kitchen rules: a sort step, played once after the intro (and again from the "Kitchen rules" button)
  rules: sortStep,
  // Said after every recipe. Its narration: "arabic_0" and "meaning_0".
  afterMealDua: z.object({ arabic: text, transliteration: text, meaning: text, narration }).strict(),
  // The lines of the meal at the end of each recipe. Optional: the apps have their own.
  // serve: the dish is ready, take a bite. dua: before the after-meal dua. short: in place of the dua after the first two recipes.
  meal: z.object({ serve: text, bite: text, dua: text, short: text, narration: z.record(kitchenClip).optional() }).strict().optional(),
  pantry: z.array(z.object({
    id: hyphenId, label: text, sprite: assetName,
    // The Sunnah garden harvest this comes from: when the child has picked it there, it shows "Grown by you"
    harvest: activityId.optional(),
  }).strict()).min(1),
  // Awarded when this many recipes have been cooked
  badges: z.array(z.object({ id: activityId, label: text, after: count }).strict()).min(1),
  recipes: z.array(z.object({
    id: hyphenId, order, title: text, subtitle: text,
    source: z.enum(['quran', 'hadith']),
    ref: text,
    // The recipe card's picture in the book, and the finished dish
    card: assetName, dish: assetName,
    // Where the recipe is found in the kitchen home: the thing in the room that opens to it
    place: z.enum(KITCHEN_PLACES).optional(),
    // Said with a knock at the kitchen door, inviting the child to cook this (for someone else). Its clip is narration.knock_0.
    knock: text.optional(),
    // Said in the kitchen home when this is the next recipe, telling the child what to tap (after the knock, when it has one). Its clip is narration.invite_0.
    invite: text.optional(),
    narration: z.record(kitchenClip).optional(),
    steps: z.array(stepSchema).min(1),
  }).strict()).min(1),
}).strict().superRefine((k, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(k.recipes.map((r) => r.id))) issue(['recipes'], `duplicate id: ${d}`);
  for (const d of duplicates(k.recipes.map((r) => r.order))) issue(['recipes'], `duplicate order: ${d}`);
  for (const d of duplicates(k.pantry.map((p) => p.id))) issue(['pantry'], `duplicate id: ${d}`);
  for (const d of duplicates(k.badges.map((b) => b.id))) issue(['badges'], `duplicate badge: ${d}`);
  for (const b of k.badges) if (b.after > k.recipes.length) issue(['badges'], `badge "${b.id}" needs ${b.after} recipes, there are ${k.recipes.length}`);
  const allSteps = k.recipes.flatMap((r) => r.steps);
  for (const d of duplicates([k.rules.id, ...allSteps.map((s) => s.id)])) issue(['recipes'], `duplicate step id: ${d}`);
  const pantry = new Set(k.pantry.map((p) => p.id));
  k.recipes.forEach((r, ri) => r.steps.forEach((s, si) => {
    const at = ['recipes', ri, 'steps', si];
    if (s.type === 'chop' && !pantry.has(s.item)) issue(at, `chop item "${s.item}" is not in the pantry`);
    if (s.type === 'wash' && !pantry.has(s.item)) issue(at, `wash item "${s.item}" is not in the pantry`);
    if (s.type === 'pour' && !KITCHEN_POUR_FROM.includes(s.from)) issue(at, `pour from "${s.from}": use one of ${KITCHEN_POUR_FROM.join(', ')}`);
    if (s.type === 'trace' && s.path !== 'loop') issue(at, 'a kitchen trace is a loop (stirring)');
    if (s.type === 'trace' && !s.around) issue(at, 'a stirring loop needs "around"');
    if (!['explain', 'explore', 'say', 'drag', 'sort', 'trace', 'chop', 'wash', 'pour', 'cook'].includes(s.type)) issue(at, `step type "${s.type}" isn't played in the kitchen`);
  }));
});

// ---- Gates (Gates of Jannah): a garden path with eight arched doors to open, then a ninth arch for the finale ----
// activities/{id}. Each door is cut out of its gate picture (art, closed) at its door box and swings open onto the
// same box of artOpen; its card tells the gate's story and a deed to do today. Once all eight are open, the finale
// arch appears: the wudu steps, the shahadah, then every door glows and the badge is given.
const gatesClip = z.object({
  tts: text,
  audio: z.string().regex(/^audio\/[A-Za-z0-9_-]+\.mp3$/).optional(),
  // Word timings beside the clip ({clip}.words.json), for lighting up each word as it is said
  words: z.string().regex(/^audio\/[A-Za-z0-9_-]+\.words\.json$/).optional(),
}).strict();
const gatesArt = z.string().regex(/^art\/[a-z0-9_/-]+\.webp$/, 'a picture in art/, as .webp');

export const gatesSchema = z.object({
  type: z.literal('gates'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // With no tap for this long, the next closed door (or the finale arch) glows
  hintAfterSeconds: z.number().int().min(1).max(120),
  // The wide garden path the doors stand along; the large arch at its end; the star a deed done today puts over a door
  scene: gatesArt,
  finaleArch: gatesArt,
  star: gatesArt,
  // Said in the dialog the first time it is opened, a part at a time; each part's lines are one clip ({id}_text)
  intro: z.array(z.object({ id: hyphenId, lines: z.array(text).min(1), source: text.optional(), narration: gatesClip.optional() }).strict()).min(1),
  gates: z.array(z.object({
    id: hyphenId,
    gateName: text,
    gateNameAr: text,
    // Where the gate's name comes from: named in hadith, or mentioned by scholars
    nameSource: z.enum(['hadith', 'scholars']),
    text: z.array(text).min(1),
    // "A deed I can do today"
    deed: text,
    art: gatesArt,
    artOpen: gatesArt,
    // The doorway in art and artOpen, as fractions of the picture: the box round the arch (its top a half circle as wide as the box)
    door: z.object({ x: z.number().min(0).max(1), y: z.number().min(0).max(1), w: z.number().min(0).max(1), h: z.number().min(0).max(1) }).strict(),
    // The small sign over the arch that hints at the gate
    symbol: gatesArt,
    narration: z.object({ text: gatesClip.optional(), deed: gatesClip.optional() }).strict().optional(),
  }).strict()).length(8),
  finale: z.object({
    text: z.array(text).min(1),
    source: text.optional(),
    // Shown over the wudu steps
    prompt: text,
    // In order; each has its icon at art/wudu/{id}.webp
    wuduSteps: z.array(z.object({ id: hyphenId, label: text }).strict()).min(1),
    say: z.array(z.object({ arabic: text, transliteration: text, meaning: text }).strict()).min(1),
    outro: text,
    // Given when the wudu and the shahadah are done (the outro's end)
    badge: badge.optional(),
    // Keyed by clip: text, prompt, outro, wudu_{step}, say_{n}_arabic, say_{n}_meaning
    narration: z.record(z.string().regex(/^[a-z0-9_-]+$/), gatesClip).optional(),
  }).strict(),
  // The quiz gate at the very end of the path, a "?" over it: it opens once the finale (the wudu and the shahadah) is
  // done. Clips quiz_{n}_question and quiz_{n}_explain.
  quiz: z.object({
    gate: z.object({
      id: hyphenId,
      art: gatesArt,
      artOpen: gatesArt,
      door: z.object({ x: z.number().min(0).max(1), y: z.number().min(0).max(1), w: z.number().min(0).max(1), h: z.number().min(0).max(1) }).strict(),
      symbol: gatesArt,
    }).strict(),
    questions: z.array(z.object({ question: text, options: z.array(text).min(2).max(4), answer: z.number().int().min(0), explain: text }).strict()).min(1),
    narration: z.record(z.string().regex(/^[a-z0-9_-]+$/), gatesClip).optional(),
  }).strict().optional(),
  // Given at the very end: after the quiz, or after the finale when there is no quiz
  badge,
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  if (g.finale.badge?.id === g.badge.id) issue(['finale', 'badge'], 'the finale\'s badge and the last badge must differ');
  for (const d of duplicates([...g.gates.map((x) => x.id), ...(g.quiz ? [g.quiz.gate.id] : [])])) issue(['gates'], `duplicate id: ${d}`);
  g.quiz?.questions.forEach((q, i) => { if (q.answer >= q.options.length) issue(['quiz', 'questions', i], `answer ${q.answer} is not one of its ${q.options.length} options`); });
  for (const d of duplicates([...g.intro.map((x) => x.id), ...g.gates.map((x) => x.id)])) issue(['intro'], `an intro part and a gate share the id "${d}" (their clips are both {id}_text)`);
  for (const d of duplicates(g.finale.wuduSteps.map((s) => s.id))) issue(['finale', 'wuduSteps'], `duplicate step: ${d}`);
  g.gates.forEach((x, i) => { if (x.door.x + x.door.w > 1.0001 || x.door.y + x.door.h > 1.0001) issue(['gates', i, 'door'], 'the door reaches past the picture\'s edge'); });
});

/** Every picture a gates activity shows, relative to its storagePath */
export function gatesArtList(g) {
  const quiz = g.quiz ? [g.quiz.gate.art, g.quiz.gate.artOpen, g.quiz.gate.symbol] : [];
  return [...new Set([g.scene, g.finaleArch, g.star, ...g.gates.flatMap((x) => [x.art, x.artOpen, x.symbol]), ...quiz, ...g.finale.wuduSteps.map((s) => `art/wudu/${s.id}.webp`)])];
}

// ---- A playground (Signs in nature): one living landscape, a tray of tools, and a sign to find with each trigger ----
// activities/{id}. Each sign is found by doing something in the scene (its trigger); its card shows its title, its
// lines, its ayah and "Look outside!". Once all are found, the closing words to say, the outro and the badge; then
// it stays a sandbox. Every trigger is drawn by the apps, in the places the placeholders and the art share.
export const PLAYGROUND_TRIGGERS = ['push-sky', 'orbit', 'sun-arc', 'rain-field', 'wind-join', 'raise', 'water-three', 'paint'];
// The pictures, each art/{name}.webp; the apps know them by these keys
export const PLAYGROUND_ART = ['landscape', 'skyDome', 'fieldDry', 'fieldGreen', 'mountain', 'mountainStripes', 'tent', 'tentPegs',
  'sprout', 'datePalm', 'lemonTree', 'grapevine', 'flowersGrey', 'flowersColour', 'birdsGrey', 'birdsColour', 'space', 'sun', 'moon',
  'stars', 'cloud', 'cloudBig', 'rain', 'hail', 'glow', 'toolSun', 'toolCloud', 'toolWind', 'toolCan', 'toolBrush'];

export const playgroundSchema = z.object({
  type: z.literal('playground'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // With no tap for this long, a sign not found yet is hinted: its tool, then the place to use it, and its prompt said
  hintAfterSeconds: z.number().int().min(1).max(120),
  art: z.object(Object.fromEntries(PLAYGROUND_ART.map((k) => [k, gatesArt]))).strict(),
  // Said in the dialog the first time it is opened; its lines are one clip (intro_text)
  intro: z.object({ lines: z.array(text).min(1), narration: gatesClip.optional() }).strict(),
  // How to play: said after the intro and from the light bulb (guide_howto); in the space view, what to do there
  // (guide_space) and how to go back once its sign is found (guide_spaceback)
  guide: z.object({
    howTo: z.array(text).min(1),
    space: text,
    spaceBack: text,
    narration: z.object({ howTo: gatesClip, space: gatesClip, spaceBack: gatesClip }).partial().strict().optional(),
  }).strict().optional(),
  signs: z.array(z.object({
    id: hyphenId,
    title: text,
    text: z.array(text).min(1),
    ayah: z.object({ arabic: text, transliteration: text, meaning: text, ref: text }).strict(),
    lookOutside: text,
    trigger: z.enum(PLAYGROUND_TRIGGERS),
    // Said with the hint: what to do to find it
    prompt: text,
    // Its small picture in the row of signs found, and on its card
    icon: gatesArt,
    // Clips {id}_title, {id}_text, {id}_ayah_arabic, {id}_ayah_meaning, {id}_look, {id}_prompt
    narration: z.object({ title: gatesClip, text: gatesClip, ayahArabic: gatesClip, ayahMeaning: gatesClip, look: gatesClip, prompt: gatesClip }).partial().strict().optional(),
  }).strict()).min(1),
  finale: z.object({
    text: z.array(text).min(1),
    source: text.optional(),
    say: z.array(z.object({ arabic: text, transliteration: text, meaning: text }).strict()).min(1),
    outro: text,
    // Keyed by clip: text (dua_text), say_{n}_arabic, say_{n}_meaning, outro
    narration: z.record(z.string().regex(/^[a-z0-9_-]+$/), gatesClip).optional(),
  }).strict(),
  // Given once the finale is done
  badge,
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(g.signs.map((x) => x.id))) issue(['signs'], `duplicate id: ${d}`);
  for (const d of duplicates(g.signs.map((x) => x.trigger))) issue(['signs'], `two signs share the trigger "${d}"`);
});

// ---- A treasure room (Amazing Quran): a calm room round a closed Mushaf on its rehal, a glowing gem at each spot ----
// activities/{id}. Tapping a gem plays its interaction (drawn by the apps with the pictures below); then its fact card
// opens (title, lines, a ref, words to say). Once every gem is found: the finale's lines, its words to say, the outro
// and the badge. The pictures are art/{name}.webp, the apps know them by these names.
export const TREASURE_SPOTS = ['shelf-left-1', 'shelf-left-2', 'shelf-left-3', 'shelf-right-1', 'shelf-right-2', 'window', 'ceiling', 'table',
  'prayer-mat', 'floor-left', 'lamp', 'drawer', 'scroll-case', 'vase', 'globe'];
export const TREASURE_ART = ['room', 'mushaf', 'gem', 'gem_gold', 'cave_hira', 'word_iqra', 'night_sky', 'bright_star', 'shelf_books', 'stars',
  'five_prayers', 'light_jar', 'lamp', 'soft_light', 'page_card', 'letter_seal', 'letter_read', 'rose', 'petals_open', 'staff_sparkles', 'globe_lights',
  'scroll', 'timeline_path'];
const treasureArt = z.enum(TREASURE_ART);
// A gem's id may start with a number ("114", "30-juz")
const gemId = z.string().regex(/^[a-z0-9]+(-[a-z0-9]+)*$/, 'use lowercase-with-hyphens');
const treasureSay = z.object({ arabic: text, transliteration: text, meaning: text, ref: text.optional() }).strict();
const prompt = { prompt: text };
const treasureInteraction = z.discriminatedUnion('type', [
  // Tap the target; it glows and the reveal appears over it
  z.object({ type: z.literal('tap-glow'), ...prompt, target: treasureArt, reveal: treasureArt }).strict(),
  // Drag a marker along the path from one place to the other; a counter runs up to countTo in its unit
  z.object({ type: z.literal('timeline'), ...prompt, from: text, to: text, countTo: z.number().int().positive(), unit: text }).strict(),
  // Each tap adds to the counter and fills the visual; with steps, each labelled step is tapped to add its amount.
  // displayText is shown at the end in place of the exact number.
  z.object({
    type: z.literal('counter'), ...prompt, visual: treasureArt, countTo: z.number().int().positive(), displayText: text.optional(),
    steps: z.array(z.object({ label: text, add: z.number().int().positive() }).strict()).min(2).optional(),
  }).strict(),
  // Swipes across a circle cut it; then it falls into this many equal slices
  z.object({ type: z.literal('slice'), ...prompt, slices: z.number().int().min(2).max(60) }).strict(),
  // Two scrolls, pulled open to a length that matches their value
  z.object({ type: z.literal('compare'), ...prompt, items: z.array(z.object({ label: text, value: z.number().int().positive() }).strict()).length(2) }).strict(),
  // Each tap fills the jar by one share of light, until full
  z.object({ type: z.literal('fill'), ...prompt, visual: treasureArt, taps: z.number().int().min(1).max(6) }).strict(),
  // A row of cards, all decorated but the odd one (counted from 0), which is plain: tap it
  z.object({ type: z.literal('find-card'), ...prompt, cards: z.number().int().min(3).max(7), odd: z.number().int().min(0) }).strict(),
  // Tap the wax seal to open the letter; a glowing decoration appears in it
  z.object({ type: z.literal('find-hidden'), ...prompt, visual: treasureArt }).strict(),
  // Spin the globe with a swipe; lights appear across every continent
  z.object({ type: z.literal('world-lights'), ...prompt, visual: treasureArt }).strict(),
]);

export const treasureRoomSchema = z.object({
  type: z.literal('treasure-room'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Said the first time it is opened (intro_text)
  intro: z.object({ lines: z.array(text).min(1), narration: gatesClip.optional() }).strict(),
  // With no tap for this long, the nearest gem not found yet pulses brighter
  hintAfterSeconds: z.number().int().min(1).max(120),
  badge,
  gems: z.array(z.object({
    id: gemId,
    order: z.number().int().positive(),
    spot: z.enum(TREASURE_SPOTS),
    title: text,
    fact: z.array(text).min(1),
    ref: text.optional(),
    say: treasureSay.optional(),
    interaction: treasureInteraction,
    // Clips {id}_title, {id}_fact, {id}_prompt, {id}_say_arabic, {id}_say_meaning
    narration: z.object({ title: gatesClip, fact: gatesClip, prompt: gatesClip, sayArabic: gatesClip, sayMeaning: gatesClip }).partial().strict().optional(),
  }).strict()).min(1),
  finale: z.object({
    lines: z.array(text).min(1),
    say: treasureSay,
    outro: text,
    // Clips finale_text, finale_say_arabic, finale_say_meaning, finale_outro
    narration: z.object({ text: gatesClip, sayArabic: gatesClip, sayMeaning: gatesClip, outro: gatesClip }).partial().strict().optional(),
  }).strict(),
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(g.gems.map((x) => x.id))) issue(['gems'], `duplicate gem id: ${d}`);
  for (const d of duplicates(g.gems.map((x) => x.spot))) issue(['gems'], `two gems share the spot "${d}"`);
  for (const d of duplicates(g.gems.map((x) => x.order))) issue(['gems'], `two gems share the order ${d}`);
  g.gems.forEach((gem, i) => {
    const x = gem.interaction;
    if (x.type === 'find-card' && x.odd >= x.cards) issue(['gems', i, 'interaction', 'odd'], `odd is counted from 0: there are only ${x.cards} cards`);
    if (x.type === 'counter' && x.steps && x.steps.reduce((t, st) => t + st.add, 0) !== x.countTo) issue(['gems', i, 'interaction', 'steps'], `the steps add up to ${x.steps.reduce((t, st) => t + st.add, 0)}, not countTo ${x.countTo}`);
  });
});

/** Every picture a treasure room shows, relative to its storagePath */
export function treasureArtList() {
  return TREASURE_ART.map((k) => `art/${k}.webp`);
}

/** Every picture a playground shows, relative to its storagePath */
export function playgroundArtList(g) {
  return [...new Set([...Object.values(g.art), ...g.signs.map((s) => s.icon)])];
}

// ---- A workshop (Muslim discoverers): one long city street that grows, a discoverer at each building plot ----
// activities/{id}. The street is a wide picture (city.scene, city.aspect wide for each unit of height) the child pans
// along. Each discoverer stands by their empty plot (faces are allowed here only: facesAllowed); tapping it plays their
// mini-game (drawn by the apps with the pictures below), then their building rises and their card opens (story,
// still used today, try at home). Finished buildings come alive (building.life), and townsfolk and boats fill the
// city. Once every building stands: the night tour, where each name is dragged onto what they built and its lanterns
// light; then the outro and the badge.
// Pictures, relative to storagePath: the city scene; art/{character.sprite}.webp, art/{building.art}.webp; the shared
// art/plot, art/scaffold, art/townsfolk_1..3, art/boat, art/camel; each mini-game's parts (workshopGameArt).
export const WORKSHOP_GAMES = ['pinhole', 'balance', 'build', 'assemble', 'rotate', 'route', 'glider', 'distill', 'site-test', 'doctor-match', 'tusi-spin'];
// What a finished building does while the child looks on (drawn by the apps over the building)
export const WORKSHOP_LIFE = ['beam', 'clock-bird', 'glider', 'students', 'caravan', 'windows', 'steam', 'flag', 'herbs', 'dome', 'astrolabe'];
export const WORKSHOP_SHARED_ART = ['plot', 'scaffold', 'townsfolk_1', 'townsfolk_2', 'townsfolk_3', 'boat', 'camel'];
const workshopArtName = activityId;
const labelled = z.object({ label: text, value: z.number().int().positive() }).strict();
const workshopInteraction = z.discriminatedUnion('type', [
  // Slide the tiny hole into the light: the object appears upside down inside the dark box
  z.object({ type: z.literal('pinhole'), ...prompt, object: workshopArtName, result: workshopArtName }).strict(),
  // Drag each part to its place, in order from the bottom; then it runs
  z.object({ type: z.literal('assemble'), ...prompt, parts: z.array(workshopArtName).min(2).max(6), result: workshopArtName }).strict(),
  // Drag the wings on, launch (a wobbly landing), then the fix appears: drag it on, launch again (a smooth landing)
  z.object({ type: z.literal('glider'), ...prompt, parts: z.array(workshopArtName).length(2), fix: workshopArtName }).strict(),
  // Each stage: tap or drag count items onto the target, one by one
  z.object({ type: z.literal('build'), ...prompt, stages: z.array(z.object({ item: workshopArtName, count: z.number().int().min(1).max(12), target: workshopArtName }).strict()).min(1).max(3) }).strict(),
  // Trace the journey stop to stop; a counter runs up to countTo in its unit
  z.object({ type: z.literal('route'), ...prompt, stops: z.array(text).min(2).max(7), countTo: z.number().int().positive(), unit: text }).strict(),
  // Add weights to the right pan until it balances the left; the mystery is then shown as the answer
  z.object({
    type: z.literal('balance'), ...prompt, left: z.array(labelled).min(1).max(3), rightStart: z.array(labelled).max(3),
    weights: z.array(z.number().int().positive()).min(1).max(6), answer: z.number().int().positive(),
  }).strict(),
  // Tap the burner: the flask bubbles, steam goes through the tube, and clean drops fill the jar
  z.object({ type: z.literal('distill'), ...prompt, start: workshopArtName, result: workshopArtName }).strict(),
  // Hang meat at each spot, wait a day: all but the best spoil; tap the best and a hospital is built there
  z.object({ type: z.literal('site-test'), ...prompt, spots: z.array(workshopArtName).min(2).max(5), best: workshopArtName }).strict(),
  // Drag each habit onto the patient it helps
  z.object({ type: z.literal('doctor-match'), ...prompt, pairs: z.array(z.object({ problem: text, habit: text }).strict()).min(2).max(5) }).strict(),
  // Roll the small circle round inside the big one: the red dot draws a straight line
  z.object({ type: z.literal('tusi-spin'), ...prompt, result: workshopArtName }).strict(),
  // Turn each ring until the target lines up with the pointer
  z.object({ type: z.literal('rotate'), ...prompt, rings: z.number().int().min(1).max(3), target: workshopArtName }).strict(),
]);

export const workshopSchema = z.object({
  type: z.literal('workshop'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Faces may be drawn for this activity's discoverers (never prophets, companions or angels)
  facesAllowed: z.boolean(),
  // Said the first time it is opened (intro_text)
  intro: z.object({ lines: z.array(text).min(1), narration: gatesClip.optional() }).strict(),
  // With no tap for this long, the city slides to the nearest empty plot and it glows
  hintAfterSeconds: z.number().int().min(1).max(120),
  badge: z.object({ id: activityId, label: text, awardedWhen: text.optional() }).strict(),
  // The street: its picture, and how many times wider than tall it is
  city: z.object({ scene: scenePath, aspect: z.number().min(2).max(12) }).strict(),
  finale: z.object({
    type: z.literal('night-tour'),
    prompt: text,
    outro: text,
    // Clips finale_prompt, finale_outro
    narration: z.object({ prompt: gatesClip, outro: gatesClip }).partial().strict().optional(),
  }).strict(),
  discoverers: z.array(z.object({
    id: hyphenId,
    order,
    name: text,
    nameAr: text,
    place: text,
    years: text,
    character: z.object({ sprite: workshopArtName, look: text }).strict(),
    // What they build: its name, its picture, where along the street (0 to 1), what it does once built, and the
    // night tour's question for it
    building: z.object({ name: text, art: workshopArtName, x: z.number().min(0).max(1), life: z.enum(WORKSHOP_LIFE), ask: text }).strict(),
    interaction: workshopInteraction,
    story: z.array(text).min(1),
    todayWeUse: text,
    tryAtHome: z.object({ title: text, steps: z.array(text).min(1), safety: z.string() }).strict(),
    // Clips {id}_prompt, {id}_story, {id}_today, {id}_try_title, {id}_try_steps, {id}_try_safety, {id}_ask
    narration: z.object({ prompt: gatesClip, story: gatesClip, today: gatesClip, tryTitle: gatesClip, trySteps: gatesClip, trySafety: gatesClip, ask: gatesClip }).partial().strict().optional(),
  }).strict()).min(2).max(14),
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(g.discoverers.map((b) => b.id))) issue(['discoverers'], `duplicate discoverer id: ${d}`);
  for (const d of duplicates(g.discoverers.map((b) => b.order))) issue(['discoverers'], `two discoverers share the order ${d}`);
  for (const d of duplicates(g.discoverers.map((b) => b.building.art))) issue(['discoverers'], `two buildings share the picture "${d}"`);
  // Plots need room: each building is about half a screen-height wide
  const xs = g.discoverers.map((b) => b.building.x).sort((a, b) => a - b);
  xs.slice(1).forEach((x, i) => { if ((x - xs[i]) * g.city.aspect < 0.5) issue(['discoverers'], `two plots are too close at x ${xs[i]} and ${x} (keep them half a height apart)`); });
  g.discoverers.forEach((b, i) => {
    const x = b.interaction;
    if (x.type === 'site-test' && !x.spots.includes(x.best)) issue(['discoverers', i, 'interaction', 'best'], `"${x.best}" is not one of the spots`);
    if (x.type === 'balance') {
      const need = x.left.reduce((t, w) => t + w.value, 0) - x.rightStart.reduce((t, w) => t + w.value, 0);
      const sums = x.weights.reduce((s, w) => new Set([...s, ...[...s].map((v) => v + w)]), new Set([0]));
      if (need <= 0 || !sums.has(need)) issue(['discoverers', i, 'interaction', 'weights'], `no set of weights adds the ${need} needed to balance`);
      if (!x.left.some((w) => w.label === '?' && w.value === x.answer)) issue(['discoverers', i, 'interaction', 'answer'], 'the left pan needs a "?" weighing the answer');
    }
  });
});

export function workshopGameArt(x) {
  switch (x.type) {
    case 'pinhole': return ['pinhole_box', x.object];
    case 'assemble': return [...x.parts];
    case 'glider': return ['hill', 'glider_body', ...x.parts, x.fix];
    case 'build': return ['library_frame', ...x.stages.map((s) => s.item)];
    case 'route': return ['world_map', 'traveller'];
    case 'balance': return ['balance_scale'];
    case 'distill': return ['flask_muddy', 'burner', 'cooling_tube', 'jar'];
    case 'site-test': return ['city_map', 'meat_fresh', 'meat_spoiled', 'hospital'];
    case 'doctor-match': return x.pairs.flatMap((_, n) => [`patient_${n + 1}`, `habit_${n + 1}`]);
    case 'tusi-spin': return [];
    case 'rotate': return ['astrolabe_base', ...Array.from({ length: x.rings }, (_, n) => `astrolabe_ring_${n + 1}`), x.target];
    default: return [];
  }
}

/** Every picture a workshop shows, relative to its storagePath */
export function workshopArtList(g) {
  return [...new Set([
    g.city.scene,
    ...WORKSHOP_SHARED_ART.map((n) => `art/${n}.webp`),
    ...g.discoverers.flatMap((b) => [b.character.sprite, b.building.art, ...workshopGameArt(b.interaction)].map((n) => `art/${n}.webp`)),
  ])];
}

// ---- A sky (The night sky): a night panorama the child pans across, a twinkling glow for each wonder ----
// activities/{id}. Tapping a glow plays its interaction over the sky (drawn by the apps with the pictures below);
// then its card opens (title, lines, an ayah). Found wonders turn into small gold stars. Once all are found: the
// caravan finale (find the Pole Star, lead the caravan north to the town gate, dawn), its words to say, the outro,
// the badge. Pictures, relative to storagePath: the panorama; art/{name}.webp for every name in SKY_ART.
export const SKY_INTERACTIONS = ['tap-light', 'reveal-moon', 'tap-glow', 'time-spin', 'connect', 'tap-label', 'telescope', 'catch', 'lights-off'];
export const SKY_ART = ['glow', 'star_gold', 'moon', 'sun', 'earth', 'clock_dial', 'star_bright', 'telescope_lens', 'shooting_star',
  'town_lights_on', 'town_lights_off', 'milky_way', 'ship', 'caravan_camp', 'caravan', 'town_gate', 'finale_desert'];
const skyArtName = activityId;
const skyAyah = z.object({ arabic: text, transliteration: text, meaning: text, ref: text }).strict();
const skyPrompt = { prompt: text };
const skyInteraction = z.discriminatedUnion('type', [
  // Tap the dark sky: a star lights up at each tap, until count are lit
  z.object({ type: z.literal('tap-light'), ...skyPrompt, count: z.number().int().min(3).max(20) }).strict(),
  // Tap the moon: the sun appears to one side, and a beam shows its light reaching the moon and on to the Earth
  z.object({ type: z.literal('reveal-moon'), ...skyPrompt }).strict(),
  // Tap each target on the horizon: it glows, and a dotted line links it up to a star
  z.object({ type: z.literal('tap-glow'), ...skyPrompt, targets: z.array(skyArtName).min(1).max(4) }).strict(),
  // Drag the clock: the night passes and the stars wheel round one point; tap the one that stays still
  z.object({ type: z.literal('time-spin'), ...skyPrompt, find: skyArtName }).strict(),
  // For each shape, drag from numbered star to numbered star in order; its label appears when done
  z.object({
    type: z.literal('connect'), ...skyPrompt,
    shapes: z.array(z.object({ id: skyArtName, label: text, points: z.number().int().min(3).max(8) }).strict()).min(1).max(4),
  }).strict(),
  // Tap each bright star: a label pops up with its English name, its Arabic name and its meaning
  z.object({
    type: z.literal('tap-label'), ...skyPrompt,
    stars: z.array(z.object({ name: text, arabic: text, meaning: text }).strict()).min(1).max(5),
  }).strict(),
  // Drag the telescope lens across the sky: each planet under it shows up close
  z.object({ type: z.literal('telescope'), ...skyPrompt, planets: z.array(z.enum(['venus', 'mars', 'jupiter', 'saturn'])).min(1).max(4) }).strict(),
  // A shooting star streaks across; tap it while it moves (another comes if missed)
  z.object({ type: z.literal('catch'), ...skyPrompt }).strict(),
  // Tap the town's lights to switch them off: the sky darkens and the Milky Way fades in
  z.object({ type: z.literal('lights-off'), ...skyPrompt }).strict(),
]);

export const skySchema = z.object({
  type: z.literal('sky'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Said the first time it is opened (intro_text)
  intro: z.object({ lines: z.array(text).min(1), narration: gatesClip.optional() }).strict(),
  // With no tap for this long, the sky slides to the nearest wonder not found yet and it twinkles brighter
  hintAfterSeconds: z.number().int().min(1).max(120),
  badge,
  // The panorama: its picture, how many screens wide it is, and what's along its horizon (for the artist)
  scene: z.object({ panorama: scenePath, widthScreens: z.number().min(1).max(6), horizon: text }).strict(),
  wonders: z.array(z.object({
    id: hyphenId,
    order,
    // Where its glow sits across the panorama (0 is the left end, 1 the right)
    position: z.number().min(0).max(1),
    title: text,
    text: z.array(text).min(1),
    ayah: skyAyah.optional(),
    interaction: skyInteraction,
    // Clips {id}_title, {id}_text, {id}_prompt, {id}_ayah_arabic, {id}_ayah_meaning, and a tap-label's {id}_star_{n}
    narration: z.record(z.string().regex(/^(title|text|prompt|ayahArabic|ayahMeaning|star_\d+)$/), gatesClip).optional(),
  }).strict()).min(1),
  finale: z.object({
    type: z.literal('caravan'),
    intro: text,
    prompt: text,
    steps: z.array(z.enum(['find-pole-star', 'lead-caravan'])).min(1),
    doneLines: z.array(text).min(1),
    say: skyAyah,
    outro: text,
    // Clips finale_intro, finale_prompt, finale_done, finale_say_arabic, finale_say_meaning, finale_outro
    narration: z.object({ intro: gatesClip, prompt: gatesClip, done: gatesClip, sayArabic: gatesClip, sayMeaning: gatesClip, outro: gatesClip }).partial().strict().optional(),
  }).strict(),
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(g.wonders.map((x) => x.id))) issue(['wonders'], `duplicate wonder id: ${d}`);
  for (const d of duplicates(g.wonders.map((x) => x.order))) issue(['wonders'], `two wonders share the order ${d}`);
  const xs = g.wonders.map((x) => x.position).sort((a, b) => a - b);
  xs.slice(1).forEach((x, i) => { if ((x - xs[i]) * g.scene.widthScreens < 0.15) issue(['wonders'], `two wonders are too close at ${xs[i]} and ${x}`); });
});

/** Every picture a sky shows, relative to its storagePath */
export function skyArtList(g) {
  const planets = g.wonders.flatMap((w) => (w.interaction.type === 'telescope' ? w.interaction.planets : []));
  return [...new Set([g.scene.panorama, ...SKY_ART.map((n) => `art/${n}.webp`), ...planets.map((p) => `art/planet_${p}.webp`)])];
}

// ---- A body (My amazing body): the child's chosen explorer standing in a bright room, a marker at each part ----
// activities/{id}. First open: the intro and its ayah, then the child chooses a boy or a girl and a skin tone (kept in
// progress). Tapping a marker plays that part's interaction; organs and bones appear only inside a round, friendly
// cartoon "x-ray bubble" over the clothes, which always stay on. Then the part's card (title, lines, an ayah, Try it
// now). Once all are found: the finale's lines, its ayah, its words to say, the outro, the badge.
// Pictures, relative to storagePath: the room; art/{name}.webp for every name in BODY_ART; sounds audio/sfx_{name}.mp3.
export const BODY_SPOTS = ['chest-left', 'chest', 'hand', 'eyes', 'ears', 'head', 'body', 'tummy', 'whole'];
export const BODY_ART = ['char_boy', 'char_boy_skin', 'char_girl', 'char_girl_skin', 'marker', 'star_gold', 'xray_bubble', 'heart', 'lungs',
  'skeleton_2', 'fingerprint_pad', 'colour_scene', 'sound_bird', 'sound_bell', 'sound_drum', 'memory_apple', 'memory_key', 'memory_ball', 'cup',
  'plate', 'food_dates', 'food_bread', 'food_fruit', 'food_water', 'moon', 'bed_2', 'bed_blanket_2', 'xray_glass'];
export const BODY_SOUNDS = ['bird', 'bell', 'drum'];
const bodyAyah = z.object({ arabic: text, transliteration: text, meaning: text, ref: text }).strict();
const bodyPrompt = { prompt: text };
const bodyInteraction = z.discriminatedUnion('type', [
  // A cartoon heart beats steadily; each tap makes a pulse of light; done after `beats` taps, timed or not
  z.object({ type: z.literal('rhythm'), ...bodyPrompt, beats: z.number().int().min(3).max(20) }).strict(),
  // Press and hold: the lungs fill ("breathe in"); let go: they empty ("breathe out"); done after `cycles`
  z.object({ type: z.literal('breathe'), ...bodyPrompt, cycles: z.number().int().min(1).max(6) }).strict(),
  // Press and hold on the pad: a fingerprint draws itself from the touch, different every time; then doneLine
  z.object({ type: z.literal('fingerprint'), ...bodyPrompt, doneLine: text }).strict(),
  // Tap the eyes, then tap `count` differently coloured things in a colourful scene; each says its colour
  z.object({ type: z.literal('colours'), ...bodyPrompt, count: z.number().int().min(2).max(8), colours: z.array(z.enum(['red', 'orange', 'yellow', 'green', 'blue', 'purple', 'pink', 'brown'])).min(2) }).strict(),
  // A sound plays from the left or the right; tap that side; `rounds` times
  z.object({ type: z.literal('where-sound'), ...bodyPrompt, rounds: z.number().int().min(2).max(8) }).strict(),
  // Look at `items` objects, they hide under cups, then tap where each one was
  z.object({ type: z.literal('memory'), ...bodyPrompt, items: z.number().int().min(2).max(3) }).strict(),
  // Drag the x-ray glass over the explorer: a friendly cartoon skeleton stands inside it, arms down
  z.object({ type: z.literal('xray'), ...bodyPrompt }).strict(),
  // A plate in three: drag food to the first third, a drink to the second, leave the last empty (fullLine if overfilled)
  z.object({ type: z.literal('plate'), ...bodyPrompt, items: z.array(z.enum(['dates', 'bread', 'fruit', 'water'])).min(2), fullLine: text }).strict(),
  // Drag the moon up: the room dims, and the explorer yawns and tucks into bed
  z.object({ type: z.literal('night'), ...bodyPrompt }).strict(),
]);

export const bodySchema = z.object({
  type: z.literal('body'),
  version: z.number().int().positive(),
  artVersion,
  premium: z.boolean(),
  storagePath: z.string().regex(/^activities\/[a-z0-9]+(-[a-z0-9]+)*\/v\d+\/$/, 'use activities/{activity id}/v{n}/'),
  cardArt: text,
  title: text,
  // Faces may be drawn for the child explorer (never prophets, companions or angels)
  facesAllowed: z.boolean(),
  // Said the first time it is opened (intro_text), then its ayah (intro_ayah_arabic, intro_ayah_meaning)
  intro: z.object({
    lines: z.array(text).min(1), ayah: bodyAyah,
    narration: z.object({ text: gatesClip, ayahArabic: gatesClip, ayahMeaning: gatesClip }).partial().strict().optional(),
  }).strict(),
  character: z.object({
    choose: z.array(z.enum(['boy', 'girl'])).min(1),
    skinTones: z.array(z.string().regex(/^#[0-9A-Fa-f]{6}$/)).min(2).max(8),
    looks: z.object({ boy: text, girl: text }).partial().strict(),
    note: text,
    // Said while choosing: the explorer (choose_kind), then the skin tone (choose_skin)
    lines: z.object({ kind: text, skin: text }).strict(),
    narration: z.object({ kind: gatesClip, skin: gatesClip }).partial().strict().optional(),
  }).strict(),
  hintAfterSeconds: z.number().int().min(1).max(120),
  badge,
  parts: z.array(z.object({
    id: hyphenId,
    order,
    spot: z.enum(BODY_SPOTS),
    title: text,
    text: z.array(text).min(1),
    ayah: bodyAyah.optional(),
    interaction: bodyInteraction,
    tryNow: text,
    // Clips {id}_title, {id}_text, {id}_prompt, {id}_ayah_arabic, {id}_ayah_meaning, {id}_try, and the interaction's
    // own lines: {id}_done (fingerprint), {id}_full (plate), {id}_colour_{name} (colours)
    narration: z.record(z.string().regex(/^(title|text|prompt|ayahArabic|ayahMeaning|try|done|full|colour_[a-z]+)$/), gatesClip).optional(),
  }).strict()).min(1),
  finale: z.object({
    lines: z.array(text).min(1),
    ayah: bodyAyah,
    say: z.object({ arabic: text, transliteration: text, meaning: text }).strict(),
    outro: text,
    // Clips finale_text, finale_ayah_arabic, finale_ayah_meaning, finale_say_arabic, finale_say_meaning, finale_outro
    narration: z.object({ text: gatesClip, ayahArabic: gatesClip, ayahMeaning: gatesClip, sayArabic: gatesClip, sayMeaning: gatesClip, outro: gatesClip }).partial().strict().optional(),
  }).strict(),
}).strict().superRefine((g, ctx) => {
  const issue = (path, message) => ctx.addIssue({ code: z.ZodIssueCode.custom, path, message });
  for (const d of duplicates(g.parts.map((x) => x.id))) issue(['parts'], `duplicate part id: ${d}`);
  for (const d of duplicates(g.parts.map((x) => x.order))) issue(['parts'], `two parts share the order ${d}`);
  for (const d of duplicates(g.parts.map((x) => x.spot))) issue(['parts'], `two parts share the spot "${d}"`);
  g.parts.forEach((p, i) => {
    const x = p.interaction;
    if (x.type === 'colours' && x.colours.length < x.count) issue(['parts', i, 'interaction', 'colours'], `only ${x.colours.length} colours for a count of ${x.count}`);
    for (const kind of g.character.choose) if (!g.character.looks[kind]) issue(['character', 'looks'], `no look for "${kind}"`);
  });
});

/** Every picture and sound a body shows or plays, relative to its storagePath */
export function bodyArtList(g) {
  return ['scenes/room.webp', ...BODY_ART.map((n) => `art/${n}.webp`), ...BODY_SOUNDS.map((n) => `audio/sfx_${n}.mp3`)];
}
