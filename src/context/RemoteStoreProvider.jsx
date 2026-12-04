import { useCallback, useEffect, useMemo, useState } from 'react';
import { api } from '../services/api.js';
import { SEED_VERSION } from '../data/seed.js';
import { normalizeProduct, normalizeCategory, normalizeUser } from '../services/normalize.js';
import { StoreContext } from './StoreContext.jsx';

const empty = { version: SEED_VERSION, settings: { lowStockThreshold: 5 }, categories: [], products: [], users: [], orders: [] };
const errorResult = (error) => ({ ok: false, error: error.message, errors: { form: error.message } });

export function RemoteStoreProvider({ children }) {
  const [db, setDb] = useState(empty);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const reloadPublic = useCallback(async () => {
    try {
      const [products, categories] = await Promise.all([api('/products'), api('/categories')]);
      setDb((current) => ({ ...current, products, categories })); setError('');
    } catch (cause) { setError(cause.message); }
    finally { setLoading(false); }
  }, []);
  const reloadPrivate = useCallback(async (role) => {
    const [orders, users] = await Promise.all([api('/orders'), role === 'admin' ? api('/users') : Promise.resolve([])]);
    setDb((current) => ({ ...current, orders, users }));
  }, []);
  const clearPrivate = useCallback(() => setDb((current) => ({ ...current, orders: [], users: [] })), []);
  useEffect(() => { reloadPublic(); }, [reloadPublic]);

  const write = useCallback(async (kind, method, id, input) => {
    try {
      const record = await api(`/${kind}${id ? `/${encodeURIComponent(id)}` : ''}`, { method, ...(input ? { body: input } : {}) });
      setDb((current) => ({ ...current, [kind]: method === 'POST' ? [...current[kind], record] : method === 'DELETE' ? current[kind].filter((item) => item.id !== id) : current[kind].map((item) => item.id === id ? record : item) }));
      return { ok: true, record };
    } catch (cause) { return errorResult(cause); }
  }, []);
  const value = useMemo(() => ({
    db, loading, error, reloadPublic, reloadPrivate, clearPrivate,
    createProduct: (input) => write('products', 'POST', null, normalizeProduct(input)),
    updateProduct: (id, input) => write('products', 'PUT', id, { ...db.products.find((p) => p.id === id), ...normalizeProduct(input) }),
    deleteProduct: (id) => write('products', 'DELETE', id),
    createCategory: (input) => write('categories', 'POST', null, normalizeCategory(input)),
    updateCategory: (id, input) => write('categories', 'PUT', id, normalizeCategory(input)),
    deleteCategory: (id) => write('categories', 'DELETE', id),
    createUser: (input) => write('users', 'POST', null, { ...normalizeUser(input), username: input.username }),
    updateUser: async (id, input) => {
      try {
        const current = db.users.find((u) => u.id === id);
        const path = current ? `/users/${id}` : '/auth/me';
        const record = await api(path, { method: 'PUT', body: { ...current, ...normalizeUser(input), username: input.username ?? current?.username } });
        setDb((state) => ({ ...state, users: state.users.map((u) => u.id === id ? record : u) }));
        return { ok: true, record };
      } catch (cause) { return errorResult(cause); }
    },
    deleteUser: (id) => write('users', 'DELETE', id),
    changePassword: async (id, password) => { try { await api('/auth/me', { method: 'PUT', body: { ...db.users.find((u) => u.id === id), password } }); return { ok: true }; } catch (cause) { return errorResult(cause); } },
    registerOrder: async (order) => { try { const saved = await api('/orders', { method: 'POST', body: order }); setDb((current) => ({ ...current, orders: [...current.orders, saved] })); await reloadPublic(); return { ok: true, order: saved }; } catch (cause) { return errorResult(cause); } },
    registerView: () => {},
    resetDemoData: () => {},
  }), [db, loading, error, reloadPublic, reloadPrivate, clearPrivate, write]);
  return <StoreContext.Provider value={value}>
    {error && <div role="alert" className="alert alert-danger mb-0">No se pudo conectar con la API: {error}. Inicia el backend en el puerto 8080.</div>}
    {children}
  </StoreContext.Provider>;
}
