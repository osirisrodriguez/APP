const ICONS = {
  menu: '<path d="M4 7h16M4 12h16M4 17h16"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  refresh: '<path d="M20 11a8 8 0 1 0-2.3 5.7"/><path d="M20 4v7h-7"/>',
  arrow: '<path d="M5 12h14"/><path d="m13 6 6 6-6 6"/>',
  heart: '<path d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10Z"/>',
  heartFill: '<path fill="currentColor" stroke="none" d="M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10Z"/>',
  close: '<path d="M6 6l12 12M18 6 6 18"/>',
  back: '<path d="M15 6l-6 6 6 6"/>',
  chevron: '<path d="m9 6 6 6-6 6"/>',
  wifi: '<path d="M2 8.5a15 15 0 0 1 20 0"/><path d="M5 12a10 10 0 0 1 14 0"/><path d="M8.5 15.5a5 5 0 0 1 7 0"/><circle cx="12" cy="19" r="1"/>',
  logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="m16 17 5-5-5-5"/><path d="M21 12H9"/>',
  person: '<circle cx="12" cy="8" r="3.5"/><path d="M5 20a7 7 0 0 1 14 0"/>',
  lock: '<rect x="4" y="10" width="16" height="10" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/>',
  eye: '<path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12Z"/><circle cx="12" cy="12" r="2.5"/>',
  eyeOff: '<path d="M3 3l18 18"/><path d="M10.6 6.2A9.8 9.8 0 0 1 12 6c6.5 0 10 6 10 6a17 17 0 0 1-3.2 3.8"/><path d="M6.5 7.8A16.7 16.7 0 0 0 2 12s3.5 6 10 6a9.7 9.7 0 0 0 4-.8"/>',
  volume: '<path d="M4 9v6h3l5 4V5L7 9H4Z"/><path d="M16 8.5a5 5 0 0 1 0 7"/>',
  volumeOff: '<path d="M4 9v6h3l5 4V5L7 9H4Z"/><path d="m16 9 5 5m0-5-5 5"/>',
  expand: '<path d="M4 9V5h4M20 9V5h-4M4 15v4h4M20 15v4h-4"/>',
  home: '<path d="m4 10 8-6 8 6"/><path d="M6 9v10h12V9"/>',
  history: '<path d="M3 12a9 9 0 1 0 3-6.7"/><path d="M3 4v5h5"/><path d="M12 8v4l3 2"/>',
  trash: '<path d="M4 7h16"/><path d="M9 7V5h6v2"/><path d="M6 7l1 13h10l1-13"/>',
  visibilityOff: '<path d="M3 3l18 18"/><path d="M10.6 6.2A9.8 9.8 0 0 1 12 6c6.5 0 10 6 10 6a17 17 0 0 1-3.2 3.8"/><path d="M6.5 7.8A16.7 16.7 0 0 0 2 12s3.5 6 10 6a9.7 9.7 0 0 0 4-.8"/>',
  male: '<circle cx="10" cy="14" r="5"/><path d="M14 10l6-6"/><path d="M15 4h5v5"/>',
  play: '<path fill="currentColor" stroke="none" d="M8 5v14l11-7z"/>',
};

function icon(name, cls) {
  return `<svg class="ico${cls ? ' ' + cls : ''}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${ICONS[name] || ''}</svg>`;
}

const SOURCE_BASE = {
  xvideos: 'https://www.xvideos.es',
  xhamster: 'https://es.xhamster.com',
  okxxx: 'https://es.ok.xxx',
  muyzorras: 'https://www.muyzorras.com',
};

const SOURCE_LABEL = {
  xvideos: 'XVideos',
  xhamster: 'xHamster',
  okxxx: 'OK.XXX',
  muyzorras: 'MuyZorras',
};

const SOURCE_COLOR = {
  xvideos: '#e50914',
  xhamster: '#f5a623',
  okxxx: '#3b82f6',
  muyzorras: '#a855f7',
};

const ALL_SOURCES = Object.keys(SOURCE_BASE);

const CATEGORIES = [
  {
    name: 'Gay',
    query: 'gay',
    subCategories: [
      { name: 'Todo', query: 'gay' },
      { name: 'Jóvenes', query: 'gay joven' },
      { name: 'Maduros', query: 'gay maduro' },
      { name: 'Latinos', query: 'gay latino' },
      { name: 'Negros', query: 'gay negro' },
      { name: 'Asiáticos', query: 'gay asiatico' },
      { name: 'Bears', query: 'gay bear' },
      { name: 'Twinks', query: 'gay twink' },
      { name: 'Español', query: 'gay español' },
      { name: 'Anal', query: 'gay anal' },
    ],
  },
  {
    name: 'Hetero',
    query: 'hetero',
    subCategories: [
      { name: 'Todo', query: 'hetero' },
      { name: 'Español', query: 'español' },
      { name: 'Casero', query: 'casero' },
      { name: 'Maduras', query: 'maduras' },
      { name: 'Jóvenes', query: 'joven' },
      { name: 'Latinas', query: 'latinas' },
      { name: 'Anal', query: 'anal' },
      { name: 'Mamadas', query: 'mamada' },
      { name: 'Tríos', query: 'trio' },
      { name: 'Lesbianas', query: 'lesbianas' },
    ],
  },
];

const STORE_KEY = 'xv_web_v1';

