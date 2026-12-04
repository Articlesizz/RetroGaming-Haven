// Genera archivos Word de entrega desde las fuentes Markdown y sus capturas verificadas.
const fs = require('node:fs');
const path = require('node:path');
const { Document, Packer, Paragraph, TextRun, ImageRun, HeadingLevel, AlignmentType } = require('docx');

const docs = path.join(__dirname, '..', 'docs');
function paragraph(text, options = {}) { return new Paragraph({ text, spacing: { after: 130 }, ...options }); }
async function render(name) {
  const lines = fs.readFileSync(path.join(docs, `${name}.md`), 'utf8').split(/\r?\n/);
  const children = [];
  for (const raw of lines) {
    const line = raw.trim();
    if (!line) continue;
    if (line.startsWith('![   ')) continue;
    const image = line.match(/^!\[.*\]\(([^)]+\.png)\)$/);
    if (image) {
      const data = fs.readFileSync(path.join(docs, image[1]));
      const width = data.readUInt32BE(16), height = data.readUInt32BE(20);
      const scale = Math.min(550 / width, 570 / height);
      children.push(new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 120, after: 100 },
        border: Object.fromEntries(['top', 'bottom', 'left', 'right'].map((edge) => [edge, { color: '000000', size: 6, space: 2 }])),
        children: [new ImageRun({ data, type: 'png', transformation: { width: Math.round(width * scale), height: Math.round(height * scale) } })] }));
    } else if (line.startsWith('# ')) children.push(paragraph(line.slice(2), { heading: HeadingLevel.TITLE, spacing: { after: 350 } }));
    else if (line.startsWith('## ')) children.push(paragraph(line.slice(3), { heading: HeadingLevel.HEADING_1, spacing: { before: 250, after: 150 } }));
    else if (line.startsWith('### ')) children.push(paragraph(line.slice(4), { heading: HeadingLevel.HEADING_2 }));
    else if (line.startsWith('*Nota:')) children.push(new Paragraph({ children: [new TextRun({ text: line.replace(/^\*|\*$/g, ''), italics: true, size: 18 })], spacing: { after: 220 } }));
    else if (line.startsWith('|')) children.push(paragraph(line.replace(/^\||\|$/g, '').replace(/\|/g, '  —  '), { spacing: { after: 75 } }));
    else if (/^\d+\. /.test(line)) children.push(paragraph(line, { indent: { left: 350 } }));
    else if (line.startsWith('- ')) children.push(paragraph(line.slice(2), { bullet: { indent: 320 }, spacing: { after: 100 } }));
    else children.push(paragraph(line.replaceAll('**', '').replaceAll('`', '')));
  }
  const doc = new Document({ styles: { default: { document: { run: { font: 'Arial', size: 21, color: '222222' } } } },
    sections: [{ properties: { page: { margin: { top: 1000, right: 900, bottom: 1000, left: 900 } } }, children }] });
  fs.writeFileSync(path.join(docs, `${name}.docx`), await Packer.toBuffer(doc));
}
Promise.all(['MANUAL_USUARIO_EP3', 'INTEGRACION_API'].map(render)).catch((error) => { console.error(error); process.exitCode = 1; });
