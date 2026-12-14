const cheerio = require('cheerio');

const SOURCES = {
  xvideos: { id: 'xvideos', label: 'XVideos', baseUrl: 'https://www.xvideos.es' },
  xhamster: { id: 'xhamster', label: 'xHamster', baseUrl: 'https://es.xhamster.com' },
  okxxx: { id: 'okxxx', label: 'OK.XXX', baseUrl: 'https://es.ok.xxx' },
  muyzorras: { id: 'muyzorras', label: 'MuyZorras', baseUrl: 'https://www.muyzorras.com' },
};

const USER_AGENT =
  'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ' +
  '(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36';

const MAX_FETCH_ATTEMPTS = 2;
const DURATION_REGEX = /^\d{1,3}:\d{2}$/;
const HD_REGEX = /^(HD|UHD|4K|SD)$/i;
const TUBE_EMBED_HOSTS = ['pornhub', 'xhcdn', 'xhamster', 'xvideos', 'ok.xxx', 'okxxx', 'muyzorras'];
const MUYZORRAS_PROVIDERS = ['pornhub', 'xvideos'];

function cookieFor(url) {
  return /pornhub\./i.test(url)
    ? 'platform=pc; age_verified=1; accessAgeDisclaimerPH=1'
    : 'age_verified=1; has_verified=1; adult=1';
}

function httpErrorMessage(code) {
  if (code === 403) {
    return 'El servidor bloqueó la solicitud (HTTP 403). Puede ser el control parental del operador o un filtro de red. Prueba con otra conexión.';
  }
  if (code === 451) return 'Contenido no disponible por restricciones legales o regionales (HTTP 451).';
  if (code === 429) return 'Demasiadas solicitudes (HTTP 429). Espera un momento e inténtalo de nuevo.';
  if (code === 404) return 'El contenido ya no está disponible (HTTP 404).';
  if (code >= 500 && code <= 599) return `El servidor no está disponible (HTTP ${code}). Inténtalo más tarde.`;
  return `El servidor respondió HTTP ${code}.`;
}

async function fetchHtml(url, source, referer) {
  const ref = referer || `${source.baseUrl}/`;
  let lastCode = 0;
  for (let attempt = 0; attempt < MAX_FETCH_ATTEMPTS; attempt += 1) {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 30000);
    try {
      const response = await fetch(url, {
        redirect: 'follow',
        signal: controller.signal,
        headers: {
          'User-Agent': USER_AGENT,
          Accept: 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8',
          'Accept-Language': 'es-ES,es;q=0.9,en;q=0.6',
          Referer: ref,
          Cookie: cookieFor(url),
        },
      });
      if (response.ok) return await response.text();
      lastCode = response.status;
      if (attempt < MAX_FETCH_ATTEMPTS - 1 && (lastCode === 429 || (lastCode >= 500 && lastCode <= 599))) {
        await new Promise((resolve) => setTimeout(resolve, 400 * (attempt + 1)));
        continue;
      }
      throw new Error(httpErrorMessage(lastCode));
    } finally {
      clearTimeout(timer);
    }
  }
  throw new Error(httpErrorMessage(lastCode));
}

function muyzorrasSlug(query) {
  return query
    .trim()
    .toLowerCase()
    .normalize('NFD')
    .replace(/\p{M}+/gu, '')
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '') || 'sexo';
}

function searchUrl(source, query, page) {
  const term = encodeURIComponent(query.trim());
  const blank = query.trim() === '';
  switch (source.id) {
    case 'xvideos':
      return blank ? `${source.baseUrl}/?p=${page}` : `${source.baseUrl}/?k=${term}&p=${page}`;
    case 'xhamster':
      return blank
        ? `${source.baseUrl}/?page=${page + 1}`
        : `${source.baseUrl}/search/${term}?page=${page + 1}`;
    case 'okxxx':
      if (blank) return page === 0 ? `${source.baseUrl}/` : `${source.baseUrl}/?page=${page + 1}`;
      return page === 0
        ? `${source.baseUrl}/search/${term}/`
        : `${source.baseUrl}/search/${term}/${page + 1}/`;
    case 'muyzorras':
      if (blank) {
        return page === 0 ? `${source.baseUrl}/videos/` : `${source.baseUrl}/videos/${page + 1}/`;
      }
      return page === 0
        ? `${source.baseUrl}/tags/${muyzorrasSlug(query)}`
        : `${source.baseUrl}/tags/${muyzorrasSlug(query)}/${page + 1}`;
    default:
      return source.baseUrl;
  }
}

