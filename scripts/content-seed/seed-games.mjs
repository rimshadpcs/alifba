// Writes each Play game (one document) to Firestore:
//
//   content/games/{gameId}/{gameId}.json  ->  games/{gameId}
//
//   node seed-games.mjs [--dry-run] [--production] [--only=<game id>]
//
// Every game is validated (games.schema.mjs) before anything is written; --only writes just that one. Without
// --production it only talks to the Firestore emulator. With --production it also checks that every picture and clip
// the game uses is in Storage. A document is only written when it differs from its file. Nothing is ever deleted:
// games in Firestore with no folder here are only reported.
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { gameSchemas, gameKinds } from './games.schema.mjs';
import { parseOptions, failIfProblems, connect, createWriter } from './seed-lib.mjs';

const SOURCE_DIR = new URL('../../content/games/', import.meta.url);
const COLLECTION = 'games';

const onlyArg = process.argv.find((a) => a.startsWith('--only='));
if (onlyArg) process.argv.splice(process.argv.indexOf(onlyArg), 1);
const only = onlyArg?.slice('--only='.length);
const options = parseOptions('seed-games.mjs', ['--dry-run', '--production']);
const dryRun = options['--dry-run'];

// 1. Read and validate every game
const problems = [];
const games = [];
const folders = existsSync(SOURCE_DIR) ? readdirSync(SOURCE_DIR, { withFileTypes: true }).filter((e) => e.isDirectory()).map((e) => e.name).sort() : [];
for (const folder of folders) {
  const name = `${folder}/${folder}.json`;
  if (!existsSync(new URL(name, SOURCE_DIR))) continue;
  let raw;
  try {
    raw = JSON.parse(readFileSync(new URL(name, SOURCE_DIR), 'utf8'));
  } catch (error) {
    problems.push(`${name}: not valid JSON (${error.message})`);
    continue;
  }
  const schema = gameSchemas[raw.type];
  if (!schema) { problems.push(`${name}: unknown game type "${raw.type}" (known: ${Object.keys(gameSchemas).join(', ')})`); continue; }
  const parsed = schema.safeParse(raw);
  if (!parsed.success) { for (const i of parsed.error.issues) problems.push(`${name}: ${i.path.join('.') || '(root)'}: ${i.message}`); continue; }
  if (!parsed.data.storagePath.startsWith(`games/${folder}/`)) { problems.push(`${name}: storagePath should start with games/${folder}/`); continue; }
  games.push({ id: folder, data: parsed.data });
}
if (!games.length && !problems.length) problems.push('no {gameId}/{gameId}.json files found');
if (only && !games.some((g) => g.id === only)) problems.push(`--only=${only}: no such game`);
failIfProblems('content/games', problems);

// 2. Connect (emulator unless --production)
const { db, target } = connect({ production: options['--production'], emulatorScript: 'emulator:games' });
const writer = createWriter(db, { dryRun, sourceName: 'content/games' });
console.log(`Target: ${target}`);
console.log(`Source: ${games.length} game file${games.length === 1 ? '' : 's'}${dryRun ? '   [dry run: nothing will be written]' : ''}\n`);

let bucket;
/** Everything under a game's storagePath, by its path relative to it: one listing per game (asking about each file
 *  on its own was slow, and sometimes stalled) */
async function storedFiles(storagePath) {
  if (!bucket) {
    const { initializeApp, applicationDefault } = await import('firebase-admin/app');
    const { getStorage } = await import('firebase-admin/storage');
    const app = initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: 'alifba-app.appspot.com' }, 'storage');
    bucket = getStorage(app).bucket();
  }
  const [files] = await bucket.getFiles({ prefix: storagePath });
  return new Set(files.map((f) => f.name.slice(storagePath.length)));
}

// 3. One document per game
for (const { id, data } of games) {
  if (only && id !== only) continue;
  await writer.upsert(db.collection(COLLECTION).doc(id), data,
    `${COLLECTION}/${id}   ${data.type} v${data.version}, ${gameKinds[data.type].summary(data)}`);
  // Only lines the file gives a narration entry count (the memory games have no voice today)
  const clips = gameKinds[data.type].clips(data).filter(Boolean);
  const unvoiced = clips.filter((c) => !c.audio).length;
  if (unvoiced) console.log(`             ${unvoiced} of ${clips.length} clips not recorded yet (narrate-safari.mjs ${id})`);
  if (options['--production']) {
    const wanted = [...gameKinds[data.type].art(data), ...clips.flatMap((c) => [c?.audio, c?.words]).filter(Boolean)];
    const stored = await storedFiles(data.storagePath);
    const missing = wanted.filter((f) => !stored.has(f));
    console.log(missing.length ? `             NOT in Storage yet: ${missing.join(', ')}` : `             all ${wanted.length} pictures and clips are in Storage`);
  }
}

// 4. Games in Firestore with no folder here: reported, never deleted
const wanted = new Set(games.map((g) => g.id));
if (!only) for (const ref of await db.collection(COLLECTION).listDocuments()) {
  if (!wanted.has(ref.id)) await writer.stray(ref, `${COLLECTION}/${ref.id}`, { canPrune: false });
}

console.log(`\n${writer.summary()}`);
