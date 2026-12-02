// Writes each activity (its structure and English content, one document) to Firestore:
//
//   content/activities/{activityId}/{activityId}.json  ->  activities/{activityId}
//   content/activities/{activityId}/{activityId}-{n}.json  ->  activities/{activityId}-{n}
//       (a collection's chapters live beside it: prophets/prophets.json lists them, prophets/prophets-1.json is one)
//
//   node seed-activities.mjs [--dry-run] [--production] [--only=<activity id>]
//
// --only=<id> writes just that one activity (every activity is still validated); it is how one activity is published
// while another's is waiting for its go-ahead. Strays are not reported with it.
//
// Without --production it only ever talks to the Firestore emulator and refuses to run unless one
// is up (FIRESTORE_EMULATOR_HOST, which `firebase emulators:exec` sets). --production writes to
// the live alifba-app project using application-default credentials.
//
// A journey file can point at stops shared between journeys, replace some of their steps, and
// ask for a scene variant; resolve-activity.mjs turns it into one complete document first, and
// that is what is validated and written. content/activities/shared/ is not an activity.
//
// Safe to run repeatedly: a document is only written when it differs from its file.
// This script never deletes anything: activities in Firestore that have no folder here are only
// reported. It also lists how many scenes, figures and sprites the content refers to.
// --dry-run validates and reports, and writes nothing.
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { journeySchema, collectionSchema, safariSchema, gardenSchema, kitchenSchema, voyageSchema, gatesSchema, gatesArtList, playgroundSchema, playgroundArtList, treasureRoomSchema, treasureArtList, workshopSchema, workshopArtList, skySchema, skyArtList, bodySchema, bodyArtList, documentId, idIssues, assetNames } from './activities.schema.mjs';
import { parseOptions, failIfProblems, connect, createWriter } from './seed-lib.mjs';
import { resolveJourney } from './resolve-activity.mjs';

const SOURCE_DIR = new URL('../../content/activities/', import.meta.url);
const COLLECTION = 'activities';

// --only=<id> carries a value, so it is taken out before the plain options are read
const onlyArg = process.argv.find((a) => a.startsWith('--only='));
if (onlyArg) process.argv.splice(process.argv.indexOf(onlyArg), 1);
const only = onlyArg?.slice('--only='.length);
const options = parseOptions('seed-activities.mjs', ['--dry-run', '--production']);
const dryRun = options['--dry-run'];

let bucket;
async function sceneExists(objectPath) {
  if (!bucket) {
    const { initializeApp, applicationDefault } = await import('firebase-admin/app');
    const { getStorage } = await import('firebase-admin/storage');
    const app = initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: 'alifba-app.appspot.com' }, 'scenes');
    bucket = getStorage(app).bucket();
  }
  return (await bucket.file(objectPath).exists())[0];
}

