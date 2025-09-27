import { spring } from './client';

// 공통 응답 래퍼 (서버 스펙)
type ApiRes<T> = {
  status: 'OK' | 'CREATED' | 'ERROR' | string;
  message: string;
  data: T;
};

// 공통: 정렬 모드
export type SortMode = 'LATEST' | 'PRICE_ASC' | 'EXPIRY_ASC' | 'RECOMMENDED';

// Trade/오승언/브랜드 조회  — GET /api/brands
type BrandResWire = {
  brand_id: number | string;
  name: string;
  image_url: string;
};

// 프론트 사용 모델(동일)
export type BrandWire = {
  id: number;
  name: string;
  logo_url: string;
};

export async function fetchBrands(): Promise<BrandWire[]> {
  const res = await spring.get<ApiRes<BrandResWire[]>>('/api/brands');
  if (String(res.data.status).toUpperCase() === 'ERROR') {
    throw new Error(res.data.message || '브랜드 목록 조회 실패');
  }

  const rows = Array.isArray(res.data.data) ? res.data.data : [];

  return rows
    .map((b): BrandWire | null => {
      const idNum = Number(b?.brand_id);
      if (!Number.isFinite(idNum)) return null;
      return {
        id: idNum,
        name: (b.name ?? '').trim(),
        logo_url: (b.image_url ?? '').trim(),
      };
    })
    .filter((x): x is BrandWire => x !== null);
}

// Trade/조수인/거래글 목록 (메인) — GET /api/posts
// Trade/조수인/브랜드별 목록 — GET /api/posts/brand/{brandId}
type PostListItemRes = {
  post_id: number;
  menu_image_url: string;
  menu_name: string;
  brand_name: string;
  menu_price: number;
  post_price: number;
  seller_user_id: number;
};
type PostBrandListItemRes = PostListItemRes & {
  // 브랜드별 목록에서만 제공 가능
  expires_at?: string;
};
type PostListRes<TItem> = {
  cursor?: string | null;
  items?: TItem[];
  item?: TItem[]; // 문서 오타(item) 대비
};

// 프론트 뷰모델 (통일)
export type PostListItem = {
  postId: number;
  menuImageUrl: string;
  menuName: string;
  brandName: string;
  menuPrice: number;
  postPrice: number;
  sellerUserId: number;

  /** 브랜드별 목록에서만 제공될 수 있음 */
  expiresAt?: string;
};

// Trade/조수인 — 메인 페이지 GET /api/posts
export async function fetchPosts(params?: {
  sortMode?: SortMode;
  cursor?: string | null;
  limit?: number;
}): Promise<{ cursor: string | null; items: PostListItem[] }> {
  const res = await spring.get<ApiRes<PostListRes<PostListItemRes>>>(
    '/api/posts',
    {
      params: {
        sortMode: params?.sortMode ?? 'LATEST',
        cursor: params?.cursor ?? undefined,
        limit: params?.limit ?? 10,
      },
    },
  );
  if (res.data.status === 'ERROR')
    throw new Error(res.data.message || '목록 조회 실패');

  const { cursor = null, items: _items, item: _item } = res.data.data ?? {};
  const items = (_items ?? _item ?? []) as PostListItemRes[];

  return {
    cursor,
    items: items.map(
      (it): PostListItem => ({
        postId: it.post_id,
        menuImageUrl: it.menu_image_url,
        menuName: it.menu_name,
        brandName: it.brand_name,
        menuPrice: it.menu_price,
        postPrice: it.post_price,
        sellerUserId: it.seller_user_id,
      }),
    ),
  };
}

// Trade/조수인 — 브랜드별 페이지 GET /api/posts/brand/{brandId}
export async function fetchPostsByBrand(
  brandId: number,
  params?: { sortMode?: SortMode; cursor?: string | null; limit?: number },
): Promise<{ cursor: string | null; items: PostListItem[] }> {
  const res = await spring.get<ApiRes<PostListRes<PostBrandListItemRes>>>(
    `/api/posts/brand/${brandId}`,
    {
      params: {
        sortMode: params?.sortMode ?? 'LATEST',
        cursor: params?.cursor ?? undefined,
        limit: params?.limit ?? 10,
      },
    },
  );
  if (res.data.status === 'ERROR')
    throw new Error(res.data.message || '브랜드별 목록 조회 실패');

  const { cursor = null, items: _items, item: _item } = res.data.data ?? {};
  const items = (_items ?? _item ?? []) as PostBrandListItemRes[];

  return {
    cursor,
    items: items.map(
      (it): PostListItem => ({
        postId: it.post_id,
        menuImageUrl: it.menu_image_url,
        menuName: it.menu_name,
        brandName: it.brand_name,
        menuPrice: it.menu_price,
        postPrice: it.post_price,
        sellerUserId: it.seller_user_id,
        expiresAt: it.expires_at,
      }),
    ),
  };
}

