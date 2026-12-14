const http = require('http');
const fs = require('fs');
const path = require('path');
const { Readable } = require('stream');
const { SOURCES, USER_AGENT, cookieFor, search, details } = require('./scraper');

const PORT = Number(process.env.PORT) || 4321;
const PUBLIC_DIR = path.join(__dirname, 'public');

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.webp': 'image/webp',
  '.ico': 'image/x-icon',
  '.woff2': 'font/woff2',
};

function sendJson(res, status, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Cache-Control': 'no-store',
  });
  res.end(body);
}

function refererFor(target) {
  try {
    return `${new URL(target).origin}/`;
  } catch (_) {
    return '';
  }
}

function upstreamHeaders(target, ref, range) {
  const headers = {
    'User-Agent': USER_AGENT,
    Accept: '*/*',
    'Accept-Language': 'es-ES,es;q=0.9,en;q=0.6',
    'Accept-Encoding': 'identity',
    Referer: ref || refererFor(target),
    Cookie: cookieFor(target),
  };
  if (range) headers.Range = range;
  return headers;
}

function isHttpUrl(value) {
  try {
    const url = new URL(value);
    return url.protocol === 'http:' || url.protocol === 'https:';
  } catch (_) {
    return false;
  }
}

async function proxyMedia(req, res, target, ref) {
  if (!isHttpUrl(target)) return sendJson(res, 400, { error: 'URL no válida.' });
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 45000);
  try {
    const response = await fetch(target, {
      redirect: 'follow',
      signal: controller.signal,
      headers: upstreamHeaders(target, ref, req.headers.range),
    });
    if (!response.ok && response.status !== 206) {
      res.writeHead(response.status, { 'Access-Control-Allow-Origin': '*' });
      res.end();
      return;
    }
    const headers = { 'Access-Control-Allow-Origin': '*', 'Cache-Control': 'public, max-age=1800' };
    for (const name of ['content-type', 'content-length', 'content-range', 'accept-ranges', 'etag', 'last-modified']) {
      const value = response.headers.get(name);
      if (value) headers[name] = value;
    }
    res.writeHead(response.status, headers);
    if (req.method === 'HEAD') {
      res.end();
      return;
    }
    Readable.fromWeb(response.body).pipe(res);
  } catch (error) {
    if (!res.headersSent) sendJson(res, 502, { error: error.message || 'No se pudo obtener el recurso.' });
    else res.end();
  } finally {
    clearTimeout(timer);
  }
}

function wrapUri(uri, base, ref, forcePlaylist) {
  let absolute;
  try {
    absolute = new URL(uri, base).toString();
  } catch (_) {
    return uri;
  }
  if (!isHttpUrl(absolute)) return uri;
  const refParam = ref ? `&ref=${encodeURIComponent(ref)}` : '';
  const playlist = forcePlaylist || /\.m3u8(\?|$)/i.test(absolute) || /m3u8/i.test(absolute);
  const endpoint = playlist ? '/api/hls' : '/api/proxy';
  return `${endpoint}?url=${encodeURIComponent(absolute)}${refParam}`;
}

function rewritePlaylist(text, base, ref) {
  const isMaster = /#EXT-X-STREAM-INF|#EXT-X-MEDIA:/i.test(text);
  return text
    .split(/\r?\n/)
    .map((line) => {
      if (line.startsWith('#')) {
        const tag = line.split(':')[0].toUpperCase();
        return line.replace(/URI="([^"]+)"/g, (_all, uri) => {
          const force = tag === '#EXT-X-MEDIA' && isMaster;
          return `URI="${wrapUri(uri, base, ref, force)}"`;
        });
      }
      if (!line.trim()) return line;
      return wrapUri(line.trim(), base, ref, isMaster);
    })
    .join('\n');
}