// 1. Read, resolve and validate every activity before touching any database
const problems = [];
const activities = [];
const folders = readdirSync(SOURCE_DIR, { withFileTypes: true }).filter((e) => e.isDirectory()).map((e) => e.name).sort();
// Every activity file: a folder's own {id}.json, and its chapters {id}-{n}.json
const files = [];
for (const folder of folders) {
  if (!existsSync(new URL(`${folder}/${folder}.json`, SOURCE_DIR))) continue; // a folder without {id}.json isn't an activity yet
  if (!documentId.safeParse(folder).success) {
    problems.push(`${folder}/: the folder name is the activity id, so use lowercase words joined by _ or -`);
    continue;
  }
  files.push({ id: folder, name: `${folder}/${folder}.json` });
  for (const f of readdirSync(new URL(`${folder}/`, SOURCE_DIR)).sort()) {
    const chapter = new RegExp(`^(${folder}-\\d+)\\.json$`).exec(f);
    if (chapter) files.push({ id: chapter[1], name: `${folder}/${f}` });
  }
}
for (const { id, name } of files) {
  const file = new URL(name, SOURCE_DIR);
  let raw;
  try {
    raw = JSON.parse(readFileSync(file, 'utf8'));
  } catch (error) {
    problems.push(`${name}: not valid JSON (${error.message})`);
    continue;
  }
  if (raw.type === 'collection' || raw.type === 'safari' || raw.type === 'garden' || raw.type === 'kitchen' || raw.type === 'voyage' || raw.type === 'gates' || raw.type === 'playground' || raw.type === 'treasure-room' || raw.type === 'workshop' || raw.type === 'sky' || raw.type === 'body') {
    const parsed = (raw.type === 'safari' ? safariSchema : raw.type === 'garden' ? gardenSchema : raw.type === 'kitchen' ? kitchenSchema : raw.type === 'voyage' ? voyageSchema : raw.type === 'gates' ? gatesSchema : raw.type === 'playground' ? playgroundSchema : raw.type === 'treasure-room' ? treasureRoomSchema : raw.type === 'workshop' ? workshopSchema : raw.type === 'sky' ? skySchema : raw.type === 'body' ? bodySchema : collectionSchema).safeParse(raw);
    if (!parsed.success) for (const issue of parsed.error.issues) problems.push(`${name}: ${issue.path.join('.') || '(root)'}: ${issue.message}`);
    else if (idIssues(id, parsed.data).length) problems.push(...idIssues(id, parsed.data).map((m) => `${name}: ${m}`));
    else activities.push({ id, data: parsed.data, missingScenes: [] });
    continue;
  }
  // Scenes of a variant are looked for in Storage, which only the live project has
  const resolved = await resolveJourney(raw, options['--production'] ? sceneExists : null);
  if (resolved.problems.length) { problems.push(...resolved.problems.map((m) => `${name}: ${m}`)); continue; }
  const parsed = journeySchema.safeParse(resolved.data);
  if (!parsed.success) {
    for (const issue of parsed.error.issues) {
      problems.push(`${name}: ${issue.path.join('.') || '(root)'}: ${issue.message}`);
    }
    continue;
  }
  const extra = idIssues(id, parsed.data);
  if (extra.length) problems.push(...extra.map((m) => `${name}: ${m}`));
  else activities.push({ id, data: parsed.data, missingScenes: resolved.missingScenes });
}
if (!activities.length && !problems.length) problems.push('no {activityId}/{activityId}.json files found');
failIfProblems('content/activities', problems);

// 2. Connect (emulator unless --production)
const { db, target } = connect({ production: options['--production'], emulatorScript: 'emulator:activities' });
const writer = createWriter(db, { dryRun, sourceName: 'content/activities' });
console.log(`Target: ${target}`);
console.log(`Source: ${activities.length} activity file${activities.length === 1 ? '' : 's'}${dryRun ? '   [dry run: nothing will be written]' : ''}\n`);

// 3. One document per activity
// A chapter must be listed by its collection, with the same badge
const byId = new Map(activities.map((a) => [a.id, a.data]));
for (const { id, data } of activities) {
  if (data.type !== 'journey' || !data.collection) continue;
  const listed = byId.get(data.collection)?.chapters?.find((c) => c.id === id);
  if (!listed) problems.push(`${id}: collection "${data.collection}" doesn't list this chapter`);
  else if (listed.badge.id !== data.chapterBadge || listed.order !== data.chapter) problems.push(`${id}: chapter ${data.chapter} / badge "${data.chapterBadge}" don't match the collection's entry`);
}
failIfProblems('content/activities', problems);

/** Says whether every picture and clip a gates or playground activity uses is in Storage (only the live project has them) */
async function storageReport(data, art, clips) {
  if (!options['--production']) return;
  const wanted = [...art, ...clips.flatMap((c) => [c?.audio, c?.words]).filter(Boolean)];
  const missing = [];
  for (const f of wanted) if (!(await sceneExists(data.storagePath + f))) missing.push(f);
  console.log(missing.length ? `             NOT in Storage yet: ${missing.join(', ')}` : `             all ${wanted.length} pictures and clips are in Storage`);
}

