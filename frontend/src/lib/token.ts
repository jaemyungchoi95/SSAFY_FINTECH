const KEY = 'access_token';
const storage: Storage = localStorage;

export function saveToken(raw: string) {
  const value = raw.startsWith('Bearer') ? raw : `Bearer ${raw}`;
  console.log('[token] save ->', value);
  storage.setItem(KEY, value);
  return value;
}
export function loadToken() {
  const v = storage.getItem(KEY);
  console.log('[token] load ->', v);
  return v;
}
export function clearToken() {
  console.log('[token] clear');
  storage.removeItem(KEY);
}
