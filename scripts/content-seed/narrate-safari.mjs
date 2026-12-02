// Makes the narration for a safari (the Quran zoo), a garden (the Sunnah garden), a kitchen (the
// Sunnah kitchen), a voyage or gates (Gates of Jannah, whose clips are listed where they are gathered): one clip for
// each intro line; for a safari, one for each animal's story (its lines read together) and one for
// each action's text; for a garden, one for each grow step's prompt, and for each plant one for its
// story, one for its Sunnah tip and one for its action's text; for a kitchen, every line of its
// rules and recipe steps (kept on each step, keyed as a journey step's), the after-meal dua's Arabic
// and meaning, and the meal's lines. Same voice, glossary
// and clean-up as narrate.mjs, whose matcher and audio functions are copied here unchanged.
//
//   FISH_AUDIO_API_KEY=... FISH_AUDIO_VOICE_ID=... node narrate-safari.mjs quran-zoo [options]
//   --text-only    build and write the TTS text, generate no audio (needs no key)
//   --dry-run      show what would be generated; change nothing
//   --retts        rebuild every TTS text from the glossary, discarding hand corrections
//   --redo <clip>  record one clip again though its text hasn't changed (repeatable), e.g. --redo camel_story
//   --facts / --all  a memory game: also its facts / also its intro, done line and Arabic names (default: names only)
//
// It writes "narration" blocks into the content file (intro.narration.lines_{n}; an animal's
// narration.story and narration.action), each with the "tts" text and, once recorded, the "audio"
// path; audio-manifest.json beside it; and the clips at {storagePath}audio/. "version" goes up by
// one if anything changed. After it: node seed-activities.mjs --production.
import { readFileSync, writeFileSync, existsSync, mkdtempSync, rmSync } from 'node:fs';
import { createHash } from 'node:crypto';
import { execFileSync } from 'node:child_process';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const contentRoot = path.resolve(here, '../../content');
const BUCKET = 'alifba-app.appspot.com';
const FISH_URL = 'https://api.fish.audio/v1/tts';

const argv = process.argv.slice(2);
const activity = argv.find((a) => !a.startsWith('--') && argv[argv.indexOf(a) - 1] !== '--redo');
const flags = new Set(argv.filter((a) => a.startsWith('--')));
const redo = argv.flatMap((a, i) => (a === '--redo' && argv[i + 1] ? [argv[i + 1]] : []));
const textOnly = flags.has('--text-only');
const dryRun = flags.has('--dry-run');
if (!activity) { console.error('Usage: node narrate-safari.mjs <activity> [--text-only] [--dry-run] [--retts] [--redo <clip>]'); process.exit(2); }
const apiKey = process.env.FISH_AUDIO_API_KEY;
const voice = process.env.FISH_AUDIO_VOICE_ID;
const model = process.env.FISH_AUDIO_MODEL || 's2.1-pro-free';
if (!textOnly && !dryRun && (!apiKey || !voice)) { console.error('Set FISH_AUDIO_API_KEY and FISH_AUDIO_VOICE_ID (or use --text-only or --dry-run).'); process.exit(2); }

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


const sha = (s) => createHash('sha256').update(s).digest('hex').slice(0, 16);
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

// ---- the safari ----
// An activity (content/activities/{id}/) or a Play game (content/games/{id}/, e.g. a memory game)
const folder = existsSync(path.join(contentRoot, 'activities', activity, `${activity}.json`)) ? 'activities' : 'games';
const file = path.join(contentRoot, folder, activity, `${activity}.json`);
const before = readFileSync(file, 'utf8');
const safari = JSON.parse(before);
if (!['safari', 'garden', 'kitchen', 'voyage', 'gates', 'playground', 'treasure-room', 'workshop', 'sky', 'body', 'memory', 'match-lines', 'order-timeline'].includes(safari.type)) { console.error(`${activity} is not a safari, a garden, a kitchen, a voyage, gates, a playground, a treasure room, a workshop, a sky, a body, a memory game, a match-lines game or an order-timeline game`); process.exit(2); }
const manifestFile = path.join(contentRoot, folder, activity, 'audio-manifest.json');
const manifest = existsSync(manifestFile) ? JSON.parse(readFileSync(manifestFile, 'utf8')) : { clips: {} };

