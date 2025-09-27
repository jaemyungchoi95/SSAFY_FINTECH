import { spring } from './client';

// 개인 보관함 / 오승언 / 내 기프티콘 목록 조회 / GET요청
// /api/gifticons
export type MyGifticonsWire = {
  gifticon_id: number;
  post_id: number | null; // 연동된 거래글 ID
  image_url: string;
  brand: string;
  title: string;
  expires_at: string;
};

export type GifticonStatus = 'available' | 'for_sale' | 'used';

type ApiResponse<T> = {
  status: string; // "OK" | "CREATED" | "ERROR" ...
  message: string;
  data: T;
};

type ApiEnvelope<T> = {
  status: 'OK' | 'CREATED' | 'ERROR' | string;
  message: string;
  data: T | null;
};

type UploadGifticonData = {
  gifticon_id: number; // 서버가 이렇게 내려줌
};


type GifticonsData = {
  cursor: string | null; // 다음 페이지 커서
  items: MyGifticonsWire[];
};

const serverStatusMap: Record<
  GifticonStatus,
  'AVAILABLE' | 'FOR_SALE' | 'USED'
> = {
  available: 'AVAILABLE',
  for_sale: 'FOR_SALE',
  used: 'USED',
};

export async function fetchMyGifticons(params: {
  status: GifticonStatus;
  cursor?: string | null;
  limit?: number;
}): Promise<{
  items: MyGifticonsWire[];
  nextCursor: string | null;
  hasMore: boolean;
}> {
  const { status, cursor, limit = 10 } = params;
  const res = await spring.get<ApiResponse<GifticonsData>>('/api/gifticons', {
    params: {
      status: serverStatusMap[status],
      limit,
      cursor: cursor ?? undefined,
    },
  });

  if (res.data.status !== 'OK') {
    throw new Error(res.data.message || 'fetchMyGifticons failed');
  }

  const { items, cursor: nextCursor } = res.data.data;
  return { items, nextCursor, hasMore: nextCursor != null };
}

// 개인 보관함 / 오승언 / 내 기프티콘 등록 / POST요청
// /api/gifticons
// export async function uploadGifticon(image: Blob) {
//   const fd = new FormData();
//   // 백엔드가 요구하는 필드명은 'file' 입니다.
//   fd.append('file', image, 'gifticon.jpg');

//   const res = await spring.post<ApiResponse<{}>>('/api/gifticons', fd);

//   if (res.data.status === 'CREATED' || res.data.status === 'OK') {
//     return true;
//   }

//   // 서버 오류 메시지 살려서 throw
//   throw new Error(res.data?.message ?? '기프티콘 등록 실패');
// }

/** 등록 성공 시 gifticon_id 반환하도록 수정 */
export async function uploadGifticon(image: Blob): Promise<number> {
  const fd = new FormData();
  fd.append('file', image, 'gifticon.jpg');

  const res = await spring.post<ApiEnvelope<UploadGifticonData>>('/api/gifticons', fd);

  // ✅ 정상일 때만 ok = true
  const ok = res.data?.status === 'OK' || res.data?.status === 'CREATED';
  if (!ok) {
    throw new Error(res.data?.message ?? '기프티콘 등록 실패');
  }

  const payload = res.data?.data;
  if (!payload || typeof payload.gifticon_id !== 'number') {
    throw new Error(`서버 응답에 gifticon_id가 없습니다.\nbody=${JSON.stringify(res.data)}`);
  }

  return payload.gifticon_id;
}

// 개인 보관함 / 오승언 / 내 기프티콘 개수 조회 / GET요청
// /api/gifticons/count
export type MyGifticonCountsWire = {
  available: number;
  for_sale: number;
  used: number;
};

type CountsResponse = {
  status: 'OK' | 'ERROR';
  message: string;
  data: MyGifticonCountsWire;
};

export async function fetchMyGifticonCounts(): Promise<MyGifticonCountsWire> {
  const res = await spring.get<CountsResponse>('/api/gifticons/count');
  if (res.data.status !== 'OK') {
    throw new Error(res.data.message || 'fetchMyGifticonCounts failed');
  }
  return res.data.data;
}

// 개인 보관함 / 오승언 / 기프티콘 사용 / POST요청
// /api/gifticons/use
type VoidDataResponse = {
  status: string;
  message: string;
  data: {};
};

export async function markGifticonUsed(gifticonId: number): Promise<void> {
  try {
    const res = await spring.post<VoidDataResponse>('/api/gifticons/use', null, {
      params: { gifticonId },
      // 필요시 headers: { 'Content-Type': 'application/json' },
    });
    if (res.data.status !== 'OK') {
      throw new Error(res.data.message || 'use API failed');
    }
  } catch (e: any) {
    // 서버가 POST를 안받고 GET만 받는 경우 대비(스웨거가 애매할 때 유용)
    if (e?.response?.status === 405) {
      const res = await spring.get<VoidDataResponse>('/api/gifticons/use', {
        params: { gifticonId },
      });
      if (res.data.status !== 'OK') {
        throw new Error(res.data.message || 'use API failed (GET fallback)');
      }
      return;
    }
    throw e;
  }
}

// 거래글 / 조수인 / 단일 거래글 조회(상세페이지) / GET 요청
// /api/posts/{post_id}
// 호정이가 만든 trade.ts에서 fetchPostDetail 요청을 끌어다 사용하는 것으로 변경

// export type SingleTradeDetailWire = {
//   post_id: number;
//   menu_image_url: string;
//   menu_name: string;
//   menu_description: string;
//   menu_price: number;
//   post_price: number;
//   people_count: number;
//   is_active: boolean;
//   created_at: string;
//   modified_at: string;
//   total_offered_price: number;
// };

// type TradeDetailResponse = {
//   status: 'OK' | 'ERROR';
//   message: string;
//   data: SingleTradeDetailWire | null;
// };

// export async function fetchSingleTradeDetail(
//   post_id: number,
// ): Promise<SingleTradeDetailWire> {
//   const res = await spring.get<TradeDetailResponse>(`/api/posts/${post_id}`);

//   if (res.data.status !== 'OK' || !res.data.data) {
//     throw new Error(res.data.message || 'fetchSingleTradeDetail failed');
//   }
//   return res.data.data;
// }
