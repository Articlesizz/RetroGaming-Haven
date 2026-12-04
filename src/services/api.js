// El access token solo vive en memoria. La cookie de refresh HttpOnly pertenece al servidor.
export const API_BASE = globalThis.__HAVEN_API_URL__ ?? null;
let accessToken = null;
let refreshInFlight = null;
export const setAccessToken = (value) => { accessToken = value; };

async function refresh() {
  if (!refreshInFlight) {
    refreshInFlight = fetch(`${API_BASE}/auth/refresh`, { method: 'POST', credentials: 'include' })
      .then(async (response) => {
        if (!response.ok) throw new Error('La sesión expiró. Inicia sesión nuevamente.');
        const session = await response.json();
        accessToken = session.accessToken;
        return session;
      }).finally(() => { refreshInFlight = null; });
  }
  return refreshInFlight;
}

export const restoreSession = () => refresh();

export async function api(path, { method = 'GET', body, retry = true } = {}) {
  const headers = { ...(body === undefined ? {} : { 'Content-Type': 'application/json' }), ...(accessToken ? { Authorization: `Bearer ${accessToken}` } : {}) };
  const response = await fetch(`${API_BASE}${path}`, { method, headers, credentials: 'include', ...(body === undefined ? {} : { body: JSON.stringify(body) }) });
  if (response.status === 401 && retry && !['/auth/login', '/auth/register', '/auth/refresh'].includes(path)) {
    await refresh();
    return api(path, { method, body, retry: false });
  }
  if (!response.ok) {
    let detail;
    try { detail = (await response.json()).detail; } catch { /* respuesta sin JSON */ }
    throw new Error(detail || `Error ${response.status} en ${method} ${path}`);
  }
  return response.status === 204 ? null : response.json();
}
