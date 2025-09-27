// 로컬 Blob에서 바코드 감지→크롭 (네이티브 BarcodeDetector + 휴리스틱)
const PADDING = 12;

function drawCrop(bitmap: ImageBitmap, box: {x:number;y:number;width:number;height:number}) {
  const x = Math.max(0, Math.floor(box.x - PADDING));
  const y = Math.max(0, Math.floor(box.y - PADDING));
  const w = Math.min(bitmap.width - x, Math.ceil(box.width + PADDING*2));
  const h = Math.min(bitmap.height - y, Math.ceil(box.height + PADDING*2));

  const c = document.createElement('canvas');
  c.width = Math.max(1, w); c.height = Math.max(1, h);
  const ctx = c.getContext('2d')!;
  ctx.imageSmoothingEnabled = true;
  ctx.imageSmoothingQuality = 'high';
  ctx.drawImage(bitmap, x, y, w, h, 0, 0, w, h);
  return c.toDataURL('image/png');
}

async function detectByBarcodeDetector(bitmap: ImageBitmap) {
  // @ts-ignore
  if (!('BarcodeDetector' in window)) return null;
  // @ts-ignore
  const detector = new window.BarcodeDetector({
    formats: ['code_128','code_39','ean_13','ean_8','upc_a','upc_e','itf','qr_code','pdf417'],
  });
  const results = await detector.detect(bitmap);
  if (!results?.length) return null;
  const best = results[0] as any;
  return { box: best.boundingBox as DOMRectReadOnly, rawValue: best.rawValue as string|undefined };
}

export async function extractBarcodeCropFromBlob(file: Blob) {
  const bitmap = await createImageBitmap(file);

  let cropped: string | null = null;
  let raw: string | undefined;

  try {
    const det = await detectByBarcodeDetector(bitmap);
    if (det) {
      cropped = drawCrop(bitmap, det.box as any);
      raw = det.rawValue;
    }
  } catch {/* ignore */}

  if (!cropped) {
    // 휴리스틱 박스: 하단 중앙부
    const w = bitmap.width, h = bitmap.height;
    const box = {
      x: Math.floor(w * 0.2),
      y: Math.floor(h * 0.6 - h * 0.125),
      width: Math.floor(w * 0.6),
      height: Math.floor(h * 0.25),
    };
    cropped = drawCrop(bitmap, box);
  }
  return { croppedDataUrl: cropped, rawValue: raw };
}
