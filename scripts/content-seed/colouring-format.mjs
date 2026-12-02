// Checks a colouring page against docs/colouring-page-format.md, measures what each region actually shows, and
// renders the finished preview from the reference colours. Used by seed-colouring.mjs.
import { XMLBuilder, XMLParser } from 'fast-xml-parser';
import { Resvg } from '@resvg/resvg-js';

export const VIEW_BOX = '0 0 1600 900';
export const WIDTH = 1600;
export const HEIGHT = 900;
const OUTLINE = '#2b2b33';
const SHAPES = new Set(['path', 'circle', 'ellipse', 'rect', 'polygon']);
const FORBIDDEN = new Set(['text', 'image', 'style', 'filter', 'mask', 'clippath', 'pattern', 'use', 'foreignobject', 'script']);
/** The smallest a region may show: its visible part spans at least this many units each way... */
export const MIN_SIDE = 40;
/** ...and covers at least this many square units */
export const MIN_AREA = 800;

/** The palette's solid colours, by swatch id, in the palette's order. The apps carry the same list. */
export const SOLID_SWATCHES = {
  'baby-blue': '#BFDDF2', 'blush-pink': '#F6C6CF', lavender: '#D7C8EE', 'butter-yellow': '#F8E3A0',
  mint: '#C9EBD8', peach: '#F8D1B0', 'soft-green': '#B8DDA0', 'warm-cream': '#FBF3E3',
  'skin-1': '#F9DCC4', 'skin-2': '#F1C29B', 'skin-3': '#D9A06F', 'skin-4': '#B5784A', 'skin-5': '#8A5634', 'skin-6': '#5E3A24',
  'sky-blue': '#5BA8E0', rose: '#E87A90', purple: '#9B7FD1', sunflower: '#F2C744', 'leaf-green': '#6FB45A',
  orange: '#F29A55', brown: '#A6714B', grey: '#9A958C', black: '#2B2B33', white: '#FFFFFF',
  coral: '#F28C7A', red: '#E05555', bubblegum: '#F29CC0', berry: '#C2508F', turquoise: '#7FD3D0', teal: '#3FAFA6', navy: '#3A5BA0',
  indigo: '#6C63C9', 'forest-green': '#3E8E4F', lime: '#B5CC52', mustard: '#E0A82E', sand: '#E3C9A0', 'light-grey': '#D3D0CA', chocolate: '#6E4A33',
  // Shades added for the colour families
  plum: '#8E3B6E', 'light-coral': '#F9C0B4', 'dark-red': '#B53B3B', apricot: '#F5B47E', pumpkin: '#E07B2E', rust: '#B85A26', ochre: '#C08A22', 'pale-aqua': '#C8EEEC', 'deep-teal': '#2A7F78', cornflower: '#8CC0EA', blue: '#3E7FCC', lilac: '#BBA5E3', 'deep-purple': '#5A3F96', tan: '#C99B6B', 'dark-grey': '#5F5B55',
};
const PALETTE = new Set(Object.values(SOLID_SWATCHES).map((c) => c.toLowerCase()));
/** The swatch whose colour is `hex`, for listing regions */
export const swatchOf = (hex) => Object.entries(SOLID_SWATCHES).find(([, c]) => c.toLowerCase() === String(hex).toLowerCase())?.[0];

const parser = new XMLParser({ preserveOrder: true, ignoreAttributes: false, attributeNamePrefix: '', allowBooleanAttributes: true, parseAttributeValue: false, trimValues: true });
const builder = new XMLBuilder({ preserveOrder: true, ignoreAttributes: false, attributeNamePrefix: '', suppressEmptyNode: true });

const tagOf = (node) => Object.keys(node).find((k) => k !== ':@');
const attrsOf = (node) => node[':@'] ?? {};
const kidsOf = (node) => (Array.isArray(node[tagOf(node)]) ? node[tagOf(node)] : []);
const isHex = (v) => /^#[0-9a-fA-F]{6}$/.test(v ?? '');

/**
 * Checks `svgText`. Returns `{ problems, regions, uncovered }`: what's wrong (empty when the page is valid), every
 * region with its colour (or locked colour and note) and what it shows, and how many units of the page no fill covers.
 */