async function proxyHls(req, res, target, ref) {
  if (!isHttpUrl(target)) return sendJson(res, 400, { error: 'URL no válida.' });
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 30000);
  try {
    const response = await fetch(target, {
      redirect: 'follow',
      signal: controller.signal,
      headers: upstreamHeaders(target, ref),
    });
    if (!response.ok) {
      sendJson(res, response.status, { error: `Playlist HTTP ${response.status}` });
      return;
    }
    const text = await response.text();
    const base = response.url || target;
    const rewritten = rewritePlaylist(text, base, ref);
    res.writeHead(200, {
      'Content-Type': 'application/vnd.apple.mpegurl; charset=utf-8',
      'Access-Control-Allow-Origin': '*',
      'Cache-Control': 'no-store',
    });
    res.end(rewritten);
  } catch (error) {
    if (!res.headersSent) sendJson(res, 502, { error: error.message || 'No se pudo obtener la playlist.' });
    else res.end();
  } finally {
    clearTimeout(timer);
  }
}

function interleave(lists) {
  if (!lists.length) return [];
  const longest = Math.max(...lists.map((list) => list.length));
  const merged = [];
  const seen = new Set();
  for (let index = 0; index < longest; index += 1) {
    for (const list of lists) {
      const video = list[index];
      if (video && !seen.has(video.url)) {
        seen.add(video.url);
        merged.push(video);
      }
    }
  }
  return merged;
}

async function handleFeed(url, res) {
  const query = url.searchParams.get('q') || '';
  const page = Math.max(0, Number(url.searchParams.get('page')) || 0);
  const requested = (url.searchParams.get('sources') || '')
    .split(',')
    .map((item) => item.trim())
    .filter((item) => SOURCES[item]);
  const ids = requested.length ? requested : Object.keys(SOURCES);
  const responses = await Promise.all(
    ids.map(async (id) => {
      try {
        return await search(id, query, page);
      } catch (_) {
        return null;
      }
    }),
  );
  const successes = responses.filter((item) => item !== null);
  const videos = interleave(successes);
  sendJson(res, 200, {
    videos,
    error: successes.length === 0 ? 'No se pudo conectar con las fuentes. Comprueba tu conexión.' : null,
  });
}

async function handleDetails(url, res) {
  const source = url.searchParams.get('source') || '';
  const target = url.searchParams.get('url') || '';
  const title = url.searchParams.get('title') || '';
  if (!SOURCES[source] || !isHttpUrl(target)) {
    return sendJson(res, 400, { error: 'Parámetros no válidos.' });
  }
  try {
    const data = await details(source, target, title);
    sendJson(res, 200, {
      ...data,
      referer: `${SOURCES[source].baseUrl}/`,
    });
  } catch (error) {
    sendJson(res, 502, { error: error.message || 'No se pudieron cargar los datos del video.' });
  }
}

async function handleApi(req, res, url) {
  switch (url.pathname) {
    case '/api/health':
      return sendJson(res, 200, { ok: true });
    case '/api/feed':
      return handleFeed(url, res);
    case '/api/details':
      return handleDetails(url, res);
    case '/api/proxy':
      return proxyMedia(req, res, url.searchParams.get('url') || '', url.searchParams.get('ref') || '');
    case '/api/hls':
      return proxyHls(req, res, url.searchParams.get('url') || '', url.searchParams.get('ref') || '');
    default:
      return sendJson(res, 404, { error: 'No encontrado.' });
  }
}

function serveStatic(res, pathname) {
  let relative = decodeURIComponent(pathname);
  if (relative === '/' || relative === '') relative = '/index.html';
  const target = path.join(PUBLIC_DIR, relative);
  if (!target.startsWith(PUBLIC_DIR)) {
    res.writeHead(403);
    res.end('Prohibido');
    return;
  }
  fs.readFile(target, (error, data) => {
    if (error) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('No encontrado');
      return;
    }
    res.writeHead(200, {
      'Content-Type': MIME[path.extname(target).toLowerCase()] || 'application/octet-stream',
      'Cache-Control': 'no-cache',
    });
    res.end(data);
  });
}

const server = http.createServer((req, res) => {
  const url = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  if (req.method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, HEAD, OPTIONS',
      'Access-Control-Allow-Headers': 'Range, Content-Type',
    });
    res.end();
    return;
  }
  if (url.pathname.startsWith('/api/')) {
    handleApi(req, res, url).catch((error) => {
      if (!res.headersSent) sendJson(res, 500, { error: error.message || 'Error interno.' });
      else res.end();
    });
    return;
  }
  serveStatic(res, url.pathname);
});

server.listen(PORT, () => {
  console.log(`Xagenda web disponible en http://localhost:${PORT}`);
});
