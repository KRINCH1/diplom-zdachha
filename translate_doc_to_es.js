import { readFile, writeFile } from 'node:fs/promises';
import { existsSync } from 'node:fs';

const SOURCE_PATH = 'D:\\book-diplom\\diplom_es_source_paragraphs.tsv';
const OUTPUT_PATH = 'D:\\book-diplom\\translation_es_map.json';
const BATCH_CHAR_LIMIT = 320;
const BATCH_ITEM_LIMIT = 4;
const REQUEST_DELAY_MS = 3000;
const MAX_RETRIES = 8;

function parseTsv(content) {
  return content
    .split(/\r?\n/)
    .filter(Boolean)
    .map((line) => {
      const parts = line.includes('`t') ? line.split('`t') : line.split('\t');
      if (parts.length < 4) {
        throw new Error(`Malformed TSV line: ${line}`);
      }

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

function buildBatches(entries) {
  const batches = [];
  let current = [];
  let currentLang = null;
  let currentSize = 0;

  for (const entry of entries) {
    const lang = detectSourceLanguage(entry.text);
    if (!lang) {
      continue;
    }

    const estimatedSize = entry.text.length + 20;
    const shouldFlush =
      current.length >= BATCH_ITEM_LIMIT ||
      currentSize + estimatedSize > BATCH_CHAR_LIMIT ||
      (currentLang && currentLang !== lang);

    if (shouldFlush && current.length > 0) {
      batches.push({ lang: currentLang, entries: current });
      current = [];
      currentLang = null;
      currentSize = 0;
    }

    if (!currentLang) {
      currentLang = lang;
    }

    current.push(entry);
    currentSize += estimatedSize;
  }

  if (current.length > 0) {
    batches.push({ lang: currentLang, entries: current });
  }

  return batches;
}

function escapeForBatch(text) {
  return text.replace(/\r?\n/g, ' ');
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

async function fetchJsonWithRetry(url) {
  let attempt = 0;

  while (true) {
    const response = await fetch(url, {
      headers: {
        accept: 'application/json',
        'user-agent': 'Mozilla/5.0',
      },
    });

    if (response.ok) {
      return response.json();
    }

    if (response.status === 429 && attempt < MAX_RETRIES) {
      attempt += 1;
      await sleep(3000 * attempt);
      continue;
    }

    throw new Error(`Translation request failed: ${response.status} ${response.statusText}`);
  }
}

async function requestBatch(entries, lang) {
  const payload = entries
    .map((entry) => `[[[P${entry.idx}]]] ${escapeForBatch(entry.text)}`)
    .join('\n');

  const url = `https://api.mymemory.translated.net/get?q=${encodeURIComponent(payload)}&langpair=${lang}|es`;
  const json = await fetchJsonWithRetry(url);
  const translated = json?.responseData?.translatedText;

  if (!translated || typeof translated !== 'string') {
    throw new Error(`Unexpected translation payload: ${JSON.stringify(json)}`);
  }

  const results = new Map();
  const regex = /\[\[\[[Pp](\d+)\]\]\]\s*([\s\S]*?)(?=(?:\n\[\[\[[Pp]\d+\]\]\])|$)/g;
  let match;

  while ((match = regex.exec(translated)) !== null) {
    results.set(Number(match[1]), match[2].trim());
  }

  if (results.size !== entries.length) {
    throw new Error(
      `Marker mismatch: expected ${entries.length}, got ${results.size}. Payload: ${translated.slice(0, 400)}`
    );
  }

  return entries.map((entry) => ({
    idx: entry.idx,
    translated: results.get(entry.idx),
  }));
}

async function requestPlainTranslation(text, lang) {
  const url = `https://api.mymemory.translated.net/get?q=${encodeURIComponent(text)}&langpair=${lang}|es`;
  const json = await fetchJsonWithRetry(url);
  const translated = json?.responseData?.translatedText;

  if (!translated || typeof translated !== 'string') {
    throw new Error(`Unexpected translation payload: ${JSON.stringify(json)}`);
  }

  return translated.trim();
}

function splitLongText(text, maxLen = 260) {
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

async function translateSingleEntryInChunks(entry, lang) {
  const chunks = splitLongText(entry.text);
  const translatedChunks = [];

  for (const chunk of chunks) {
    translatedChunks.push(await requestPlainTranslation(chunk, lang));
    await sleep(REQUEST_DELAY_MS);
  }

  return [
    {
      idx: entry.idx,
      translated: translatedChunks.join(' ').replace(/\s+/g, ' ').trim(),
    },
  ];
}

async function translateEntries(entries, lang) {
  if (entries.length === 1) {
    const [entry] = entries;
    if (entry.text.length > 260) {
      return translateSingleEntryInChunks(entry, lang);
    }

    try {
      return await requestBatch(entries, lang);
    } catch {
      return translateSingleEntryInChunks(entry, lang);
    }
  }

  try {
    return await requestBatch(entries, lang);
  } catch {
    const middle = Math.floor(entries.length / 2);
    const left = await translateEntries(entries.slice(0, middle), lang);
    await sleep(REQUEST_DELAY_MS);
    const right = await translateEntries(entries.slice(middle), lang);
    return [...left, ...right];
  }
}

export async function run() {
  const raw = await readFile(SOURCE_PATH, 'utf8');
  const parsed = parseTsv(raw);
  const candidates = parsed.filter(shouldTranslate);
  const existingMap = new Map();

  if (existsSync(OUTPUT_PATH)) {
    try {
      const existingRaw = await readFile(OUTPUT_PATH, 'utf8');
      const existingPayload = JSON.parse(existingRaw);
      for (const item of existingPayload.translations || []) {
        existingMap.set(item.idx, item.translated);
      }
    } catch {
      // Ignore corrupt partial output and rebuild from scratch.
    }
  }

  const pending = candidates.filter((entry) => !existingMap.has(entry.idx));
  const batches = buildBatches(pending);

  for (const batch of batches) {
    const translated = await translateEntries(batch.entries, batch.lang);
    for (const item of translated) {
      existingMap.set(item.idx, item.translated);
    }

    const snapshot = {
      generatedAt: new Date().toISOString(),
      sourcePath: SOURCE_PATH,
      outputLanguage: 'es',
      translatedParagraphs: existingMap.size,
      translations: Array.from(existingMap.entries())
        .map(([idx, translated]) => ({ idx, translated }))
        .sort((a, b) => a.idx - b.idx),
    };

    await writeFile(OUTPUT_PATH, JSON.stringify(snapshot, null, 2), 'utf8');
    await sleep(REQUEST_DELAY_MS);
  }

  const payload = {
    generatedAt: new Date().toISOString(),
    sourcePath: SOURCE_PATH,
    outputLanguage: 'es',
    translatedParagraphs: existingMap.size,
    translations: Array.from(existingMap.entries())
      .map(([idx, translated]) => ({ idx, translated }))
      .sort((a, b) => a.idx - b.idx),
  };

  await writeFile(OUTPUT_PATH, JSON.stringify(payload, null, 2), 'utf8');
  return payload;
}
