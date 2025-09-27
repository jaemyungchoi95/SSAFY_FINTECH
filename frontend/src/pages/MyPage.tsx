import { useState, useEffect, useRef, useCallback, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';

import man from '@/assets/mypage/man.png';
import coin from '@/assets/mypage/coin.png';
import MyFavoriteModal, {
  type Gifticon,
} from '@/components/mypage/MyFavoriteModal';
import Button from '@/components/common/Button';
import { clearToken } from '@/lib/token';
import {
  fetchUserData,
  logoutUser,
  deleteUser,
  fetchMyOffers,
  type UserDataWire,
  type OfferWire,
} from '@/api/mypage';
import { isLoggedIn } from '@/lib/auth';
import PleaseLogin from '@/components/auth/PleaseLogin';

const MyPage = () => {
  const loggedIn = isLoggedIn();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [userData, setUserData] = useState<UserDataWire | null>(null);
  const [offers, setOffers] = useState<OfferWire[]>([]);
  const [cursor, setCursor] = useState<string | null>(null);
  const [loadingMore, setLoadingMore] = useState(false);
  const loadingMoreRef = useRef(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const normalizeStatus = (s?: string) =>
    String(s ?? '')
      .trim()
      .toUpperCase();
  const isPending = (s?: string) => normalizeStatus(s) === 'PENDING';

  const navigate = useNavigate();

  const pendingOffers = useMemo(
    () => offers.filter((o) => isPending(o.status)),
    [offers],
  );

  // 페이지 스크롤 완전 비활성화
  useEffect(() => {
    document.body.style.overflow = 'hidden';
    return () => {
      document.body.style.overflow = 'unset';
    };
  }, []);

  // API 데이터 로드
  useEffect(() => {
    if (!loggedIn) return;
    const loadData = async () => {
      try {
        setLoading(true);
        setError(null);

        const [profile, offersPage] = await Promise.all([
          fetchUserData(),
          fetchMyOffers({ limit: 10 }),
        ]);

        setUserData(profile);
        setOffers(offersPage.items);
        setCursor(offersPage.cursor ?? null);
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : '데이터를 불러오는데 실패했습니다.',
        );
        console.error('Failed to load data:', err);
      } finally {
        setLoading(false);
      }
    };

    loadData();
  }, [loggedIn]);

  const loadMore = useCallback(async () => {
    if (!cursor) return;
    if (loadingMoreRef.current) return;

    try {
      loadingMoreRef.current = true;
      setLoadingMore(true);
      const next = await fetchMyOffers({ cursor, limit: 12 });
      setOffers((prev) => [...prev, ...next.items]);
      setCursor(next.cursor ?? null);
    } catch (err) {
      console.error('loadMore failed', err);
    } finally {
      setLoadingMore(false);
      loadingMoreRef.current = false;
    }
  }, [cursor]);

  const modalItems: Gifticon[] = pendingOffers.map((o) => ({
    id: o.post_id,
    image_url: o.s3_image_url,
    brand: o.brand_name,
    title: o.post_title,
    offer_price: o.offer_price,
  }));

  const handleItemClick = (g: Gifticon) => {
    navigate(`/post/${g.id}`);
  };

  const handleLogout = async () => {
    try {
      await logoutUser();
      clearToken();
      console.log('로그아웃 성공');
      navigate('/');
    } catch (err) {
      console.error('로그아웃 실패:', err);
      setError('로그아웃에 실패했습니다.');
    }
  };

  const handleDelete = async () => {
    try {
      clearToken();
      await deleteUser();
      console.log('탈퇴 성공');
      navigate('/');
    } catch (err) {
      console.error('탈퇴 실패:', err);
      setError('탈퇴에 실패했습니다.');
    }
  };

  if (!loggedIn) {
    return (
      <PleaseLogin
        title="마이페이지는 로그인 후 이용할 수 있어요"
        message="보안을 위해 인증이 필요합니다."
        cta="로그인하기"
      />
    );
  }

  // 로딩 상태
  if (loading) {
    return (
      <div className="h-screen bg-[var(--primary)] flex items-center justify-center">
        <div className="text-white text-lg">로딩 중...</div>
      </div>
    );
  }

  // 에러 상태
  if (error) {
    return (
      <div className="h-screen bg-[var(--primary)] flex items-center justify-center">
        <div className="text-white text-center">
          <div className="text-lg mb-2">오류가 발생했습니다</div>
          <div className="text-sm">{error}</div>
        </div>
      </div>
    );
  }

  return (
    <div className="h-screen bg-[var(--primary)] overflow-hidden">
      <div className="bg-[var(--primary)] px-2 pt-16 pb-8 relative h-[50vh] flex items-center">
        <div className="flex items-center gap-2 w-full">
          {/* 캐릭터 */}
          <div className="flex-shrink-0">
            <img
              src={man}
              alt="캐릭터"
              className="w-[220px]  mt-20 object-contain"
            />
          </div>

          {/* 우측 섹션 */}
          <div className="flex flex-col items-center text-white flex-1 mr-10 mt-10">
            <div className="text-sm mb-2">
              {userData?.name || '사용자'}님의 잔여 금액
            </div>
            <div className="flex items-center gap-3">
              <img src={coin} alt="코인" className="w-[30px]" />
              <div className="text-3xl font-bold">{userData?.balance || 0}</div>
            </div>
            <div className="pt-8">
              <div className="pb-3">
                <Button
                  variant="tertiary"
                  size="m"
                  className="w-[140px]"
                  onClick={handleLogout}
                >
                  로그아웃
                </Button>
              </div>
              <div>
                <Button
                  variant="tertiary"
                  size="m"
                  className="w-[140px]"
                  onClick={handleDelete}
                >
                  탈퇴하기
                </Button>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* 하단 모달 */}
      <MyFavoriteModal
        open={isModalOpen}
        setOpen={setIsModalOpen}
        items={modalItems}
        title="찔러보기 한 상품"
        onItemClick={handleItemClick}
        hasMore={!!cursor}
        onLoadMore={loadMore}
        loadingMore={loadingMore}
      />
    </div>
  );
};

export default MyPage;
