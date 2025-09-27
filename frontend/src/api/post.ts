import { spring } from './client';

type ApiRes<T> = {
  status: 'OK' | 'ERROR' | 'CREATED';
  message: string;
  data: T;
};

// Trade/조수인/거래글 등록 / POST요청
// /api/posts
export type CreatePostBody = {
  gifticon_id: number; // 개인 보관함 기프티콘 ID
  price: number; // 소수점 없는 판매가
};

export type PostWire = {
  post_id: number;
  menu_image_url: string;
  menu_name: string;
  menu_description: string;
  menu_price: number;
  post_price: number;
  people_count: number;
  is_active: boolean;
  created_at: string;
  modified_at: string;
  total_offered_price: number;
};

// Trade/오승언/ai 가격 추천 / GET 요청
// api/menus/recommend-price
export type AIRecommendyWire = {
  recommend_price: number;
};

// Chart/오승언/메뉴별 평균 판매가 조회 / GET 요청
// /api/menus/price-history
export type PriceHistoryItemWire = {
  date: string;
  average_price: number;
};

export type MenuPriceHistoryWire = {
  today_average_price: number;
  history: PriceHistoryItemWire[];
};

// Trade/조수인/거래글 등록 / POST요청
// /api/posts
export async function createPost(body: CreatePostBody): Promise<PostWire> {
  const res = await spring.post<ApiRes<PostWire>>('/api/posts', body);
  if (res.data.status !== 'CREATED' && res.data.status !== 'OK')
    throw new Error(res.data.message);
  return res.data.data;
}

// Trade/오승언/ai 가격 추천 / GET 요청
// api/menus/recommend-price
export async function fetchAIRecommend(
  gifticonId: number,
): Promise<AIRecommendyWire> {
  const res = await spring.get<ApiRes<AIRecommendyWire>>(
    '/api/menus/recommend-price',
    {
      params: { gifticonId },
    },
  );

  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}

// Chart/오승언/메뉴별 평균 판매가 조회 / GET 요청
// /api/menus/price-history
export async function fetchMenuPriceHistory(
  gifticonId: number,
): Promise<MenuPriceHistoryWire> {
  const res = await spring.get<ApiRes<MenuPriceHistoryWire>>(
    '/api/menus/price-history',
    {
      params: { gifticonId },
    },
  );
  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}

export function toChartSeries(
  history: { date: string; average_price: number }[],
) {
  return history
    .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime()) // 오래된 순 정렬
    .map((h) => {
      const day = new Date(h.date).getDate(); // 날짜에서 일(day)만 추출
      return {
        date: `${day}일`,
        value: h.average_price,
      };
    });
}
