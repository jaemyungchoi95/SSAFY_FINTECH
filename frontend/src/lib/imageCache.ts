// src/lib/imageCache.ts
const DB_NAME = 'gifticon-image-cache';
const STORE = 'images';
const DB_VERSION = 1;

type ImageCacheItem = {
  urlHash: string;
  blob: Blob;
  fetchedAt: number;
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

export async function getImageItem(key: string): Promise<ImageCacheItem | null> {
  const db = await openDB();
  return new Promise((resolve) => {
    const tx = db.transaction(STORE, 'readonly');
    const req = tx.objectStore(STORE).get(key);
    req.onsuccess = () => resolve((req.result as ImageCacheItem) ?? null);
    req.onerror = () => resolve(null);
  });
}

export async function putImageItem(key: string, value: ImageCacheItem): Promise<void> {
  const db = await openDB();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.objectStore(STORE).put(value, key);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function fetchAndCacheImageBlob(
  gifticonId: number,
  imageUrl: string,
  urlHash: string
): Promise<Blob> {
  const key = `${gifticonId}:${urlHash}`;
  const cached = await getImageItem(key);
  if (cached?.blob) return cached.blob;

  // presigned URL은 보통 CORS 열려 있어야 함. 아니면 서버 프록시 필요.
  const res = await fetch(imageUrl, { mode: 'cors', credentials: 'omit' });
  if (!res.ok) throw new Error(`image fetch failed: ${res.status}`);
  const blob = await res.blob();
  await putImageItem(key, { urlHash, blob, fetchedAt: Date.now() });
  return blob;
}
