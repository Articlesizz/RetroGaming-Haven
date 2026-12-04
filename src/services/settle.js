// Conserva las acciones síncronas del modo local y espera promesas en modo API.
export function settle(result, callback) {
  return result && typeof result.then === 'function' ? result.then(callback) : callback(result);
}
