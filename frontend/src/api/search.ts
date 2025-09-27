import axios from "axios";

/** 공통 API Response 타입 */
export type ApiRes<T> = {
  status: "OK" | "CREATED" | "ERROR" | string;
  message: string;
  data: T;
};

/** (프론트 표준) Search 와이어 */
export type SearchPostWire = {
  id: number;
  menu: string;
  brand: string;
  image_url: string;
  regular_price: number;
  discount_price: number;
  discount_rate: number;
  expires_at?: string;
  seller_user_id?: number;
};

export type SearchPagingWire = {
  nextCursor?: string | null;
  hasNext: boolean;
};

export type SearchDataWire = {
  posts: SearchPostWire[];
  paging: SearchPagingWire;
};

export type SearchQuery = {
  keyword: string;
  cursor?: string | null;
  signal?: AbortSignal;
};

/* ===== 서버 응답 원형 (그대로 매핑) ===== */
type ServerSearchItem = {
  post_id: number;
  menu_image_url: string;
  menu_name: string;
  brand_name: string;
  menu_price: number; // 정상가
  post_price: number; // 판매가
  expires_at: string;
  seller_user_id: number;
};

type ServerSearchData = {
  cursor: string | null;
  items: ServerSearchItem[];
};

/* ===== 공용 언랩 ===== */
function unwrap<T>(payload: ApiRes<T>): T {
  if (payload.status !== "OK" && payload.status !== "CREATED") {
    throw new Error(payload.message || "API 요청 실패");
  }
  return payload.data;
}

/* ===== 유틸 ===== */
function calcDiscountRate(regular: number, sale: number) {
  if (!Number.isFinite(regular) || regular <= 0) return 0;
  return Math.round((1 - sale / regular) * 100);
}

function mapItem(i: ServerSearchItem): SearchPostWire {
  const regular = i.menu_price;
  const sale = i.post_price;
  return {
    id: i.post_id,
    menu: i.menu_name,
    brand: i.brand_name,
    image_url: i.menu_image_url,
    regular_price: regular,
    discount_price: sale,
    discount_rate: calcDiscountRate(regular, sale),
    expires_at: i.expires_at,
    seller_user_id: i.seller_user_id,
  };
}

/* ===== API ===== */
/**
 * 검색 결과 조회 (커서 기반 페이지네이션)
 * - 첫 페이지: fetchSearchPosts({ keyword })
 * - 다음 페이지: fetchSearchPosts({ keyword, cursor })
 */
export async function fetchSearchPosts(params: SearchQuery): Promise<SearchDataWire> {
  const { keyword, cursor, signal } = params;

  const res = await axios.get<ApiRes<ServerSearchData>>("/api/search", {
    params: { keyword, ...(cursor ? { cursor } : {}) },
    signal,
  });

  const server = unwrap<ServerSearchData>(res.data);

  const posts = (server.items ?? []).map(mapItem);
  const nextCursor = server.cursor ?? null;

  return {
    posts,
    paging: {
      nextCursor,
      hasNext: Boolean(nextCursor),
    },
  };
}

/** 다음 페이지 편의 함수 */
export async function fetchSearchNext(
  keyword: string,
  cursor: string,
  signal?: AbortSignal
) {
  return fetchSearchPosts({ keyword, cursor, signal });
}