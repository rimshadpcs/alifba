// Renders SVG files to PNG for the Play games' placeholders.py (Pillow can't read SVG).
//
//   node render_svg.mjs <width> <in.svg> <out.png> [<in.svg> <out.png> ...]
//
// Uses resvg from scripts/content-seed/node_modules, so run `npm install` there first.
import { readFileSync, writeFileSync } from 'node:fs';
import { createRequire } from 'node:module';

const require = createRequire(new URL('../../scripts/content-seed/package.json', import.meta.url));
const { Resvg } = require('@resvg/resvg-js');

const [width, ...pairs] = process.argv.slice(2);
if (!width || pairs.length % 2) {
  console.error('usage: node render_svg.mjs <width> <in.svg> <out.png> [...]');
  process.exit(1);
}
for (let i = 0; i < pairs.length; i += 2) {
  const png = new Resvg(readFileSync(pairs[i]), { fitTo: { mode: 'width', value: Number(width) } }).render().asPng();
  writeFileSync(pairs[i + 1], png);
}
