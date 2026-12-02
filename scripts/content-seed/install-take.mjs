// Makes a test recording the real one: copies {storagePath}audio-test/{take}.mp3 over
// {storagePath}audio/{clip}.mp3 and raises the activity's version, so the apps fetch it.
// Use it when a clip's text is right but its take came out wrong: record takes, listen, pick.
//
//   node install-take.mjs <activity> <take> <clip>      e.g.  node install-take.mjs hajj akbar_1 jamarah-3_intro_0
//
// Then: node seed-activities.mjs --production
import { readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getStorage } from 'firebase-admin/storage';

const [activity, take, clip] = process.argv.slice(2);
if (!activity || !take || !clip) { console.error('Usage: node install-take.mjs <activity> <take> <clip>'); process.exit(2); }
const file = path.resolve(path.dirname(fileURLToPath(import.meta.url)), `../../content/activities/${activity}/${activity}.json`);
const source = readFileSync(file, 'utf8');
const journey = JSON.parse(source);
if (!source.includes(`"audio/${clip}.mp3"`)) { console.error(`${activity} has no clip called ${clip}`); process.exit(1); }

initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: 'alifba-app.appspot.com' });
const bucket = getStorage().bucket();
const [data] = await bucket.file(`${journey.storagePath}audio-test/${take}.mp3`).download();
await bucket.file(`${journey.storagePath}audio/${clip}.mp3`).save(data, { contentType: 'audio/mpeg', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
writeFileSync(file, source.replace(/"version": (\d+)/, (_, v) => `"version": ${Number(v) + 1}`));
console.log(`installed ${take} as ${clip} (${(data.length / 1024).toFixed(0)} KB); ${activity} is now version ${journey.version + 1}`);
