const state = {
  authHeader: null,
  items: [],
  myRatings: new Map(),
};

function setStatus(text, isError = false) {
  const el = document.getElementById('authStatus');
  el.textContent = text || '';
  el.style.color = isError ? '#f87171' : '#a7f3d0';
}

function basicAuthHeader(username, password) {
  const token = btoa(`${username}:${password}`);
  return `Basic ${token}`;
}

async function api(path, options = {}) {
  const headers = options.headers || {};
  if (state.authHeader) headers['Authorization'] = state.authHeader;
  headers['Content-Type'] = 'application/json';
  const res = await fetch(path, { ...options, headers });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(`${res.status} ${res.statusText}: ${text}`);
  }
  const ct = res.headers.get('content-type') || '';
  return ct.includes('application/json') ? res.json() : res.text();
}

async function loadItems() {
  try {
    const items = await api('/api/public/items');
    state.items = items;
    renderItems();
  } catch (err) {
    setStatus(err.message, true);
  }
}

function renderItems() {
  const container = document.getElementById('items');
  container.innerHTML = '';
  state.items.forEach((item) => {
    const card = document.createElement('div');
    card.className = 'card';
    const myScore = state.myRatings.get(item.id) ?? 5;
    card.innerHTML = `
      <h3>${item.name}</h3>
      <p>${item.description || ''}</p>
      ${item.url ? `<p><a href="${item.url}" target="_blank" style="color: var(--accent-2); text-decoration: none;">🔗 View Details</a></p>` : ''}
      <div class="rating">
        <input type="number" min="1" max="5" value="${myScore}" id="score-${item.id}" />
        <button data-id="${item.id}">Rate</button>
      </div>
    `;
    card.querySelector('button').addEventListener('click', async (e) => {
      const itemId = Number(e.currentTarget.dataset.id);
      const score = Number(document.getElementById(`score-${itemId}`).value);
      try {
        await api('/api/ratings', {
          method: 'POST',
          body: JSON.stringify({ itemId, score }),
        });
        setStatus('Rated successfully');
        // cache my rating and reflect immediately
        state.myRatings.set(itemId, score);
        const input = document.getElementById(`score-${itemId}`);
        if (input) input.value = String(score);
        // Try to refresh recommendations after a rating (if logged in)
        loadRecommendations();
        // Reload ratings list for this item
        loadItemRatings(itemId);
      } catch (err) {
        setStatus(err.message, true);
      }
    });
    container.appendChild(card);
    // Load ratings list for each item
    loadItemRatings(item.id);
  });
}

async function loadRecommendations() {
  try {
    const recs = await api('/api/recommendations?limit=10');
    const container = document.getElementById('recs');
    container.innerHTML = '';
    recs.forEach((item) => {
      const card = document.createElement('div');
      card.className = 'card';
      card.innerHTML = `<h3>${item.name}</h3><p>${item.description || ''}</p>`;
      container.appendChild(card);
    });
  } catch (err) {
    setStatus(err.message, true);
  }
}

async function loadItemRatings(itemId) {
  try {
    const list = await api(`/api/public/items/${itemId}/ratings`);
    const container = document.getElementById(`ratings-${itemId}`);
    if (!container) return;
    if (!list.length) {
      container.textContent = 'No ratings yet';
      return;
    }
    container.innerHTML = list
      .map((r) => `<span class="pill">${r.username}: ${r.score}/5</span>`)
      .join(' ');
  } catch (err) {
    // Do not block UI for public info
  }
}

function setupAuth() {
  // Check if user is logged in from sessionStorage
  const authHeader = sessionStorage.getItem('authHeader');
  const username = sessionStorage.getItem('username');
  
  if (!authHeader || !username) {
    // Redirect to login page if not authenticated
    window.location.href = '/login.html';
    return;
  }
  
  state.authHeader = authHeader;
  
  // Display welcome message
  const welcomeEl = document.getElementById('welcomeUser');
  welcomeEl.textContent = `Welcome, ${username}!`;
  
  // Setup logout button
  const logoutBtn = document.getElementById('logoutBtn');
  logoutBtn.addEventListener('click', () => {
    sessionStorage.removeItem('authHeader');
    sessionStorage.removeItem('username');
    window.location.href = '/login.html';
  });
}

function setupRecs() {
  document.getElementById('loadRecsBtn').addEventListener('click', loadRecommendations);
}

window.addEventListener('DOMContentLoaded', async () => {
  setupAuth();
  setupRecs();
  
  // Only proceed if user is authenticated
  if (state.authHeader) {
    try {
      await loadItems();
      await loadMyRatings();
      renderItems();
    } catch (err) {
      setStatus('Failed to load data: ' + err.message, true);
    }
  }
});

async function loadMyRatings() {
  try {
    const list = await api('/api/my/ratings');
    const map = new Map();
    list.forEach((r) => map.set(r.itemId, r.score));
    state.myRatings = map;
  } catch (_) {
    state.myRatings = new Map();
  }
}