const state = {
  query: '',
  source: null,
  page: 0,
  feedRotation: 0,
  results: [],
  loading: false,
  loadingMore: false,
  hasMore: true,
  error: null,
  favorites: [],
  history: [],
  favoritesHidden: false,
  tab: 'home',
  playing: null,
  details: null,
  streams: [],
  selectedUrl: null,
  hls: null,
  drawerOpen: false,
  openCategory: null,
};

let authMode = 'login';
const authFields = { username: '', password: '', confirm: '' };
let passwordVisible = false;

function loadStore() {
  try {
    const parsed = JSON.parse(localStorage.getItem(STORE_KEY) || 'null');
    if (parsed && parsed.accounts) {
      return { accounts: parsed.accounts, current: parsed.current || null, wifiOnly: !!parsed.wifiOnly };
    }
  } catch (_) {}
  return { accounts: {}, current: null, wifiOnly: false };
}

let store = loadStore();

function saveStore() {
  localStorage.setItem(STORE_KEY, JSON.stringify(store));
}

function currentAccount() {
  if (!store.current) return null;
  return store.accounts[store.current] || null;
}

function normalizeName(name) {
  return name.trim().toLowerCase();
}

function findAccountKey(name) {
  const wanted = normalizeName(name);
  return Object.keys(store.accounts).find((key) => key === wanted) || null;
}

function $(selector, root) {
  return (root || document).querySelector(selector);
}

function clear(node) {
  while (node.firstChild) node.removeChild(node.firstChild);
}

function make(tag, cls, text) {
  const node = document.createElement(tag);
  if (cls) node.className = cls;
  if (text !== undefined && text !== null) node.textContent = text;
  return node;
}

function bytesToBase64(bytes) {
  let binary = '';
  for (let i = 0; i < bytes.length; i += 1) binary += String.fromCharCode(bytes[i]);
  return btoa(binary);
}

function base64ToBytes(value) {
  const binary = atob(value);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i += 1) bytes[i] = binary.charCodeAt(i);
  return bytes;
}

function randomSalt() {
  const bytes = new Uint8Array(16);
  crypto.getRandomValues(bytes);
  return bytesToBase64(bytes);
}

async function hashPassword(password, salt) {
  const keyMaterial = await crypto.subtle.importKey('raw', new TextEncoder().encode(password), 'PBKDF2', false, ['deriveBits']);
  const bits = await crypto.subtle.deriveBits(
    { name: 'PBKDF2', salt: base64ToBytes(salt), iterations: 100000, hash: 'SHA-256' },
    keyMaterial,
    256,
  );
  return bytesToBase64(new Uint8Array(bits));
}

let toastTimer = null;

function toast(message) {
  const node = $('#toast');
  node.textContent = message;
  node.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => node.classList.remove('show'), 2800);
}

async function fetchJson(url) {
  const response = await fetch(url);
  let data = null;
  try {
    data = await response.json();
  } catch (_) {}
  if (!response.ok) {
    throw new Error((data && data.error) || `HTTP ${response.status}`);
  }
  return data;
}

function proxied(url, source) {
  if (!url) return '';
  const ref = `${SOURCE_BASE[source] || ''}/`;
  return `/api/proxy?url=${encodeURIComponent(url)}&ref=${encodeURIComponent(ref)}`;
}

function isCellular() {
  const connection = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
  return !!connection && connection.type === 'cellular';
}

function persistUser() {
  const account = currentAccount();
  if (!account) return;
  account.favorites = state.favorites;
  account.history = state.history;
  saveStore();
}

function isFavorite(url) {
  return state.favorites.some((video) => video.url === url);
}

function toggleFavorite(video) {
  if (isFavorite(video.url)) {
    state.favorites = state.favorites.filter((item) => item.url !== video.url);
  } else {
    state.favorites = [video, ...state.favorites];
  }
  persistUser();
  if (state.tab === 'favorites') renderView();
  if (state.playing) {
    updatePlayerButtons();
    renderPlayerBody();
  }
}

function recordHistory(video) {
  state.history = [video, ...state.history.filter((item) => item.url !== video.url)].slice(0, 100);
  persistUser();
}

function hydrateUser() {
  const account = currentAccount();
  state.favorites = account && Array.isArray(account.favorites) ? account.favorites.slice() : [];
  state.history = account && Array.isArray(account.history) ? account.history.slice() : [];
  state.favoritesHidden = false;
  state.tab = 'home';
  state.query = '';
  state.source = null;
  state.results = [];
  state.loading = false;
  state.loadingMore = false;
  state.hasMore = true;
  state.error = null;
  state.page = 0;
  state.feedRotation = 0;
}

function showAuth() {
  $('#app').classList.add('hidden');
  $('#auth').classList.remove('hidden');
  renderAuth();
}

