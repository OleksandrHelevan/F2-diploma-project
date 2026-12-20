import { readFile, writeFile, mkdir } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import sharp from "sharp";

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const publicDir = path.join(root, "public");
const iconsDir = path.join(publicDir, "icons");
const sourcePath = path.join(iconsDir, "logo-mark.svg");

const TILE = "#6FBFA4";
const ON_TILE = { "#6FBFA4": "#152321", "#4A9A80": "#22312D" };
const MARK_BOX = { minX: 4, minY: 0.2, maxX: 52.7, maxY: 55 };

const source = await readFile(sourcePath, "utf8");
const inner = Object.entries(ON_TILE).reduce(
  (svg, [from, to]) => svg.replaceAll(from, to),
  source.replace(/^[\s\S]*?<svg[^>]*>/, "").replace(/<\/svg>\s*$/, ""),
);

function composeSvg({ size, radius, markHeight }) {
  const boxW = MARK_BOX.maxX - MARK_BOX.minX;
  const boxH = MARK_BOX.maxY - MARK_BOX.minY;
  const scale = (size * markHeight) / boxH;
  const cx = MARK_BOX.minX + boxW / 2;
  const cy = MARK_BOX.minY + boxH / 2;
  const half = size / 2;
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${size} ${size}" width="${size}" height="${size}"><rect width="${size}" height="${size}" rx="${size * radius}" fill="${TILE}"/><g transform="translate(${half} ${half}) scale(${scale}) translate(${-cx} ${-cy})">${inner.trim()}</g></svg>`;
}

const variants = {
  any: { radius: 0.22, markHeight: 0.62 },
  maskable: { radius: 0, markHeight: 0.5 },
  apple: { radius: 0, markHeight: 0.58 },
  favicon: { radius: 0.2, markHeight: 0.72 },
};

async function renderPng(variant, size) {
  const svg = composeSvg({ size, ...variants[variant] });
  return sharp(Buffer.from(svg)).png({ compressionLevel: 9 }).toBuffer();
}

function buildIco(images) {
  const header = Buffer.alloc(6);
  header.writeUInt16LE(0, 0);
  header.writeUInt16LE(1, 2);
  header.writeUInt16LE(images.length, 4);
  const entries = [];
  let offset = 6 + images.length * 16;
  for (const { size, data } of images) {
    const entry = Buffer.alloc(16);
    entry.writeUInt8(size >= 256 ? 0 : size, 0);
    entry.writeUInt8(size >= 256 ? 0 : size, 1);
    entry.writeUInt8(0, 2);
    entry.writeUInt8(0, 3);
    entry.writeUInt16LE(1, 4);
    entry.writeUInt16LE(32, 6);
    entry.writeUInt32LE(data.length, 8);
    entry.writeUInt32LE(offset, 12);
    entries.push(entry);
    offset += data.length;
  }
  return Buffer.concat([header, ...entries, ...images.map((i) => i.data)]);
}

await mkdir(iconsDir, { recursive: true });

const outputs = [
  ["icon-192.png", "any", 192],
  ["icon-512.png", "any", 512],
  ["maskable-512.png", "maskable", 512],
  ["apple-touch-icon.png", "apple", 180],
  ["favicon-32.png", "favicon", 32],
];

for (const [file, variant, size] of outputs) {
  await writeFile(path.join(iconsDir, file), await renderPng(variant, size));
  console.log(`icons/${file}`);
}

await writeFile(path.join(iconsDir, "icon.svg"), composeSvg({ size: 64, ...variants.favicon }) + "\n");
console.log("icons/icon.svg");

const icoImages = [];
for (const size of [16, 32, 48]) {
  icoImages.push({ size, data: await renderPng("favicon", size) });
}
await writeFile(path.join(publicDir, "favicon.ico"), buildIco(icoImages));
console.log("favicon.ico");