function absolute(href, source) {
  if (href.startsWith('http')) return href;
  if (href.startsWith('//')) return `https:${href}`;
  if (href.startsWith('/')) return source.baseUrl + href;
  return `${source.baseUrl}/${href}`;
}

function resolveThumbnail(raw, source) {
  let value = (raw || '').trim();
  if (!value) return '';
  value = value.replace(/\\\//g, '/').replace(/\\u0026/g, '&').replace(/&amp;/g, '&');
  if (value.startsWith('data:')) return '';
  if (value.startsWith('//')) value = `https:${value}`;
  if (value.toLowerCase().startsWith('http://')) value = `https://${value.slice(7)}`;
  if (!value.toLowerCase().startsWith('https://')) {
    value = value.startsWith('/') ? source.baseUrl + value : `${source.baseUrl}/${value}`;
  }
  return value;
}

function thumbnailUrl($, img, source) {
  if (!img) return '';
  const candidates = [
    img.attr('data-src'),
    img.attr('data-original'),
    img.attr('data-lazy-src'),
    img.attr('data-url'),
    img.attr('data-thumb'),
    (img.attr('srcset') || '').split(',')[0].trim().split(' ')[0],
    (img.attr('data-srcset') || '').split(',')[0].trim().split(' ')[0],
    img.attr('src'),
  ];
  for (const raw of candidates) {
    const url = resolveThumbnail(raw, source);
    if (url) return url;
  }
  return '';
}

function normalizeUrl(raw) {
  const cleaned = (raw || '')
    .replace(/\\\//g, '/')
    .replace(/\\u0026/g, '&')
    .replace(/&amp;/g, '&')
    .trim();
  if (!cleaned) return '';
  if (cleaned.startsWith('//')) return `https:${cleaned}`;
  return cleaned;
}

function firstIn($, root, selector) {
  const found = root.find(selector).first();
  return found.length ? found : null;
}

function attr(node, name) {
  return node ? node.attr(name) || '' : '';
}

function textOf(node) {
  return node ? node.text().trim() : '';
}

function decodeEntities(value) {
  if (!value) return '';
  try {
    return cheerio.load(String(value), null, false).text().trim();
  } catch (_) {
    return String(value).trim();
  }
}

function toVideo(source, $, element) {
  const el = $(element);
  if (source.id === 'xvideos') return xvideosVideo(source, $, el);
  if (source.id === 'xhamster') return xhamsterVideo(source, $, el);
  if (source.id === 'okxxx') return okVideo(source, $, el);
  return muyzorrasVideo(source, $, el);
}

function xvideosVideo(source, $, el) {
  const titleLink = firstIn($, el, 'p.title a[href]');
  const link = titleLink || firstIn($, el, 'a[href*="/video"]');
  if (!link) return null;
  const href = attr(link, 'href').trim();
  if (!href) return null;
  const img = el.find('img').first();
  const title =
    attr(titleLink, 'title').trim() ||
    textOf(titleLink) ||
    attr(img, 'alt').trim() ||
    'Video';
  return {
    url: absolute(href, source),
    title,
    thumbnail: thumbnailUrl($, img, source),
    duration: textOf(el.find('.duration').first()),
    quality: textOf(el.find('.video-hd-mark, .hdx-mark').first()),
    source: source.id,
  };
}

function xhamsterVideo(source, $, el) {
  const link = firstIn(
    $,
    el,
    'a.video-thumb-info__name[href], a.video-thumb__image-container[href], a[href*="/videos/"]',
  );
  if (!link) return null;
  const href = attr(link, 'href').trim();
  if (!href) return null;
  const img = el.find('img.thumb-image-container__image, img[data-role=thumb-preview-img], img').first();
  const title = attr(link, 'title').trim() || textOf(link) || attr(img, 'alt').trim() || 'Video';
  return {
    url: absolute(href, source),
    title,
    thumbnail: thumbnailUrl($, img, source),
    duration: textOf(el.find('.thumb-image-container__duration').first()),
    quality: textOf(el.find('.thumb-image-container__icon, .video-thumb__quality').first()),
    source: source.id,
  };
}

function okVideo(source, $, el) {
  const link = firstIn($, el, 'a[href*="/video/"]');
  if (!link) return null;
  const href = attr(link, 'href').trim();
  if (!href) return null;
  const img = el.find('img.thumb, img').first();
  const title = attr(link, 'title').trim() || attr(img, 'alt').trim() || textOf(link) || 'Video';
  return {
    url: absolute(href, source),
    title,
    thumbnail: thumbnailUrl($, img, source),
    duration: textOf(el.find('ul.video-meta li span').first()),
    quality: '',
    source: source.id,
  };
}

function muyzorrasVideo(source, $, el) {
  let link = firstIn($, el, 'figcaption h3 a[href], .if > a[href]');
  if (!link) link = firstIn($, el, 'a[href*="/videos/"]');
  if (!link) return null;
  const href = attr(link, 'href').trim();
  if (!href || !href.includes('/videos/')) return null;

  const provider = textOf(el.find('.itb').first());
  if (provider && !MUYZORRAS_PROVIDERS.some((p) => provider.toLowerCase().includes(p))) {
    return null;
  }

  const img = el.find('img[data-src], img.lz, img').first();
  const title = attr(link, 'title').trim() || textOf(link) || attr(img, 'alt').trim() || 'Video';

  let duration = '';
  let quality = '';
  el.find('.rh span').each((_, span) => {
    const text = $(span).text().trim();
    if (!duration && DURATION_REGEX.test(text)) duration = text;
    else if (!quality && HD_REGEX.test(text)) quality = text;
  });

  return {
    url: absolute(href, source),
    title,
    thumbnail: thumbnailUrl($, img, source),
    duration,
    quality,
    source: source.id,
  };
}

async function search(sourceId, query, page) {
  const source = SOURCES[sourceId];
  if (!source) throw new Error(`Fuente desconocida: ${sourceId}`);
  const html = await fetchHtml(searchUrl(source, query, page), source);
  const $ = cheerio.load(html);
  let blocks = [];
  switch (source.id) {
    case 'xvideos':
      blocks = $('div.mozaique div.thumb, div.mozaique div.thumb-block').toArray();
      break;
    case 'xhamster':
      blocks = $('div.thumb-list__item.video-thumb').toArray();
      break;
    case 'okxxx':
      blocks = $('div.item.thumb-bl-video, div.thumb-bl-video').toArray();
      break;
    case 'muyzorras':
      blocks = $('div.ltv article, article').toArray();
      break;
  }
  const seen = new Set();
  const videos = [];
  for (const block of blocks) {
    const video = toVideo(source, $, block);
    if (video && !seen.has(video.url)) {
      seen.add(video.url);
      videos.push(video);
    }
  }
  return videos;
}

function readJsonLd($) {
  try {
    const candidates = $('script[type=application/ld+json]')
      .map((_, el) => $(el).html())
      .get()
      .filter(Boolean);
    const raw = candidates.find(
      (item) => /VideoObject/i.test(item) || item.includes('"actor"'),
    );
    if (!raw) return null;
    const trimmed = raw.trim();
    if (trimmed.startsWith('[')) {
      const array = JSON.parse(trimmed);
      return array.find((item) => String(item['@type'] || '').toLowerCase().includes('video')) || array[0] || null;
    }
    return findVideoObject(JSON.parse(trimmed));
  } catch (_) {
    return null;
  }
}

function isVideoObject(value) {
  return String(value && value['@type'] || '').toLowerCase().includes('video');
}

function findVideoObject(root) {
  if (!root) return null;
  if (isVideoObject(root)) return root;
  const graph = root['@graph'];
  if (Array.isArray(graph)) {
    return graph.find((item) => isVideoObject(item)) || null;
  }
  return root;
}

function addActors(jsonLd, target) {
  if (!jsonLd) return;
  const actor = jsonLd.actor;
  if (Array.isArray(actor)) {
    for (const item of actor) {
      const name = (item && typeof item === 'object' ? item.name : item) || '';
      if (String(name).trim()) target.add(String(name).trim());
    }
  } else if (actor && typeof actor === 'object') {
    if (String(actor.name || '').trim()) target.add(String(actor.name).trim());
  } else if (typeof actor === 'string' && actor.trim()) {
    target.add(actor.trim());
  }
}

function addKeywords(jsonLd, target) {
  if (!jsonLd) return;
  const keywords = jsonLd.keywords;
  if (Array.isArray(keywords)) {
    for (const item of keywords) {
      if (String(item).trim()) target.add(String(item).trim());
    }
  } else if (typeof keywords === 'string') {
    for (const item of keywords.split(',')) {
      if (item.trim()) target.add(item.trim());
    }
  }
}

function addTexts($, elements, target) {
  elements.each((_, el) => {
    const text = $(el).text().trim();
    if (text) target.add(text);
  });
}

function parseMetaList(description, pattern, target) {
  const match = new RegExp(pattern, 'i').exec(description || '');
  if (!match || !match[1]) return;
  for (const value of match[1].split(',')) {
    if (value.trim()) target.add(value.trim());
  }
}

function parseDetails(source, html, fallbackTitle, streams) {
  const $ = cheerio.load(html);
  const jsonLd = readJsonLd($);

  const title =
    decodeEntities(jsonLd && jsonLd.name) ||
    textOf($('h1, h2.page-title, #video-title').first()) ||
    fallbackTitle ||
    'Video';

  const performers = new Set();
  const tags = new Set();

  if (source.id === 'xvideos') {
    addTexts(
      $,
      $('a[href*="/pornstar/"], a[href*="/pornstars/"], a[href*="/model/"], .video-models a, .models-list a, .ps-video-list a'),
      performers,
    );
    addTexts($, $('.video-tags-list a, .tags-list a, .video-tags a'), tags);
  } else if (source.id === 'xhamster') {
    const description = $('meta[name=description]').attr('content') || '';
    parseMetaList(description, 'Protagonistas:\\s*(.+?)\\.(?:\\s|$)', performers);
    parseMetaList(description, 'Categor[ií]a:\\s*(.+?)\\.(?:\\s|$)', tags);
  } else if (source.id === 'muyzorras') {
    addTexts($, $('a.te.tp[href*="/actrices-porno/"]'), performers);
    addTexts($, $('a.tcn[href*="/tags/"]'), tags);
  }

  addActors(jsonLd, performers);
  addKeywords(jsonLd, tags);

  return {
    title: title || fallbackTitle,
    performers: [...performers],
    tags: [...tags],
    streams,
  };
}

function collectStreams(html, patterns) {
  const found = new Map();
  const add = (raw, label, mime) => {
    const url = normalizeUrl(raw);
    if (!url.startsWith('http')) return;
    if (!found.has(url)) found.set(url, { label, url, mimeType: mime });
  };
  for (const rule of patterns) {
    const regex = new RegExp(rule.regex.source, rule.regex.flags);
    let match;
    while ((match = regex.exec(html)) !== null) {
      add(match[rule.group], rule.label, rule.mime);
      if (match.index === regex.lastIndex) regex.lastIndex += 1;
    }
  }
  return { found, add };
}

function xvideosStreams(html) {
  const { found, add } = collectStreams(html, [
    { regex: /setVideoHls\(['"]([^'"]+)['"]\)/g, group: 1, label: 'HLS', mime: 'application/x-mpegURL' },
    { regex: /setVideoUrlHigh\(['"]([^'"]+)['"]\)/g, group: 1, label: 'Alta', mime: 'video/mp4' },
    { regex: /setVideoUrlHighMobile\(['"]([^'"]+)['"]\)/g, group: 1, label: 'Alta (móvil)', mime: 'video/mp4' },
    { regex: /setVideoUrlLow\(['"]([^'"]+)['"]\)/g, group: 1, label: 'Baja', mime: 'video/mp4' },
    { regex: /"contentUrl"\s*:\s*"([^"]+)"/g, group: 1, label: 'Preview', mime: 'video/mp4' },
  ]);
  const rank = { HLS: 0, Alta: 1, 'Alta (móvil)': 2, Baja: 3, Preview: 4 };
  return [...found.values()].sort((a, b) => (rank[a.label] ?? 99) - (rank[b.label] ?? 99));
}

function xhamsterStreams(html) {
  const { found } = collectStreams(html, [
    { regex: /https:\/\/video[^"'\s<>]+\.m3u8/g, group: 0, label: 'HLS', mime: 'application/x-mpegURL' },
    { regex: /https:\/\/video[0-9]*\.xhcdn\.com[^"'\s<>]+\.mp4/g, group: 0, label: 'Alta', mime: 'video/mp4' },
  ]);
  const rank = { HLS: 0, Alta: 1 };
  return [...found.values()].sort((a, b) => (rank[a.label] ?? 99) - (rank[b.label] ?? 99));
}

function okStreams(html) {
  const $ = cheerio.load(html);
  let url = '';
  $('video source').each((_, el) => {
    if (url) return;
    const candidate = normalizeUrl($(el).attr('src') || '');
    if (candidate.startsWith('http')) url = candidate;
  });
  if (!url) {
    const match = /https:\/\/[^"'\s<>]+\/get_file\/[^"'\s<>]+\.mp4\/?/.exec(html);
    if (match) url = normalizeUrl(match[0]);
  }
  if (!url.startsWith('http')) return [];
  return [{ label: 'HLS', url, mimeType: 'application/x-mpegURL' }];
}

function directStreams(html) {
  const { found } = collectStreams(html, [
    { regex: /https?:\/\/[^"'\s<>\\]+\.m3u8[^"'\s<>\\]*/g, group: 0, label: 'HLS', mime: 'application/x-mpegURL' },
    { regex: /https?:\/\/[^"'\s<>\\]+\.mp4[^"'\s<>\\]*/g, group: 0, label: 'Alta', mime: 'video/mp4' },
  ]);
  return [...found.values()];
}

function hostOf(url) {
  try {
    return new URL(url).host;
  } catch (_) {
    return '';
  }
}

function muyzorrasEmbedUrl(html) {
  const $ = cheerio.load(html);
  let result = null;
  $('iframe[data-src], iframe[src]').each((_, el) => {
    if (result) return;
    const raw = ($(el).attr('data-src') || '').trim() || ($(el).attr('src') || '').trim();
    if (!raw) return;
    const url = normalizeUrl(raw);
    if (!url.startsWith('http')) return;
    const host = hostOf(url);
    const title = $(el).attr('title') || '';
    if (TUBE_EMBED_HOSTS.some((item) => host.toLowerCase().includes(item)) || /video/i.test(title)) {
      result = url;
    }
  });
  return result;
}

function embedStreams(html) {
  const found = new Map();
  const add = (raw, label, mime) => {
    const url = normalizeUrl(raw);
    if (!url.startsWith('http')) return;
    if (!found.has(url)) found.set(url, { label, url, mimeType: mime });
  };

  const normalized = html.replace(/\\+"/g, '"');
  const media = /"height":(\d+),"width":\d+,"defaultQuality":(?:true|false),"format":"(hls|mp4)","videoUrl":"([^"]+)"/g;
  let match;
  while ((match = media.exec(normalized)) !== null) {
    const height = match[1];
    const format = match[2];
    const raw = match[3];
    if (format === 'hls') add(raw, `HLS ${height}p`, 'application/x-mpegURL');
    else add(raw, `Alta ${height}p`, 'video/mp4');
  }

  const captures = [
    [/setVideoUrlLow\('([^']+)'\)/, 'Baja', 'video/mp4'],
    [/setVideoUrlHigh\('([^']+)'\)/, 'Alta', 'video/mp4'],
    [/setVideoHLS\('([^']+)'\)/, 'HLS', 'application/x-mpegURL'],
  ];
  for (const [regex, label, mime] of captures) {
    const hit = regex.exec(html);
    if (hit) add(hit[1], label, mime);
  }

  if (found.size === 0) {
    let hit;
    const hls = /https?:\/\/[^"'\s<>\\]+\.m3u8[^"'\s<>\\]*/g;
    while ((hit = hls.exec(html)) !== null) add(hit[0], 'HLS', 'application/x-mpegURL');
    const mp4 = /https?:\/\/[^"'\s<>\\]+\.mp4[^"'\s<>\\]*/g;
    while ((hit = mp4.exec(html)) !== null) add(hit[0], 'Alta', 'video/mp4');
  }

  return [...found.values()].sort((a, b) => {
    const am = /mpegURL/i.test(a.mimeType) ? 0 : 1;
    const bm = /mpegURL/i.test(b.mimeType) ? 0 : 1;
    if (am !== bm) return am - bm;
    return (heightInLabel(a.label) ?? Number.MAX_SAFE_INTEGER) - (heightInLabel(b.label) ?? Number.MAX_SAFE_INTEGER);
  });
}

function heightInLabel(label) {
  const match = /(\d{3,4})\s*p/i.exec(label || '');
  return match ? Number(match[1]) : null;
}

async function muyzorrasStreams(html, pageUrl) {
  const direct = directStreams(html);
  if (direct.length) return direct;
  const embedUrl = muyzorrasEmbedUrl(html);
  if (!embedUrl) return [];
  try {
    const embedHtml = await fetchHtml(embedUrl, SOURCES.muyzorras, pageUrl);
    return embedStreams(embedHtml);
  } catch (_) {
    return [];
  }
}

async function details(sourceId, videoUrl, fallbackTitle) {
  const source = SOURCES[sourceId];
  if (!source) throw new Error(`Fuente desconocida: ${sourceId}`);
  const html = await fetchHtml(videoUrl, source);
  const streams = source.id === 'muyzorras' ? await muyzorrasStreams(html, videoUrl) : parseStreams(source, html);
  if (!streams.length) {
    throw new Error('La página no expuso ningún stream reproducible. Puede que el formato del sitio haya cambiado.');
  }
  return parseDetails(source, html, fallbackTitle, streams);
}

function parseStreams(source, html) {
  switch (source.id) {
    case 'xvideos':
      return xvideosStreams(html);
    case 'xhamster':
      return xhamsterStreams(html);
    case 'okxxx':
      return okStreams(html);
    default:
      return directStreams(html);
  }
}

module.exports = {
  SOURCES,
  USER_AGENT,
  search,
  details,
  cookieFor,
  httpErrorMessage,
};