function renderAuth() {
  const root = $('#auth');
  clear(root);

  const card = make('div', 'auth-card');

  const brand = make('div', 'auth-brand');
  const title = make('h1', null, 'Xvideos');
  const subtitle = make('p', null, 'Todos tus videos');
  brand.append(title, subtitle);

  const panel = make('div', 'auth-panel glass');

  const segment = make('div', 'segment');
  const loginTab = make('button', authMode === 'login' ? 'active' : null, 'Entrar');
  const registerTab = make('button', authMode === 'register' ? 'active' : null, 'Crear cuenta');
  loginTab.type = 'button';
  registerTab.type = 'button';
  loginTab.addEventListener('click', () => {
    authMode = 'login';
    renderAuth();
  });
  registerTab.addEventListener('click', () => {
    authMode = 'register';
    renderAuth();
  });
  segment.append(loginTab, registerTab);
  panel.append(segment);

  const errorNode = make('div', 'auth-error');

  function addField(labelText, key, placeholder, iconName, type) {
    const wrap = make('div', 'field');
    wrap.append(make('label', null, labelText));
    const shell = make('div', 'input-shell');
    const iconHolder = make('span');
    iconHolder.innerHTML = icon(iconName);
    const input = make('input');
    const reveal = (key === 'password' || key === 'confirm') && passwordVisible;
    input.type = reveal ? 'text' : type || 'text';
    input.placeholder = placeholder;
    input.value = authFields[key];
    input.autocomplete = key === 'password' ? 'current-password' : 'off';
    input.addEventListener('input', () => {
      authFields[key] = input.value;
      errorNode.textContent = '';
    });
    shell.append(iconHolder, input);
    if (key === 'password' || key === 'confirm') {
      const eye = make('button', 'eye');
      eye.type = 'button';
      eye.innerHTML = icon(passwordVisible ? 'eyeOff' : 'eye');
      eye.addEventListener('click', () => {
        passwordVisible = !passwordVisible;
        renderAuth();
      });
      shell.append(eye);
    }
    wrap.append(shell);
    panel.append(wrap);
    return input;
  }

  const userInput = addField('Usuario', 'username', 'Escribe tu nombre', 'person', 'text');
  addField('Contraseña', 'password', 'Al menos 4 caracteres', 'lock', 'password');
  if (authMode === 'register') addField('Repetir contraseña', 'confirm', 'Vuelve a escribirla', 'lock', 'password');

  panel.append(errorNode);

  const submit = make('button', 'btn-primary', authMode === 'login' ? 'Entrar' : 'Crear cuenta');
  submit.type = 'submit';
  submit.addEventListener('click', () => submitAuth(errorNode, submit));
  panel.append(submit);

  panel.append(make('div', 'auth-note', 'Tu cuenta, favoritos e historial se guardan solo en este dispositivo.'));

  const foot = make(
    'div',
    'auth-foot',
    'Cliente no oficial con fines educativos. El contenido pertenece a sus respectivos sitios y se reproduce desde sus servidores.',
  );

  card.append(brand, panel, foot);
  root.append(card);
  if (userInput) userInput.focus();
}

async function submitAuth(errorNode, submit) {
  const name = authFields.username.trim();
  const password = authFields.password;

  const fail = (message) => {
    errorNode.textContent = message;
  };

  if (!name || !password) {
    fail('Escribe tu usuario y tu contraseña.');
    return;
  }

  submit.disabled = true;
  submit.textContent = 'Espera…';

  try {
    if (authMode === 'register') {
      if (name.length < 3 || name.length > 24) {
        fail('El nombre debe tener entre 3 y 24 caracteres.');
        return;
      }
      if (password.length < 4) {
        fail('La contraseña debe tener al menos 4 caracteres.');
        return;
      }
      if (password !== authFields.confirm) {
        fail('Las contraseñas no coinciden.');
        return;
      }
      if (findAccountKey(name)) {
        fail('Ese usuario ya existe en este dispositivo.');
        return;
      }
      const salt = randomSalt();
      const hash = await hashPassword(password, salt);
      const key = normalizeName(name);
      store.accounts[key] = { display: name, salt, hash, favorites: [], history: [] };
      store.current = key;
      saveStore();
      authFields.username = '';
      authFields.password = '';
      authFields.confirm = '';
      enterApp();
      return;
    }

    const key = findAccountKey(name);
    if (!key) {
      fail('No existe una cuenta con ese nombre.');
      return;
    }
    const account = store.accounts[key];
    const hash = await hashPassword(password, account.salt);
    if (hash !== account.hash) {
      fail('Contraseña incorrecta.');
      return;
    }
    store.current = key;
    saveStore();
    authFields.username = '';
    authFields.password = '';
    authFields.confirm = '';
    enterApp();
  } catch (error) {
    fail(error.message || 'No se pudo completar la operación.');
  } finally {
    submit.disabled = false;
    submit.textContent = authMode === 'login' ? 'Entrar' : 'Crear cuenta';
  }
}

function enterApp() {
  $('#auth').classList.add('hidden');
  $('#app').classList.remove('hidden');
  hydrateUser();
  buildShell();
  switchTab('home');
  loadFeed();
}

function buildShell() {
  renderTopbar();
  renderSearchbar();
  renderBottombar();
}

function renderTopbar() {
  const account = currentAccount();
  const bar = $('#topbar');
  clear(bar);
  bar.innerHTML = `
    <button class="icon-btn" id="menuBtn" aria-label="Abrir menú">${icon('menu')}</button>
    <div class="hello"><span class="hi">Hola,</span><strong id="helloName"></strong></div>
    <button class="ghost-btn" id="refreshBtn" aria-label="Refrescar videos">${icon('refresh')}</button>
    <div class="avatar" id="avatarEl"></div>
  `;
  $('#helloName').textContent = (account && account.display) || 'Invitado';
  const initial = ((account && account.display) || '').trim().slice(0, 1).toUpperCase();
  $('#avatarEl').textContent = initial || icon('person');
  if (!initial) $('#avatarEl').innerHTML = icon('person');
  $('#menuBtn').addEventListener('click', openDrawer);
  $('#refreshBtn').addEventListener('click', refreshFeed);
}

