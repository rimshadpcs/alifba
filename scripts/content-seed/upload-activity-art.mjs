// Uploads an activity's pictures, content/activities/{activity}/art/**, to Storage at {storagePath}art/, each only
// when it differs from what is there. Optionally copies, inside Storage, the recorded clips its file points at from
// another folder, for an activity made from content that was recorded elsewhere (Gates of Jannah, from its book):
// each clip ("audio") and its word timings ("words") found in the file's narration, copied from {from}{path} to
// {storagePath}{path} when it isn't there yet. Nothing is ever deleted. When a picture replaces a different one, the
// activity's artVersion goes up in its file; seed it afterwards.
//
//   node upload-activity-art.mjs gates-of-jannah [--dry-run] [--copy-audio-from books/gates-of-jannah/v1/]
//   node upload-activity-art.mjs sunnah-kitchen --from content/activities/sunnah-kitchen/room/art
//
// --from <folder> (relative to the repo) uploads that folder's pictures to the same paths under {storagePath}, in place
// of art/: for an activity whose pictures live elsewhere in its folder (the Sunnah kitchen's room/art/scenes/).
//
// After it: FISH_AUDIO_... node narrate-safari.mjs {activity} for any line with no clip yet, then
// node seed-activities.mjs --production --dry-run, which checks every picture and clip is in Storage.
import { createHash } from 'node:crypto';
import { existsSync, readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const argv = process.argv.slice(2);
const activity = argv.find((a, i) => !a.startsWith('--') && argv[i - 1] !== '--copy-audio-from' && argv[i - 1] !== '--from');
const fromDir = argv.includes('--from') ? argv[argv.indexOf('--from') + 1] : null;
const dryRun = argv.includes('--dry-run');
const copyFrom = argv[argv.indexOf('--copy-audio-from') + 1] && argv.includes('--copy-audio-from') ? argv[argv.indexOf('--copy-audio-from') + 1] : null;
if (!activity) { console.error('Usage: node upload-activity-art.mjs <activity> [--dry-run] [--copy-audio-from <storage folder>/]'); process.exit(2); }
if (copyFrom && !/^[a-z0-9-]+\/[a-z0-9-]+\/v\d+\/$/.test(copyFrom)) { console.error('--copy-audio-from takes a folder like books/gates-of-jannah/v1/'); process.exit(2); }

// An activity (content/activities/{id}/) or a Play game (content/games/{id}/, e.g. a memory game: then run
// seed-games.mjs --production --dry-run after it)
const activityFolder = path.resolve(here, '../../content/activities', activity);
const folder = existsSync(path.join(activityFolder, `${activity}.json`)) ? activityFolder : path.resolve(here, '../../content/games', activity);
const data = JSON.parse(readFileSync(path.join(folder, `${activity}.json`), 'utf8'));
const { initializeApp, applicationDefault } = await import('firebase-admin/app');
const { getStorage } = await import('firebase-admin/storage');
initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: 'alifba-app.appspot.com' });
const bucket = getStorage().bucket();

function walk(dir) {
  return readdirSync(dir).flatMap((name) => {
    const full = path.join(dir, name);
    return statSync(full).isDirectory() ? walk(full) : [full];
  });
}

let uploaded = 0; let same = 0; let replaced = 0;
const artRoot = fromDir ? path.resolve(here, '../..', fromDir) : path.join(folder, 'art');
for (const file of walk(artRoot).filter((f) => f.endsWith('.webp')).sort()) {
  // Under art/ a picture keeps its art/ path; from --from it goes to the same path straight under the storagePath
  const rel = fromDir ? path.relative(artRoot, file).split(path.sep).join('/') : path.relative(folder, file).split(path.sep).join('/');
  const body = readFileSync(file);
  const md5 = createHash('md5').update(body).digest('base64');
  const target = bucket.file(data.storagePath + rel);
  const [exists] = await target.exists();
  if (exists && (await target.getMetadata())[0].md5Hash === md5) { same++; continue; }
  console.log(`  ${dryRun ? 'would upload' : 'uploaded    '}  ${data.storagePath}${rel}  (${Math.round(body.length / 1024)} KB)`);
  if (!dryRun) await target.save(body, { contentType: 'image/webp', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
  uploaded++;
  if (exists) replaced++;
}

// Phones keep downloaded pictures by address, so redrawn ones need a higher artVersion in the activity's content
if (replaced) {
  const jsonPath = path.join(folder, `${activity}.json`);
  const next = (data.artVersion ?? 1) + 1;
  const before = readFileSync(jsonPath, 'utf8');
  const after = data.artVersion
    ? before.replace(/"artVersion": \d+/, `"artVersion": ${next}`)
    : before.replace(/"version": \d+,(\n?)/, (m, line) => (line ? `${m}  "artVersion": ${next},\n` : `${m} "artVersion": ${next},`));
  if (JSON.parse(after).artVersion !== next) { console.error(`Couldn't raise artVersion in ${activity}.json: set it to ${next} by hand.`); process.exitCode = 1; }
  else {
    if (!dryRun) writeFileSync(jsonPath, after);
    console.log(`  ${dryRun ? 'would raise' : 'raised     '}  artVersion to ${next} in ${activity}.json (${replaced} redrawn). Seed it, so phones that kept the old pictures get the new ones.`);
  }
}

let copied = 0; let there = 0;
if (copyFrom) {
  // Every clip and word-timing file the narration points at, wherever it is kept in the file
  const paths = new Set();
  (function find(v) {
    if (Array.isArray(v)) v.forEach(find);
    else if (v && typeof v === 'object') {
      for (const k of ['audio', 'words']) if (typeof v[k] === 'string' && v[k].startsWith('audio/')) paths.add(v[k]);
      Object.values(v).forEach(find);
    }
  })(data);
  for (const rel of [...paths].sort()) {
    const target = bucket.file(data.storagePath + rel);
    if ((await target.exists())[0]) { there++; continue; }
    const source = bucket.file(copyFrom + rel);
    if (!(await source.exists())[0]) { console.log(`  not in ${copyFrom}: ${rel} (record it with narrate-safari.mjs)`); continue; }
    console.log(`  ${dryRun ? 'would copy' : 'copied    '}  ${copyFrom}${rel}  ->  ${data.storagePath}${rel}`);
    if (!dryRun) await source.copy(target);
    copied++;
  }
}
console.log(`${activity}: ${uploaded} pictures ${dryRun ? 'to upload' : 'uploaded'}, ${same} unchanged` + (copyFrom ? `; ${copied} clips ${dryRun ? 'to copy' : 'copied'}, ${there} already there` : '') + (dryRun ? '   [dry run]' : ''));
