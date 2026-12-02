// Publishes the stamps in content/stamps/stamps.json (the activities' stamps and badges, and the Bookshelf books'
// badges): uploads each image to Storage at
// activities/badges/{id}.png and writes its entry in the badges collection, which is where the
// apps look up what an earned achievement is called and looks like.
//
//   node seed-stamps.mjs [--dry-run]      (always the live project; there is no emulator for Storage here)
//
// A stamp is a badge document with "kind": "stamp" and criteria type "journey_stamp". App
// versions that don't know that type never award it by themselves and ignore "kind"; "count" is
// there because older iOS builds can't read a badge without one. Only the stamps listed in the
// file are touched; other badges are left alone.
import { existsSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getStorage } from 'firebase-admin/storage';

const dryRun = process.argv.includes('--dry-run');
const here = path.dirname(fileURLToPath(import.meta.url));
const folder = path.resolve(here, '../../content/stamps');
const { stamps } = JSON.parse(readFileSync(path.join(folder, 'stamps.json'), 'utf8'));
const BUCKET = 'alifba-app.appspot.com';

const problems = [];
const seen = new Set();
for (const s of stamps) {
  for (const f of ['id', 'activity', 'name', 'description', 'image']) if (typeof s[f] !== 'string' || !s[f].trim()) problems.push(`${s.id ?? '?'}: needs "${f}"`);
  if (!/^[a-z][a-z0-9_]*$/.test(s.id ?? '')) problems.push(`${s.id}: the id must be lower_snake_case`);
  if (seen.has(s.id)) problems.push(`${s.id}: listed twice`);
  seen.add(s.id);
  // Every stamp must be one an activity (or a Bookshelf book) actually awards. A book that became an activity (Gates
  // of Jannah, Signs in nature) is checked against the activity, whose badges it keeps.
  const bookFile = path.resolve(folder, `../books/${s.activity}/${s.activity}.json`);
  const activityFile = path.resolve(folder, `../activities/${s.activity}/${s.activity}.json`);
  if (existsSync(bookFile) && !existsSync(activityFile)) {
    if (JSON.parse(readFileSync(bookFile, 'utf8')).badge?.id !== s.id) problems.push(`${s.id}: the book ${s.activity} doesn't award this badge`);
    continue;
  }
  try {
    // A chapter ("prophets-1") lives in its collection's folder
    const journey = JSON.parse(readFileSync(path.resolve(folder, `../activities/${s.activity.replace(/-\d+$/, '')}/${s.activity}.json`), 'utf8'));
    const awards = journey.type === 'gates' || journey.type === 'playground' || journey.type === 'treasure-room' || journey.type === 'workshop' || journey.type === 'sky' || journey.type === 'body'
      // Its badge at the end, and (gates) the finale's own badge
      ? journey.badge?.id === s.id || journey.finale?.badge?.id === s.id
      : journey.type === 'collection'
      // A collection awards its final badge, and can carry its chapters' badges before those chapters have content
      ? journey.finalBadge?.id === s.id || journey.chapters.some((c) => c.badge.id === s.id)
      : journey.type === 'garden'
      ? journey.finalBadge?.id === s.id || journey.beds.some((b) => b.badge.id === s.id)
      : journey.type === 'kitchen'
      ? journey.badges.some((b) => b.id === s.id)
      : journey.type === 'voyage'
      ? journey.finalBadge?.id === s.id || journey.zones.some((z) => z.badge.id === s.id)
      : journey.type === 'safari'
      ? journey.finalBadge?.id === s.id || journey.habitats.some((h) => h.badge.id === s.id)
      : journey.parts.some((p) => p.stamp === s.id) || journey.finalStamp === s.id || journey.chapterBadge === s.id;
    if (!awards) problems.push(`${s.id}: ${s.activity} doesn't award this stamp (not a part's stamp, its finalStamp, its chapterBadge or a collection's finalBadge)`);
  } catch { problems.push(`${s.id}: activity "${s.activity}" has no content file`); }
}
if (problems.length) { console.error(`stamps.json is not valid:\n  ${problems.join('\n  ')}`); process.exit(1); }

initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: BUCKET });
const db = getFirestore();
const bucket = getStorage().bucket();
console.log(`Target: PRODUCTION (alifba-app)${dryRun ? '   [dry run: nothing will be written]' : ''}`);

for (const s of stamps) {
  const image = readFileSync(path.join(folder, s.image));
  const objectPath = `activities/badges/${s.id}.png`;
  const doc = {
    id: s.id,
    name: s.name,
    description: s.description,
    // The version changes the address when the picture changes, so a saved copy of the old one isn't shown
    imageUrl: `https://firebasestorage.googleapis.com/v0/b/${BUCKET}/o/${encodeURIComponent(objectPath)}?alt=media&v=${s.version ?? 1}`,
    criteria: { type: 'journey_stamp', count: 1 },
    kind: 'stamp',
    activity: s.activity,
  };
  const existing = (await db.doc(`badges/${s.id}`).get()).data();
  const same = existing && JSON.stringify(Object.entries(existing).sort()) === JSON.stringify(Object.entries(doc).sort());
  console.log(`  ${dryRun ? 'would upload' : 'uploaded    '} ${objectPath}  (${(image.length / 1024).toFixed(0)} KB)`);
  console.log(`  ${same ? 'unchanged   ' : dryRun ? 'would write ' : existing ? 'updated     ' : 'created     '} badges/${s.id}  "${s.name}"`);
  if (dryRun) continue;
  await bucket.file(objectPath).save(image, { contentType: 'image/png', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
  if (!same) await db.doc(`badges/${s.id}`).set(doc);
}