function renderSearchbar() {
  const wrap = $('#searchbar');
  clear(wrap);
  const bar = make('div', 'searchbar glass');
  const iconHolder = make('span');
  iconHolder.innerHTML = icon('search');
  const input = make('input');
  input.type = 'search';
  input.placeholder = 'Buscar videos…';
  input.value = state.query;
  input.autocomplete = 'off';
  input.addEventListener('input', () => {
    state.query = input.value;
  });
  input.addEventListener('keydown', (event) => {
    if (event.key === 'Enter') {
      event.preventDefault();
      newSearch();
    }
  });
  const go = make('button', 'search-go');
  go.type = 'button';
  go.setAttribute('aria-label', 'Buscar');
  go.innerHTML = icon('arrow');
  go.addEventListener('click', newSearch);
  bar.append(iconHolder, input, go);
  wrap.append(bar);
}

function renderBottombar() {
  const bar = $('#bottombar');
  clear(bar);
  bar.className = 'bottombar glass';
  const tabs = [
    { id: 'home', label: 'Inicio', icon: 'home' },
    { id: 'favorites', label: 'Favoritos', icon: 'heart' },
    { id: 'history', label: 'Historial', icon: 'history' },
  ];
  tabs.forEach((tab) => {
    const button = make('button', `tab${state.tab === tab.id ? ' active' : ''}`);
    button.type = 'button';
    button.dataset.tab = tab.id;
    button.innerHTML = `${icon(tab.icon)}<span>${tab.label}</span>`;
    bar.append(button);
  });
}

function applyTabUI(tab) {
  state.tab = tab;
  $('#searchbar').classList.toggle('hidden', tab !== 'home');
  document.querySelectorAll('#bottombar .tab').forEach((button) => {
    button.classList.toggle('active', button.dataset.tab === tab);
  });
}

function switchTab(tab) {
  applyTabUI(tab);
  renderView();
  if (tab === 'home') window.scrollTo({ top: 0, behavior: 'smooth' });
}

function renderView() {
  if (state.tab === 'home') renderHome();
  else if (state.tab === 'favorites') renderFavorites();
  else renderHistory();
}

function panelView(iconName, title, subtitle, actionLabel, onAction) {
  const panel = make('div', 'panel glass');
  const holder = make('div');
  holder.innerHTML = icon(iconName);
  panel.append(holder);
  panel.append(make('h3', null, title));
  if (subtitle) panel.append(make('p', null, subtitle));
  if (actionLabel && onAction) {
    const button = make('button', 'pill', actionLabel);
    button.type = 'button';
    button.addEventListener('click', onAction);
    panel.append(button);
  }
  return panel;
}

function videoCard(video) {
  const card = make('article', 'card');
  card.style.setProperty('--src', SOURCE_COLOR[video.source] || '#4ade80');
  const thumb = make('div', 'thumb');

  const fallback = make('div', 'thumb-fallback');
  fallback.append(make('span', null, video.title));
  thumb.append(fallback);

  if (video.thumbnail) {
    const img = make('img');
    img.loading = 'lazy';
    img.alt = video.title;
    img.src = proxied(video.thumbnail, video.source);
    img.addEventListener('error', () => {
      img.style.display = 'none';
    });
    thumb.append(img);
  }

  const shade = make('div', 'thumb-shade');
  thumb.append(shade);

  if (video.quality) thumb.append(make('span', 'tag quality', video.quality));

  const fav = make('button', 'fav' + (isFavorite(video.url) ? ' on' : ''));
  fav.type = 'button';
  fav.setAttribute('aria-label', isFavorite(video.url) ? 'Quitar de favoritos' : 'Añadir a favoritos');
  fav.innerHTML = icon(isFavorite(video.url) ? 'heartFill' : 'heart');
  fav.addEventListener('click', (event) => {
    event.stopPropagation();
    toggleFavorite(video);
    fav.classList.toggle('on', isFavorite(video.url));
    fav.innerHTML = icon(isFavorite(video.url) ? 'heartFill' : 'heart');
  });
  thumb.append(fav);

  if (video.duration) thumb.append(make('span', 'tag duration', video.duration));

  card.append(thumb);
  card.append(make('p', 'card-title', video.title));
  card.addEventListener('click', () => openPlayer(video));
  return card;
}

function renderHome() {
  const root = $('#views');
  clear(root);

  if (state.loading && state.results.length === 0) {
    root.append(make('div', 'spinner'));
    return;
  }

  if (state.results.length === 0 && state.error) {
    root.append(panelView('wifi', state.error, null, 'Reintentar', () => loadFeed()));
    return;
  }

  if (state.results.length === 0) {
    root.append(
      panelView(
        'search',
        'Escribe algo o pulsa buscar',
        'Explora el catálogo y descubre nuevos videos.',
      ),
    );
    return;
  }

  const grid = make('div', 'grid');
  state.results.forEach((video) => grid.append(videoCard(video)));
  root.append(grid);

  if (state.hasMore) {
    const row = make('div', 'more-row');
    if (state.loadingMore) {
      row.append(make('div', 'spinner'));
      row.firstChild.style.margin = '0';
    } else {
      const button = make('button', 'pill', 'Cargar más');
      button.type = 'button';
      button.addEventListener('click', loadMore);
      row.append(button);
    }
    root.append(row);
  }
}

