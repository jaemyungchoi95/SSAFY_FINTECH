// utils/balanceStore.ts
const KEY = 'gifticonBalances'; // { [gifticonId]: { face: number, remain: number, updatedAt: number } }

type Balance = { face: number; remain: number; updatedAt: number };
type Store = Record<string, Balance>;

function readStore(): Store {
  try { return JSON.parse(localStorage.getItem(KEY) || '{}'); } catch { return {}; }
}
function writeStore(s: Store) { localStorage.setItem(KEY, JSON.stringify(s)); }

export function getBalance(gifticonId: number): Balance | null {
  const s = readStore(); return s[String(gifticonId)] || null;
}
export function upsertBalance(gifticonId: number, face: number, remain?: number) {
  const s = readStore();
  const current = s[String(gifticonId)];
  const nextRemain = typeof remain === 'number'
    ? remain
    : current?.remain ?? face;
  s[String(gifticonId)] = { face, remain: nextRemain, updatedAt: Date.now() };
  writeStore(s);
}
export function deduct(gifticonId: number, amount: number) {
  const s = readStore();
  const cur = s[String(gifticonId)];
  if (!cur) return null;
  const remain = Math.max(0, cur.remain - amount);
  s[String(gifticonId)] = { ...cur, remain, updatedAt: Date.now() };
  writeStore(s);
  return s[String(gifticonId)];
}
export function removeBalance(gifticonId: number) {
  const s = readStore(); delete s[String(gifticonId)]; writeStore(s);
}
