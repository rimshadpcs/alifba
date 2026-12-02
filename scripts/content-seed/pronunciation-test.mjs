// A small listening test for how the narration voice says Arabic words inside an English
// sentence. For each word it makes the sentence "Pilgrims learn about the ___ today." four ways
// and uploads them to {storagePath}audio-test/{word}_{a|b|c|d}.mp3:
//
//   a  the word in plain Arabic script                       (إحرام)
//   b  the word in Arabic with tashkeel                      (إِحْرَام)
//   c  the Arabic word (with tashkeel) spoken as its own clip, then joined into the English
//      sentence, whose two halves are also their own clips
//   d  the word as an English phoneme tag (CMU Arpabet), Fish Audio's own pronunciation control.
//      Arpabet has only English sounds, so ح ع ق غ come out as their nearest English ones.
//
//   FISH_AUDIO_API_KEY=... FISH_AUDIO_VOICE_ID=... node pronunciation-test.mjs [activity]
//
// Nothing here touches the content file, the manifest or the real audio folder.
import { readFileSync, writeFileSync, mkdtempSync, rmSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getStorage } from 'firebase-admin/storage';

const here = path.dirname(fileURLToPath(import.meta.url));
const contentRoot = path.resolve(here, '../../content');
const activity = process.argv[2] || 'hajj';
const journey = JSON.parse(readFileSync(path.join(contentRoot, 'activities', activity, `${activity}.json`), 'utf8'));
const glossary = JSON.parse(readFileSync(path.join(contentRoot, 'tts-glossary.json'), 'utf8')).terms;
const apiKey = process.env.FISH_AUDIO_API_KEY;
const voice = process.env.FISH_AUDIO_VOICE_ID;
const model = process.env.FISH_AUDIO_MODEL || 's2.1-pro-free';
if (!apiKey || !voice) { console.error('Set FISH_AUDIO_API_KEY and FISH_AUDIO_VOICE_ID.'); process.exit(2); }

// The words under test, with a first attempt at each in CMU Arpabet
const words = { ihram: 'IH0 HH R AA1 M', miqat: 'M IY0 K AA1 T', talbiyah: 'T AE0 L B IY1 Y AH0', ghusl: 'G UH1 S AH0 L', izar: 'IH0 Z AA1 R', rida: 'R IH0 D AA1' };
const sentence = (word) => `Pilgrims learn about the ${word} today.`;
const plain = (arabic) => arabic.replace(/[ً-ْٰ]/g, '');   // tashkeel removed

async function speak(text) {
  for (let attempt = 1; ; attempt++) {
    const res = await fetch('https://api.fish.audio/v1/tts', {
      method: 'POST',
      headers: { Authorization: `Bearer ${apiKey}`, 'Content-Type': 'application/json', model },
      body: JSON.stringify({ text, reference_id: voice, format: 'wav', normalize: true, latency: 'normal' }),
    });
    if (res.ok) return Buffer.from(await res.arrayBuffer());
    if ((res.status === 429 || res.status >= 500) && attempt < 5) { await new Promise((r) => setTimeout(r, 2000 * attempt)); continue; }
    throw new Error(`Fish Audio answered ${res.status}: ${(await res.text()).slice(0, 200)}`);
  }
}

const tmp = mkdtempSync(path.join(tmpdir(), 'pronounce-'));
const trim = 'silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.04,areverse,silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.08,areverse';
/** Trimmed, about -16 LUFS, mono 44.1 kHz WAV: a piece ready to be joined or encoded. */
function piece(wav, name) {
  const input = path.join(tmp, `${name}.in.wav`); const output = path.join(tmp, `${name}.wav`);
  writeFileSync(input, wav);
  execFileSync('ffmpeg', ['-hide_banner', '-loglevel', 'error', '-y', '-i', input, '-af', `${trim},loudnorm=I=-16:TP=-1.5:LRA=11`, '-ac', '1', '-ar', '44100', output]);
  return output;
}
/** Joins pieces with a short breath between them and encodes mono 64 kbps MP3. */
function mp3(pieces, name) {
  const output = path.join(tmp, `${name}.mp3`);
  const inputs = pieces.flatMap((p) => ['-i', p]);
  const gap = 'adelay=70:all=1';
  const chain = pieces.map((_, i) => (i === 0 ? `[${i}:a]anull[p${i}]` : `[${i}:a]${gap}[p${i}]`)).join(';');
  const filter = pieces.length === 1 ? '[0:a]anull[out]' : `${chain};${pieces.map((_, i) => `[p${i}]`).join('')}concat=n=${pieces.length}:v=0:a=1[out]`;
  execFileSync('ffmpeg', ['-hide_banner', '-loglevel', 'error', '-y', ...inputs, '-filter_complex', filter, '-map', '[out]', '-ac', '1', '-ar', '44100', '-c:a', 'libmp3lame', '-b:a', '64k', output]);
  return readFileSync(output);
}

initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: 'alifba-app.appspot.com' });
const bucket = getStorage().bucket();
const upload = async (name, data, sent) => {
  await bucket.file(`${journey.storagePath}audio-test/${name}`).save(data, { contentType: 'audio/mpeg', resumable: false, metadata: { cacheControl: 'no-cache' } });
  console.log(`${name.padEnd(16)} ${sent}`);
};

try {
  // The English halves of method c are made once and shared by every word
  const before = piece(await speak('Pilgrims learn about the'), 'before');
  const after = piece(await speak('today.'), 'after');
  for (const [word, arpabet] of Object.entries(words)) {
    const arabic = glossary[word];
    if (!arabic) { console.error(`${word} is not in the glossary`); continue; }
    const a = sentence(plain(arabic));
    const b = sentence(arabic);
    const d = sentence(`<|phoneme_start|>${arpabet}<|phoneme_end|>`);
    await upload(`${word}_a.mp3`, mp3([piece(await speak(a), `${word}_a`)], `${word}_a`), a);
    await upload(`${word}_b.mp3`, mp3([piece(await speak(b), `${word}_b`)], `${word}_b`), b);
    await upload(`${word}_c.mp3`, mp3([before, piece(await speak(arabic), `${word}_w`), after], `${word}_c`), `"Pilgrims learn about the" + "${arabic}" + "today."`);
    await upload(`${word}_d.mp3`, mp3([piece(await speak(d), `${word}_d`)], `${word}_d`), d);
  }
} finally {
  rmSync(tmp, { recursive: true, force: true });
}
