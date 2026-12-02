// Publishes the Bookshelf's books in content/books/{bookId}/: checks {bookId}.json against book.schema.mjs and that
// every picture it shows is in its art/ folder, uploads the pictures to Storage under the book's storagePath, and
// writes books/{bookId}.
//
//   node seed-books.mjs --list         check every book; touches nothing online
//   node seed-books.mjs --dry-run      also compare with what's live and say what would change
//   node seed-books.mjs                publish (always the live project; there is no emulator for Storage)
//
// It only writes what changed: an upload is skipped when the file in Storage is the same, and the document is
// written only when it differs. It never deletes anything. Pictures in art/ that no page shows are reported.
import { createHash } from 'node:crypto';
import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { applicationDefault, initializeApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getStorage } from 'firebase-admin/storage';
import { bookArt, bookIssues, bookSchema } from './book.schema.mjs';
import { createWriter, failIfProblems, parseOptions } from './seed-lib.mjs';

const options = parseOptions('seed-books.mjs', ['--list', '--dry-run']);
const listOnly = options['--list'];
const dryRun = options['--dry-run'];
const here = path.dirname(fileURLToPath(import.meta.url));
const folder = path.resolve(here, '../../content/books');
const BUCKET = 'alifba-app.appspot.com';

/** Every file under `dir`, relative to it */
function filesUnder(dir, prefix = '') {
  if (!existsSync(dir)) return [];
  return readdirSync(dir).flatMap((name) => {
    const full = path.join(dir, name);
    return statSync(full).isDirectory() ? filesUnder(full, `${prefix}${name}/`) : [`${prefix}${name}`];
  });
}

// ---- read and check everything first ----
const books = [];
const problems = [];
for (const id of readdirSync(folder, { withFileTypes: true }).filter((d) => d.isDirectory() && /^[a-z]/.test(d.name)).map((d) => d.name).sort()) {
  const where = path.join(folder, id);
  const file = path.join(where, `${id}.json`);
  if (!existsSync(file)) { problems.push(`${id}/: no ${id}.json`); continue; }
  let raw;
  try {
    raw = JSON.parse(readFileSync(file, 'utf8'));
  } catch (e) {
    problems.push(`${id}/${id}.json: ${e.message}`);
    continue;
  }
  const parsed = bookSchema.safeParse(raw);
  if (!parsed.success) {
    for (const issue of parsed.error.issues) problems.push(`${id}: ${issue.path.join('.')}: ${issue.message}`);
    continue;
  }
  const book = parsed.data;
  for (const issue of bookIssues(id, book)) problems.push(`${id}: ${issue}`);
  const art = bookArt(book);
  for (const a of art) if (!existsSync(path.join(where, a))) problems.push(`${id}: ${a} is shown but isn't in the folder`);
  const present = filesUnder(path.join(where, 'art'), 'art/').filter((f) => f.endsWith('.webp'));
  const unused = present.filter((f) => !art.includes(f));
  books.push({ id, book, raw, where, art, unused });
}
failIfProblems('content/books', problems);

for (const { id, book, art, unused } of books) {
  console.log(`\n${id}: ${book.title} (version ${book.version}${book.premium ? ', premium' : ''})`);
  for (const p of book.pages) {
    const it = p.interaction ? ` · ${p.interaction.type}` : '';
    const gate = p.gateName ? ` · ${p.gateName} (${p.nameSource})` : '';
    console.log(`  ${String(p.order).padStart(2)}. ${p.id}${gate}${it} · ${p.text.length} lines`);
  }
  console.log(`  quiz: ${book.quiz.length} questions · badge ${book.badge.id} "${book.badge.label}" · ${art.length} pictures`);
  if (unused.length) console.log(`  not shown by any page: ${unused.join(', ')}`);
}
console.log('\nEvery book follows the schema.');
if (listOnly) process.exit(0);

// ---- compare with what's live, and publish ----
initializeApp({ credential: applicationDefault(), projectId: 'alifba-app', storageBucket: BUCKET });
const db = getFirestore();
const bucket = getStorage().bucket();
const md5 = (buf) => createHash('md5').update(buf).digest('base64');
console.log(`\n${dryRun ? 'Dry run against' : 'Publishing to'} PRODUCTION (alifba-app)`);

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
  if (!dryRun) await file.save(data, { contentType, metadata: { cacheControl: 'public, max-age=31536000' } });
}

const writer = createWriter(db, { dryRun, sourceName: 'content/books' });
for (const { id, raw, where, art } of books) {
  for (const a of art) await upload(`${raw.storagePath}${a}`, readFileSync(path.join(where, a)), 'image/webp');
  await writer.upsert(db.collection('books').doc(id), raw, `books/${id} (version ${raw.version})`);
}
console.log(`\n${writer.summary()}`);
if (dryRun) console.log('Dry run: nothing was written.');