/** Every clip: its name, the screen text it reads, and where its narration entry is kept. */
const clips = [];
if (safari.type === 'order-timeline') {
  // An order-timeline game (games.schema.mjs): the intro (intro), played once on open, the done line (done), and each
  // card's hint ({id}_hint, "Next comes …"), played by the lightbulb or after a wait.
  safari.narration ??= {};
  clips.push({ name: 'intro', source: safari.intro, holder: safari.narration, key: 'intro' });
  clips.push({ name: 'done', source: safari.doneText, holder: safari.narration, key: 'done' });
  for (const p of safari.prophets) {
    p.narration ??= {};
    clips.push({ name: `${p.id.replace(/-/g, '_')}_hint`, source: p.hint, holder: p.narration, key: 'hint' });
  }
} else if (safari.type === 'match-lines') {
  // A match-lines game (games.schema.mjs): the intro (intro), played once on open, and each pair's clue ({id}_clue),
  // played by the lightbulb or after a wait. Clip names use _ for the - in pair ids.
  safari.narration ??= {};
  clips.push({ name: 'intro', source: safari.intro, holder: safari.narration, key: 'intro' });
  for (const p of safari.pairs) {
    p.narration ??= {};
    clips.push({ name: `${p.id.replace(/-/g, '_')}_clue`, source: p.clue, holder: p.narration, key: 'clue' });
  }
} else if (safari.type === 'memory') {
  // A memory game (games.schema.mjs). On a match the apps play only the pair's English name ({id}_name), so by default
  // only those are made. --facts adds each pair's fact ({id}_fact, played by the dialog's speaker button). --all also
  // adds the intro and done lines (intro, done) and the Arabic names ({id}_name_ar, read through the glossary, which
  // gives them their tashkeel), which the apps don't play yet. Lines left out keep their "tts" text with no clip.
  // Clip names use _ for the - in pair ids.
  const all = flags.has('--all');
  const facts = all || flags.has('--facts');
  safari.narration ??= {};
  if (all) {
    clips.push({ name: 'intro', source: safari.intro, holder: safari.narration, key: 'intro' });
    clips.push({ name: 'done', source: safari.doneText, holder: safari.narration, key: 'done' });
  }
  for (const p of safari.pairs) {
    p.narration ??= {};
    const base = p.id.replace(/-/g, '_');
    clips.push({ name: `${base}_name`, source: p.name, holder: p.narration, key: 'name' });
    if (all) clips.push({ name: `${base}_name_ar`, source: p.nameAr, holder: p.narration, key: 'nameAr' });
    if (facts) clips.push({ name: `${base}_fact`, source: p.fact, holder: p.narration, key: 'fact' });
  }
} else if (safari.type === 'gates') {
  // Gates (Gates of Jannah): its clips keep the names they had in the book it came from, so the recorded ones carry
  // over: each intro part's lines ({id}_text), each gate's lines and deed ({gate}_text, {gate}_deed), and the finale's
  // lines (wudu_text), prompt (finale_prompt), wudu steps (wudu_{step}), shahadah (say_{n}_arabic, say_{n}_meaning)
  // and outro
  for (const part of safari.intro) clips.push({ name: `${part.id}_text`, source: part.lines.join(' '), holder: part, key: 'narration' });
  for (const gate of safari.gates) {
    gate.narration ??= {};
    clips.push({ name: `${gate.id}_text`, source: gate.text.join(' '), holder: gate.narration, key: 'text' });
    clips.push({ name: `${gate.id}_deed`, source: gate.deed, holder: gate.narration, key: 'deed' });
  }
  const f = safari.finale;
  f.narration ??= {};
  clips.push({ name: 'wudu_text', source: f.text.join(' '), holder: f.narration, key: 'text' });
  clips.push({ name: 'finale_prompt', source: f.prompt, holder: f.narration, key: 'prompt' });
  for (const s of f.wuduSteps) clips.push({ name: `wudu_${s.id}`, source: s.label, holder: f.narration, key: `wudu_${s.id}` });
  f.say.forEach((s, n) => {
    clips.push({ name: `say_${n + 1}_arabic`, source: s.arabic, plain: true, holder: f.narration, key: `say_${n + 1}_arabic` });
    clips.push({ name: `say_${n + 1}_meaning`, source: s.meaning, holder: f.narration, key: `say_${n + 1}_meaning` });
  });
  clips.push({ name: 'outro', source: f.outro, holder: f.narration, key: 'outro' });
  // The quiz gate's questions and explanations (quiz_{n}_question, quiz_{n}_explain)
  if (safari.quiz) {
    safari.quiz.narration ??= {};
    safari.quiz.questions.forEach((q, n) => {
      clips.push({ name: `quiz_${n + 1}_question`, source: q.question, holder: safari.quiz.narration, key: `quiz_${n + 1}_question` });
      clips.push({ name: `quiz_${n + 1}_explain`, source: q.explain, holder: safari.quiz.narration, key: `quiz_${n + 1}_explain` });
    });
  }
} else if (safari.type === 'body') {
  // A body (My amazing body): the intro and its ayah (intro_text, intro_ayah_arabic, intro_ayah_meaning); the lines
  // said while choosing the explorer (choose_kind, choose_skin); each part's title, lines, prompt, ayah, try it now,
  // and its interaction's own lines ({id}_done, {id}_full, {id}_colour_{name}); the finale's lines, ayah, words to say
  // and outro
  const intro = safari.intro;
  intro.narration ??= {};
  clips.push({ name: 'intro_text', source: intro.lines.join(' '), holder: intro.narration, key: 'text' });
  clips.push({ name: 'intro_ayah_arabic', source: intro.ayah.arabic, plain: true, holder: intro.narration, key: 'ayahArabic' });
  clips.push({ name: 'intro_ayah_meaning', source: intro.ayah.meaning, holder: intro.narration, key: 'ayahMeaning' });
  const ch = safari.character;
  ch.narration ??= {};
  clips.push({ name: 'choose_kind', source: ch.lines.kind, holder: ch.narration, key: 'kind' });
  clips.push({ name: 'choose_skin', source: ch.lines.skin, holder: ch.narration, key: 'skin' });
  for (const p of safari.parts) {
    p.narration ??= {};
    clips.push({ name: `${p.id}_title`, source: p.title, holder: p.narration, key: 'title' });
    clips.push({ name: `${p.id}_text`, source: p.text.join(' '), holder: p.narration, key: 'text' });
    clips.push({ name: `${p.id}_prompt`, source: p.interaction.prompt, holder: p.narration, key: 'prompt' });
    if (p.ayah) {
      clips.push({ name: `${p.id}_ayah_arabic`, source: p.ayah.arabic, plain: true, holder: p.narration, key: 'ayahArabic' });
      clips.push({ name: `${p.id}_ayah_meaning`, source: p.ayah.meaning, holder: p.narration, key: 'ayahMeaning' });
    }
    clips.push({ name: `${p.id}_try`, source: p.tryNow, holder: p.narration, key: 'try' });
    const x = p.interaction;
    if (x.doneLine) clips.push({ name: `${p.id}_done`, source: x.doneLine, holder: p.narration, key: 'done' });
    if (x.fullLine) clips.push({ name: `${p.id}_full`, source: x.fullLine, holder: p.narration, key: 'full' });
    for (const c of x.colours ?? []) clips.push({ name: `${p.id}_colour_${c}`, source: `${c[0].toUpperCase()}${c.slice(1)}!`, holder: p.narration, key: `colour_${c}` });
  }
  const f = safari.finale;
  f.narration ??= {};
  clips.push({ name: 'finale_text', source: f.lines.join(' '), holder: f.narration, key: 'text' });
  clips.push({ name: 'finale_ayah_arabic', source: f.ayah.arabic, plain: true, holder: f.narration, key: 'ayahArabic' });
  clips.push({ name: 'finale_ayah_meaning', source: f.ayah.meaning, holder: f.narration, key: 'ayahMeaning' });
  clips.push({ name: 'finale_say_arabic', source: f.say.arabic, plain: true, holder: f.narration, key: 'sayArabic' });
  clips.push({ name: 'finale_say_meaning', source: f.say.meaning, holder: f.narration, key: 'sayMeaning' });
  clips.push({ name: 'finale_outro', source: f.outro, holder: f.narration, key: 'outro' });
} else if (safari.type === 'sky') {
  // A sky (The night sky): the intro (intro_text); each wonder's title, lines, prompt, ayah (the Arabic read as
  // written, then the meaning) and a tap-label's star labels ({id}_title, {id}_text, {id}_prompt, {id}_ayah_arabic,
  // {id}_ayah_meaning, {id}_star_{n}); the finale's intro, prompt, done lines, words to say and outro
  clips.push({ name: 'intro_text', source: safari.intro.lines.join(' '), holder: safari.intro, key: 'narration' });
  for (const w of safari.wonders) {
    w.narration ??= {};
    clips.push({ name: `${w.id}_title`, source: w.title, holder: w.narration, key: 'title' });
    clips.push({ name: `${w.id}_text`, source: w.text.join(' '), holder: w.narration, key: 'text' });
    clips.push({ name: `${w.id}_prompt`, source: w.interaction.prompt, holder: w.narration, key: 'prompt' });
    if (w.ayah) {
      clips.push({ name: `${w.id}_ayah_arabic`, source: w.ayah.arabic, plain: true, holder: w.narration, key: 'ayahArabic' });
      clips.push({ name: `${w.id}_ayah_meaning`, source: w.ayah.meaning, holder: w.narration, key: 'ayahMeaning' });
    }
    // A star's label: its name, its Arabic name and its meaning (correct the Arabic's vowels by hand in its tts)
    (w.interaction.stars ?? []).forEach((st, n) => {
      clips.push({ name: `${w.id}_star_${n}`, source: `${st.name}. ${st.arabic}, ${st.meaning}.`, holder: w.narration, key: `star_${n}` });
    });
  }
  const f = safari.finale;
  f.narration ??= {};
  clips.push({ name: 'finale_intro', source: f.intro, holder: f.narration, key: 'intro' });
  clips.push({ name: 'finale_prompt', source: f.prompt, holder: f.narration, key: 'prompt' });
  clips.push({ name: 'finale_done', source: f.doneLines.join(' '), holder: f.narration, key: 'done' });
  clips.push({ name: 'finale_say_arabic', source: f.say.arabic, plain: true, holder: f.narration, key: 'sayArabic' });
  clips.push({ name: 'finale_say_meaning', source: f.say.meaning, holder: f.narration, key: 'sayMeaning' });
  clips.push({ name: 'finale_outro', source: f.outro, holder: f.narration, key: 'outro' });
} else if (safari.type === 'workshop') {
  // A workshop (Muslim discoverers): the intro (intro_text); each discoverer's prompt, story, still used today, try at
  // home (its title, steps and safety line) and the night tour's question ({id}_prompt, {id}_story, {id}_today,
  // {id}_try_title, {id}_try_steps, {id}_try_safety, {id}_ask); the night tour's prompt and outro (finale_prompt,
  // finale_outro)
  clips.push({ name: 'intro_text', source: safari.intro.lines.join(' '), holder: safari.intro, key: 'narration' });
  for (const b of safari.discoverers) {
    b.narration ??= {};
    clips.push({ name: `${b.id}_prompt`, source: b.interaction.prompt, holder: b.narration, key: 'prompt' });
    clips.push({ name: `${b.id}_story`, source: b.story.join(' '), holder: b.narration, key: 'story' });
    clips.push({ name: `${b.id}_today`, source: b.todayWeUse, holder: b.narration, key: 'today' });
    clips.push({ name: `${b.id}_try_title`, source: b.tryAtHome.title, holder: b.narration, key: 'tryTitle' });
    clips.push({ name: `${b.id}_try_steps`, source: b.tryAtHome.steps.join(' '), holder: b.narration, key: 'trySteps' });
    if (b.tryAtHome.safety.trim()) clips.push({ name: `${b.id}_try_safety`, source: b.tryAtHome.safety, holder: b.narration, key: 'trySafety' });
    clips.push({ name: `${b.id}_ask`, source: b.building.ask, holder: b.narration, key: 'ask' });
  }
  const f = safari.finale;
  f.narration ??= {};
  clips.push({ name: 'finale_prompt', source: f.prompt, holder: f.narration, key: 'prompt' });
  clips.push({ name: 'finale_outro', source: f.outro, holder: f.narration, key: 'outro' });
} else if (safari.type === 'treasure-room') {
  // A treasure room (Amazing Quran): the intro (intro_text); each gem's title, fact lines, prompt and words to say
  // (the Arabic read as written, then the meaning); the finale's lines, words to say and outro
  clips.push({ name: 'intro_text', source: safari.intro.lines.join(' '), holder: safari.intro, key: 'narration' });
  for (const gem of safari.gems) {
    gem.narration ??= {};
    clips.push({ name: `${gem.id}_title`, source: gem.title, holder: gem.narration, key: 'title' });
    clips.push({ name: `${gem.id}_fact`, source: gem.fact.join(' '), holder: gem.narration, key: 'fact' });
    clips.push({ name: `${gem.id}_prompt`, source: gem.interaction.prompt, holder: gem.narration, key: 'prompt' });
    if (gem.say) {
      clips.push({ name: `${gem.id}_say_arabic`, source: gem.say.arabic, plain: true, holder: gem.narration, key: 'sayArabic' });
      clips.push({ name: `${gem.id}_say_meaning`, source: gem.say.meaning, holder: gem.narration, key: 'sayMeaning' });
    }
  }
  const f = safari.finale;
  f.narration ??= {};
  clips.push({ name: 'finale_text', source: f.lines.join(' '), holder: f.narration, key: 'text' });
  clips.push({ name: 'finale_say_arabic', source: f.say.arabic, plain: true, holder: f.narration, key: 'sayArabic' });
  clips.push({ name: 'finale_say_meaning', source: f.say.meaning, holder: f.narration, key: 'sayMeaning' });
  clips.push({ name: 'finale_outro', source: f.outro, holder: f.narration, key: 'outro' });
} else if (safari.type === 'playground') {
  // A playground (Signs in nature): its clips keep the names they had in the book it came from, so the recorded ones
  // carry over: the intro (intro_text); each sign's title, lines, ayah (the Arabic read as written, then the meaning)
  // and "Look outside!" ({id}_title, {id}_text, {id}_ayah_arabic, {id}_ayah_meaning, {id}_look) and its prompt
  // ({id}_prompt); the finale's lines (dua_text), words to say (say_{n}_arabic, say_{n}_meaning) and outro
  clips.push({ name: 'intro_text', source: safari.intro.lines.join(' '), holder: safari.intro, key: 'narration' });
  // How to play (guide_howto), and the space view's two lines (guide_space, guide_spaceback)
  if (safari.guide) {
    const g = safari.guide;
    g.narration ??= {};
    clips.push({ name: 'guide_howto', source: g.howTo.join(' '), holder: g.narration, key: 'howTo' });
    clips.push({ name: 'guide_space', source: g.space, holder: g.narration, key: 'space' });
    clips.push({ name: 'guide_spaceback', source: g.spaceBack, holder: g.narration, key: 'spaceBack' });
  }
  for (const sign of safari.signs) {
    sign.narration ??= {};
    clips.push({ name: `${sign.id}_title`, source: sign.title, holder: sign.narration, key: 'title' });
    clips.push({ name: `${sign.id}_text`, source: sign.text.join(' '), holder: sign.narration, key: 'text' });
    clips.push({ name: `${sign.id}_ayah_arabic`, source: sign.ayah.arabic, plain: true, holder: sign.narration, key: 'ayahArabic' });
    clips.push({ name: `${sign.id}_ayah_meaning`, source: sign.ayah.meaning, holder: sign.narration, key: 'ayahMeaning' });
    clips.push({ name: `${sign.id}_look`, source: sign.lookOutside, holder: sign.narration, key: 'look' });
    clips.push({ name: `${sign.id}_prompt`, source: sign.prompt, holder: sign.narration, key: 'prompt' });
  }
  const f = safari.finale;
  f.narration ??= {};
  clips.push({ name: 'dua_text', source: f.text.join(' '), holder: f.narration, key: 'text' });
  f.say.forEach((s, n) => {
    clips.push({ name: `say_${n + 1}_arabic`, source: s.arabic, plain: true, holder: f.narration, key: `say_${n + 1}_arabic` });
    clips.push({ name: `say_${n + 1}_meaning`, source: s.meaning, holder: f.narration, key: `say_${n + 1}_meaning` });
  });
  clips.push({ name: 'outro', source: f.outro, holder: f.narration, key: 'outro' });
} else {
  safari.intro.narration ??= {};
  safari.intro.lines.forEach((line, i) => clips.push({ name: `intro_lines_${i}`, source: line, holder: safari.intro.narration, key: `lines_${i}` }));
}
for (const animal of safari.animals ?? []) {
  animal.narration ??= {};
  clips.push({ name: `${animal.id}_story`, source: animal.story.join(' '), holder: animal.narration, key: 'story' });
  if (animal.action) clips.push({ name: `${animal.id}_action`, source: animal.action.text, holder: animal.narration, key: 'action' });
}
// A voyage: each wonder's story, its action's text, and its say block (the Arabic read as written, then the meaning)
for (const wonder of safari.type === 'sky' ? [] : safari.wonders ?? []) {
  wonder.narration ??= {};
  clips.push({ name: `${wonder.id}_story`, source: wonder.story.join(' '), holder: wonder.narration, key: 'story' });
  clips.push({ name: `${wonder.id}_action`, source: wonder.action.text, holder: wonder.narration, key: 'action' });
  if (wonder.say) {
    clips.push({ name: `${wonder.id}_say_arabic`, source: wonder.say.arabic, plain: true, holder: wonder.narration, key: 'sayArabic' });
    clips.push({ name: `${wonder.id}_say_meaning`, source: wonder.say.meaning, holder: wonder.narration, key: 'sayMeaning' });
  }
}
// A garden: each grow step's prompt (kept on the step itself), and each plant's story, tip and action
for (const step of safari.growSteps ?? []) clips.push({ name: `step_${step.id}`, source: step.prompt, holder: step, key: 'narration' });
for (const plant of safari.plants ?? []) {
  plant.narration ??= {};
  clips.push({ name: `${plant.id}_story`, source: plant.story.join(' '), holder: plant.narration, key: 'story' });
  if (plant.sunnahTip) clips.push({ name: `${plant.id}_tip`, source: plant.sunnahTip, holder: plant.narration, key: 'tip' });
  if (plant.action) clips.push({ name: `${plant.id}_action`, source: plant.action.text, holder: plant.narration, key: 'action' });
}