type RecommendationItemRes = {
  post_id: number;
  menu_id: number;
  menu_name: string;
  menu_description: string;
  brand_name: string;
  image_url: string;
  original_price: number;
  actual_price: number;
  discount_rate: number;
  expires_at: string;
  seller_name: string;
};

// Trade/추천순 — GET /api/recommendations?brandId=1&limit=10
export async function fetchRecommendationsByBrand(
  brandId: number,
  limit = 10,
): Promise<{ items: PostListItem[] }> {
  const res = await spring.get<
    ApiRes<{ cursor: string | null; items: RecommendationItemRes[] }>
  >(`/api/recommendations`, { params: { brandId, limit } });
  if (res.data.status === 'ERROR') {
    throw new Error(res.data.message || '추천순 조회 실패');
  }

  const items = res.data.data?.items ?? [];

  return {
    items: items.map((it): PostListItem => {
      return {
        postId: it.post_id,
        menuImageUrl: it.image_url,
        menuName: it.menu_name,
        brandName: it.brand_name,
        menuPrice: it.original_price,
        postPrice: it.actual_price,
        sellerUserId: 0,
        expiresAt: it.expires_at,
      };
    }),
  };
}

// Trade/조수인/거래글 상세 — GET /api/posts/{postId}
type OfferRes = { user_id: number; user_name: string; offered_price: number };

type PostDetailRes = {
  offers: OfferRes[] | null;
  seller_name: string;
  seller_user_id?: number; // 추가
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
  expires_at: string;
  total_offered_price: number;
};

export type PostDetailWire = {
  offers: OfferRes[];
  seller_name: string;
  seller_user_id?: number; // 추가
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
  expires_at: string;
  total_offered_price: number;
};

export async function fetchPostDetail(postId: number): Promise<PostDetailWire> {
  const res = await spring.get<ApiRes<PostDetailRes>>(`/api/posts/${postId}`);
  if (res.data.status === 'ERROR')
    throw new Error(res.data.message || '상세 조회 실패');
  const d = res.data.data;
  return {
    ...d,
    offers: Array.isArray(d.offers) ? d.offers : [],
    seller_user_id: d.seller_user_id,
  };
}

// Trade/조수인/거래글 수정 — PUT /api/posts/{postId}
export async function updatePostPrice(
  postId: number,
  price: number,
): Promise<void> {
  const res = await spring.put<ApiRes<null>>(`/api/posts/${postId}`, { price });
  if (res.data.status === 'ERROR')
    throw new Error(res.data.message || '거래글 수정 실패');
}

// Trade/조수인/거래글 삭제 — DELETE /api/post/{postId}
export async function deletePost(postId: number): Promise<void> {
  const res = await spring.delete<ApiRes<null>>(`/api/posts/${postId}`, {});
  if (res.data.status === 'ERROR')
    throw new Error(res.data.message || '거래글 삭제 실패');
}

// Trade/조수인/즉시구매 — POST /api/posts/{postId}/purchase/instance
export type PaymentMethod = 'BALANCE';

// 즉시구매 응답 모델
export type OrderWire = {
  payment_id: number;
  order_id: number;
  seller_user_id: number;
  buyer_user_id: number;
  final_price: number;
  status: 'APPROVED' | 'PENDING' | 'CANCELED' | string;
  type: 'INSTANT';
  created_at: string;
  post_id: number;
  menu_id: number;
};

export async function createOrder(
  postId: number,
  paymentMethod: PaymentMethod = 'BALANCE',
): Promise<void> {
  const res = await spring.post<ApiRes<null>>(
    `/api/payments/posts/${postId}/purchase/instance`,
    { paymentMethod },
    // 헤더 client.ts 전역 설정
  );
  if (String(res.data.status).toUpperCase() !== 'OK') {
    throw new Error(res.data.message || '즉시구매 실패');
  }
  // 반환값 없음
}

// Trade/조수인/찔러보기 — POST /api/payments/posts/{postId}/purchase/offer
type OfferStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | string;

export type PriceOfferWire = {
  id: number;
  post_id: number;
  buyer_user_id: number;
  offered_price: number;
  status: OfferStatus;
  created_at: string;
  expired_at: string;
};

export async function createFork(
  postId: number,
  offeredPrice: number,
): Promise<void> {
  const res = await spring.post<ApiRes<null>>(
    `/api/payments/posts/${postId}/purchase/offer`,
    {
      offer_price: offeredPrice,
    },
  );

  if (String(res.data.status).toUpperCase() !== 'OK') {
    throw new Error(res.data.message || '가격 찔러보기 생성 실패');
  }
}
