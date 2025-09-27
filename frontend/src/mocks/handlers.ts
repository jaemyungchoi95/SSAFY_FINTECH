import { http, HttpResponse } from 'msw';
import {
  ok,
  err,
  brandsMock,
  postRecordsMock,
  toSummary,
  toDetail,
  makeFork,
  makeOrder,
  toSearchPost,
  encodeCursor,
  decodeCursor,
} from '@/mocks/h_data';
import {
  makePostFromGifticon,
  resolveUserFromAuth,
  menuPriceHistoryMock,
  brandNameMock,
  myGifticonsByBrandMock,
  userDataMock,
  myOffersPageMock,
} from './g_data';
import {
  testMock,
  paramTestMock,
  myGifticonsMock,
  gifticonTotalCountMock,
  notificationsMock,
} from './data';

// MyGifticion 무한스크롤 페이지네이션 관련 코드 시작
type Status = 'available' | 'for_sale' | 'used';

// 커서 토큰이 어떤 위치를 가리키는지 저장
type TokenState = { status: Status; index: number };
const tokenStore = new Map<string, TokenState>();

const makeToken = (s: Status, index: number) => {
  const t =
    (globalThis.crypto as any)?.randomUUID?.() ??
    `t_${Math.random().toString(36).slice(2)}_${Date.now()}`;
  tokenStore.set(t, { status: s, index });
  return t;
};

// MyGifticion 무한스크롤 페이지네이션 관련 코드 끝

