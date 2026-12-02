// Turns a journey's content file into the complete document the apps read.
//
// A journey file may leave three things for this to work out:
//
//   { "ref": "shared/ihram", "order": 1, "part": "umrah" }
//       a stop kept in content/activities/shared/stops/{id}.json, so several journeys can use
//       it. The journey says where it comes (order, part, and day if it has one).
//   "overrides": [ { "id": "trim-3", ... } ]
//       on such a stop: complete steps. One with the id of a shared step replaces it; any other
//       is the journey's own step and is added after the shared ones (the shared "trim the hair"
//       stop ends where the journeys differ, and each adds its own last two steps).
//   "sceneVariant": "night"
//       every scene (a stop's and any step's own) becomes scenes/night/{name}.webp in the
//       journey's own folder ("sceneFolder": "night2" picks another folder for the same variant,
//       so redrawn scenes get new addresses and no app shows an old cached copy). Where that file isn't in Storage yet the day path is kept, so the
//       journey still works, and the missing ones are listed.
//
// The result has no refs or overrides left, and is what gets validated and written.
import { readFileSync, existsSync } from 'node:fs';

const SHARED_STOPS = new URL('../../content/activities/shared/stops/', import.meta.url);

/**
 * @param raw the parsed journey file
 * @param sceneExists async (path in the bucket) => boolean, or null when Storage can't be asked
 *   (the emulator), in which case every variant scene counts as missing
 * @returns { data, problems, missingScenes }
 */
export async function resolveJourney(raw, sceneExists = null) {
  const problems = [];
  const stops = (raw.stops ?? []).map((entry, i) => {
    if (!entry.ref) return entry;
    const match = /^shared\/([a-z0-9-]+)$/.exec(entry.ref);
    const file = match && new URL(`${match[1]}.json`, SHARED_STOPS);
    if (!match || !existsSync(file)) { problems.push(`stops.${i}: no shared stop "${entry.ref}"`); return entry; }
    const shared = JSON.parse(readFileSync(file, 'utf8'));
    const { ref, overrides = [], ...placement } = entry;
    // An override with the id of a shared step takes its place; any other is the journey's own
    // step and follows the shared ones, in the order given
    const steps = [
      ...shared.steps.map((step) => overrides.find((o) => o.id === step.id) ?? step),
      ...overrides.filter((o) => !shared.steps.some((s) => s.id === o.id)),
    ];
    return { ...shared, ...placement, steps };
  });

  const missingScenes = [];
  const variant = raw.sceneVariant;
  const folder = raw.sceneFolder ?? variant;
  if (variant) {
    const turn = async (scene) => {
      const wanted = scene.replace(/^scenes\//, `scenes/${folder}/`);
      const there = sceneExists ? await sceneExists(`${raw.storagePath}${wanted}`) : false;
      if (!there && !missingScenes.includes(wanted)) missingScenes.push(wanted);
      return there ? wanted : scene;
    };
    for (const stop of stops) {
      if (typeof stop.scene === 'string') stop.scene = await turn(stop.scene);
      stop.steps = await Promise.all((stop.steps ?? []).map(async (step) => (step.scene ? { ...step, scene: await turn(step.scene) } : step)));
    }
  }
  return { data: { ...raw, stops }, problems, missingScenes };
}
