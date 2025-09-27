// src/lib/barcode.ts
import { getBarcodeCrop, putBarcodeCrop } from './barcodeCache';

const PADDING = 12;

function drawCrop(
  imgBitmap: ImageBitmap,
  box: { x: number; y: number; width: number; height: number }
): string {
  const x = Math.max(0, Math.floor(box.x - PADDING));
  const y = Math.max(0, Math.floor(box.y - PADDING));
  const w = Math.min(imgBitmap.width - x, Math.ceil(box.width + PADDING * 2));
  const h = Math.min(imgBitmap.height - y, Math.ceil(box.height + PADDING * 2));

  const canvas = document.createElement('canvas');
  canvas.width = Math.max(1, w);
  canvas.height = Math.max(1, h);
  const ctx = canvas.getContext('2d')!;
  ctx.imageSmoothingEnabled = true;
  ctx.imageSmoothingQuality = 'high';
  ctx.drawImage(imgBitmap, x, y, w, h, 0, 0, w, h);
  return canvas.toDataURL('image/png');
}

async function detectByBarcodeDetector(imgBitmap: ImageBitmap) {
  // @ts-ignore
  if (!('BarcodeDetector' in window)) return null;
  // @ts-ignore
  const detector = new window.BarcodeDetector({
    formats: ['code_128','code_39','ean_13','ean_8','upc_a','upc_e','itf','qr_code','pdf417'],
  });
  const results = await detector.detect(imgBitmap);
  if (!results?.length) return null;
  const best = results[0] as any;
  return { box: best.boundingBox as DOMRectReadOnly, rawValue: best.rawValue as string | undefined };
}

/**
 * Blob + urlHash를 받아서(이미지 캐시와 1:1 매칭) 바코드 크롭을 캐시/반환
 */
export async function getOrMakeBarcodeCropFromBlob(
  gifticonId: number,
  blob: Blob,
  urlHash: string
) {
  const cacheKey = `${gifticonId}:${urlHash}`;
  const cached = await getBarcodeCrop(cacheKey);
  if (cached) return cached;

  const bitmap = await createImageBitmap(blob);

  let croppedDataUrl: string | null = null;
  let rawValue: string | undefined;

  try {
    const det = await detectByBarcodeDetector(bitmap);
    if (det) {
      croppedDataUrl = drawCrop(bitmap, det.box);
      rawValue = det.rawValue;
    }
  } catch {}

  if (!croppedDataUrl) {
    // 휴리스틱(하단 중앙 대략)
    const w = bitmap.width, h = bitmap.height;
    const box = {
      x: Math.floor(w * 0.2),
      y: Math.floor(h * 0.6 - h * 0.125),
      width: Math.floor(w * 0.6),
      height: Math.floor(h * 0.25),
    };
    croppedDataUrl = drawCrop(bitmap, box);
  }

  const item = { urlHash, croppedDataUrl, rawValue, updatedAt: Date.now() };
  await putBarcodeCrop(cacheKey, item);
  return item;
}
