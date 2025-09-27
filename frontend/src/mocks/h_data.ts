// 공통 타입/유틸
export type ApiRes<T> = { success: boolean; message: string; data: T };

import type {
  BrandWire,
  PostSummaryWire,
  PostDetailWire,
  ForkWire,
  OrderWire,
} from "@/api/trade";

import type { SearchPostWire } from "@/api/search";

export const ok = <T,>(data: T, message = "OK"): ApiRes<T> => ({
  success: true,
  message,
  data,
});
export const err = (message: string) => ({
  success: false,
  message,
  data: null as unknown as never,
});

// 시간 유틸
const nowIso = () => new Date().toISOString();

// Trade/오승언/브랜드 조회 / GET요청
// /api/brands
import Starbucks from "@/assets/brand/Starbucks.png";
import Twosome from "@/assets/brand/Twosome_Place.png";
import Paris from "@/assets/brand/Paris_Baguette.png";
import Baemin from "@/assets/brand/Delivery_Nation.png";
import CU from "@/assets/brand/CU.png";
import Mega from "@/assets/brand/MEGA.png";
import BR from "@/assets/brand/BR.png";


export const brands: BrandWire[] = [
  { id: 1, name: "스타벅스", logo_url: Starbucks },
  { id: 2, name: "투썸플레이스", logo_url: Twosome },
  { id: 3, name: "파리바게뜨", logo_url: Paris },
  { id: 4, name: "배달의 민족", logo_url: Baemin },
  { id: 5, name: "CU", logo_url: CU },
  { id: 6, name: "메가커피", logo_url: Mega },
  { id: 7, name: "베스킨라빈스", logo_url: BR },
  { id: 8, name: "배달의 민족", logo_url: Baemin },
];

export const brandsMock = brands;

// Trade/조수인/거래글 목록 조회 / GET요청
// /api/posts
type PostRecord = {
  post_id: number;
  brand_id: number;
  brand_name: string;
  menu_image_url: string;
  menu_name: string;
  menu_description: string;
  menu_price: number;
  post_price: number;
  people_count: number;
  is_active: boolean;
  created_at: string;
  modified_at: string;
  expire_at: string; 
  total_offered_price: number;
};

// 유효기간 생성 유틸
const daysFromNow = (d: number) => new Date(Date.now() + d*86400000).toISOString();

import Mega5000 from "@/assets/item/mega_5000.png";
import Americano from "@/assets/item/americano.png";
import Americano_Cake from "@/assets/item/americano_cake_starbucks.png"

export const postRecordsMock: PostRecord[] = [
  {
    post_id: 101,
    brand_id: 1,
    brand_name: "스타벅스",
    menu_image_url: Americano,
    menu_name: "아이스 아메리카노",
    menu_description: "시원한 에스프레소의 기본.",
    menu_price: 4500,
    post_price: 4000,
    people_count: 1,
    is_active: true,
    created_at: nowIso(),
    modified_at: nowIso(),
    expire_at: daysFromNow(30), 
    total_offered_price: 0,
  },
  // {
  //   post_id: 102,
  //   brand_id: 2,
  //   brand_name: "투썸플레이스",
  //   menu_image_url: Americano,
  //   menu_name: "카페 라떼",
  //   menu_description: "부드러운 우유 거품과 에스프레소.",
  //   menu_price: 4900,
  //   post_price: 4200,
  //   people_count: 2,
  //   is_active: true,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   expire_at: daysFromNow(30), 
  //   total_offered_price: 0,
  // },
  // {
  //   post_id: 103,
  //   brand_id: 1,
  //   brand_name: "스타벅스",
  //   menu_image_url: Americano,
  //   menu_name: "콜드브루",
  //   menu_description: "진한 콜드브루의 풍미.",
  //   menu_price: 5500,
  //   post_price: 4800,
  //   people_count: 3,
  //   is_active: false,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   expire_at: daysFromNow(30), 
  //   total_offered_price: 0,
  // },
  {
    post_id: 104,
    brand_id: 1,
    brand_name: "스타벅스",
    menu_image_url: Americano_Cake,
    menu_name: "가나슈 케이크 + 아메리카노",
    menu_description: "달콤한 가나슈 케이크와 시원한 아메리카노.",
    menu_price: 4200,
    post_price: 3500,
    people_count: 2,
    is_active: true,
    created_at: nowIso(),
    modified_at: nowIso(),
    expire_at: daysFromNow(30), 
    total_offered_price: 0,
  },
  {
    post_id: 105,
    brand_id: 6,
    brand_name: "메가커피",
    menu_image_url: Mega5000,
    menu_name: "5000원권",
    menu_description: "죠리퐁이 올라간 고소하고 달콤한 쉐이크.",
    menu_price: 3900,
    post_price: 3200,
    people_count: 1,
    is_active: true,
    created_at: nowIso(),
    modified_at: nowIso(),
    expire_at: daysFromNow(30), 
    total_offered_price: 0,
  },
  // {
  //   post_id: 107,
  //   brand_id: 1,
  //   brand_name: "스타벅스",
  //   menu_image_url: "https://s3.mock/menus/java_chip_frappuccino.jpg",
  //   menu_name: "자바 칩 프라푸치노",
  //   menu_description: "커피, 초콜릿, 자바칩의 환상적인 조화.",
  //   menu_price: 6300,
  //   post_price: 5500,
  //   people_count: 2,
  //   is_active: true,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   total_offered_price: 0,
  // },
  // {
  //   post_id: 108,
  //   brand_id: 2,
  //   brand_name: "투썸플레이스",
  //   menu_image_url: "https://s3.mock/menus/strawberry_peach_frappe.jpg",
  //   menu_name: "스트로베리 피치 프라페",
  //   menu_description: "딸기와 복숭아의 상큼한 만남.",
  //   menu_price: 5800,
  //   post_price: 5000,
  //   people_count: 1,
  //   is_active: false,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   total_offered_price: 0,
  // },
  // {
  //   post_id: 109,
  //   brand_id: 6,
  //   brand_name: "공차",
  //   menu_image_url: "https://s3.mock/menus/black_milk_tea.jpg",
  //   menu_name: "블랙 밀크티",
  //   menu_description: "공차의 베스트셀러, 쫀득한 펄과 함께.",
  //   menu_price: 4500,
  //   post_price: 4000,
  //   people_count: 3,
  //   is_active: true,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   total_offered_price: 0,
  // },
  // {
  //   post_id: 110,
  //   brand_id: 3,
  //   brand_name: "이디야커피",
  //   menu_image_url: "https://s3.mock/menus/toffee_nut_latte.jpg",
  //   menu_name: "토피 넛 라떼",
  //   menu_description: "달콤한 토피와 고소한 견과류의 풍미.",
  //   menu_price: 4500,
  //   post_price: 3800,
  //   people_count: 1,
  //   is_active: false,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   total_offered_price: 0,
  // },
  // {
  //   post_id: 111,
  //   brand_id: 4,
  //   brand_name: "메가커피",
  //   menu_image_url: "https://s3.mock/menus/cube_latte.jpg",
  //   menu_name: "큐브라떼",
  //   menu_description: "커피 얼음으로 끝까지 진하게 즐기는 라떼.",
  //   menu_price: 4200,
  //   post_price: 3700,
  //   people_count: 2,
  //   is_active: true,
  //   created_at: nowIso(),
  //   modified_at: nowIso(),
  //   total_offered_price: 0,
  // },
];

