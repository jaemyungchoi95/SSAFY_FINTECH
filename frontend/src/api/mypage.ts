import { spring } from './client';

type ApiRes<T> = { status: 'OK' | 'ERROR'; message: string; data: T };

// 마이페이지/사용자 정보 조회 / GET요청
// /api/users/me
export type UserDataWire = {
  user_id: number;
  name: string;
  email: string;
  balance: number;
  created_at: string;
};

// 마이페이지/사용자별 가격 찔러보기 목록 조회 / GET요청
// /api/payments/my-offers?
export type OfferWire = {
  post_id: number;
  fork_id: number;
  post_title: string;
  offer_price: number;
  original_price: number;
  status: string;
  created_at: string;
  brand_name: string;
  s3_image_url: string;
};

export type MyOffersPageWire = {
  cursor: string | null;
  items: OfferWire[];
};

// 마이페이지/사용자 정보 조회 / GET요청
// /api/users/me
export async function fetchUserData(): Promise<UserDataWire> {
  const res = await spring.get<ApiRes<UserDataWire>>(`/api/users/me`);
  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}

// 마이페이지/사용자 로그아웃 / POST요청
// /api/users/logout
export async function logoutUser(): Promise<object> {
  const res = await spring.post<ApiRes<object>>('/api/users/logout');
  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}

// 마이페이지/사용자 탈퇴 / DELETE요청
// /api/users/me
export async function deleteUser(): Promise<object> {
  const res = await spring.delete<ApiRes<object>>('/api/users/me');
  if (res.data.status !== 'OK') throw new Error(res.data.message);
  return res.data.data;
}

// 사용자별 가격 찔러보기 목록 조회 / GET요청
// /api/payments/my-offers?
export async function fetchMyOffers(params?: {
  cursor?: string;
  limit?: number;
}): Promise<MyOffersPageWire> {
  const res = await spring.get<ApiRes<MyOffersPageWire>>(
    '/api/payments/my-offers',
    {
      params: {
        cursor: params?.cursor,
        limit: params?.limit ?? 10,
      },
    },
  );

  if (res.data.status !== 'OK') {
    throw new Error(res.data.message);
  }
  console.log(res.data.data);
  return res.data.data;
}
