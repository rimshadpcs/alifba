// Uploads the Write lesson's spoken lines to Storage, where both apps fetch them once and keep them.
// The clips are made by iosApp/write-letters/voices/lesson.py (Fish Audio). Overwrites clips of the same name: raise
// "version" in content/write/voice.json when a clip is remade, so devices drop their old copy.
//   node upload-write-voice.mjs [folder] [--dry-run]
import { readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getStorage } from 'firebase-admin/storage';

const dir = process.argv.slice(2).find((a) => !a.startsWith('--')) ?? '/Users/rimshad/Documents/iosApp/write-letters/voices/lesson';
const dry = process.argv.includes('--dry-run');
const PREFIX = 'activities/write/audio/';
const files = readdirSync(dir).filter((f) => f.endsWith('.mp3')).sort();
console.log(`${files.length} clips -> gs://alifba-app.appspot.com/${PREFIX}`);
if (dry) process.exit(0);
initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: 'alifba-app.appspot.com' });
const bucket = getStorage().bucket();
for (const f of files) {
  await bucket.file(PREFIX + f).save(readFileSync(join(dir, f)), { contentType: 'audio/mpeg', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
  console.log('uploaded', f);
}