export const handlers = [
  //1. 테스트 핸들러
  http.get('/api/test', () => {
    return HttpResponse.json({
      success: true,
      message: '요청 성공!',
      data: testMock,
    });
  }),

  // 2) 파라미터 테스트
  http.get('/api/test/:id', ({ params }) => {
    const idStr = params.id as string | undefined;
    const idNum = idStr ? Number(idStr) : NaN;

    if (Number.isNaN(idNum)) {
      return HttpResponse.json(
        { success: false, message: '잘못된 id 파라미터', data: null },
        { status: 400 },
      );
    }

    const paramData = paramTestMock.find((item) => item.id === idNum);

    if (!paramData) {
      return HttpResponse.json(
        { success: false, message: '데이터를 찾을 수 없습니다.', data: null },
        { status: 404 },
      );
    }

    return HttpResponse.json({
      success: true,
      message: '요청 성공!',
      data: paramData,
    });
  }),

  // 개인 보관함 / 오승언 / 내 기프티콘 목록 조회 / GET요청
  // /api/gifticons
  http.get(`/api/gifticons`, ({ request }) => {
    const url = new URL(request.url);

    const status = (url.searchParams.get('status') ?? 'available') as Status;
    const limit = Number(url.searchParams.get('limit') ?? '10');
    const cursor = url.searchParams.get('cursor');

    const base = myGifticonsMock[status] ?? [];

    let startIndex = 0;

    if (cursor) {
      const st = tokenStore.get(cursor);
      if (!st || st.status !== status) {
        return HttpResponse.json(
          { status: 'ERROR', message: 'Invalid cursor', data: null },
          { status: 400 },
        );
      }
      startIndex = st.index;
    }

    const items = base.slice(startIndex, startIndex + limit);
    console.log(
      '[MSW]',
      status,
      { cursor, startIndex, limit },
      '→ ids:',
      items.map((i) => i.id),
    );
    const nextIndex = startIndex + items.length;
    const nextCursor =
      nextIndex < base.length ? makeToken(status, nextIndex) : null;

    return HttpResponse.json({
      status: 'OK',
      message: '기프티콘 목록 조회에 성공하였습니다.',
      data: { items, cursor: nextCursor }, // ← 응답 스키마: items + cursor
    });
  }),

  // 개인 보관함 / 오승언 / 내 기프티콘 개수 조회 / GET요청
  // /api/gifticons/count
  http.get('/api/gifticons/count', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '전체 기프티콘 개수 조회에 성공했습니다.',
      data: gifticonTotalCountMock,
    });
  }),

  // 알림 / 장준우 / 알림 목록 조회 / GET요청
  // /api/notifications
  http.get('/api/notifications', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '알림 목록 조회 성공',
      data: notificationsMock, // satisfies NotificationWire[]
    });
  }),

  // 가격 찔러보기/장준우/가격 찔러보기 수락, 거절 개발 예정 (스켈레톤임)
  http.post('/api/notifications/:id/:action', ({ params }) => {
    // action: 'accept' | 'reject' 등
    return HttpResponse.json({
      status: 'OK',
      message: String(params.action),
      data: null,
    });
  }),

  // ──────────────────────────────────────────────
  // 검색 / 장준우  / GET요청
  // /api/search?keyword=...&cursor=BASE64(createdAt,id)
  http.get('/api/search', ({ request }) => {
    const url = new URL(request.url);
    const keyword = (url.searchParams.get('keyword') || '').trim();
    const cursor = url.searchParams.get('cursor') || null;

    // 테스트 편의: pageSize 쿼리 지원 (없으면 10)
    const pageSize = Number(url.searchParams.get('pageSize') || '10');

    if (!keyword) {
      return HttpResponse.json(err('keyword 파라미터가 필요합니다.'), {
        status: 400,
      });
    }

    // 1) 키워드 필터 (메뉴명/브랜드명)
    const q = keyword.toLowerCase();
    const filtered = postRecordsMock.filter(
      (r) =>
        r.menu_name.toLowerCase().includes(q) ||
        r.brand_name.toLowerCase().includes(q),
    );

    // 2) 정렬: created_at desc, post_id desc
    const sorted = [...filtered].sort((a, b) => {
      if (a.created_at === b.created_at) return b.post_id - a.post_id;
      return a.created_at < b.created_at ? 1 : -1;
    });

    // 3) 커서 해석 → 시작 인덱스
    let start = 0;
    if (cursor) {
      const cur = decodeCursor(cursor);
      if (!cur) {
        return HttpResponse.json(err('잘못된 cursor 값입니다.'), {
          status: 400,
        });
      }
      const idx = sorted.findIndex(
        (r) => r.created_at === cur.createdAt && r.post_id === cur.id,
      );
      start = idx >= 0 ? idx + 1 : 0;
    }

    // 4) 페이지 슬라이스
    const page = sorted.slice(start, start + pageSize);

    // 5) nextCursor / hasNext
    const last = page[page.length - 1] || null;
    const hasNext = start + page.length < sorted.length;
    const nextCursor = last
      ? encodeCursor(last.created_at, last.post_id)
      : null;

    // 6) 응답 (success 포맷) — search.ts의 unwrap이 status/success 모두 지원
    return HttpResponse.json(
      ok(
        {
          posts: page.map(toSearchPost),
          paging: { nextCursor, hasNext },
        },
        '검색 결과 조회에 성공하였습니다.',
      ),
    );
  }),

  // Trade/오승언/브랜드 조회 / GET요청
  // /api/brands
  http.get('/api/brands', async () => {
    return HttpResponse.json(ok(brandsMock, '브랜드 목록 조회 성공'));
  }),

  // Trade/조수인/거래글 목록 조회 / GET요청
  // /api/posts
  http.get('/api/posts', async () => {
    const items = postRecordsMock.map(toSummary);
    return HttpResponse.json(ok({ items }, '거래글 목록 조회 성공'));
  }),

  // Trade/조수인/브랜드별 거래글 조회 / GET요청
  // /api/posts/brand/:brandId
  http.get('/api/posts/brand/:brandId', async ({ params }) => {
    const brandId = Number(params.brandId);
    if (!Number.isFinite(brandId)) {
      return HttpResponse.json(err('잘못된 brandId'), { status: 400 });
    }
    const items = postRecordsMock
      .filter((p) => p.brand_id === brandId)
      .map(toSummary);

    return HttpResponse.json(ok({ items }, '브랜드별 거래글 조회 성공'));
  }),

  // Trade/조수인/거래글 상세 조회 / GET요청
  // /api/posts/:postId
  http.get('/api/posts/:postId', async ({ params }) => {
    const postId = Number(params.postId);
    if (!Number.isFinite(postId)) {
      return HttpResponse.json(err('잘못된 postId'), { status: 400 });
    }
    const rec = postRecordsMock.find((p) => p.post_id === postId);
    if (!rec) {
      return HttpResponse.json(err('해당 게시글이 없습니다.'), { status: 404 });
    }
    return HttpResponse.json(ok(toDetail(rec), '거래글 상세 조회 성공'));
  }),

  // Trade/장준우/가격 찔러보기 생성 / POST요청
  // /api/forks
  http.post('/api/forks', async ({ request }) => {
    const body = await request.json().catch(() => ({}) as any);
    const { post_id, offered_price } = body ?? {};

    if (!Number.isFinite(post_id) || !Number.isFinite(offered_price)) {
      return HttpResponse.json(err('post_id, offered_price가 필요합니다.'), {
        status: 400,
      });
    }

    const rec = postRecordsMock.find((p) => p.post_id === Number(post_id));
    if (!rec) {
      return HttpResponse.json(err('존재하지 않는 post_id 입니다.'), {
        status: 404,
      });
    }

    const fork = makeFork(Number(post_id), Number(offered_price));
    return HttpResponse.json(ok(fork, '가격 찔러보기 생성 성공'));
  }),

  // Trade/조수인/주문 생성 / POST요청
  // /api/orders
  http.post('/api/orders', async ({ request }) => {
    const body = await request.json().catch(() => ({}) as any);
    const { post_id, final_price } = body ?? {};

    if (!Number.isFinite(post_id) || !Number.isFinite(final_price)) {
      return HttpResponse.json(err('post_id, final_price가 필요합니다.'), {
        status: 400,
      });
    }

    const order = makeOrder(Number(post_id), Number(final_price));
    return HttpResponse.json(ok(order, '주문 생성에 성공하였습니다.'));
  }),

  // Trade/조수인/거래글 등록 / POST요청
  // /api/posts
  http.post('/api/posts', async ({ request }) => {
    const authHeader = request.headers.get('Authorization');
    const user = resolveUserFromAuth(authHeader);

    if (!user) {
      return HttpResponse.json(
        { status: 401, message: '인증이 필요합니다.', data: null },
        { status: 401 },
      );
    }

    const body = await request.json().catch(() => ({}) as any);
    const { gifticon_id, price } = body ?? {};

    if (!Number.isFinite(gifticon_id) || !Number.isFinite(price)) {
      return HttpResponse.json(
        {
          status: 400,
          message: 'gifticon_id와 price가 필요합니다.',
          data: null,
        },
        { status: 400 },
      );
    }

    try {
      const post = makePostFromGifticon(
        user.user_id,
        Number(gifticon_id),
        Number(price),
      );
      return HttpResponse.json(
        { status: 201, message: '거래글 등록에 성공하였습니다.', data: post },
        { status: 201 },
      );
    } catch (error) {
      const message =
        error instanceof Error ? error.message : '거래글 등록에 실패했습니다.';
      return HttpResponse.json(
        { status: 400, message, data: null },
        { status: 400 },
      );
    }
  }),

  // Chart/오승언/메뉴별 평균 판매가 조회 / GET 요청
  // /api/menus/price-history
  http.get('/api/menus/price-history', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '가격 기록 조회 성공',
      data: menuPriceHistoryMock,
    });
  }),

  // Map/오승언/내가 가진 기프티콘 브랜드 목록 조회 / GET 요청
  // /api/brands/me
  http.get('/api/brands/me', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '나의 기프티콘 브랜드 목록 조회에 성공하였습니다.',
      data: brandNameMock,
    });
  }),

  // Map/오승언/특정 브랜드의 내가 가진 기프티콘 목록 조회 / GET 요청
  // /api/gifticons/brand
  http.get('/api/gifticons/brand', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '특정 브랜드의 내가 가진 기프티콘 목록 조회에 성공하였습니다.',
      data: myGifticonsByBrandMock,
    });
  }),

  // 마이페이지/사용자 정보 조회 / GET요청
  // /api/users/me
  http.get('/api/users/me', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '사용자 잔액 조회에 성공하였습니다.',
      data: userDataMock,
    });
  }),

  // 마이페이지/사용자 로그아웃 / POST요청
  // /api/auth/logout
  http.post('/api/auth/logout', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '로그아웃 되었습니다.',
      data: null,
    });
  }),

  // 마이페이지/사용자 탈퇴 / DELETE요청
  // /api/auth/account
  http.delete('/api/auth/account', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '회원탈퇴에 성공하였습니다.',
      data: null,
    });
  }),

  // 사용자별 가격 찔러보기 목록 조회 / GET요청
  // /api/payments/my-offers?
  http.get('/api/payments/my-offers', () => {
    return HttpResponse.json({
      status: 'OK',
      message: '내 찔러보기 조회에 성공하였습니다.',
      data: myOffersPageMock,
    });
  }),
];
