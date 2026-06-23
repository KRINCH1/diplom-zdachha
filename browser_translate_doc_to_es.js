import { existsSync } from 'node:fs';
import { readFile, writeFile } from 'node:fs/promises';

const SOURCE_PATH = 'D:\\book-diplom\\diplom_es_source_paragraphs.tsv';
const OUTPUT_PATH = 'D:\\book-diplom\\translation_es_map_browser.json';
const BATCH_CHAR_LIMIT = 1600;
const BATCH_ITEM_LIMIT = 12;
const WAIT_MS = 4500;
const LONG_ENTRY_LIMIT = 1100;

function parseTsv(content) {
  return content
    .split(/\r?\n/)
    .filter(Boolean)
    .map((line) => {
      const parts = line.includes('`t') ? line.split('`t') : line.split('\t');
      const [idx, page, style, ...textParts] = parts;
      return {
        idx: Number(idx),
        page: Number(page),
        style,
        text: textParts.join('\t').trim(),
      };
    });
}

function hasCyrillic(text) {
  return /\p{Script=Cyrillic}/u.test(text);
}

function hasLatin(text) {
  return /\p{Script=Latin}/u.test(text);
}

function hasLetters(text) {
  return /[\p{Script=Cyrillic}\p{Script=Latin}]/u.test(text);
}

function detectSourceLanguage(text) {
  if (hasCyrillic(text)) {
    return 'ru';
  }

  if (hasLatin(text)) {
    return 'en';
  }

  return null;
}

