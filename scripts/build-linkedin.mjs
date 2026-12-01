#!/usr/bin/env node
// Folio is a modified version of PennyWise AI by Sarim Ahmed, licensed under AGPL v3.
// Modified by Bilal Maisoor, 2026.
//
// Renders the LinkedIn carousel (docs/linkedin/slides.html, the website's styles and Sprig) to
// docs/linkedin/01.png .. 08.png at 1080 x 1350 with headless Chrome (set CHROME to its path if
// it isn't found). Optional: a folder to copy the PNGs into.
//
//   node scripts/build-linkedin.mjs ["C:/Users/you/Desktop/Folio LinkedIn"]
import { execFileSync } from "node:child_process";
import { copyFileSync, existsSync, mkdirSync, readFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "..");
const dir = join(root, "docs", "linkedin");
const html = join(dir, "slides.html");
const count = (readFileSync(html, "utf8").match(/<section class="slide"/g) || []).length;
const chrome = process.env.CHROME || [
  "C:/Program Files/Google/Chrome/Application/chrome.exe",
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
  "/usr/bin/google-chrome", "/usr/bin/chromium",
].find(existsSync);
if (!chrome) { console.error("Chrome not found; set CHROME to its path."); process.exit(1); }

const copyTo = process.argv[2];
if (copyTo) mkdirSync(copyTo, { recursive: true });
for (let n = 1; n <= count; n++) {
  const name = String(n).padStart(2, "0") + ".png";
  execFileSync(chrome, [
    "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
    "--allow-file-access-from-files", "--window-size=1080,1350", "--virtual-time-budget=3000",
    "--screenshot=" + join(dir, name), pathToFileURL(html).href + "?n=" + n,
  ], { stdio: "ignore" });
  if (copyTo) copyFileSync(join(dir, name), join(copyTo, name));
  console.log("wrote docs/linkedin/" + name);
}
