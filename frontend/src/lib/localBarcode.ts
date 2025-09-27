// 로컬 업로드 이미지 전용 바코드 캐시 (서버 이미지와 무관/CORS 無)
const DB_NAME = 'gifthub-local-barcodes';
const STORE = 'barcodes';

type LocalBarcodeItem = {
  key: string;           // fingerprint
  croppedDataUrl: string;
  rawValue?: string;
  updatedAt: number;
};

function openDB(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, 1);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE)) db.createObjectStore(STORE);
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function putLocalBarcode(item: LocalBarcodeItem) {
  const db = await openDB();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.objectStore(STORE).put(item, item.key);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
  db.close();
}

export async function getLocalBarcode(key: string): Promise<LocalBarcodeItem | null> {
  const db = await openDB();
  const out = await new Promise<LocalBarcodeItem | null>((resolve) => {
    const tx = db.transaction(STORE, 'readonly');
    const req = tx.objectStore(STORE).get(key);
    req.onsuccess = () => resolve((req.result as LocalBarcodeItem) ?? null);
    req.onerror = () => resolve(null);
  });
  db.close();
  return out;
}

// brand/title/expires 기반 fingerprint (공백/대소문자/구두점 정규화)
export function barcodeFingerprint(brand: string, title: string, expires: string) {
  const norm = (s: string) => s.trim().toLowerCase().replace(/\s+/g, ' ');
  return `v1:${norm(brand)}|${norm(title)}|${(expires || '').slice(0,10)}`;
}
