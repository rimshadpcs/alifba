// Makes the narration for a Bookshelf book, with word timings so the reader can light up each word as it is said.
// Same voice, glossary and clean-up as narrate.mjs (the matcher and audio functions are copied from narrate-safari.mjs
// unchanged).
//
//   FISH_AUDIO_API_KEY=... FISH_AUDIO_VOICE_ID=... node narrate-book.mjs gates-of-jannah [options]
//   --text-only    build and write the TTS text, generate no audio (needs no key)
//   --dry-run      show what would be generated; change nothing
//   --retts        rebuild every TTS text from the glossary, discarding hand corrections
//   --redo <clip>  record one clip again though its text hasn't changed (repeatable), e.g. --redo salah_text
//   --retime       ask for the word timings again for every clip that has audio, without recording it again
//
// The clips: each page's title ({page}_title), its words ({page}_text, its lines read together), its ayah's Arabic
// and meaning ({page}_ayah_arabic, {page}_ayah_meaning), its "Look outside!" ({page}_look) and its deed
// ({page}_deed); each wudu step (wudu_{step}); each thing to say, its Arabic and its meaning (say_{n}_arabic,
// say_{n}_meaning), from a wudu-then-say or say page; the outro; each quiz question and its explanation
// (quiz_{n}_question, quiz_{n}_explain). The Arabic goes to the voice as written, with its vowel marks, without the
// glossary.
//
// The word timings: once a clip is recorded, it goes to Fish Audio's speech-to-text with timestamps, and the words
// heard are lined up with the words on the page. Each word on the page gets the time it is said; one the voice says
// differently (an Arabic term, a number written out) gets the time between the words around it. They are written to
// {clip}.words.json next to the clip:
//   { "clip", "duration", "words": [ { "text", "line", "start", "end" } ] }   (seconds)
// with one entry for every word of the screen text, in order, its lines split on spaces exactly as the apps split
// them. A clip with no timings falls back, in the apps, to lighting up a line at a time.
//
// What it writes: an "audio" block in the book file, one entry per clip with its "tts" text, and once recorded its
// "file" and "words" (relative to storagePath); audio-manifest.json beside it, so a re-run only records what changed;
// and the clips and timings in Storage at {storagePath}audio/. After it: node seed-books.mjs --dry-run, then publish.
import { existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { execFileSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const contentRoot = path.resolve(here, '../../content');
const BUCKET = 'alifba-app.appspot.com';
const FISH_URL = 'https://api.fish.audio/v1/tts';
const ASR_URL = 'https://api.fish.audio/v1/asr';

const argv = process.argv.slice(2);
const bookId = argv.find((a, i) => !a.startsWith('--') && argv[i - 1] !== '--redo');
const flags = new Set(argv.filter((a) => a.startsWith('--')));
const redo = argv.flatMap((a, i) => (a === '--redo' && argv[i + 1] ? [argv[i + 1]] : []));
const textOnly = flags.has('--text-only');
const dryRun = flags.has('--dry-run');
const retime = flags.has('--retime');
if (!bookId) { console.error('Usage: node narrate-book.mjs <book> [--text-only] [--dry-run] [--retts] [--redo <clip>] [--retime]'); process.exit(2); }
const apiKey = process.env.FISH_AUDIO_API_KEY;
const voice = process.env.FISH_AUDIO_VOICE_ID;
const model = process.env.FISH_AUDIO_MODEL || 's2.1-pro-free';
if (!textOnly && !dryRun && (!apiKey || !voice)) { console.error('Set FISH_AUDIO_API_KEY and FISH_AUDIO_VOICE_ID (or use --text-only or --dry-run).'); process.exit(2); }

// ---- glossary (as in narrate-safari.mjs) ----
const glossary = JSON.parse(readFileSync(path.join(contentRoot, 'tts-glossary.json'), 'utf8'));
const escape = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
const terms = Object.entries(glossary.terms).sort(([a], [b]) => b.length - a.length);
const lookup = new Map(terms.map(([k, v]) => [k.toLowerCase().replace(/’/g, "'"), v]));
const termPattern = new RegExp(
  `(?<![\\p{L}\\p{N}'’])(${terms.map(([k]) => escape(k).replace(/['’]/g, "['’]")).join('|')})(s)?(['’]s)?(?![\\p{L}\\p{N}'’])`,
  'giu',
);
const ONES = ['zero', 'one', 'two', 'three', 'four', 'five', 'six', 'seven', 'eight', 'nine', 'ten', 'eleven', 'twelve',
  'thirteen', 'fourteen', 'fifteen', 'sixteen', 'seventeen', 'eighteen', 'nineteen'];
const TENS = ['', '', 'twenty', 'thirty', 'forty', 'fifty', 'sixty', 'seventy', 'eighty', 'ninety'];
const ORDINALS = { one: 'first', two: 'second', three: 'third', five: 'fifth', eight: 'eighth', nine: 'ninth', twelve: 'twelfth' };
function cardinal(n) {
  if (n < 20) return ONES[n];
  if (n < 100) return TENS[Math.floor(n / 10)] + (n % 10 ? `-${ONES[n % 10]}` : '');
  if (n < 1000) return `${ONES[Math.floor(n / 100)]} hundred${n % 100 ? ` and ${cardinal(n % 100)}` : ''}`;
  if (n < 1000000) return `${cardinal(Math.floor(n / 1000))} thousand${n % 1000 ? ` ${n % 1000 < 100 ? 'and ' : ''}${cardinal(n % 1000)}` : ''}`;
  return String(n);
}
function ordinal(n) {
  const words = cardinal(n);
  const last = words.split(/[- ]/).pop();
  const turned = ORDINALS[last] ?? (last.endsWith('y') ? `${last.slice(0, -1)}ieth` : `${last}th`);
  return words.slice(0, words.length - last.length) + turned;
}
function numbersToWords(text) {
  return text
    .replace(/\b\d{1,3}(,\d{3})+\b/g, (n) => cardinal(Number(n.replace(/,/g, ''))))
    .replace(/\b(\d{1,3})(st|nd|rd|th)\b/g, (_, n) => ordinal(Number(n)))
    .replace(/\b\d{1,3}\b/g, (n) => cardinal(Number(n)))
    .replace(/^[a-z]/, (c) => c.toUpperCase());
}
function toTts(text) {
  let out = numbersToWords(text).replace(termPattern, (m, term, plural, possessive) => {
    const arabic = lookup.get(term.toLowerCase().replace(/’/g, "'"));
    return arabic ? arabic + (possessive ?? '') : m;
  });
  for (const [symbol, spoken] of Object.entries(glossary.symbols ?? {})) out = out.split(symbol).join(` ${spoken} `);
  return out.replace(/\s+/g, ' ').replace(/ ([.,!?;:])/g, '$1').trim();
}

const sha = (s) => createHash('sha256').update(s).digest('hex').slice(0, 16);
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function speak(text) {
  for (let attempt = 1; ; attempt++) {
    const res = await fetch(FISH_URL, {
      method: 'POST',
      headers: { Authorization: `Bearer ${apiKey}`, 'Content-Type': 'application/json', model },
      body: JSON.stringify({ text, reference_id: voice, format: 'wav', normalize: true, latency: 'normal' }),
    });
    if (res.ok) return Buffer.from(await res.arrayBuffer());
    const body = (await res.text()).slice(0, 300);
    if ((res.status === 429 || res.status >= 500) && attempt < 5) { await sleep(2000 * attempt); continue; }
    throw new Error(`Fish Audio answered ${res.status}: ${body}`);
  }
}

/** Trims silence at both ends, brings loudness to about -16 LUFS, and encodes mono 64 kbps MP3. */
function finish(wav, dir, name) {
  const input = path.join(dir, `${name}.wav`);
  const output = path.join(dir, name);
  writeFileSync(input, wav);
  const trim = 'silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.04,areverse,'
    + 'silenceremove=start_periods=1:start_threshold=-45dB:start_silence=0.12,areverse';
  let loud = 'loudnorm=I=-16:TP=-1.5:LRA=11';
  try {
    const probe = execFileSync('ffmpeg', ['-hide_banner', '-i', input, '-af', `${trim},${loud}:print_format=json`, '-f', 'null', '-'], { stdio: ['ignore', 'ignore', 'pipe'] }).toString();
    const m = JSON.parse(probe.slice(probe.lastIndexOf('{')));
    if ([m.input_i, m.input_tp, m.input_lra, m.input_thresh].every((v) => Number.isFinite(Number(v)))) {
      loud += `:measured_I=${m.input_i}:measured_TP=${m.input_tp}:measured_LRA=${m.input_lra}:measured_thresh=${m.input_thresh}:offset=${m.target_offset}:linear=true`;
    }
  } catch { /* keep the single-pass filter */ }
  execFileSync('ffmpeg', ['-hide_banner', '-loglevel', 'error', '-y', '-i', input, '-af', `${trim},${loud}`, '-ac', '1', '-ar', '44100', '-c:a', 'libmp3lame', '-b:a', '64k', output]);
  return readFileSync(output);
}

// ---- word timings ----

/** The words Fish Audio's speech-to-text hears in a clip, each with its start and end in seconds */
async function hear(mp3, language) {
  for (let attempt = 1; ; attempt++) {
    const form = new FormData();
    form.append('audio', new Blob([mp3], { type: 'audio/mpeg' }), 'clip.mp3');
    form.append('ignore_timestamps', 'false');
    form.append('language', language);
    const res = await fetch(ASR_URL, { method: 'POST', headers: { Authorization: `Bearer ${apiKey}`, model: 'transcribe-1-pro' }, body: form });
    if (res.ok) {
      const json = await res.json();
      return { duration: json.duration, segments: (json.segments ?? []).filter((s) => Number.isFinite(s.start) && Number.isFinite(s.end)) };
    }
    const body = (await res.text()).slice(0, 300);
    if ((res.status === 429 || res.status >= 500) && attempt < 5) { await sleep(2000 * attempt); continue; }
    throw new Error(`Fish Audio speech-to-text answered ${res.status}: ${body}`);
  }
}

/** How a word is compared: lower case, letters and numbers only (numbers written out, as the voice says them) */
const plainWord = (w) => numbersToWords(w).toLowerCase().normalize('NFKD').replace(/[^\p{L}\p{N}]+/gu, '');

/** The longest run of words that match in order (a classic LCS), as pairs of indexes */
function matchInOrder(a, b) {
  const n = a.length; const m = b.length;
  const dp = Array.from({ length: n + 1 }, () => new Array(m + 1).fill(0));
  for (let i = n - 1; i >= 0; i--) for (let j = m - 1; j >= 0; j--) dp[i][j] = a[i] && a[i] === b[j] ? dp[i + 1][j + 1] + 1 : Math.max(dp[i + 1][j], dp[i][j + 1]);
  const pairs = [];
  for (let i = 0, j = 0; i < n && j < m;) {
    if (a[i] && a[i] === b[j]) { pairs.push([i, j]); i++; j++; } else if (dp[i + 1][j] >= dp[i][j + 1]) i++; else j++;
  }
  return pairs;
}

/**
 * Gives every word of the screen text a time: the words heard that match it in order lend it theirs, and those in
 * between share the gap by their length.
 */
function lineUp(lines, heard, duration) {
  const words = lines.flatMap((line, li) => line.split(/\s+/).filter(Boolean).map((text) => ({ text, line: li })));
  const pairs = matchInOrder(words.map((w) => plainWord(w.text)), heard.map((s) => plainWord(s.text)));
  const times = new Array(words.length).fill(null);
  for (const [i, j] of pairs) times[i] = { start: heard[j].start, end: heard[j].end };
  // Fill each gap between known words, by the length of the words in it
  let i = 0;
  while (i < words.length) {
    if (times[i]) { i++; continue; }
    let k = i;
    while (k < words.length && !times[k]) k++;
    const from = i > 0 ? times[i - 1].end : 0;
    const to = k < words.length ? times[k].start : duration;
    const lengths = words.slice(i, k).map((w) => Math.max(w.text.length, 1));
    const total = lengths.reduce((a, b) => a + b, 0);
    let at = from;
    for (let x = i; x < k; x++) {
      const span = Math.max(to - from, 0) * lengths[x - i] / total;
      times[x] = { start: at, end: at + span };
      at += span;
    }
    i = k;
  }
  const round = (t) => Math.round(t * 1000) / 1000;
  return words.map((w, x) => ({ text: w.text, line: w.line, start: round(times[x].start), end: round(times[x].end) }));
}

// ---- the book ----
const folder = path.join(contentRoot, 'books', bookId);
const file = path.join(folder, `${bookId}.json`);
const before = readFileSync(file, 'utf8');
const book = JSON.parse(before);
const manifestFile = path.join(folder, 'audio-manifest.json');
const manifest = existsSync(manifestFile) ? JSON.parse(readFileSync(manifestFile, 'utf8')) : { clips: {} };

/** Every clip: its name, the screen lines it reads, whether it goes through the glossary, and its language */
const clips = [];
const add = (name, lines, { plain = false, language = 'en' } = {}) => clips.push({ name, lines, plain, language });
for (const p of book.pages) {
  if (p.title) add(`${p.id}_title`, [p.title]);
  add(`${p.id}_text`, p.text);
  if (p.ayah) {
    add(`${p.id}_ayah_arabic`, [p.ayah.arabic], { plain: true, language: 'ar' });
    add(`${p.id}_ayah_meaning`, [p.ayah.meaning]);
  }
  if (p.lookOutside) add(`${p.id}_look`, [p.lookOutside]);
  if (p.deed) add(`${p.id}_deed`, [p.deed]);
  const it = p.interaction;
  if (it?.type === 'wudu-then-say' || it?.type === 'say') {
    for (const s of it.wuduSteps ?? []) add(`wudu_${s.id}`, [s.label]);
    it.say.forEach((s, n) => {
      add(`say_${n + 1}_arabic`, [s.arabic], { plain: true, language: 'ar' });
      add(`say_${n + 1}_meaning`, [s.meaning]);
    });
    add('outro', [it.outro]);
  }
}
book.quiz.forEach((q, n) => {
  add(`quiz_${n + 1}_question`, [q.question]);
  add(`quiz_${n + 1}_explain`, [q.explain]);
});

let bucket;
if (!textOnly && !dryRun) {
  const { initializeApp, applicationDefault } = await import('firebase-admin/app');
  const { getStorage } = await import('firebase-admin/storage');
  initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: BUCKET });
  bucket = getStorage().bucket();
}
const audio = book.audio ?? {};
const tmp = mkdtempSync(path.join(tmpdir(), 'narrate-book-'));
let generated = 0; let kept = 0; let failed = 0; let timed = 0;
for (const clip of clips) {
  const source = clip.lines.join(' ');
  const sourceHash = sha(source);
  const known = manifest.clips[clip.name];
  const entry = audio[clip.name] ?? {};
  // A hand-corrected tts is kept while its screen text is unchanged
  if (!entry.tts || flags.has('--retts') || known?.source !== sourceHash) entry.tts = clip.plain ? source : toTts(source);
  audio[clip.name] = entry;
  if (textOnly) continue;
  const hash = sha(`${entry.tts}\n${voice ?? ''}`);
  const same = known?.hash === hash && entry.file && !redo.includes(clip.name);
  if (same && !(retime || !entry.words)) { kept++; known.source = sourceHash; continue; }
  if (dryRun) {
    console.log(`  would ${same ? 'time' : 'generate'}  ${clip.name}   ${entry.tts.slice(0, 70)}`);
    if (same) timed++; else generated++;
    continue;
  }
  try {
    let mp3;
    if (same) {
      [mp3] = await bucket.file(`${book.storagePath}${entry.file}`).download();
    } else {
      mp3 = finish(await speak(entry.tts), tmp, `${clip.name}.mp3`);
      await bucket.file(`${book.storagePath}audio/${clip.name}.mp3`).save(mp3, { contentType: 'audio/mpeg', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
      entry.file = `audio/${clip.name}.mp3`;
      generated++;
      // Kept as recorded even if its timing fails, so a re-run only times it
      manifest.clips[clip.name] = { hash, source: sourceHash, bytes: mp3.length };
    }
    const heard = await hear(mp3, clip.language);
    const words = lineUp(clip.lines, heard.segments, heard.duration);
    const body = Buffer.from(JSON.stringify({ clip: clip.name, duration: heard.duration, words }) + '\n');
    await bucket.file(`${book.storagePath}audio/${clip.name}.words.json`).save(body, { contentType: 'application/json', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
    entry.words = `audio/${clip.name}.words.json`;
    timed++;
    manifest.clips[clip.name] = { ...(manifest.clips[clip.name] ?? {}), hash, source: sourceHash, bytes: mp3.length, heard: heard.segments.length };
    console.log(`  ${same ? 'timed    ' : 'generated'}  ${clip.name}   ${Math.round(mp3.length / 1024)} KB, ${heard.segments.length} words heard for ${words.length}`);
  } catch (error) {
    failed++;
    console.error(`  FAILED  ${clip.name}: ${error.message}`);
  }
}
rmSync(tmp, { recursive: true, force: true });
if (textOnly) for (const clip of clips) manifest.clips[clip.name] = { ...(manifest.clips[clip.name] ?? {}), source: sha(clip.lines.join(' ')) };

if (!dryRun) {
  book.audio = audio;
  const body = JSON.stringify(book, null, 2) + '\n';
  if (body !== before) writeFileSync(file, body);
  writeFileSync(manifestFile, JSON.stringify(manifest, null, 2) + '\n');
}
console.log(`${bookId}: ${clips.length} clips; ` + (textOnly ? 'no audio (text only)'
  : `${generated} ${dryRun ? 'to generate' : 'generated'}, ${timed} ${dryRun ? 'to time' : 'timed'}, ${kept} unchanged${failed ? `, ${failed} FAILED` : ''}`));
