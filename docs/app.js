/* Browser copy of the Java console. Same menu, same messages (texts: i18n/en.json, i18n/fr.json, keys "c.").
   Three parts: the data, what each menu option does, what the page shows. */
const $ = id => document.getElementById(id);
const term = $('term'), sqlBox = $('sql'), input = $('in');
const esc = s => String(s).replace(/[&<>"]/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;'}[c]));

// ---- The data: one list per storage, as in the Java program. No password is ever kept here.
const MAX_USERS = 100, MAX_USERNAME = 50, today = new Date().toLocaleDateString('en-CA'); // en-CA writes 2026-12-24
const examples = () => ['ada', 'grace', 'linus'].map(name => ({name, date: today}));
const lists = {mem: examples(), db: examples()};
let mode = 'mem', step = 'menu', typedName = '';
const users = () => lists[mode];
const sorted = list => [...list].sort((a, b) => a.name < b.name ? -1 : 1);

// ---- The two screens: what the user sees, and what happens behind
function print(text, end = '\n') {
  term.insertAdjacentHTML('beforeend', esc(text) + end);
  term.scrollTop = term.scrollHeight;
}
const say = (key, ...values) => print(values.reduce((s, v) => s.replace('%s', () => v), t('c.' + key)));
const ask = (key, next) => { print(t('c.' + key) + ' ', ''); step = next; input.type = next === 'addPassword' ? 'password' : 'text'; };

function behind(why, query, ...values) {
  if (mode !== 'db') return;
  sqlBox.insertAdjacentHTML('beforeend', `<li><span>${esc(t('why.' + why))}</span><code>${esc(query)}</code>`
    + (values.length ? `<small>? = ${esc(values.map(v => JSON.stringify(v)).join(', '))}</small>` : '') + '</li>');
  sqlBox.scrollTop = sqlBox.scrollHeight;
}

function menu() { print(''); say('menu'); ask('ask.choice', 'menu'); }

/** Starts the program: empty screens, full menu, scrolled to the top. */
function start() {
  term.textContent = ''; sqlBox.textContent = '';
  $('main').classList.remove('stopped');
  document.querySelectorAll('.quick button').forEach(b => b.disabled = false);
  say(mode === 'db' ? 'storage.database' : 'storage.memory');
  behind('create', 'CREATE TABLE IF NOT EXISTS users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(100) NOT NULL, created_on DATE)');
  menu(); show();
  term.scrollTop = 0; sqlBox.scrollTop = 0;
}

/** Option 5. Memory forgets its users, the database keeps them. */
function quit() {
  say('bye');
  if (mode === 'mem') lists.mem = [];
  step = 'stopped';
  $('main').classList.add('stopped');
  document.querySelectorAll('.quick button').forEach(b => b.disabled = true);
  $('stopText').textContent = t(mode === 'mem' ? 'stop.mem' : 'stop.db').replace('{n}', users().length);
  show();
}

// ---- What each answer does
function answer(typed) {
  if (step === 'stopped') return;
  const text = typed.trim();
  print(step === 'addPassword' ? '' : typed);
  if (step === 'menu') {
    if (text === '1') return ask('ask.username', 'addName');
    if (text === '2') return ask('ask.delete', 'delete');
    if (text === '3') return ask('ask.search', 'search');
    if (text === '5') return quit();
    if (text === '4') list(); else say('invalid');
  } else if (step === 'addName') {
    typedName = text;
    return ask('ask.password', 'addPassword');
  } else if (step === 'addPassword') add(typedName, text);
  else if (step === 'delete') remove(text);
  else if (step === 'search') search(text);
  menu(); show();
}

function add(name, password) {
  if (!name || !password) return say('add.required');
  if (name.length > MAX_USERNAME) return say('add.long', MAX_USERNAME);
  behind('add', 'INSERT INTO users (username, password, created_on) VALUES (?, ?, ?)', name, 'pbkdf2$600000$…', today);
  if (users().some(u => u.name === name)) return say('add.duplicate');
  if (mode === 'mem' && users().length >= MAX_USERS) return say('add.full');
  users().push({name, date: today});
  say('add.done');
}

function remove(name) {
  behind('delete', 'DELETE FROM users WHERE username = ?', name);
  const i = users().findIndex(u => u.name === name);
  if (i === -1) return say('delete.none');
  users().splice(i, 1);
  say('deleted');
}

function search(text) {
  if (!text) return say('search.empty');
  behind('search', 'SELECT username, created_on FROM users WHERE LOCATE(LOWER(?), LOWER(username)) > 0 ORDER BY username', text);
  const found = sorted(users().filter(u => u.name.toLowerCase().includes(text.toLowerCase())));
  if (!found.length) say('search.none', text);
  found.forEach(u => say('search.line', u.name, u.date));
}

function list() {
  behind('list', 'SELECT username FROM users ORDER BY username');
  if (!users().length) say('list.none');
  sorted(users()).forEach(u => print(' - ' + u.name));
}

// ---- The page around the console
const CROSS = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M18 6 6 18M6 6l12 12"/></svg>';
function show() {
  document.querySelectorAll('.seg button').forEach(b => b.setAttribute('aria-checked', b.dataset.mode === mode));
  $('modeText').innerHTML = t(mode === 'db' ? 'mode.db' : 'mode.mem');
  $('noSql').hidden = mode === 'db'; sqlBox.hidden = mode !== 'db';
  $('daoName').textContent = mode === 'db' ? 'JdbcUserDAO.java' : 'InMemoryUserDAO.java';
  $('cards').innerHTML = sorted(users()).map(u => `<article class="card"><div class="top"><span class="av" aria-hidden="true">${esc(u.name.slice(0, 2).toUpperCase())}</span><b>${esc(u.name)}</b></div>
 <button class="del" data-name="${esc(u.name)}" aria-label="${esc(t('del'))} ${esc(u.name)}"${step === 'stopped' ? ' disabled' : ''}>${CROSS}</button>
 <dl><dt>${esc(t('added'))}</dt><dd>${u.date}</dd><dt>${esc(t('pw'))}</dt><dd>${esc(t('hidden'))}</dd></dl></article>`).join('') || `<p class="empty">${esc(t('none'))}</p>`;
}

$('form').onsubmit = e => { e.preventDefault(); const typed = input.value; input.value = ''; answer(typed); focusIn(); };
document.querySelectorAll('.quick button').forEach(b => b.onclick = () => { answer(b.dataset.k); focusIn(); });
document.querySelectorAll('.seg button').forEach(b => b.onclick = () => { if (mode !== b.dataset.mode) { mode = b.dataset.mode; start(); } });
$('restart').onclick = () => { start(); focusIn(); };
$('cards').onclick = e => {
  const b = e.target.closest('.del');
  if (!b) return;
  if (step !== 'menu') { print(''); menu(); } // leave the question in progress
  answer('2'); answer(b.dataset.name);
};
/** Puts the cursor in the console without moving the page. After Quit, the Restart button gets it. */
function focusIn() { (step === 'stopped' ? $('restart') : input).focus({preventScroll: true}); }

addEventListener('langchange', start);
i18nReady.then(() => { if (!term.textContent) start(); });
