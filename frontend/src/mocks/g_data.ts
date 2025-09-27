import { myGifticonsMock, type GifticonApiItem } from './data';
import type { PostWire, MenuPriceHistoryWire } from '@/api/post';
import type { BrandNameWire, MyGifticonsWire } from '@/api/map';
import type { UserDataWire, OfferWire, MyOffersPageWire } from '@/api/mypage';
import americano from '@/assets/item/americano.png';

type UserRecord = {
  user_id: number;
  nickname: string;
};

export type PostRecord = {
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
  total_offered_price: number;
};

const nowIso = () => new Date().toISOString();

// 데모 유저/기프티콘 저장소
export const usersStore: UserRecord[] = [{ user_id: 1, nickname: '응가' }];
export const postRecordsRef: PostRecord[] = [];
let postPk = 2000;

// 인증 유저 확인
export const resolveUserFromAuth = (
  authHeader: string | null,
): UserRecord | null => {
  if (!authHeader) return null;
  return usersStore.find((u) => u.user_id === 1) ?? null;
};

export const toWire = (rec: PostRecord): PostWire => ({
  post_id: rec.post_id,
  menu_image_url: rec.menu_image_url,
  menu_name: rec.menu_name,
  menu_description: rec.menu_description,
  menu_price: rec.menu_price,
  post_price: rec.post_price,
  people_count: rec.people_count,
  is_active: rec.is_active,
  created_at: rec.created_at,
  modified_at: rec.modified_at,
  total_offered_price: rec.total_offered_price,
});

// gifticon → post 생성
export const makePostFromGifticon = (
  userId: number,
  gifticonId: number,
  postPrice: number,
): PostWire => {
  // 사용자 조회
  const user = usersStore.find((u) => u.user_id === userId);
  if (!user) throw new Error('사용자를 찾을 수 없습니다.');

  // 기프티콘 조회
  const gifticon: GifticonApiItem | undefined = myGifticonsMock.available.find(
    (g) => g.id === gifticonId,
  );
  if (!gifticon) throw new Error('기프티콘을 찾을 수 없습니다.');

  // 거래글 등록
  const createdAt = nowIso();
  const record: PostRecord = {
    post_id: ++postPk,
    brand_id: gifticon.brand_id,
    brand_name: gifticon.brand_name,
    menu_image_url: gifticon.image_url,
    menu_name: gifticon.title,
    menu_description: gifticon.description ?? '',
    menu_price: gifticon.price,
    post_price: postPrice,
    people_count: 1,
    is_active: true,
    created_at: createdAt,
    modified_at: createdAt,
    total_offered_price: 0,
  };

  postRecordsRef.push(record);
  return toWire(record);
};

// 차트
export const menuPriceHistoryMock: MenuPriceHistoryWire = {
  today_average_price: 3750,
  ai_recommend_price: 3600,
  history: [
    { date: '2025-09-04', average_price: 3860 },
    { date: '2025-09-05', average_price: 3800 },
    { date: '2025-09-06', average_price: 3600 },
    { date: '2025-09-07', average_price: 3750 },
    { date: '2025-09-08', average_price: 3650 },
    { date: '2025-09-09', average_price: 3420 },
    { date: '2025-09-10', average_price: 3800 },
  ],
};

//------지도-------

// 지도(브랜드 이름)
export const brandNameMock: BrandNameWire[] = [
  {
    brand_id: 1,
    brand: '스타벅스',
  },
  {
    brand_id: 2,
    brand: 'bhc',
  },
  {
    brand_id: 3,
    brand: '투썸플레이스',
  },
];

// 자도(브랜드 별 기프티콘)
export const myGifticonsByBrandMock: MyGifticonsWire[] = [
  {
    id: 1,
    post_id: null,
    image_url: 's3://giftom/americano.jpg',
    brand: '스타벅스',
    title: '아메리카노 2잔',
    expires_at: '2025-09-11',
  },
  {
    id: 2,
    post_id: null,
    image_url: 's3://giftom/americano.jpg',
    brand: '스타벅스',
    title: '아메리카노 2잔',
    expires_at: '2025-09-11',
  },
];

//------마이페이지-------
export const userDataMock: UserDataWire = {
  user_id: 1,
  name: '조수인',
  email: 'chosuin0826@naver.com',
  balance: 30000,
  created_at: '2024-01-15T10:30:00',
};

