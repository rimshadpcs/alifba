// Writes content/activity_hub/*.json to Firestore:
//
//   content/activity_hub/{sectionId}.json  ->  activity_hub/{sectionId}
//   each entry of its "items" array        ->  activity_hub/{sectionId}/items/{itemId}
//
//   node seed-activity-hub.mjs [--dry-run] [--prune] [--production]
//
// Without --production it only ever talks to the Firestore emulator and refuses to run unless one
// is up (FIRESTORE_EMULATOR_HOST, which `firebase emulators:exec` sets). --production writes to
// the live alifba-app project using application-default credentials.
//
// Safe to run repeatedly: a document is only written when it differs from the JSON files.
// Documents in Firestore that the files don't mention are reported and left alone, unless --prune
// is given, which deletes them. --dry-run validates and reports, and writes nothing.
import { readFileSync, readdirSync } from 'node:fs';
import { sectionFileSchema, crossSectionIssues, slug } from './activity-hub.schema.mjs';
import { parseOptions, failIfProblems, connect, createWriter } from './seed-lib.mjs';

const SOURCE_DIR = new URL('../../content/activity_hub/', import.meta.url);
const COLLECTION = 'activity_hub';

const options = parseOptions('seed-activity-hub.mjs', ['--dry-run', '--prune', '--production']);
const dryRun = options['--dry-run'];

// 1. Read and validate every section file before touching any database
const problems = [];
const sections = [];
for (const file of readdirSync(SOURCE_DIR).filter((f) => f.endsWith('.json')).sort()) {
  const id = file.replace(/\.json$/, '');
  if (!slug.safeParse(id).success) {
    problems.push(`${file}: the file name is the section id, so use lowercase_with_underscores`);
    continue;
  }
  let raw;
  try {
    raw = JSON.parse(readFileSync(new URL(file, SOURCE_DIR), 'utf8'));
  } catch (error) {
    problems.push(`${file}: not valid JSON (${error.message})`);
    continue;
  }
  const parsed = sectionFileSchema.safeParse(raw);
  if (parsed.success) {
    sections.push({ id, data: parsed.data });
  } else {
    for (const issue of parsed.error.issues) {
      problems.push(`${file}: ${issue.path.join('.') || '(root)'}: ${issue.message}`);
    }
  }
}
problems.push(...crossSectionIssues(sections));
if (!sections.length && !problems.length) problems.push('no section files found');
failIfProblems('content/activity_hub', problems);
sections.sort((a, b) => a.data.order - b.data.order);

// 2. Connect (emulator unless --production)
const { db, target } = connect({ production: options['--production'], emulatorScript: 'emulator:activity-hub' });
const writer = createWriter(db, { dryRun, prune: options['--prune'], sourceName: 'content/activity_hub' });
console.log(`Target: ${target}`);
console.log(`Source: ${sections.length} section files${dryRun ? '   [dry run: nothing will be written]' : ''}\n`);

// 3. Sections and their items
for (const { id, data } of sections) {
  const { items, ...sectionDoc } = data;
  const sectionRef = db.collection(COLLECTION).doc(id);
  await writer.upsert(sectionRef, sectionDoc,
    `${COLLECTION}/${id}   order ${data.order}, "${data.title}", icon ${data.icon}, ${items.length} items`);

  for (const { id: itemId, ...itemDoc } of [...items].sort((a, b) => a.order - b.order)) {
    await writer.upsert(sectionRef.collection('items').doc(itemId), itemDoc,
      `${COLLECTION}/${id}/items/${itemId}   order ${itemDoc.order}, "${itemDoc.title}"`);
  }
  const wantedItems = new Set(items.map((it) => it.id));
  for (const ref of await sectionRef.collection('items').listDocuments()) {
    if (!wantedItems.has(ref.id)) await writer.stray(ref, `${COLLECTION}/${id}/items/${ref.id}`);
  }
}

// 4. Section documents that no file mentions
const wantedSections = new Set(sections.map((s) => s.id));
for (const ref of await db.collection(COLLECTION).listDocuments()) {
  if (!wantedSections.has(ref.id)) await writer.stray(ref, `${COLLECTION}/${ref.id}`);
}

console.log(`\n${writer.summary()}`);
