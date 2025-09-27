// src/lib/barcodeCache.ts
const DB_NAME = 'gifticon-barcode-cache';
const STORE = 'barcodes';
const DB_VERSION = 1;

export type BarcodeCacheItem = {
  urlHash: string;        // 이미지 URL 해시
  croppedDataUrl: string; // 잘라낸 바코드 이미지(base64)
  rawValue?: string;      // 감지된 코드 값(있으면)
  updatedAt: number;
};

function openDB(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE)) {
        db.createObjectStore(STORE);
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function getBarcodeCrop(key: string): Promise<BarcodeCacheItem | null> {
  const db = await openDB();
  return new Promise((resolve) => {
    const tx = db.transaction(STORE, 'readonly');
    const store = tx.objectStore(STORE);
    const req = store.get(key);
    req.onsuccess = () => resolve((req.result as BarcodeCacheItem) ?? null);
    req.onerror = () => resolve(null); // 오류도 null로 처리(흐름 끊지 않음)
  });
}

export async function putBarcodeCrop(key: string, value: BarcodeCacheItem): Promise<void> {
  const db = await openDB();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    const store = tx.objectStore(STORE);
    const req = store.put(value, key);
    req.onsuccess = () => resolve();
    req.onerror = () => reject(req.error);
  });
}
