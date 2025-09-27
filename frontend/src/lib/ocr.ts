// src/lib/ocr.ts
// 프론트 OCR 사용 여부 (기본 false)
const FE_OCR_ENABLED = import.meta.env.VITE_FE_OCR === 'true';

// 껍데기: FE_OCR을 쓰지 않을 땐 항상 빈 값 반환
export async function ocrBlob(_blob: Blob): Promise<string> {
  if (!FE_OCR_ENABLED) return '';
  // ↓ 실제로 켤 때만 동적 import (번들 용량 증가 방지)
  const { createWorker } = await import('tesseract.js');

  // ⚠ logger 넘기지 말기 (DataCloneError 방지)
  const worker = await createWorker();
  await worker.loadLanguage('kor+eng');
  await worker.initialize('kor+eng');

  const {
    data: { text },
  } = await worker.recognize(_blob);

  await worker.terminate();
  return text ?? '';
}

// 필요하면 그대로 사용
export function parseOCR(text: string) {
  const plain = text.replace(/\s+/g, ' ').trim();
  const barcode =
    (plain.match(/(?:\d[\s-]?){12,18}/g) || [])
      .map((s) => s.replace(/\D/g, ''))
      .find((s) => s.length >= 12 && s.length <= 18) || '';

  const d1 = plain.match(/\b(20\d{2})[.\-/ ]?(\d{1,2})[.\-/ ]?(\d{1,2})\b/);
  const d2 = plain.match(/\b(\d{2})[.\-/ ]?(\d{1,2})[.\-/ ]?(\d{1,2})\b/);
  let expires = '';
  if (d1) {
    const [, y, m, d] = d1;
    expires = `${y}-${m.padStart(2, '0')}-${d.padStart(2, '0')}`;
  } else if (d2) {
    let [, y, m, d] = d2;
    if (y.length === 2) y = '20' + y;
    expires = `${y}-${m.padStart(2, '0')}-${d.padStart(2, '0')}`;
  }

  const BRANDS = ['스타벅스','투썸플레이스','파리바게뜨','배달의 민족','CU','메가커피','베스킨라빈스'];
  const brand = BRANDS.find((b) => plain.includes(b)) || '';

  const productName = plain
    .split(/[ ]+/)
    .filter((w) => /[가-힣]{2,}/.test(w) && !BRANDS.includes(w))
    .slice(0, 3)
    .join(' ');

  return { brand, productName, barcode, expires };
}
