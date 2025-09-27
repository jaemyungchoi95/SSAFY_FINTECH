// src/lib/db.ts
const DB_NAME = 'gifthub-local';
const DB_VERSION = 1;
const STORE = 'images';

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

/** 기존: 임시 이미지 저장 (랜덤 키) */
export async function saveImage(file: Blob): Promise<string> {
  const db = await openDB();
  const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
    tx.objectStore(STORE).put(file, id);
  });
  db.close();
  return id;
}

export async function getImageBlob(id: string): Promise<Blob | null> {
  const db = await openDB();
  const blob = await new Promise<Blob | null>((resolve, reject) => {
    const tx = db.transaction(STORE, 'readonly');
    tx.onerror = () => reject(tx.error);
    const req = tx.objectStore(STORE).get(id);
    req.onsuccess = () => resolve((req.result as Blob) ?? null);
    req.onerror = () => reject(req.error);
  });
  db.close();
  return blob;
}

export async function deleteImage(id: string): Promise<void> {
  const db = await openDB();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
    tx.objectStore(STORE).delete(id);
  });
  db.close();
}

/* ---------- 신규: 기프티콘ID 기반 원본 보관/조회 ---------- */

/** orig:${gifticonId} 키 생성 */
const origKey = (gifticonId: number) => `orig:${gifticonId}`;

/** 업로드 성공 후, 임시키 → orig:${id} 로 승격 */
export async function promoteImageToGifticon(tempId: string, gifticonId: number) {
  const blob = await getImageBlob(tempId);
  if (!blob) return;
  const db = await openDB();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
    const store = tx.objectStore(STORE);
    store.put(blob, origKey(gifticonId));
    store.delete(tempId); // 임시키 제거(선택)
  });
  db.close();
}

/** 원본 직접 저장(필요 시) */
export async function saveOriginalForGifticon(gifticonId: number, blob: Blob) {
  const db = await openDB();
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE, 'readwrite');
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
    tx.objectStore(STORE).put(blob, origKey(gifticonId));
  });
  db.close();
}

/** 원본 Blob 조회 */
export async function getOriginalBlobByGifticonId(gifticonId: number): Promise<Blob | null> {
  return getImageBlob(origKey(gifticonId));
}

/** 표시용 objectURL (호출 후 사용이 끝나면 URL.revokeObjectURL로 해제해 주세요) */
export async function getOriginalObjectURLByGifticonId(gifticonId: number): Promise<string | null> {
  const blob = await getOriginalBlobByGifticonId(gifticonId);
  return blob ? URL.createObjectURL(blob) : null;
}

/** 원본 삭제 (사용완료 시 정리) */
export async function deleteOriginalByGifticonId(gifticonId: number) {
  await deleteImage(origKey(gifticonId));
}