export const forkMock: OfferWire[] = [
  {
    post_id: 1,
    fork_id: 456,
    post_title: '스타벅스 아메리카노',
    offer_price: 3000,
    original_price: 4500,
    status: 'PENDING',
    created_at: '2025-01-15T10:30:00',
    brand_name: '스타벅스',
    s3_image_url: americano,
  },
  {
    post_id: 2,
    fork_id: 457,
    post_title: '투썸플레이스 케이크',
    offer_price: 25000,
    original_price: 30000,
    status: 'APPROVED',
    created_at: '2025-01-14T15:20:00',
    brand_name: '투썸플레이스',
    s3_image_url: americano,
  },
  {
    post_id: 3,
    fork_id: 458,
    post_title: '이디야 콜드브루',
    offer_price: 3500,
    original_price: 4800,
    status: 'REJECTED',
    created_at: '2025-01-13T09:10:00',
    brand_name: '이디야',
    s3_image_url: americano,
  },
  {
    post_id: 4,
    fork_id: 459,
    post_title: '메가커피 라떼',
    offer_price: 2800,
    original_price: 4000,
    status: 'PENDING',
    created_at: '2025-01-12T18:00:00',
    brand_name: '메가커피',
    s3_image_url: americano,
  },
  {
    post_id: 5,
    fork_id: 460,
    post_title: '파리바게뜨 바게뜨빵',
    offer_price: 4500,
    original_price: 5500,
    status: 'APPROVED',
    created_at: '2025-01-11T11:45:00',
    brand_name: '파리바게뜨',
    s3_image_url: americano,
  },
  {
    post_id: 6,
    fork_id: 461,
    post_title: '던킨도너츠 세트',
    offer_price: 7000,
    original_price: 9000,
    status: 'PENDING',
    created_at: '2025-01-10T14:00:00',
    brand_name: '던킨',
    s3_image_url: americano,
  },
  {
    post_id: 7,
    fork_id: 462,
    post_title: '롯데리아 불고기버거 세트',
    offer_price: 5500,
    original_price: 6500,
    status: 'APPROVED',
    created_at: '2025-01-09T13:30:00',
    brand_name: '롯데리아',
    s3_image_url: americano,
  },
  {
    post_id: 8,
    fork_id: 463,
    post_title: '버거킹 와퍼세트',
    offer_price: 6000,
    original_price: 7500,
    status: 'REJECTED',
    created_at: '2025-01-08T17:40:00',
    brand_name: '버거킹',
    s3_image_url: americano,
  },
  {
    post_id: 9,
    fork_id: 464,
    post_title: '맥도날드 빅맥세트',
    offer_price: 5200,
    original_price: 6800,
    status: 'PENDING',
    created_at: '2025-01-07T10:10:00',
    brand_name: '맥도날드',
    s3_image_url: americano,
  },
  {
    post_id: 10,
    fork_id: 465,
    post_title: 'BHC 치킨세트',
    offer_price: 15000,
    original_price: 20000,
    status: 'APPROVED',
    created_at: '2025-01-06T20:00:00',
    brand_name: 'BHC',
    s3_image_url: americano,
  },
  {
    post_id: 11,
    fork_id: 466,
    post_title: '교촌치킨 허니콤보',
    offer_price: 16000,
    original_price: 21000,
    status: 'PENDING',
    created_at: '2025-01-05T21:00:00',
    brand_name: '교촌치킨',
    s3_image_url: americano,
  },
  {
    post_id: 12,
    fork_id: 467,
    post_title: 'BBQ 황금올리브',
    offer_price: 17000,
    original_price: 22000,
    status: 'REJECTED',
    created_at: '2025-01-04T19:30:00',
    brand_name: 'BBQ',
    s3_image_url: americano,
  },
  {
    post_id: 13,
    fork_id: 468,
    post_title: 'GS25 도시락',
    offer_price: 4000,
    original_price: 5000,
    status: 'APPROVED',
    created_at: '2025-01-03T12:15:00',
    brand_name: 'GS25',
    s3_image_url: americano,
  },
  {
    post_id: 14,
    fork_id: 469,
    post_title: 'CU 편의점 커피',
    offer_price: 1500,
    original_price: 2000,
    status: 'PENDING',
    created_at: '2025-01-02T08:45:00',
    brand_name: 'CU',
    s3_image_url: americano,
  },
  {
    post_id: 15,
    fork_id: 470,
    post_title: '세븐일레븐 샌드위치',
    offer_price: 2200,
    original_price: 3000,
    status: 'APPROVED',
    created_at: '2025-01-01T09:20:00',
    brand_name: '세븐일레븐',
    s3_image_url: americano,
  },
];

export const myOffersPageMock: MyOffersPageWire = {
  cursor: null,
  items: forkMock,
};
