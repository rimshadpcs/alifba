// Shared by the seed scripts: option parsing, choosing emulator or production, and writing a
// document only when it differs from the source files.
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';

const PRODUCTION_PROJECT = 'alifba-app';

/** Parses the command line, exiting with usage on anything not in `allowed`. */
export function parseOptions(script, allowed) {
  const args = process.argv.slice(2);
  const unknown = args.filter((a) => !allowed.includes(a));
  if (unknown.length) {
    console.error(`Unknown option: ${unknown.join(', ')}\nUsage: node ${script} ${allowed.map((o) => `[${o}]`).join(' ')}`);
    process.exit(2);
  }
  return Object.fromEntries(allowed.map((o) => [o, args.includes(o)]));
}

/** Prints validation problems and exits, if there are any. */
export function failIfProblems(what, problems) {
  if (!problems.length) return;
  console.error(`${what} is not valid:`);
  for (const p of problems) console.error(`  ${p}`);
  process.exit(1);
}

/**
 * Connects to Firestore without ever falling through to production by accident: without
 * `production` it needs a running emulator (FIRESTORE_EMULATOR_HOST), and with it the emulator
 * variable must not be set. Returns the database and a description of the target.
 */
export function connect({ production, emulatorScript }) {
  const emulatorHost = process.env.FIRESTORE_EMULATOR_HOST;
  if (production) {
    if (emulatorHost) {
      console.error('--production was given but FIRESTORE_EMULATOR_HOST is set. Unset it, or drop --production.');
      process.exit(2);
    }
    initializeApp({ credential: applicationDefault(), projectId: PRODUCTION_PROJECT });
    return { db: getFirestore(), target: `PRODUCTION (${PRODUCTION_PROJECT})` };
  }
  if (!emulatorHost) {
    console.error('No Firestore emulator found (FIRESTORE_EMULATOR_HOST is not set).\n'
      + `Run through the emulator:  npm run ${emulatorScript}\n`
      + 'or pass --production to write to the live project.');
    process.exit(2);
  }
  const projectId = process.env.GCLOUD_PROJECT || 'demo-alifba-rules';
  initializeApp({ projectId });
  return { db: getFirestore(), target: `emulator at ${emulatorHost} (${projectId})` };
}

// Same data regardless of key order, so a re-run compares equal
const canonical = (value) => JSON.stringify(value, (_, v) => (
  v && typeof v === 'object' && !Array.isArray(v)
    ? Object.fromEntries(Object.entries(v).sort(([a], [b]) => a.localeCompare(b)))
    : v
));

/** Tracks and performs the writes of one run. `prune` decides what happens to stray documents. */
export function createWriter(db, { dryRun, prune = false, sourceName }) {
  const counts = { created: 0, updated: 0, unchanged: 0, deleted: 0, leftAlone: 0 };

  return {
    /** Makes the document at `ref` exactly `wanted`, writing only if it differs. */
    async upsert(ref, wanted, label) {
      const snapshot = await ref.get();
      if (snapshot.exists && canonical(snapshot.data()) === canonical(wanted)) {
        counts.unchanged += 1;
        console.log(`  unchanged  ${label}`);
        return;
      }
      const action = snapshot.exists ? 'update' : 'create';
      counts[`${action}d`] += 1;
      console.log(`  ${dryRun ? `would ${action}` : `${action}d`.padEnd(9)}  ${label}`);
      // set() without merge: the files are the source of truth, so the document becomes exactly them
      if (!dryRun) await ref.set(wanted);
    },

    /** Handles a document that exists in Firestore but that no file mentions. */
    async stray(ref, label, { canPrune = true } = {}) {
      if (prune && canPrune) {
        counts.deleted += 1;
        console.log(`  ${dryRun ? 'would delete' : 'deleted  '}  ${label}`);
        if (!dryRun) await db.recursiveDelete(ref);
      } else {
        counts.leftAlone += 1;
        const hint = canPrune ? '; --prune would delete it' : '';
        console.log(`  left alone ${label}   (not in ${sourceName}${hint})`);
      }
    },

    summary() {
      const verb = dryRun ? 'would be ' : '';
      return `${counts.created} ${verb}created, ${counts.updated} ${verb}updated, ${counts.unchanged} unchanged, `
        + `${counts.deleted} ${verb}deleted, ${counts.leftAlone} left alone.`;
    },
  };
}
