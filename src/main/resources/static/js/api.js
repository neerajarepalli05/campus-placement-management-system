const $ = id => document.getElementById(id);
const say = text => $('message').textContent = text;

async function api(url, method = 'GET', body) {
  const token = sessionStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = 'Bearer ' + token;
  const res = await fetch(url, { method, headers, body: body && JSON.stringify(body) });
  const data = await res.json().catch(() => ({}));
  if (res.status === 401 && token) { logout(); }
  if (!res.ok) throw new Error(data.message || 'Request failed');
  return data;
}

function logout() { sessionStorage.clear(); location.href = '/index.html'; }

function button(label, action, css = '') {
  const b = document.createElement('button');
  b.textContent = label;
  b.className = css;
  b.onclick = () => action().catch(e => say(e.message));
  return b;
}

function item(text, ...children) {
  const li = document.createElement('li');
  li.append(text + ' ', ...children);
  return li;
}