export function checkPage(svgText) {
  const problems = [];
  let doc;
  try {
    doc = parser.parse(svgText);
  } catch (e) {
    return { problems: [`not valid XML: ${e.message}`], regions: [], uncovered: 0 };
  }
  const svg = doc.find((n) => tagOf(n) === 'svg');
  if (!svg) return { problems: ['no <svg> element'], regions: [], uncovered: 0 };
  const root = attrsOf(svg);
  if (root.viewBox !== VIEW_BOX) problems.push(`viewBox must be "${VIEW_BOX}" (it is "${root.viewBox ?? ''}")`);
  if ('width' in root || 'height' in root) problems.push('the <svg> must not have width or height');

  // Nothing forbidden anywhere, and no outside references
  (function walk(nodes) {
    for (const n of nodes) {
      const tag = tagOf(n);
      if (!tag || tag === '#text' || tag === '?xml' || tag === '#comment') continue;
      if (FORBIDDEN.has(tag.toLowerCase())) problems.push(`<${tag}> is not allowed`);
      for (const k of Object.keys(attrsOf(n))) if (/href$/i.test(k)) problems.push(`<${tag}> has ${k}: no references are allowed`);
      walk(kidsOf(n));
    }
  })(kidsOf(svg));

  const groups = kidsOf(svg).filter((n) => tagOf(n) === 'g');
  const fillsAt = groups.findIndex((g) => attrsOf(g).id === 'fills');
  const linesAt = groups.findIndex((g) => attrsOf(g).id === 'lines');
  if (fillsAt < 0) problems.push('no <g id="fills">');
  if (linesAt < 0) problems.push('no <g id="lines">');
  if (fillsAt >= 0 && linesAt >= 0 && linesAt < fillsAt) problems.push('<g id="lines"> must come after <g id="fills">, so it sits above it');
  if (fillsAt < 0) return { problems, regions: [], uncovered: 0 };

  // The fills
  const shapes = [];
  const ids = new Set();
  for (const n of kidsOf(groups[fillsAt])) {
    const tag = tagOf(n);
    if (tag === '#text' || tag === '#comment') continue;
    const a = attrsOf(n);
    const name = a.id ?? `(a <${tag}> with no id)`;
    if (!SHAPES.has(tag)) { problems.push(`${name}: <${tag}> can't be a fill (use path, circle, ellipse, rect or polygon)`); continue; }
    if (tag === 'path' && /[Aa]/.test(a.d ?? '')) problems.push(`${name}: the apps don't draw arcs (A or a in a path); use curves or a circle or ellipse`);
    if (!/^r-[a-z0-9][a-z0-9-]*$/.test(a.id ?? '')) problems.push(`${name}: a fill's id must start with "r-" (lower case, digits and dashes)`);
    if (ids.has(a.id)) problems.push(`${a.id}: the id is used twice`);
    ids.add(a.id);
    const locked = a['data-locked'] === 'true';
    if (locked) {
      if (!isHex(a.fill)) problems.push(`${name}: a locked fill needs its fixed colour as fill="#RRGGBB"`);
      if (!(a['data-note'] ?? '').trim()) problems.push(`${name}: a locked fill needs a data-note`);
    } else {
      if ('data-locked' in a) problems.push(`${name}: data-locked must be "true" or left out`);
      if (!isHex(a['data-colour'])) problems.push(`${name}: needs data-colour="#RRGGBB"`);
      else if (!PALETTE.has(a['data-colour'].toLowerCase())) problems.push(`${name}: data-colour ${a['data-colour']} is not one of the palette's solid colours`);
      if ((a.fill ?? '').toUpperCase() !== '#FFFFFF') problems.push(`${name}: must start white (fill="#FFFFFF")`);
    }
    shapes.push({ node: n, tag, attrs: a, locked });
  }
  if (!shapes.length) problems.push('<g id="fills"> has no fills');

  // The lines: no fill, the outline colour, 5 to 6 wide, round ends and corners, set on the line or a group above it
  if (linesAt >= 0) {
    (function walk(nodes, inherited) {
      for (const n of nodes) {
        const tag = tagOf(n);
        if (tag === '#text' || tag === '#comment') continue;
        const a = { ...inherited, ...attrsOf(n) };
        if (tag === 'g') { walk(kidsOf(n), a); continue; }
        const what = attrsOf(n).id ?? `a <${tag}> in lines`;
        if ((a.fill ?? '').toLowerCase() !== 'none') problems.push(`${what}: lines need fill="none"`);
        if ((a.stroke ?? '').toLowerCase() !== OUTLINE) problems.push(`${what}: lines need stroke="#2B2B33"`);
        const w = Number(a['stroke-width']);
        if (!(w >= 5 && w <= 6)) problems.push(`${what}: stroke-width must be 5 to 6`);
        if (a['stroke-linecap'] !== 'round' || a['stroke-linejoin'] !== 'round') problems.push(`${what}: lines need round caps and joins`);
      }
    })(kidsOf(groups[linesAt]), attrsOf(groups[linesAt]));
  }

  const { shows, uncovered } = measure(shapes);
  const regions = shapes.map((s, i) => {
    const m = shows[i];
    const tooSmall = m.area === 0 || m.width < MIN_SIDE || m.height < MIN_SIDE || m.area < MIN_AREA;
    if (tooSmall && s.attrs.id) problems.push(`${s.attrs.id}: shows only ${m.width}×${m.height} units (${m.area} sq units), below ${MIN_SIDE}×${MIN_SIDE} and ${MIN_AREA}`);
    return {
      id: s.attrs.id, locked: s.locked, colour: s.locked ? s.attrs.fill : s.attrs['data-colour'], note: s.attrs['data-note'] ?? '',
      width: m.width, height: m.height, area: m.area,
    };
  });
  if (uncovered > 0) problems.push(`${uncovered} square units of the page are covered by no fill, so white would show`);
  return { problems, regions, uncovered };
}

