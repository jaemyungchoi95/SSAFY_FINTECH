import { spring } from './client';

type ApiRes<T> = { status: 'OK' | 'ERROR'; message: string; data: T };

// Map/오승언/내가 가진 기프티콘 브랜드 목록 조회 / GET 요청
// /api/brands/me
export type BrandNameWire = {
  brand_id: number;
  name: string;
};

export async function fetchBrandName(): Promise<BrandNameWire[]> {
  const res = await spring.get<ApiRes<BrandNameWire[]>>('/api/brands/me', {});
  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}

// Map/오승언/특정 브랜드의 내가 가진 기프티콘 목록 조회 / GET 요청
// /api/gifticons/brand
export type MyGifticonsWire = {
  gifticon_id: number;
  post_id: null;
  image_url: string;
  brand: string;
  title: string;
  expires_at: string;
};

export async function fetchMyGifticonsByBrand(
  brand: string,
): Promise<MyGifticonsWire[]> {
  const res = await spring.get<ApiRes<MyGifticonsWire[]>>(
    '/api/gifticons/brand',
    {
      params: { brand },
    },
  );
  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}
