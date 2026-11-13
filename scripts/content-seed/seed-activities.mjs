// Writes each activity (its structure and English content, one document) to Firestore:
//
//   content/activities/{activityId}/{activityId}.json  ->  activities/{activityId}
//
//   node seed-activities.mjs [--dry-run] [--production]
//
// Without --production it only ever talks to the Firestore emulator and refuses to run unless one
// is up (FIRESTORE_EMULATOR_HOST, which `firebase emulators:exec` sets). --production writes to
// the live alifba-app project using application-default credentials.
//
// Safe to run repeatedly: a document is only written when it differs from its file.
// This script never deletes anything: activities in Firestore that have no folder here are only
// reported. It also lists how many scenes, figures and sprites the content refers to.
// --dry-run validates and reports, and writes nothing.
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { journeySchema, activityId, idIssues, assetNames } from './activities.schema.mjs';
import { parseOptions, failIfProblems, connect, createWriter } from './seed-lib.mjs';

const SOURCE_DIR = new URL('../../content/activities/', import.meta.url);
const COLLECTION = 'activities';

const options = parseOptions('seed-activities.mjs', ['--dry-run', '--production']);
const dryRun = options['--dry-run'];

// 1. Read and validate every activity before touching any database
const problems = [];
const activities = [];
const folders = readdirSync(SOURCE_DIR, { withFileTypes: true }).filter((e) => e.isDirectory()).map((e) => e.name).sort();
for (const id of folders) {
  const name = `${id}/${id}.json`;
  const file = new URL(name, SOURCE_DIR);
  if (!existsSync(file)) continue; // a folder without {id}.json isn't an activity yet
  if (!activityId.safeParse(id).success) {
    problems.push(`${id}/: the folder name is the activity id, so use lowercase_with_underscores`);
    continue;
  }
  let raw;
  try {
    raw = JSON.parse(readFileSync(file, 'utf8'));
  } catch (error) {
    problems.push(`${name}: not valid JSON (${error.message})`);
    continue;
  }
  const parsed = journeySchema.safeParse(raw);
  if (!parsed.success) {
    for (const issue of parsed.error.issues) {
      problems.push(`${name}: ${issue.path.join('.') || '(root)'}: ${issue.message}`);
    }
    continue;
  }
  const extra = idIssues(id, parsed.data);
  if (extra.length) problems.push(...extra.map((m) => `${name}: ${m}`));
  else activities.push({ id, data: parsed.data });
}
if (!activities.length && !problems.length) problems.push('no {activityId}/{activityId}.json files found');
failIfProblems('content/activities', problems);

// 2. Connect (emulator unless --production)
const { db, target } = connect({ production: options['--production'], emulatorScript: 'emulator:activities' });
const writer = createWriter(db, { dryRun, sourceName: 'content/activities' });
console.log(`Target: ${target}`);
console.log(`Source: ${activities.length} activity file${activities.length === 1 ? '' : 's'}${dryRun ? '   [dry run: nothing will be written]' : ''}\n`);

// 3. One document per activity
for (const { id, data } of activities) {
  await writer.upsert(db.collection(COLLECTION).doc(id), data,
    `${COLLECTION}/${id}   ${data.type} v${data.version}, ${data.parts.length} parts, ${data.stops.length} stops`);
  const steps = data.stops.reduce((sum, s) => sum + s.steps.length, 0);
  const assets = assetNames(data);
  console.log(`             ${steps} steps; refers to ${assets.scenes.length} scenes, ${assets.figures.length} figures, ${assets.sprites.length} sprites`);
}

// 4. Activities in Firestore with no folder here: reported, never deleted
const wanted = new Set(activities.map((a) => a.id));
for (const ref of await db.collection(COLLECTION).listDocuments()) {
  if (!wanted.has(ref.id)) await writer.stray(ref, `${COLLECTION}/${ref.id}`, { canPrune: false });
}

console.log(`\n${writer.summary()}`);
