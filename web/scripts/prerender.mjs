// Writes one static HTML file per page, so every page reads without JavaScript.
import { readFile, rm, writeFile } from "node:fs/promises";
import { pages } from "../dist-ssr/entry-server.js";

const template = await readFile("dist/index.html", "utf8");
for (const page of pages) {
  const html = template
    .replace(/<title>.*<\/title>/, () => `<title>${page.title}</title>`)
    .replace("<!--app-->", () => page.html);
  await writeFile(`dist/${page.file}`, html);
}
await rm("dist-ssr", { recursive: true, force: true });
console.log(`Prerendered ${pages.length} pages.`);