function renderFavorites() {
  const root = $('#views');
  clear(root);

  if (state.favoritesHidden) {
    root.append(panelView('visibilityOff', 'Sin favoritos'));
    return;
  }

  if (state.favorites.length === 0) {
    root.append(
      panelView(
        'heart',
        'Todavía no tienes favoritos',
        'Toca el corazón en cualquier video para guardarlo aquí.',
      ),
    );
    return;
  }

  const grid = make('div', 'grid');
  state.favorites.forEach((video) => grid.append(videoCard(video)));
  root.append(grid);
}

function historyRow(video) {
  const row = make('div', 'history-row glass');
  const thumb = make('div', 'history-thumb');
  if (video.thumbnail) {
    const img = make('img');
    img.loading = 'lazy';
    img.alt = video.title;
    img.src = proxied(video.thumbnail, video.source);
    thumb.append(img);
  }
  if (video.duration) thumb.append(make('span', 'tag', video.duration));
  row.append(thumb);
  row.append(make('p', null, video.title));
  row.addEventListener('click', () => openPlayer(video));
  return row;
}

function renderHistory() {
  const root = $('#views');
  clear(root);

  if (state.history.length === 0) {
    root.append(
      panelView(
        'history',
        'Aún no has reproducido nada',
        'Los videos que veas aparecerán en esta sección.',
      ),
    );
    return;
  }

  const head = make('div', 'section-head');
  head.append(make('h2', null, 'Historial'));
  const clearButton = make('button', 'pill ghost', 'Vaciar');
  clearButton.type = 'button';
  clearButton.addEventListener('click', () => {
    state.history = [];
    persistUser();
    renderView();
  });
  head.append(clearButton);
  root.append(head);

  const list = make('div', 'history-list');
  state.history.forEach((video) => list.append(historyRow(video)));
  root.append(list);
}

function sourceList(rotate) {
  if (state.source) return [state.source];
  if (!rotate) return ALL_SOURCES.slice();
  const shift = state.feedRotation % ALL_SOURCES.length;
  return ALL_SOURCES.slice(shift).concat(ALL_SOURCES.slice(0, shift));
}

async function loadFeed() {
  if (state.loading) return;
  const query = state.query;
  state.loading = true;
  state.loadingMore = false;
  state.error = null;
  state.results = [];
  state.page = 0;
  state.hasMore = true;
  state.feedRotation = 0;
  renderView();

  try {
    const sources = sourceList(false);
    const data = await fetchJson(
      `/api/feed?q=${encodeURIComponent(query)}&page=0&sources=${sources.join(',')}`,
    );
    if (query !== state.query) return;
    state.results = data.videos || [];
    state.error = data.error || null;
    state.hasMore = state.results.length > 0;
  } catch (error) {
    if (query === state.query) {
      state.error = error.message || 'No se pudo conectar con las fuentes.';
      state.hasMore = false;
    }
  } finally {
    state.loading = false;
    if (query === state.query) renderView();
  }
}

async function refreshFeed() {
  if (state.loading || state.loadingMore) return;
  const query = state.query;
  const rotate = query.trim() === '' && state.results.length > 0;
  let startPage = 0;
  if (rotate) {
    state.feedRotation = (state.feedRotation + 1) % 4;
    startPage = state.feedRotation;
  }
  state.loading = true;
  state.error = null;
  renderView();

  try {
    const sources = sourceList(rotate);
    const data = await fetchJson(
      `/api/feed?q=${encodeURIComponent(query)}&page=${startPage}&sources=${sources.join(',')}`,
    );
    if (query !== state.query) return;
    const videos = data.videos || [];
    if (videos.length > 0) {
      state.results = videos;
      state.error = data.error || null;
      state.hasMore = true;
      state.page = startPage;
    } else if (state.results.length === 0) {
      state.error = data.error || null;
      state.hasMore = false;
    }
  } catch (error) {
    if (query === state.query && state.results.length === 0) state.error = error.message;
  } finally {
    state.loading = false;
    if (query === state.query) renderView();
  }
}

async function loadMore() {
  if (state.loading || state.loadingMore || !state.hasMore) return;
  const query = state.query;
  const nextPage = state.page + 1;
  state.loadingMore = true;
  renderView();

  try {
    const sources = sourceList(false);
    const data = await fetchJson(
      `/api/feed?q=${encodeURIComponent(query)}&page=${nextPage}&sources=${sources.join(',')}`,
    );
    if (query !== state.query) return;
    const videos = data.videos || [];
    if (videos.length === 0) {
      state.hasMore = false;
    } else {
      state.page = nextPage;
      const seen = new Set(state.results.map((video) => video.url));
      videos.forEach((video) => {
        if (!seen.has(video.url)) {
          seen.add(video.url);
          state.results.push(video);
        }
      });
      state.hasMore = true;
    }
  } catch (_) {
    state.hasMore = false;
  } finally {
    state.loadingMore = false;
    if (query === state.query) renderView();
  }
}

function newSearch() {
  if (state.tab !== 'home') applyTabUI('home');
  loadFeed();
}

