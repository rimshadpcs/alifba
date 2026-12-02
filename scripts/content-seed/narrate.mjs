// Makes the narration for an activity: builds the text-to-speech version of every line a child
// hears, generates the audio with Fish Audio, cleans it up with ffmpeg, uploads it to Storage,
// and writes the result back into the activity's content file. Works for any activity whose
// content file is content/activities/{id}/{id}.json.
//
//   FISH_AUDIO_API_KEY=... FISH_AUDIO_VOICE_ID=... node narrate.mjs hajj [options]
//   ... node narrate.mjs shared [options]     the stops several journeys use (see below)
//
//   --stop <id>    only this stop (repeatable; "intro" is the journey's intro lines). Without it:
//                  every stop and the journey intro.
//   --text-only    build and write the TTS text, generate no audio (needs no key)
//   --dry-run      show what would be generated, uploaded and deleted; change nothing
//   --retts        rebuild every TTS text from the glossary, discarding hand corrections
//   --force        generate audio again even where nothing changed
//   --redo <clip>  record one clip again though its text hasn't changed (repeatable), e.g.
//                  --redo arafat-5_intro_0. The voice says the same text a little differently
//                  each time, so this is how a bad take is replaced.
//   --check-matcher  print how a set of tricky phrases comes out of the glossary, and stop
//
// What it writes:
//   {id}.json            a "narration" block in each step: one entry per line, keyed
//                        "{field}_{index}", holding the "tts" text and, once generated, the
//                        "audio" path. "version" goes up by one if any of that changed.
//   audio-manifest.json  for each clip, a hash of its TTS text + voice, so a re-run only
//                        generates lines that changed.
//   Storage              {storagePath}audio/{stepId}_{field}_{index}.mp3 (mono, 64 kbps, about
//                        -16 LUFS, silence trimmed). Clips no line uses any more are deleted.
//
// The TTS text: screen text with glossary terms (content/tts-glossary.json) swapped for Arabic
// script so the voice says them properly. A "tts" you correct by hand in the content file is
// kept for as long as its screen text stays the same. For "say" steps the Arabic clip is the
// phrase's "arabic" field and the meaning clip is its "meaning", neither through the glossary.
//
// After it: node seed-activities.mjs --production --dry-run, then without --dry-run.
import { readFileSync, writeFileSync, existsSync, mkdtempSync, rmSync, readdirSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { execFileSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const contentRoot = path.resolve(here, '../../content');
const BUCKET = 'alifba-app.appspot.com';
const FISH_URL = 'https://api.fish.audio/v1/tts';

// ---- options ----
const argv = process.argv.slice(2);
const flags = new Set();
const stops = [];
const redo = [];
let activity;
for (let i = 0; i < argv.length; i++) {
  const a = argv[i];
  if (a === '--stop') stops.push(argv[++i]);
  else if (a === '--redo') redo.push(argv[++i].replace(/\.mp3$/, ''));
  else if (['--text-only', '--dry-run', '--retts', '--force', '--check-matcher'].includes(a)) flags.add(a);
  else if (!a.startsWith('--') && !activity) activity = a;
  else { console.error(`Unknown option: ${a}`); process.exit(2); }
}
if (!activity) { console.error('Usage: node narrate.mjs <activity> [--stop <id>] [--text-only] [--dry-run] [--retts] [--force]'); process.exit(2); }
const textOnly = flags.has('--text-only');
const dryRun = flags.has('--dry-run');

// "shared" is not a journey: it is the stops several journeys use (content/activities/shared/stops),
// each in its own file, with their clips in activities/shared/audio/. A journey's own run covers
// its intro, the stops it doesn't share, and its own versions ("overrides") of shared steps.
const isShared = activity === 'shared';
// A collection's chapter ("prophets-1") lives in its collection's folder, with a manifest of its own
const folder = activity.replace(/-\d+$/, '');
const activityDir = path.join(contentRoot, 'activities', folder);
const manifestFile = path.join(activityDir, folder === activity ? 'audio-manifest.json' : `audio-manifest.${activity}.json`);
const read = (file) => { const source = readFileSync(file, 'utf8'); return { file, source, json: JSON.parse(source) }; };
const docs = isShared
  ? readdirSync(path.join(activityDir, 'stops')).filter((f) => f.endsWith('.json')).sort().map((f) => read(path.join(activityDir, 'stops', f)))
  : [read(path.join(activityDir, `${activity}.json`))];
const journey = isShared ? null : docs[0].json;
const storageDir = isShared ? 'activities/shared/' : journey.storagePath;
// How a clip is written in the content: a shared clip by its full path in the bucket, a journey's
// own relative to its storagePath
const audioRef = (name) => (isShared ? `activities/shared/audio/${name}` : `audio/${name}`);
const stopIdOf = (stop) => (stop.ref ? stop.ref.split('/').pop() : stop.id);
const manifest = existsSync(manifestFile) ? JSON.parse(readFileSync(manifestFile, 'utf8')) : { clips: {} };
const allStopIds = isShared ? docs.map((d) => d.json.id) : journey.stops.map(stopIdOf);
const unknownStops = stops.filter((id) => id !== 'intro' && !allStopIds.includes(id));
if (unknownStops.length) { console.error(`No such stop: ${unknownStops.join(', ')}`); process.exit(2); }

const apiKey = process.env.FISH_AUDIO_API_KEY;
const voice = process.env.FISH_AUDIO_VOICE_ID;
const model = process.env.FISH_AUDIO_MODEL || 's2.1-pro-free';
if (!textOnly && !dryRun && (!apiKey || !voice)) {
  console.error('Set FISH_AUDIO_API_KEY and FISH_AUDIO_VOICE_ID (or use --text-only or --dry-run).');
  process.exit(2);
}

// ---- glossary ----
const glossary = JSON.parse(readFileSync(path.join(contentRoot, 'tts-glossary.json'), 'utf8'));
const escape = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
// Longest phrase first, so "Tawaf al-Ifadah" wins over "tawaf". Either kind of apostrophe matches.
const terms = Object.entries(glossary.terms).sort(([a], [b]) => b.length - a.length);
const lookup = new Map(terms.map(([k, v]) => [k.toLowerCase().replace(/’/g, "'"), v]));
// A term may be followed by a plural s ("tawafs") or a possessive 's ("Hajar's"). The plural is
// dropped (the Arabic stands for both); the possessive is kept after the Arabic. Punctuation
// right after a term is not part of the match, so "ihram." and "ihram!" match too.
const termPattern = new RegExp(
  `(?<![\\p{L}\\p{N}'’])(${terms.map(([k]) => escape(k).replace(/['’]/g, "['’]")).join('|')})(s)?(['’]s)?(?![\\p{L}\\p{N}'’])`,
  'giu',
);
// Numbers are written out as English words. Left as digits, a number next to Arabic script is
// read in Arabic ("7 times" came out as "sab'a times").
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
export function numbersToWords(text) {
  return text
    // "1,400" is one number, not two
    .replace(/\b\d{1,3}(,\d{3})+\b/g, (n) => cardinal(Number(n.replace(/,/g, ''))))
    .replace(/\b(\d{1,3})(st|nd|rd|th)\b/g, (_, n) => ordinal(Number(n)))
    .replace(/\b\d{1,3}\b/g, (n) => cardinal(Number(n)))
    // A line that began with a number still begins with a capital
    .replace(/^[a-z]/, (c) => c.toUpperCase());
}

export function toTts(text) {
  let out = numbersToWords(text).replace(termPattern, (m, term, plural, possessive) => {
    const arabic = lookup.get(term.toLowerCase().replace(/’/g, "'"));
    return arabic ? arabic + (possessive ?? '') : m;
  });
  for (const [symbol, spoken] of Object.entries(glossary.symbols ?? {})) out = out.split(symbol).join(` ${spoken} `);
  return out.replace(/\s+/g, ' ').replace(/ ([.,!?;:])/g, '$1').trim();
}

if (flags.has('--check-matcher')) {
  const cases = ["7 times, then the 8th, 9th, 10th, 11th, 12th and 13th", "21 pebbles and 25 prophets, the 1st, 2nd, 3rd, 20th, 22nd", "Enter ihram.", "IHRAM!", "Sa'i starts here", "the sa’i,", "Hijr Isma'il is low", "two rak'ahs", "many tawafs today",
    "Hajar's trust", "Tawaf al-Ifadah, then tawaf", "(miqat)", "Hajji stays English", "mina-like stays", "four-rak'ah prayers", "Masha'Allah!"];
  for (const c of cases) console.log(`${c}\n   -> ${toTts(c)}`);
  process.exit(0);
}

// ---- every line a child hears, per step ----
/** Returns [{ key, text, plain }] for a step. `plain` lines skip the glossary. */
function linesOf(step) {
  const out = [];
  const add = (field, index, text, plain = false) => { if (typeof text === 'string' && text.trim()) out.push({ key: `${field}_${index}`, text, plain }); };
  (step.lines ?? []).forEach((t, i) => add('lines', i, t));
  add('intro', 0, step.intro);
  if (step.type === 'stamp') add('text', 0, step.text);
  (step.hotspots ?? []).forEach((h, i) => add('text', i, h.text));
  (step.items ?? []).forEach((x, i) => { add('text', i, x.text); add('tip', i, x.tip); });
  if (step.type === 'drag') (step.targets ?? []).forEach((t, i) => add('text', i, t.text));
  (step.cards ?? []).forEach((c, i) => add('tip', i, c.tip));
  if (step.type === 'throw') (step.targets ?? []).forEach((t, i) => add('afterText', i, t.afterText));
  (step.phrases ?? []).forEach((p, i) => { add('arabic', i, p.arabic, true); add('meaning', i, p.meaning); });
  add('lapText', 0, step.lapText);
  add('outro', 0, step.outro);
  add('doneText', 0, step.doneText);
  return out;
}
// A drag step's items have tips and its targets have texts, so "text_i" there is a target's.
// A dress step's items have both. No step type uses one key for two different lines.

const sha = (s) => createHash('sha256').update(s).digest('hex').slice(0, 16);
const inScope = (stopId) => stops.length === 0 || stops.includes(stopId);

/** Every unit that carries lines: the journey intro (as "intro") and each step. */
const units = [];
for (const doc of docs) {
  if (isShared) {
    for (const step of doc.json.steps) units.push({ doc, id: step.id, stop: doc.json.id, node: step, lines: linesOf(step) });
    continue;
  }
  if (journey.intro?.lines?.length) units.push({ doc, id: 'intro', stop: null, node: journey.intro, lines: journey.intro.lines.map((t, i) => ({ key: `lines_${i}`, text: t, plain: false })) });
  for (const stop of journey.stops) {
    // A shared stop's lines belong to the shared files; only this journey's own versions of its steps are here
    for (const step of (stop.ref ? stop.overrides ?? [] : stop.steps)) units.push({ doc, id: step.id, stop: stopIdOf(stop), node: step, lines: linesOf(step) });
  }
}

// ---- the TTS text of every line in scope ----
let ttsChanged = 0;
const work = [];        // clips to consider generating
const expected = new Set();   // every clip name the journey could use, whether in scope or not
for (const unit of units) {
  for (const line of unit.lines) expected.add(`${unit.id}_${line.key}.mp3`);
  // "--stop intro" puts the journey's intro lines in scope alongside the stops named
  if (unit.stop ? !inScope(unit.stop) : (stops.length > 0 && !stops.includes('intro'))) continue;
  const before = unit.node.narration ?? {};
  const narration = {};
  for (const line of unit.lines) {
    const name = `${unit.id}_${line.key}.mp3`;
    const known = manifest.clips[name];
    const sourceHash = sha(line.text);
    // A hand-corrected tts is kept while its screen text is unchanged
    const keep = !flags.has('--retts') && before[line.key]?.tts && known?.source === sourceHash;
    const tts = keep ? before[line.key].tts : (line.plain ? line.text : toTts(line.text));
    if (tts !== before[line.key]?.tts) ttsChanged++;
    narration[line.key] = { tts, ...(before[line.key]?.audio ? { audio: before[line.key].audio } : {}) };
    work.push({ unit, line, name, tts, sourceHash, entry: narration[line.key] });
  }
  unit.narration = narration;
}

// ---- audio ----
let generated = 0; let skipped = 0; let failed = 0;
let bucket;
if (!textOnly && !dryRun) {
  const { initializeApp, applicationDefault } = await import('firebase-admin/app');
  const { getStorage } = await import('firebase-admin/storage');
  initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: BUCKET });
  bucket = getStorage().bucket();
}
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function speak(text) {
  for (let attempt = 1; ; attempt++) {
    const res = await fetch(FISH_URL, {
      method: 'POST',
      headers: { Authorization: `Bearer ${apiKey}`, 'Content-Type': 'application/json', model },
      // WAV out, so the only lossy encode is ours. normalize spells out numbers and symbols.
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
  // Two passes: measure, then correct by exactly what was measured. Very short clips can't be
  // measured (the meter needs 0.4 s), so those get the single-pass version.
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

const storagePath = storageDir;
const tmp = mkdtempSync(path.join(tmpdir(), 'narrate-'));
try {
  for (const w of work) {
    const hash = sha(`${w.tts}\n${voice ?? ''}`);
    const known = manifest.clips[w.name];
    const upToDate = known?.hash === hash && w.entry.audio && !flags.has('--force') && !redo.includes(w.name.replace(/\.mp3$/, ''));
    if (textOnly) { if (known) known.source = w.sourceHash; continue; }
    if (upToDate) { skipped++; known.source = w.sourceHash; continue; }
    if (dryRun) { console.log(`  would generate  ${w.name}   ${w.tts.slice(0, 70)}`); generated++; continue; }
    try {
      const mp3 = finish(await speak(w.tts), tmp, w.name);
      await bucket.file(`${storagePath}audio/${w.name}`).save(mp3, { contentType: 'audio/mpeg', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
      w.entry.audio = audioRef(w.name);
      manifest.clips[w.name] = { hash, source: w.sourceHash, bytes: mp3.length };
      generated++;
      console.log(`  generated  ${w.name}   ${(mp3.length / 1024).toFixed(0)} KB`);
      await sleep(350);
    } catch (e) {
      failed++;
      console.error(`  FAILED     ${w.name}: ${e.message}`);
      if (/40[123]/.test(e.message)) break;   // a key or credit problem won't fix itself
    }
  }
} finally {
  rmSync(tmp, { recursive: true, force: true });
}

// ---- clips nothing uses any more ----
let removed = 0;
if (!textOnly) {
  const stale = Object.keys(manifest.clips).filter((name) => !expected.has(name));
  for (const name of stale) {
    if (dryRun) { console.log(`  would delete    ${name}`); removed++; continue; }
    await bucket.file(`${storagePath}audio/${name}`).delete({ ignoreNotFound: true });
    delete manifest.clips[name];
    removed++;
    console.log(`  deleted    ${name}`);
  }
  if (!dryRun && bucket) {
    // Files in Storage that the manifest never knew about (left by an interrupted run)
    const [files] = await bucket.getFiles({ prefix: `${storagePath}audio/` });
    for (const f of files) {
      const name = path.basename(f.name);
      if (!expected.has(name)) { await f.delete({ ignoreNotFound: true }); removed++; console.log(`  deleted    ${name}`); }
    }
  }
}

// ---- write back ----
/** The narration block of one unit, as text, indented to sit inside it. */
function block(narration, indent) {
  const rows = Object.entries(narration).map(([key, v]) => {
    const audio = v.audio ? `, "audio": ${JSON.stringify(v.audio)}` : '';
    return `${indent}  ${JSON.stringify(key)}: { "tts": ${JSON.stringify(v.tts)}${audio} }`;
  });
  return `"narration": {\n${rows.join(',\n')}\n${indent}}`;
}
/** Index just past the object or array that opens at `from`. */
function closing(text, from) {
  let depth = 0; let inString = false;
  for (let i = from; i < text.length; i++) {
    const c = text[i];
    if (inString) { if (c === '\\') i++; else if (c === '"') inString = false; continue; }
    if (c === '"') inString = true;
    else if (c === '{' || c === '[') depth++;
    else if (c === '}' || c === ']') { depth--; if (depth === 0) return i + 1; }
  }
  throw new Error('unbalanced JSON');
}
for (const doc of docs) doc.updated = doc.source;
for (const unit of units) {
  // A step that says nothing (a walk with no intro) has no narration to place
  if (!unit.narration || (!unit.lines.length && !unit.node.narration)) continue;
  let updated = unit.doc.updated;
  // The narration goes right after the step's type (or at the start of the intro object)
  const anchor = unit.id === 'intro' ? '"intro": {' : `"id": ${JSON.stringify(unit.id)}, "type": ${JSON.stringify(unit.node.type)},`;
  const at = updated.indexOf(anchor);
  if (at < 0 || updated.indexOf(anchor, at + 1) >= 0) throw new Error(`Can't place the narration of ${unit.id}: expected exactly one "${anchor}"`);
  const lineStart = updated.lastIndexOf('\n', at) + 1;
  const indent = `${updated.slice(lineStart, at).match(/^\s*/)[0]}  `;
  const insertAt = at + anchor.length;
  // Take out any narration block the unit already has, wherever among its fields it sits
  // (another field may have been added between the type and the narration since it was written)
  // The object's own opening brace: a step's comes before its "id"; the intro's ends the anchor (looking back from
  // the intro would find the route's last brace instead)
  const open = unit.id === 'intro' ? insertAt - 1 : updated.lastIndexOf('{', at);
  const objectEnd = closing(updated, open) - 1;
  let rest = updated.slice(insertAt, objectEnd);
  const tail = updated.slice(objectEnd);
  for (;;) {
    let depth = 0; let inString = false; let found = -1;
    for (let i = 0; i < rest.length; i++) {
      const c = rest[i];
      if (inString) { if (c === '\\') i++; else if (c === '"') inString = false; continue; }
      if (depth === 0 && rest.startsWith('"narration": {', i)) { found = i; break; }
      if (c === '"') inString = true;
      else if (c === '{' || c === '[') depth++;
      else if (c === '}' || c === ']') depth--;
    }
    if (found < 0) break;
    let end = closing(rest, found + '"narration": '.length);
    if (rest[end] === ',') end++;
    while (rest[end] === ' ') end++;
    rest = rest.slice(0, found).replace(/ +$/, ' ') + rest.slice(end);
  }
  rest = rest.replace(/^ +(?=\n)/, '').replace(/^ +/, ' ') + tail;
  if (Object.keys(unit.narration).length === 0) { unit.doc.updated = updated.slice(0, insertAt) + rest; continue; }
  unit.doc.updated = `${updated.slice(0, insertAt)} ${block(unit.narration, indent)},${rest.startsWith('\n') || rest.startsWith(' ') ? '' : ' '}${rest}`;
}
let changed = generated > 0 && !dryRun;
for (const doc of docs) {
  // A repeated key would silently lose one of its values, so refuse to write one
  if (/"narration": \{[^]*?\n\s*\}, (?:"[a-zA-Z]+": [^{\[]*?, )*"narration": \{/.test(doc.updated)) {
    throw new Error(`${path.basename(doc.file)} would end up with two narration blocks in one step`);
  }
  JSON.parse(doc.updated);   // never write a file that doesn't parse
  doc.changed = doc.updated !== doc.source;
  changed ||= doc.changed;
}

// The apps keep clips per content version, so anything new has to raise it: a journey's own
// version, or, for the shared stops, the version of every journey that uses one.
const bumped = [];
const bump = (text) => text.replace(/"version": (\d+)/, (_, v) => `"version": ${Number(v) + 1}`);
if (changed && !dryRun) {
  if (!isShared) {
    docs[0].updated = bump(docs[0].updated);
    docs[0].changed = true;
    bumped.push(`${activity} is now version ${JSON.parse(docs[0].updated).version}`);
  } else {
    for (const dir of readdirSync(path.join(contentRoot, 'activities'), { withFileTypes: true }).filter((e) => e.isDirectory() && e.name !== 'shared')) {
      const file = path.join(contentRoot, 'activities', dir.name, `${dir.name}.json`);
      if (!existsSync(file)) continue;
      const text = readFileSync(file, 'utf8');
      if (!text.includes('"ref": "shared/')) continue;
      writeFileSync(file, bump(text));
      bumped.push(`${dir.name} is now version ${JSON.parse(bump(text)).version}`);
    }
  }
}

if (!dryRun) {
  for (const doc of docs) if (doc.changed) writeFileSync(doc.file, doc.updated);
  if (!textOnly || existsSync(manifestFile)) {
    manifest.voice = voice ?? manifest.voice;
    const sorted = Object.fromEntries(Object.entries(manifest.clips).sort(([a], [b]) => a.localeCompare(b)));
    writeFileSync(manifestFile, `${JSON.stringify({ ...manifest, clips: sorted }, null, 2)}\n`);
  }
}

console.log(`\n${activity}: ${work.length} lines in scope${stops.length ? ` (${stops.join(', ')})` : ''}; `
  + `${ttsChanged} TTS texts ${dryRun ? 'would change' : 'changed'}; `
  + (textOnly ? 'no audio (text only)' : `${generated} ${dryRun ? 'to generate' : 'generated'}, ${skipped} unchanged, ${removed} ${dryRun ? 'to delete' : 'deleted'}${failed ? `, ${failed} FAILED` : ''}`)
  + (bumped.length ? `; ${bumped.join(', ')}` : ''));
if (failed) process.exit(1);