function looksLikeCodeLine(text) {
  const codeStart = /^(package|import|public|private|protected|class|interface|enum|return|if|for|while|switch|case|break|const|let|var|window\.|document\.|@|<\?xml|<!DOCTYPE)\b/;
  const codeContent =
    /(ResponseEntity|MockMvc|SpringBootTest|RequestMapping|CrossOrigin|Autowired|addEventListener|getElementById|localStorage|innerHTML|textContent|UsernamePasswordAuthenticationFilter|JwtAuthenticationFilter|Map\.of|List<|throws Exception|=>|\{|\}|\(\)|\/api\/)/;

  if (codeStart.test(text)) {
    return true;
  }

  if (!hasCyrillic(text) && codeContent.test(text)) {
    return true;
  }

  if (!hasCyrillic(text) && /^[A-Za-z0-9_.$<>(){}\[\]/:=+*"'`, -]+$/.test(text)) {
    return true;
  }

  return false;
}

function shouldTranslate(entry) {
  if (!entry.text || entry.text === '/') {
    return false;
  }

  if (!hasLetters(entry.text)) {
    return false;
  }

  if (entry.page >= 44) {
    return !looksLikeCodeLine(entry.text);
  }

  return true;
}

function splitLongText(text, maxLen = LONG_ENTRY_LIMIT) {
  if (text.length <= maxLen) {
    return [text];
  }

  const sentences = text.split(/(?<=[.!?;:])\s+/);
  const chunks = [];
  let current = '';

  for (const sentence of sentences) {
    const candidate = current ? `${current} ${sentence}` : sentence;
    if (candidate.length <= maxLen) {
      current = candidate;
      continue;
    }

    if (current) {
      chunks.push(current);
    }

    if (sentence.length <= maxLen) {
      current = sentence;
      continue;
    }

    const words = sentence.split(/\s+/);
    let wordChunk = '';
    for (const word of words) {
      const wordCandidate = wordChunk ? `${wordChunk} ${word}` : word;
      if (wordCandidate.length <= maxLen) {
        wordChunk = wordCandidate;
      } else {
        if (wordChunk) {
          chunks.push(wordChunk);
        }
        wordChunk = word;
      }
    }
    current = wordChunk;
  }

  if (current) {
    chunks.push(current);
  }

  return chunks;
}

function buildUnits(entries) {
  const units = [];
  for (const entry of entries) {
    const lang = detectSourceLanguage(entry.text);
    if (!lang) {
      continue;
    }

    const parts = splitLongText(entry.text);
    parts.forEach((text, partIndex) => {
      units.push({
        idx: entry.idx,
        part: partIndex + 1,
        totalParts: parts.length,
        lang,
        text,
      });
    });
  }
  return units;
}

function buildBatches(units) {
  const batches = [];
  let current = [];
  let currentLang = null;
  let currentSize = 0;

  for (const unit of units) {
    const estimated = unit.text.length + 24;
    const shouldFlush =
      current.length >= BATCH_ITEM_LIMIT ||
      currentSize + estimated > BATCH_CHAR_LIMIT ||
      (currentLang && currentLang !== unit.lang);

    if (shouldFlush && current.length > 0) {
      batches.push({ lang: currentLang, units: current });
      current = [];
      currentLang = null;
      currentSize = 0;
    }

    if (!currentLang) {
      currentLang = unit.lang;
    }

    current.push(unit);
    currentSize += estimated;
  }

  if (current.length > 0) {
    batches.push({ lang: currentLang, units: current });
  }

  return batches;
}

function markerFor(unit) {
  return `[[[P${unit.idx}_${unit.part}]]]`;
}

function loadProgress() {
  if (!existsSync(OUTPUT_PATH)) {
    return new Map();
  }

  try {
    const payload = JSON.parse(require('node:fs').readFileSync(OUTPUT_PATH, 'utf8'));
    const map = new Map();
    for (const item of payload.translations || []) {
      map.set(`${item.idx}_${item.part}`, item.translated);
    }
    return map;
  } catch {
    return new Map();
  }
}

async function saveProgress(progressMap) {
  const translations = Array.from(progressMap.entries())
    .map(([key, translated]) => {
      const [idx, part] = key.split('_').map(Number);
      return { idx, part, translated };
    })
    .sort((a, b) => (a.idx - b.idx) || (a.part - b.part));

  await writeFile(
    OUTPUT_PATH,
    JSON.stringify(
      {
        generatedAt: new Date().toISOString(),
        outputLanguage: 'es',
        translatedUnits: translations.length,
        translations,
      },
      null,
      2
    ),
    'utf8'
  );
}

async function ensureTranslator(lang) {
  const targetUrl = `https://www.bing.com/translator?from=${lang}&to=es`;
  if ((await tab.url()) !== targetUrl) {
    await tab.goto(targetUrl);
    await tab.playwright.waitForLoadState({ state: 'load', timeoutMs: 20000 });
  }
}

async function translateBatch(batch) {
  await ensureTranslator(batch.lang);

  const input = tab.playwright.locator('#tta_input_ta');
  const output = tab.playwright.locator('#tta_output_ta');
  const payload = batch.units.map((unit) => `${markerFor(unit)} ${unit.text}`).join('\n');

  await input.fill(payload);
  await tab.playwright.waitForTimeout(WAIT_MS);

  let translated = await output.innerText({ timeoutMs: 10000 });
  if (!translated.includes('[[[P')) {
    await tab.playwright.waitForTimeout(2500);
    translated = await output.innerText({ timeoutMs: 10000 });
  }

  const results = new Map();
  const regex = /\[\[\[P(\d+)_(\d+)\]\]\]\s*([\s\S]*?)(?=(?:\n\[\[\[P\d+_\d+\]\]\])|$)/g;
  let match;
  while ((match = regex.exec(translated)) !== null) {
    results.set(`${match[1]}_${match[2]}`, match[3].trim());
  }

  if (results.size !== batch.units.length) {
    throw new Error(`Marker mismatch for ${batch.lang} batch. Expected ${batch.units.length}, got ${results.size}.`);
  }

  return results;
}

export async function run(limit = 10) {
  const raw = await readFile(SOURCE_PATH, 'utf8');
  const parsed = parseTsv(raw);
  const candidates = parsed.filter(shouldTranslate);
  const units = buildUnits(candidates);
  const progress = loadProgress();
  const pendingUnits = units.filter((unit) => !progress.has(`${unit.idx}_${unit.part}`));
  const batches = buildBatches(pendingUnits);

  let processed = 0;
  for (const batch of batches.slice(0, limit)) {
    const results = await translateBatch(batch);
    for (const [key, translated] of results.entries()) {
      progress.set(key, translated);
    }
    await saveProgress(progress);
    processed += 1;
  }

  const grouped = new Map();
  for (const unit of units) {
    const key = `${unit.idx}`;
    if (!grouped.has(key)) {
      grouped.set(key, []);
    }

    const translated = progress.get(`${unit.idx}_${unit.part}`);
    if (translated) {
      grouped.get(key).push({ part: unit.part, translated });
    }
  }

  const finalTranslations = Array.from(grouped.entries())
    .filter(([, parts]) => parts.length > 0)
    .map(([idx, parts]) => ({
      idx: Number(idx),
      translated: parts
        .sort((a, b) => a.part - b.part)
        .map((item) => item.translated)
        .join(' ')
        .replace(/\s+/g, ' ')
        .trim(),
    }))
    .sort((a, b) => a.idx - b.idx);

  await writeFile(
    OUTPUT_PATH,
    JSON.stringify(
      {
        generatedAt: new Date().toISOString(),
        outputLanguage: 'es',
        translatedUnits: progress.size,
        translatedParagraphs: finalTranslations.length,
        translations: finalTranslations,
      },
      null,
      2
    ),
    'utf8'
  );

  return {
    processedBatches: processed,
    pendingBatches: Math.max(0, batches.length - processed),
    translatedUnits: progress.size,
    translatedParagraphs: finalTranslations.length,
    totalUnits: units.length,
    totalParagraphs: candidates.length,
  };
}
