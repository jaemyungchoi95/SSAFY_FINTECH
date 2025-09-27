// utils/money.ts
export function parseKRWFromTitle(title: string): number | undefined {
  if (!title) return undefined;

  // 공백 정규화: 모두 제거(X) → 다중 공백을 하나로, 앞뒤 trim
  const t = title.replace(/\s+/g, ' ').trim();

  // 후보들을 모아서 "가장 오른쪽" 매치를 선택
  type Cand = { idx: number; val: number };

  const cands: Cand[] = [];

  // 1) 한글 단위: "1만 5천원", "5천원", "3만5천원권", "2만 원" 등
  const hangulRe =
    /(?:(\d+)\s*만)?\s*(?:(\d+)\s*천)?\s*(?:(\d+)\s*백)?\s*(?:(\d+)\s*십)?\s*(\d+)?\s*원(?:권)?/g;

  for (const m of t.matchAll(hangulRe)) {
    const [, man, cheon, baek, sip, il] = m;
    const val =
      (man ? parseInt(man, 10) * 10000 : 0) +
      (cheon ? parseInt(cheon, 10) * 1000 : 0) +
      (baek ? parseInt(baek, 10) * 100 : 0) +
      (sip ? parseInt(sip, 10) * 10 : 0) +
      (il ? parseInt(il, 10) : 0);

    if (val > 0) cands.push({ idx: m.index ?? 0, val });
  }

  // 2) 숫자 금액: "12,000원", "12000원", "12000원권"
  const numRe = /(\d{1,3}(?:,\d{3})*|\d+)\s*원(?:권)?/g;
  for (const m of t.matchAll(numRe)) {
    const raw = m[1].replace(/,/g, '');
    const n = parseInt(raw, 10);
    if (Number.isFinite(n) && n > 0) cands.push({ idx: m.index ?? 0, val: n });
  }

  if (!cands.length) return undefined;

  // 가장 오른쪽(문자열 내 뒤쪽) 매치를 사용
  cands.sort((a, b) => a.idx - b.idx);
  return cands[cands.length - 1].val;
}

export const isAmountCoupon = (title: string) =>
  parseKRWFromTitle(title) != null;