// A kitchen: every line a child hears in a step, keyed as narrate.mjs keys a journey step's. Arabic is read as written.
function stepLines(step) {
  const out = [];
  const add = (field, index, text, plain = false) => { if (typeof text === 'string' && text.trim()) out.push({ key: `${field}_${index}`, text, plain }); };
  (step.lines ?? []).forEach((t, i) => add('lines', i, t));
  add('intro', 0, step.intro);
  (step.hotspots ?? []).forEach((h, i) => add('text', i, h.text));
  (step.items ?? []).forEach((x, i) => { add('text', i, x.text); add('tip', i, x.tip); });
  if (step.type === 'drag') (step.targets ?? []).forEach((t, i) => add('text', i, t.text));
  (step.cards ?? []).forEach((c, i) => add('tip', i, c.tip));
  (step.phrases ?? []).forEach((p, i) => { add('arabic', i, p.arabic, true); add('meaning', i, p.meaning); });
  add('scrubText', 0, step.scrubText);
  add('offText', 0, step.offText);
  add('lapText', 0, step.lapText);
  add('outro', 0, step.outro);
  add('doneText', 0, step.doneText);
  return out;
}
if (safari.type === 'kitchen') {
  const addStep = (step) => {
    step.narration ??= {};
    for (const line of stepLines(step)) clips.push({ name: `${step.id}_${line.key}`, source: line.text, plain: line.plain, holder: step.narration, key: line.key });
  };
  addStep(safari.rules);
  const dua = safari.afterMealDua;
  dua.narration ??= {};
  clips.push({ name: 'dua_arabic_0', source: dua.arabic, plain: true, holder: dua.narration, key: 'arabic_0' });
  clips.push({ name: 'dua_meaning_0', source: dua.meaning, holder: dua.narration, key: 'meaning_0' });
  if (safari.meal) {
    safari.meal.narration ??= {};
    for (const key of ['serve', 'bite', 'dua', 'short']) clips.push({ name: `meal_${key}`, source: safari.meal[key], holder: safari.meal.narration, key });
  }
  for (const recipe of safari.recipes) {
    for (const field of ['knock', 'invite']) {
      if (!recipe[field]) continue;
      recipe.narration ??= {};
      clips.push({ name: `${recipe.id}_${field}_0`, source: recipe[field], holder: recipe.narration, key: `${field}_0` });
    }
    for (const step of recipe.steps) addStep(step);
  }
}