/** Draws every fill in its own flat colour (no edges blended) and counts what each one shows */
function measure(shapes) {
  const body = shapes.map((s, i) => {
    const k = i + 1;
    const colour = `rgb(${(k >> 16) & 255},${(k >> 8) & 255},${k & 255})`;
    const attrs = Object.entries(s.attrs)
      .filter(([key]) => !/^(fill|stroke|stroke-width|data-.*|id|opacity|fill-opacity)$/.test(key))
      .map(([key, v]) => `${key}="${String(v).replace(/"/g, '&quot;')}"`).join(' ');
    return `<${s.tag} ${attrs} fill="${colour}" shape-rendering="crispEdges"/>`;
  }).join('');
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="${VIEW_BOX}" width="${WIDTH}" height="${HEIGHT}">${body}</svg>`;
  const image = new Resvg(svg, { fitTo: { mode: 'original' }, shapeRendering: 0 }).render();
  const px = image.pixels;
  const boxes = shapes.map(() => ({ minX: Infinity, minY: Infinity, maxX: -1, maxY: -1, area: 0 }));
  let uncovered = 0;
  for (let y = 0; y < image.height; y++) {
    for (let x = 0; x < image.width; x++) {
      const o = (y * image.width + x) * 4;
      if (px[o + 3] < 128) { uncovered += 1; continue; }
      const k = (px[o] << 16) | (px[o + 1] << 8) | px[o + 2];
      const b = boxes[k - 1];
      if (!b) continue;
      b.area += 1;
      if (x < b.minX) b.minX = x;
      if (y < b.minY) b.minY = y;
      if (x > b.maxX) b.maxX = x;
      if (y > b.maxY) b.maxY = y;
    }
  }
  return {
    shows: boxes.map((b) => ({ width: b.maxX < 0 ? 0 : b.maxX - b.minX + 1, height: b.maxY < 0 ? 0 : b.maxY - b.minY + 1, area: b.area })),
    uncovered,
  };
}

/** The page as finished: every unlocked fill in its reference colour. Returns a PNG, `width` wide. */
export function renderPreview(svgText, width = WIDTH) {
  const doc = parser.parse(svgText);
  const svg = doc.find((n) => tagOf(n) === 'svg');
  const fills = kidsOf(svg).find((n) => tagOf(n) === 'g' && attrsOf(n).id === 'fills');
  for (const n of kidsOf(fills)) {
    const a = attrsOf(n);
    if (a['data-locked'] !== 'true' && a['data-colour']) a.fill = a['data-colour'];
  }
  // A white page under it, as the apps' paper
  const text = builder.build(doc).replace(/<svg([^>]*)>/, '<svg$1><rect x="0" y="0" width="1600" height="900" fill="#FFFFFF"/>');
  return new Resvg(text, { fitTo: { mode: 'width', value: width } }).render().asPng();
}