if (only && !activities.some((a) => a.id === only)) failIfProblems('content/activities', [`--only=${only}: no such activity`]);
for (const { id, data, missingScenes } of activities) {
  if (only && id !== only) continue;
  if (data.type === 'body') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   body v${data.version}, ${data.parts.length} parts`);
    await storageReport(data, bodyArtList(data), [...Object.values(data.intro.narration ?? {}), ...Object.values(data.character.narration ?? {}), ...data.parts.flatMap((p) => Object.values(p.narration ?? {})), ...Object.values(data.finale.narration ?? {})]);
    continue;
  }
  if (data.type === 'sky') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   sky v${data.version}, ${data.wonders.length} wonders`);
    await storageReport(data, skyArtList(data), [data.intro.narration, ...data.wonders.flatMap((w) => Object.values(w.narration ?? {})), ...Object.values(data.finale.narration ?? {})]);
    continue;
  }
  if (data.type === 'workshop') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   workshop v${data.version}, ${data.discoverers.length} discoverers along one street`);
    await storageReport(data, workshopArtList(data), [data.intro.narration, ...data.discoverers.flatMap((b) => Object.values(b.narration ?? {})), ...Object.values(data.finale.narration ?? {})]);
    continue;
  }
  if (data.type === 'treasure-room') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   treasure room v${data.version}, ${data.gems.length} gems`);
    await storageReport(data, treasureArtList(), [data.intro.narration, ...data.gems.flatMap((g) => Object.values(g.narration ?? {})), ...Object.values(data.finale.narration ?? {})]);
    continue;
  }
  if (data.type === 'playground') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   playground v${data.version}, ${data.signs.length} signs`);
    await storageReport(data, playgroundArtList(data), [data.intro.narration, ...Object.values(data.guide?.narration ?? {}), ...data.signs.flatMap((s) => Object.values(s.narration ?? {})), ...Object.values(data.finale.narration ?? {})]);
    continue;
  }
  if (data.type === 'gates') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   gates v${data.version}, ${data.gates.length} doors, ${data.finale.wuduSteps.length} wudu steps`);
    // Its pictures and clips must already be in Storage (upload-activity-art.mjs, narrate-safari.mjs)
    if (options['--production']) {
      const wanted = [...gatesArtList(data), ...[...data.intro.map((x) => x.narration), ...data.gates.flatMap((x) => [x.narration?.text, x.narration?.deed]), ...Object.values(data.finale.narration ?? {}), ...Object.values(data.quiz?.narration ?? {})]
        .flatMap((c) => [c?.audio, c?.words]).filter(Boolean)];
      const missing = [];
      for (const f of wanted) if (!(await sceneExists(data.storagePath + f))) missing.push(f);
      console.log(missing.length ? `             NOT in Storage yet: ${missing.join(', ')}` : `             all ${wanted.length} pictures and clips are in Storage`);
    }
    continue;
  }
  if (data.type === 'kitchen') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   kitchen v${data.version}, ${data.recipes.length} recipes, ${data.pantry.length} pantry items`);
    continue;
  }
  if (data.type === 'voyage') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   voyage v${data.version}, ${data.segments.length} segments, ${data.zones.length} zones, ${data.wonders.length} wonders`);
    continue;
  }
  if (data.type === 'garden') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   garden v${data.version}, ${data.beds.length} beds, ${data.plants.length} plants`);
    continue;
  }
  if (data.type === 'safari') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   safari v${data.version}, ${data.habitats.length} habitats, ${data.animals.length} animals`);
    continue;
  }
  if (data.type === 'collection') {
    await writer.upsert(db.collection(COLLECTION).doc(id), data, `${COLLECTION}/${id}   collection v${data.version}, ${data.chapters.length} chapters`);
    const missing = data.chapters.filter((c) => !byId.has(c.id)).map((c) => c.id);
    if (missing.length) console.log(`             no content yet for: ${missing.join(', ')} (the apps show "Coming soon")`);
    continue;
  }
  await writer.upsert(db.collection(COLLECTION).doc(id), data,
    `${COLLECTION}/${id}   ${data.type} v${data.version}, ${data.parts.length} parts, ${data.stops.length} stops`);
  const steps = data.stops.reduce((sum, s) => sum + s.steps.length, 0);
  const assets = assetNames(data);
  console.log(`             ${steps} steps; refers to ${assets.scenes.length} scenes, ${assets.figures.length} figures, ${assets.sprites.length} sprites`);
  if (missingScenes.length) console.log(`             ${data.sceneVariant} scenes not in Storage yet, so the day ones are used: ${missingScenes.join(', ')}`);
}

// 4. Activities in Firestore with no folder here: reported, never deleted
const wanted = new Set(activities.map((a) => a.id));
if (!only) for (const ref of await db.collection(COLLECTION).listDocuments()) {
  if (!wanted.has(ref.id)) await writer.stray(ref, `${COLLECTION}/${ref.id}`, { canPrune: false });
}

console.log(`\n${writer.summary()}`);