export const toSummary = (r: PostRecord): PostSummaryWire => ({
  post_id: r.post_id,
  brand_id: r.brand_id,
  brand_name: r.brand_name,
  menu_image_url: r.menu_image_url,
  menu_name: r.menu_name,
  menu_price: r.menu_price,
  post_price: r.post_price,
  created_at: r.created_at,
  expire_at: r.expire_at,                    
  discount_rate: r.menu_price > 0 ? (r.menu_price - r.post_price) / r.menu_price : 0,
});

export const toDetail = (r: PostRecord): PostDetailWire => ({
  post_id: r.post_id,
  menu_image_url: r.menu_image_url,
  menu_name: r.menu_name,
  menu_description: r.menu_description,
  menu_price: r.menu_price,
  post_price: r.post_price,
  people_count: r.people_count,
  is_active: r.is_active,
  created_at: r.created_at,
  modified_at: r.modified_at,
  expire_at: r.expire_at,     
  total_offered_price: r.total_offered_price,
});

export const getPostRecord = (postId: number) =>
  postRecordsMock.find((p) => p.post_id === postId);


// Trade/장준우/가격 찔러보기 생성 / POST요청
// /api/forks
let forkPk = 1;
export const forksStore: ForkWire[] = [];

export const makeFork = (postId: number, offeredPrice: number): ForkWire => {
  const created = new Date();
  const fork: ForkWire = {
    id: forkPk++,
    post_id: postId,
    buyer_user_id: 1, // 데모 사용자
    offered_price: offeredPrice,
    status: "PENDING",
    created_at: created.toISOString(),
    expired_at: new Date(created.getTime() + 24 * 60 * 60 * 1000).toISOString(),
  };
  forksStore.push(fork);

  const rec = getPostRecord(postId);
  if (rec) rec.total_offered_price += offeredPrice;

  return fork;
};


// Trade/조수인/주문 생성 / POST요청 
// /api/orders
let orderPk = 1;
export const ordersStore: OrderWire[] = [];

export const makeOrder = (postId: number, finalPrice: number): OrderWire => {
  const rec = getPostRecord(postId);
  if (!rec) {
    throw new Error(`post_id=${postId} not found`);
  }

  const order: OrderWire = {
    order_id: orderPk++,
    seller_user_id: 1,
    buyer_user_id: 2,
    final_price: finalPrice,
    status: "PENDING", // 필요시 "CANCELED"/"COMPLETED"로 시나리오별 생성
    type: "INSTANT",
    created_at: nowIso(),
    post_id: postId,
    menu_id: postId,      // 데모 매핑
    fork_id: null,        // 선택 필드: 필요 시 실제 fork_id 채워 넣기
  };
  ordersStore.push(order);
  return order;
};


// --------------------------------------------------------------------
// 검색 전용 변환기 (PostRecord → SearchPostWire)
// --------------------------------------------------------------------
export const toSearchPost = (r: PostRecord): SearchPostWire => ({
  id: r.post_id,
  menu: r.menu_name,
  brand: r.brand_name,
  image_url: r.menu_image_url,
  regular_price: r.menu_price,
  discount_price: r.post_price,
  discount_rate: r.menu_price > 0 ? Math.round(((r.menu_price - r.post_price) / r.menu_price) * 100) : 0,
});

// --------------------------------------------------------------------
// Cursor Encode/Decode 유틸 (createdAt + id 기반)
// --------------------------------------------------------------------
export function encodeCursor(createdAt: string, id: number): string {
  return btoa(`${createdAt},${id}`);
}

export function decodeCursor(cursor: string): { createdAt: string; id: number } | null {
  try {
    const [createdAt, idStr] = atob(cursor).split(",");
    return { createdAt, id: Number(idStr) };
  } catch {
    return null;
  }
}

// 메모리 초기화
export const resetMocks = () => {
  forksStore.length = 0;
  ordersStore.length = 0;
  forkPk = 1;
  orderPk = 1;
};