function resetFeed() {
  state.query = '';
  state.source = null;
  const input = $('#searchbar input');
  if (input) input.value = '';
  if (state.tab !== 'home') switchTab('home');
  loadFeed();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

function openDrawer() {
  state.drawerOpen = true;
  state.openCategory = null;
  renderDrawer();
  $('#drawer').classList.remove('hidden');
  $('#drawer-backdrop').classList.remove('hidden');
}

function closeDrawer() {
  state.drawerOpen = false;
  state.openCategory = null;
  $('#drawer').classList.add('hidden');
  $('#drawer-backdrop').classList.add('hidden');
}

function renderDrawer() {
  const drawer = $('#drawer');
  clear(drawer);
  drawer.className = 'drawer';

  const head = make('div', 'drawer-head');
  if (state.openCategory) {
    const back = make('button', 'icon-btn');
    back.type = 'button';
    back.setAttribute('aria-label', 'Volver al menú principal');
    back.innerHTML = icon('back');
    back.addEventListener('click', () => {
      state.openCategory = null;
      renderDrawer();
    });
    head.append(back);
  }
  head.append(make('h2', null, state.openCategory ? state.openCategory.name : 'Menú'));
  const close = make('button', 'icon-btn');
  close.type = 'button';
  close.setAttribute('aria-label', 'Cerrar');
  close.innerHTML = icon('close');
  close.addEventListener('click', closeDrawer);
  head.append(close);
  drawer.append(head);

  if (state.openCategory) {
    drawer.append(make('h3', null, 'Subcategorías'));
    state.openCategory.subCategories.forEach((sub) => {
      const row = make('div', 'sub-row');
      row.append(make('span', 'dot'));
      row.append(make('span', null, sub.name));
      const arrow = make('span');
      arrow.innerHTML = icon('chevron');
      row.append(arrow);
      row.addEventListener('click', () => selectQuery(sub.query));
      drawer.append(row);
    });
    return;
  }

  const account = currentAccount();
  const display = (account && account.display) || 'Invitado';
  const card = make('div', 'account-card glass');
  const avatar = make('div', 'avatar', display.trim().slice(0, 1).toUpperCase() || '?');
  const who = make('div', 'who');
  who.append(make('strong', null, display));
  who.append(make('span', null, 'Cuenta local'));
  const logout = make('button', 'ghost-btn');
  logout.type = 'button';
  logout.setAttribute('aria-label', 'Cerrar sesión');
  logout.innerHTML = icon('logout');
  logout.addEventListener('click', logoutUser);
  card.append(avatar, who, logout);
  drawer.append(card);

  const wifi = make('div', 'wifi-row glass' + (store.wifiOnly ? ' on' : ''));
  const wifiIcon = make('span');
  wifiIcon.innerHTML = icon('wifi');
  const wifiText = make('div', 'txt');
  wifiText.append(make('strong', null, 'Solo Wi-Fi'));
  wifiText.append(make('span', null, 'Evita usar datos móviles al reproducir'));
  const toggle = make('div', 'switch' + (store.wifiOnly ? ' on' : ''));
  wifi.append(wifiIcon, wifiText, toggle);
  wifi.addEventListener('click', () => {
    store.wifiOnly = !store.wifiOnly;
    saveStore();
    renderDrawer();
  });
  drawer.append(wifi);

  drawer.append(make('h3', null, 'Fuentes'));
  const chips = make('div', 'chips');
  const allChip = make('button', 'chip' + (state.source === null ? ' active' : ''), 'Todas');
  allChip.type = 'button';
  allChip.addEventListener('click', () => selectSource(null));
  chips.append(allChip);
  ALL_SOURCES.forEach((id) => {
    const chip = make('button', 'chip' + (state.source === id ? ' active' : ''), SOURCE_LABEL[id]);
    chip.type = 'button';
    chip.addEventListener('click', () => selectSource(id));
    chips.append(chip);
  });
  drawer.append(chips);

  drawer.append(make('h3', null, 'Categorías'));
  CATEGORIES.forEach((category) => {
    const cat = make('div', 'cat-card');
    const catIcon = make('div', 'cat-icon');
    catIcon.innerHTML = icon(category.name.toLowerCase() === 'gay' ? 'male' : 'heart');
    const info = make('div', 'info');
    info.append(make('strong', null, category.name));
    info.append(make('span', null, `${category.subCategories.length} subcategorías`));
    const arrow = make('span');
    arrow.innerHTML = icon('chevron');
    cat.append(catIcon, info, arrow);
    cat.addEventListener('click', () => {
      state.openCategory = category;
      renderDrawer();
    });
    drawer.append(cat);
  });
}

function selectSource(source) {
  state.source = source;
  const input = $('#searchbar input');
  if (input) input.value = state.query;
  closeDrawer();
  if (state.tab !== 'home') applyTabUI('home');
  loadFeed();
}

function selectQuery(query) {
  state.query = query;
  const input = $('#searchbar input');
  if (input) input.value = query;
  closeDrawer();
  if (state.tab !== 'home') applyTabUI('home');
  loadFeed();
}

function logoutUser() {
  closeDrawer();
  closePlayer();
  store.current = null;
  saveStore();
  state.results = [];
  state.favorites = [];
  state.history = [];
  state.error = null;
  showAuth();
}

function openPlayer(video) {
  if (navigator.onLine === false) {
    toast('Sin conexión a internet. Conéctate a Wi-Fi o activa los datos móviles.');
    return;
  }
  if (store.wifiOnly && isCellular()) {
    toast('Estás usando datos móviles y «Solo Wi-Fi» está activo. Conéctate a Wi-Fi o desactívalo en el menú.');
    return;
  }

  closePlayer();
  state.playing = video;
  state.details = null;
  state.streams = [];
  state.selectedUrl = null;
  renderPlayer(video);
  $('#player').classList.remove('hidden');
  document.body.style.overflow = 'hidden';
  recordHistory(video);
  loadDetails(video);
}

function renderPlayer(video) {
  const root = $('#player');
  clear(root);

  const head = make('div', 'player-head');
  const back = make('button', 'icon-btn');
  back.type = 'button';
  back.setAttribute('aria-label', 'Atrás');
  back.innerHTML = icon('back');
  back.addEventListener('click', closePlayer);

  const title = make('h2', null, video.title);
  title.id = 'playerTitle';

  const mute = make('button', 'ghost-btn');
  mute.id = 'playerMute';
  mute.type = 'button';
  mute.setAttribute('aria-label', 'Silenciar');
  mute.innerHTML = icon('volume');
  mute.addEventListener('click', () => {
    const videoEl = $('#videoEl');
    if (!videoEl) return;
    videoEl.muted = !videoEl.muted;
    mute.innerHTML = icon(videoEl.muted ? 'volumeOff' : 'volume');
    mute.setAttribute('aria-label', videoEl.muted ? 'Activar sonido' : 'Silenciar');
  });

  const expand = make('button', 'ghost-btn');
  expand.type = 'button';
  expand.setAttribute('aria-label', 'Pantalla completa');
  expand.innerHTML = icon('expand');
  expand.addEventListener('click', () => {
    const wrap = $('#videoWrap');
    if (!document.fullscreenElement) {
      if (wrap.requestFullscreen) wrap.requestFullscreen().catch(() => {});
    } else {
      document.exitFullscreen().catch(() => {});
    }
  });

  const fav = make('button', 'ghost-btn');
  fav.id = 'playerFav';
  fav.type = 'button';
  fav.innerHTML = icon('heart');
  fav.addEventListener('click', () => {
    if (state.playing) toggleFavorite(state.playing);
  });

  head.append(back, title, mute, expand, fav);

  const wrap = make('div', 'video-wrap');
  wrap.id = 'videoWrap';
  const videoEl = make('video');
  videoEl.id = 'videoEl';
  videoEl.controls = true;
  videoEl.playsInline = true;
  videoEl.setAttribute('playsinline', '');
  videoEl.preload = 'metadata';
  videoEl.addEventListener('playing', hideOverlay);
  videoEl.addEventListener('waiting', showOverlaySpinner);
  videoEl.addEventListener('error', () => {
    if (state.selectedUrl) showOverlayError('No se pudo reproducir este stream.');
  });
  wrap.append(videoEl);

  const overlay = make('div', 'player-overlay');
  overlay.id = 'playerOverlay';
  overlay.append(make('div', 'spinner'));
  wrap.append(overlay);

  const body = make('div', 'player-body');
  body.id = 'playerBody';

  root.append(head, wrap, body);
  updatePlayerButtons();
}

function updatePlayerButtons() {
  const fav = $('#playerFav');
  const videoEl = $('#videoEl');
  const mute = $('#playerMute');
  if (fav) {
    const active = state.playing && isFavorite(state.playing.url);
    fav.classList.toggle('on', !!active);
    fav.style.color = active ? 'var(--accent)' : 'var(--text-2)';
    fav.innerHTML = icon(active ? 'heartFill' : 'heart');
  }
  if (videoEl && mute) {
    mute.innerHTML = icon(videoEl.muted ? 'volumeOff' : 'volume');
  }
}

function showOverlaySpinner() {
  const overlay = $('#playerOverlay');
  if (!overlay) return;
  overlay.classList.remove('hidden');
  clear(overlay);
  overlay.append(make('div', 'spinner'));
}

function hideOverlay() {
  const overlay = $('#playerOverlay');
  if (!overlay) return;
  overlay.classList.add('hidden');
}

function showOverlayError(message) {
  const overlay = $('#playerOverlay');
  if (!overlay) return;
  overlay.classList.remove('hidden');
  clear(overlay);
  const card = make('div', 'error-card glass');
  card.append(make('strong', null, message));
  card.append(make('p', null, 'Comprueba tu conexión e inténtalo de nuevo.'));
  overlay.append(card);
}

async function loadDetails(video) {
  try {
    const data = await fetchJson(
      `/api/details?source=${encodeURIComponent(video.source)}&url=${encodeURIComponent(video.url)}&title=${encodeURIComponent(video.title)}`,
    );
    if (!state.playing || state.playing.url !== video.url) return;
    state.details = data;
    state.streams = data.streams || [];
    const title = $('#playerTitle');
    if (title && data.title) title.textContent = data.title;
    if (!state.streams.length) {
      showOverlayError('La página no expuso ningún stream reproducible.');
      renderPlayerBody();
      return;
    }
    const preferred = preferredStream(state.streams);
    playStream(preferred);
    renderPlayerBody();
  } catch (error) {
    if (state.playing && state.playing.url === video.url) {
      showOverlayError(error.message || 'No se pudieron cargar los datos del video.');
      renderPlayerBody();
    }
  }
}

function preferredStream(streams) {
  if (!isCellular()) return streams[0];
  const low = streams.find((stream) => /^Baja/i.test(stream.label));
  if (low) return low;
  const withHeight = streams
    .map((stream) => {
      const match = /(\d{3,4})\s*p/i.exec(stream.label || '');
      return { stream, height: match ? Number(match[1]) : Number.MAX_SAFE_INTEGER };
    })
    .sort((a, b) => a.height - b.height);
  return withHeight.length ? withHeight[0].stream : streams[0];
}

function destroyHls() {
  if (state.hls) {
    try {
      state.hls.destroy();
    } catch (_) {}
    state.hls = null;
  }
}

function playStream(stream) {
  const videoEl = $('#videoEl');
  if (!videoEl || !stream) return;
  state.selectedUrl = stream.url;
  destroyHls();

  const source = state.playing ? state.playing.source : 'xvideos';
  const ref = (state.details && state.details.referer) || `${SOURCE_BASE[source]}/`;
  const isHls = /mpegURL/i.test(stream.mimeType || '') || /\.m3u8/i.test(stream.url);
  const endpoint = isHls ? '/api/hls' : '/api/proxy';
  const src = `${endpoint}?url=${encodeURIComponent(stream.url)}&ref=${encodeURIComponent(ref)}`;

  showOverlaySpinner();

  if (isHls && window.Hls && window.Hls.isSupported()) {
    const hls = new window.Hls({ maxBufferLength: 30 });
    state.hls = hls;
    hls.on(window.Hls.Events.MANIFEST_PARSED, () => {
      videoEl.play().catch(() => {});
    });
    hls.on(window.Hls.Events.ERROR, (_event, data) => {
      if (data && data.fatal) showOverlayError('No se pudo reproducir el stream.');
    });
    hls.loadSource(src);
    hls.attachMedia(videoEl);
  } else {
    videoEl.src = src;
    videoEl.play().catch(() => {});
  }
  renderPlayerBody();
}

function renderPlayerBody() {
  const body = $('#playerBody');
  if (!body) return;
  clear(body);

  if (state.playing) {
    const favPill = make('button', 'fav-pill' + (isFavorite(state.playing.url) ? ' on' : ''));
    favPill.type = 'button';
    favPill.innerHTML = `${icon(isFavorite(state.playing.url) ? 'heartFill' : 'heart')}<span>${
      isFavorite(state.playing.url) ? 'En favoritos' : 'Añadir a favoritos'
    }</span>`;
    favPill.addEventListener('click', () => toggleFavorite(state.playing));
    body.append(favPill);
  }

  const details = state.details;

  if (details && details.performers && details.performers.length) {
    const section = make('div', 'player-section');
    section.append(make('h3', null, 'Protagonistas'));
    const row = make('div', 'pill-row');
    details.performers.forEach((name) => row.append(make('span', 'performer', name)));
    section.append(row);
    body.append(section);
  }

  if (details && details.tags && details.tags.length) {
    const section = make('div', 'player-section');
    section.append(make('h3', null, 'Etiquetas'));
    const row = make('div', 'pill-row');
    details.tags.forEach((tag) => row.append(make('span', 'tagpill', tag)));
    section.append(row);
    body.append(section);
  }

  if (state.streams.length) {
    const section = make('div', 'player-section');
    section.append(make('h3', null, 'Calidad'));
    const row = make('div', 'quality-row');
    state.streams.forEach((stream) => {
      const chip = make('button', 'qchip' + (stream.url === state.selectedUrl ? ' active' : ''), stream.label);
      chip.type = 'button';
      chip.addEventListener('click', () => playStream(stream));
      row.append(chip);
    });
    section.append(row);
    body.append(section);
  }
}

function closePlayer() {
  destroyHls();
  const videoEl = $('#videoEl');
  if (videoEl) {
    try {
      videoEl.pause();
      videoEl.removeAttribute('src');
      videoEl.load();
    } catch (_) {}
  }
  const root = $('#player');
  if (root) {
    root.classList.add('hidden');
    clear(root);
  }
  document.body.style.overflow = '';
  state.playing = null;
  state.details = null;
  state.streams = [];
  state.selectedUrl = null;
}

document.addEventListener('DOMContentLoaded', () => {
  const splash = $('#splash');
  setTimeout(() => {
    splash.classList.add('out');
    setTimeout(() => splash.remove(), 550);
  }, 2200);

  $('#drawer-backdrop').addEventListener('click', closeDrawer);

  $('#bottombar').addEventListener('click', (event) => {
    const button = event.target.closest('.tab');
    if (button) switchTab(button.dataset.tab);
  });

  $('#bottombar').addEventListener('dblclick', (event) => {
    const button = event.target.closest('.tab');
    if (!button) return;
    if (button.dataset.tab === 'home') {
      resetFeed();
    } else if (button.dataset.tab === 'favorites') {
      if (state.tab !== 'favorites') switchTab('favorites');
      state.favoritesHidden = !state.favoritesHidden;
      renderView();
    }
  });

  document.addEventListener('keydown', (event) => {
    if (event.key !== 'Escape') return;
    if (!$('#player').classList.contains('hidden')) closePlayer();
    else if (state.drawerOpen) closeDrawer();
  });

  const account = currentAccount();
  if (account) {
    $('#app').classList.remove('hidden');
    hydrateUser();
    buildShell();
    switchTab('home');
    loadFeed();
  } else {
    showAuth();
  }
});
