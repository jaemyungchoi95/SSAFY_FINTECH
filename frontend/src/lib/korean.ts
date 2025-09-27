import Hangul from 'hangul-js';

export function chosung(s: string) {
  // Hangul.d(s, true)는 [ 'ㅅ','ㅏ','ㄹ','ㅏ','ㅁ' ] 이런 식으로 분리해줌
  return Hangul.d(s, true)
    .map((jamo) => (Array.isArray(jamo) ? jamo[0] : jamo)) // 각 글자의 초성만 추출
    .join("");
}

export const norm = (s: string) => s.toLowerCase().replace(/\s+/g, "");
