// Publishes the colouring books in content/colouring/{bookId}/: checks book.json and every page SVG against
// docs/colouring-page-format.md, renders each page's finished preview from its reference colours, uploads the SVGs
// and previews to Storage at colouring/{bookId}/, and writes colouring_books/{bookId}.
//
//   node seed-colouring.mjs --list          check every page and list its regions; touches nothing online
//   node seed-colouring.mjs --dry-run       also compare with what's live and say what would change
//   node seed-colouring.mjs                 publish (always the live project; there is no emulator for Storage)
//
// It only writes what changed: an upload is skipped when the file in Storage is the same, and the document is
// written only when it differs. A book's version goes up whenever any of its pages or its book.json changes, so the
// apps know to download its SVGs again.
import { createHash } from 'node:crypto';
import { existsSync, mkdirSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { applicationDefault, initializeApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getStorage } from 'firebase-admin/storage';
import { checkPage, renderPreview, swatchOf } from './colouring-format.mjs';
import { createWriter, failIfProblems, parseOptions } from './seed-lib.mjs';

const options = parseOptions('seed-colouring.mjs', ['--list', '--dry-run', '--previews']);
const listOnly = options['--list'];
const dryRun = options['--dry-run'];
const here = path.dirname(fileURLToPath(import.meta.url));
const folder = path.resolve(here, '../../content/colouring');
const BUCKET = 'alifba-app.appspot.com';
const ID = /^[a-z][a-z0-9-]*$/;

// ---- read and check everything first ----
const books = [];
const problems = [];
for (const bookId of readdirSync(folder, { withFileTypes: true }).filter((d) => d.isDirectory() && /^[a-z]/.test(d.name)).map((d) => d.name).sort()) {
  const where = path.join(folder, bookId);
  let book;
  try {
    book = JSON.parse(readFileSync(path.join(where, 'book.json'), 'utf8'));
  } catch (e) {
    problems.push(`${bookId}/book.json: ${e.message}`);
    continue;
  }
  if (book.id !== bookId) problems.push(`${bookId}/book.json: its id must be "${bookId}", the folder's name`);
  for (const f of ['title', 'subtitle']) if (typeof book[f] !== 'string' || !book[f].trim()) problems.push(`${bookId}: needs "${f}"`);
  if (!Number.isInteger(book.order)) problems.push(`${bookId}: needs a whole-number "order"`);
  if (typeof book.visible !== 'boolean') problems.push(`${bookId}: needs "visible": true or false`);
  if (!Array.isArray(book.pages) || !book.pages.length) { problems.push(`${bookId}: needs "pages"`); continue; }
  const seen = new Set();
  const pages = [];
  for (const p of book.pages) {
    const name = `${bookId}/${p.id ?? '?'}`;
    if (!ID.test(p.id ?? '')) problems.push(`${name}: a page id is lower-case-with-dashes`);
    if (seen.has(p.id)) problems.push(`${name}: listed twice`);
    seen.add(p.id);
    for (const f of ['title', 'caption']) if (typeof p[f] !== 'string' || !p[f].trim()) problems.push(`${name}: needs "${f}"`);
    if (typeof p.premium !== 'boolean') problems.push(`${name}: needs "premium": true or false`);
    if (!Number.isInteger(p.order)) problems.push(`${name}: needs a whole-number "order"`);
    const file = path.join(where, `${p.id}.svg`);
    if (!existsSync(file)) { problems.push(`${name}: no ${p.id}.svg next to book.json`); continue; }
    const svg = readFileSync(file, 'utf8');
    const checked = checkPage(svg);
    for (const issue of checked.problems) problems.push(`${name}.svg: ${issue}`);
    pages.push({ ...p, svg, regions: checked.regions });
  }
  books.push({ ...book, pages: pages.sort((a, b) => a.order - b.order), raw: readFileSync(path.join(where, 'book.json'), 'utf8') });
}

// Every region of every page, so the drawings can be checked before they go out
for (const book of books) {
  console.log(`\n${book.id}: ${book.title}`);
  for (const p of book.pages) {
    console.log(`  ${p.id} · ${p.title} · ${p.regions.length} regions`);
    for (const r of p.regions) {
      const colour = r.locked ? `LOCKED ${r.colour}  "${r.note}"` : `${r.colour} ${swatchOf(r.colour) ?? ''}`;
      console.log(`    ${r.id.padEnd(22)} ${colour.padEnd(30)} shows ${r.width}×${r.height} (${r.area})`);
    }
  }
}
failIfProblems('content/colouring', problems);
console.log('\nEvery page follows the format.');

// The finished previews, rendered from the reference colours
const previews = new Map();
for (const book of books) for (const p of book.pages) previews.set(`${book.id}/${p.id}`, renderPreview(p.svg));
if (options['--previews']) {
  // Saved locally too, to look at before publishing
  const out = path.join(here, 'previews');
  mkdirSync(out, { recursive: true });
  for (const [key, png] of previews) writeFileSync(path.join(out, `${key.replace('/', '__')}-preview.png`), png);
  console.log(`Previews saved in ${out}`);
}
if (listOnly) process.exit(0);

// ---- publish ----
initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: BUCKET });
const db = getFirestore();
const bucket = getStorage().bucket();
const writer = createWriter(db, { dryRun, sourceName: 'content/colouring' });
const md5 = (buf) => createHash('md5').update(buf).digest('base64');

async function upload(objectPath, data, contentType) {
  const file = bucket.file(objectPath);
  const [exists] = await file.exists();
  if (exists) {
    const [meta] = await file.getMetadata();
    if (meta.md5Hash === md5(data)) {
      console.log(`  unchanged  ${objectPath}`);
      return;
    }
  }
  console.log(`  ${dryRun ? 'would upload' : 'uploaded    '} ${objectPath}  (${(data.length / 1024).toFixed(0)} KB)`);
  if (dryRun) return;
  await file.save(data, { contentType, resumable: false, metadata: { cacheControl: 'public, max-age=3600' } });
}

console.log(`\n${dryRun ? 'Dry run against' : 'Publishing to'} PRODUCTION (alifba-app)`);
for (const book of books) {
  const base = `colouring/${book.id}`;
  for (const p of book.pages) {
    await upload(`${base}/${p.id}.svg`, Buffer.from(p.svg, 'utf8'), 'image/svg+xml');
    await upload(`${base}/${p.id}-preview.png`, previews.get(`${book.id}/${p.id}`), 'image/png');
  }
  // The version goes up whenever the book or any page changes
  const contentHash = createHash('sha256').update(book.raw).update(book.pages.map((p) => p.svg).join('\n')).digest('hex').slice(0, 16);
  const ref = db.collection('colouring_books').doc(book.id);
  const live = (await ref.get()).data();
  const version = live?.contentHash === contentHash ? live.version : (live?.version ?? 0) + 1;
  await writer.upsert(ref, {
    title: book.title,
    subtitle: book.subtitle,
    order: book.order,
    visible: book.visible,
    version,
    contentHash,
    cover: `${base}/${book.pages[0].id}-preview.png`,
    pages: book.pages.map((p) => ({
      id: p.id, title: p.title, caption: p.caption, premium: p.premium, order: p.order,
      svg: `${base}/${p.id}.svg`, preview: `${base}/${p.id}-preview.png`,
      regions: p.regions.filter((r) => !r.locked).length,
    })),
  }, `colouring_books/${book.id} (version ${version})`);
}
console.log(dryRun ? '\nDry run: nothing was written.' : '\nDone.');
console.log('If a hub card\'s page was redrawn, raise its cardArtVersion in content/activity_hub/colouring.json and seed the hub.');
