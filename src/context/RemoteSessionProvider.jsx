import { useCallback, useEffect, useMemo, useState } from 'react';
import { api, restoreSession, setAccessToken } from '../services/api.js';
import { useStore } from './StoreContext.jsx';
import { SessionContext } from './SessionContext.jsx';

export function RemoteSessionProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const { reloadPrivate, clearPrivate } = useStore();
  useEffect(() => {
    let active = true;
    restoreSession().then(async (session) => {
      if (!active) return;
      setUser(session.user);
      await reloadPrivate(session.user.role);
    }).catch(() => { if (active) { setAccessToken(null); clearPrivate(); } })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [reloadPrivate, clearPrivate]);
  const accept = useCallback(async (response) => {
    setAccessToken(response.accessToken); setUser(response.user);
    await reloadPrivate(response.user.role);
    return response.user;
  }, [reloadPrivate]);
  const login = useCallback(async (username, password) => {
    try { return await accept(await api('/auth/login', { method: 'POST', body: { username, password } })); }
    catch { return null; }
  }, [accept]);
  const register = useCallback(async (values) => {
    try {
      const response = await api('/auth/register', { method: 'POST', body: values });
      const record = await accept(response);
      return { ok: true, record };
    } catch (error) { return { ok: false, errors: { form: error.message } }; }
  }, [accept]);
  const logout = useCallback(async () => {
    try { await api('/auth/logout', { method: 'POST' }); } catch { /* limpiar el estado incluso sin red */ }
    finally { setAccessToken(null); setUser(null); clearPrivate(); }
  }, [clearPrivate]);
  const value = useMemo(() => ({ user, loading, login, register, logout }), [user, loading, login, register, logout]);
  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}