let bucket = null;
if (!textOnly && !dryRun) {
  const { initializeApp, applicationDefault } = await import('firebase-admin/app');
  const { getStorage } = await import('firebase-admin/storage');
  initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: BUCKET });
  bucket = getStorage().bucket();
}
const tmp = mkdtempSync(path.join(tmpdir(), 'narrate-safari-'));
let generated = 0; let kept = 0; let failed = 0;
for (const clip of clips) {
  const sourceHash = sha(clip.source);
  const known = manifest.clips[clip.name];
  const entry = clip.holder[clip.key] ?? {};
  // A hand-corrected tts is kept while its screen text is unchanged
  if (!entry.tts || flags.has('--retts') || known?.source !== sourceHash) entry.tts = clip.plain ? clip.source : toTts(clip.source);
  clip.holder[clip.key] = entry;
  if (textOnly) continue;
  const hash = sha(`${entry.tts}\n${voice ?? ''}`);
  if (known?.hash === hash && entry.audio && !redo.includes(clip.name)) { kept++; known.source = sourceHash; continue; }
  if (dryRun) { console.log(`  would generate  ${clip.name}.mp3   ${entry.tts.slice(0, 70)}`); generated++; continue; }
  try {
    const mp3 = finish(await speak(entry.tts), tmp, `${clip.name}.mp3`);
    await bucket.file(`${safari.storagePath}audio/${clip.name}.mp3`).save(mp3, { contentType: 'audio/mpeg', resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
    entry.audio = `audio/${clip.name}.mp3`;
    manifest.clips[clip.name] = { hash, source: sourceHash, bytes: mp3.length };
    generated++;
    console.log(`  generated  ${clip.name}.mp3   ${Math.round(mp3.length / 1024)} KB`);
  } catch (error) {
    failed++;
    console.error(`  FAILED  ${clip.name}: ${error.message}`);
  }
}
rmSync(tmp, { recursive: true, force: true });
if (textOnly) for (const clip of clips) manifest.clips[clip.name] = { ...(manifest.clips[clip.name] ?? {}), source: sha(clip.source) };

if (!dryRun) {
  const body = JSON.stringify(safari, null, 2) + '\n';
  if (body !== before) {
    safari.version += 1;
    writeFileSync(file, JSON.stringify(safari, null, 2) + '\n');
  }
  writeFileSync(manifestFile, JSON.stringify(manifest, null, 2) + '\n');
}
console.log(`${activity}: ${clips.length} clips; ` + (textOnly ? 'no audio (text only)' : `${generated} ${dryRun ? 'to generate' : 'generated'}, ${kept} unchanged${failed ? `, ${failed} FAILED` : ''}`) + `; version ${safari.version}`);
