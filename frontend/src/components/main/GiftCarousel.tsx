import React, { useEffect, useMemo, useRef, useState } from 'react';
import UseCheckBtn from '@components/main/UseCheckBtn';

export type GiftCard = {
  id: number;
  name: string;
  price?: number; // face
  remain?: number; // 잔액(있으면 이걸 우선 표시)
  imageUrl?: string;
  isUsed?: boolean;
};

type GiftCarouselProps = {
  items: GiftCard[];
  onUse?: (card: GiftCard) => void; // 사용처리 콜백
  onEndReach?: () => void; // 맨 끝 도달 콜백
  className?: string;
  onCardClick?: (card: GiftCard) => void; // 선택
};

const LIFT_MAX = 60; // 최대 들어올리는 픽셀
const OPEN_THRESHOLD = 24;
const PREVENT_THRESHOLD = 6; // 브라우저 스크롤 차단 시작 임계치 (너무 빨리 막지 않도록)
const ORIENT_THRESHOLD = 8; // 방향 판단 임계치

// 카드/슬롯 높이 (버튼이 보일 바닥 확보용)
const CARD_H = 160;
const SLOT_EXTRA = LIFT_MAX + 20; // 카드 아래로 확보할 여유
const SLOT_H = CARD_H + SLOT_EXTRA;

// 보관함으로 넘어가는 tail
const TAIL_W = 96; // 마지막 카드 뒤 꼬리 폭(px) - 끌어갈 여유
const TRIGGER_RATIO = 0.1; // 꼬리의 60% 이상 끌면 이동 트리거
const SWIPE_TRIGGER = -12; // 오른쪽 스와이프 판정 민감도

const GiftCarousel: React.FC<GiftCarouselProps> = ({
  items,
  onUse,
  onEndReach,
  className = '',
  onCardClick,
}) => {
  const trackRef = useRef<HTMLDivElement | null>(null);

  const [index, setIndex] = useState(0);
  const tapRef = useRef({ x: 0, y: 0, t: 0 });

  // 들어올리기 상태
  const [lift, setLift] = useState(0); // 음수: 위로
  const [liftOpen, setLiftOpen] = useState(false);
  const [isVertDragging, setIsVertDragging] = useState(false);

  // 보관함으로 넘어가는 tail
  const [edgeHint, setEdgeHint] = useState(false); // 마지막 카드에서 오른쪽으로 밀면 보이는 힌트
  const [edgePull, setEdgePull] = useState(0); // 0~1, 꼬리 침투 정도

  const isVertDraggingRef = useRef(false);
  // useEffect(() => {
  //   isVertDraggingRef.current = isVertDragging;
  // }, [isVertDragging]);

  useEffect(() => {
    if (!isVertDragging) dragIndexRef.current = index;
  }, [index, isVertDragging]);

  // 현재 스크롤이 오른쪽 끝 근처인지(여유 8px)
  const isNearRightEnd = (el: HTMLElement) => {
    const max = el.scrollWidth - el.clientWidth;
    return el.scrollLeft >= max - 8;
  };

  // 수직 드래그가 잡힌 순간의 인덱스를 고정해서 그 카드만 올림
  const dragIndexRef = useRef(0);

  // 수평 스냅
  const goTo = (i: number) => {
    const track = trackRef.current;
    if (!track) return;
    const clamped = Math.max(0, Math.min(items.length - 1, i));
    const target = track.children[clamped] as HTMLElement | undefined;
    if (!target) return;
    track.scrollTo({ left: target.offsetLeft, behavior: 'smooth' });
    setIndex(clamped);
  };

  // 수평 스냅: 현재 scrollLeft에서 가장 가까운 슬라이드로 강제 이동
  const snapToNearest = () => {
    const root = trackRef.current;
    if (!root || !root.children.length) return;
    let best = 0,
      bestDist = Infinity;
    const x = root.scrollLeft;
    Array.from(root.children).forEach((el, i) => {
      const left = (el as HTMLElement).offsetLeft;
      const d = Math.abs(left - x);
      if (d < bestDist) {
        bestDist = d;
        best = i;
      }
    });
    goTo(best);
  };

  // 현재 슬라이드 추적 (수직 드래그 중엔 index 고정)
  useEffect(() => {
    const root = trackRef.current;
    if (!root) return;
    const io = new IntersectionObserver(
      (entries) => {
        if (isVertDraggingRef.current) return;
        const visible = entries
          .filter((e) => e.isIntersecting)
          .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
        if (!visible) return;
        const i = Array.from(root.children).indexOf(visible.target as Element);
        if (i >= 0) setIndex(i);
      },
      { root, threshold: 0.6 },
    );
    Array.from(root.children).forEach((c) => io.observe(c));
    return () => io.disconnect();
  }, [items.length]);

  // 인덱스 바뀌면 들어올림 상태 초기화
  useEffect(() => {
    setLift(0);
    setLiftOpen(false);
    setIsVertDragging(false);
  }, [index]);

  useEffect(() => {
    setEdgeHint(false);
    setEdgePull(0);
    setLift(0);
    setLiftOpen(false);
    setIsVertDragging(false);

    // index 범위 보정
    setIndex((prev) => {
      const max = Math.max(0, items.length - 1);
      return Math.min(prev, max);
    });
  }, [items]);

  // 데스크탑 드래그 + 모바일 수직 스와이프 / 항상 touch-action: none (브라우저 스크롤 개입 차단)
  useEffect(() => {
    const el = trackRef.current;
    if (!el) return;

    let startX = 0,
      startY = 0;
    let dx = 0,
      dy = 0;
    let dragging = false;
    let mode: 'undecided' | 'h' | 'v' = 'undecided';
    let startScrollLeft = 0;
    let pointerType: string = 'touch';
    let startLiftOpen = false; // ★ pointerdown 당시 열린 상태 기억

    const lastSlideLeft = () => {
      const root = el;
      if (!root || !root.children.length) return 0;
      // 마지막 '슬라이드' 엘리먼트(꼬리 바로 앞)
      const lastSlide = root.children[root.children.length - 2] as HTMLElement;
      return lastSlide.offsetLeft;
    };

    const endAll = () => {
      if (!dragging) return;
      dragging = false;

      if (mode === 'h') {
        const swipedRight = dx < SWIPE_TRIGGER;
        // 현재 침투량 환산
        const pen = Math.max(
          0,
          Math.min(TAIL_W, el.scrollLeft - lastSlideLeft()),
        );
        const ratio = pen / TAIL_W;

        if (swipedRight && ratio >= TRIGGER_RATIO) {
          setEdgePull(0);
          onEndReach?.(); // /wallet 이동
        } else {
          setEdgePull(0);
          snapToNearest();
        }
      }

      if (mode === 'v') {
        setLift((v) => (liftOpen ? -LIFT_MAX : 0));
      }
      el.style.cursor = '';
      (el.style as any).scrollSnapType = '';
      el.style.touchAction = '';
      setIsVertDragging(false);
      mode = 'undecided';
    };

    const onDown = (e: PointerEvent) => {
      dragging = true;
      mode = 'undecided';
      pointerType = e.pointerType;
      startX = e.clientX;
      startY = e.clientY;
      dx = dy = 0;
      startScrollLeft = el.scrollLeft;
      dragIndexRef.current = index;
      startLiftOpen = liftOpen; // ★
      el.setPointerCapture?.(e.pointerId);
      el.style.cursor = pointerType === 'mouse' ? 'grabbing' : '';
      setIsVertDragging(false);
      // 초기엔 페이지 스크롤 허용
      el.style.touchAction = 'auto';
      setEdgeHint(false);
    };

    const onMove = (e: PointerEvent) => {
      if (!dragging) return;
      dx = e.clientX - startX;
      dy = e.clientY - startY;

      if (mode === 'undecided' && Math.hypot(dx, dy) > ORIENT_THRESHOLD) {
        const isVertical = Math.abs(dy) > Math.abs(dx);
        mode = isVertical ? 'v' : 'h'; // ★ 위/아래 모두 수직으로 인정
        if (mode === 'v') {
          setIsVertDragging(true);
          (el.style as any).scrollSnapType = 'none';
        }
      }

      if (mode === 'h') {
        if (pointerType === 'mouse') {
          e.preventDefault();
          el.scrollLeft = startScrollLeft - dx;
        }
        // ★ 마지막 카드에서 오른쪽으로 살짝만 밀어도 힌트 표시
        const isLast = index >= items.length - 1;
        const pullingRight = dx < -8;
        if (isLast && (pullingRight || isNearRightEnd(el))) {
          setEdgeHint(true);
        } else {
          setEdgeHint(false);
        }
      } else if (mode === 'v') {
        const deltaY = e.clientY - startY;
        const pullUp = -deltaY;
        const pushDown = deltaY;

        if (Math.max(pullUp, pushDown) >= PREVENT_THRESHOLD) {
          el.style.touchAction = 'none';
          e.preventDefault();
        }

        if (startLiftOpen) {
          const shouldClose = pushDown >= OPEN_THRESHOLD;
          setLift(shouldClose ? 0 : -LIFT_MAX);
          setLiftOpen(!shouldClose);
        } else {
          const shouldOpen = pullUp >= OPEN_THRESHOLD;
          setLift(shouldOpen ? -LIFT_MAX : 0);
          setLiftOpen(shouldOpen);
        }
      }
    };

    const onEnd = () => endAll();

    el.addEventListener('pointerdown', onDown, { passive: true });
    el.addEventListener('pointermove', onMove as any, { passive: false });
    el.addEventListener('pointerup', onEnd, { passive: true });
    el.addEventListener('pointercancel', onEnd, { passive: true });
    el.addEventListener('pointerleave', onEnd, { passive: true });
    el.addEventListener('lostpointercapture', onEnd as any, { passive: true });

    return () => {
      el.removeEventListener('pointerdown', onDown as any);
      el.removeEventListener('pointermove', onMove as any);
      el.removeEventListener('pointerup', onEnd as any);
      el.removeEventListener('pointercancel', onEnd as any);
      el.removeEventListener('pointerleave', onEnd as any);
      el.removeEventListener('lostpointercapture', onEnd as any);
    };
  }, [index, liftOpen, onEndReach, items.length]);

  // 점 네비(트랙 밖 고정)
  const dots = useMemo(
    () =>
      items.map((_, i) => (
        <button
          key={i}
          onClick={() => goTo(i)}
          aria-label={`${i + 1} / ${items.length}로 이동`}
          aria-current={i === index}
          className={`h-2 w-2 rounded-full transition ${
            i === index
              ? 'scale-125 bg-black/80'
              : 'bg-black/30 hover:bg-black/50'
          }`}
        />
      )),
    [items.length, index],
  );
  // 수직 드래그 동안엔 dragIndex 고정 카드만 올림
  const activeSlide = isVertDragging ? dragIndexRef.current : index;

  // 🔧 추가
  const currentIndex = isVertDragging ? dragIndexRef.current : index;
  const current = items[currentIndex]; // <-- 기존: const current = items[index];

  return (
    <div
      className={`relative ${className}`}
      aria-roledescription="carousel"
      aria-label="기프티콘 캐러셀"
    >
      {/* ================= 이미지 트랙(좌우 스크롤 영역) ================= */}
      <div className="relative px-[12px]">
        <div
          ref={trackRef}
          className="flex w-full overflow-x-auto scroll-smooth snap-x snap-mandatory
                    select-none cursor-grab [-ms-overflow-style:'none']
                    [scrollbar-width:none] [&::-webkit-scrollbar]:hidden
                    touch-pan-x md:touch-auto
                   "
          style={{
            touchAction: 'auto',
            // 세로 드래그 중엔 페이지 바운스/상위 스크롤을 흡수
            overscrollBehaviorY: isVertDragging
              ? ('contain' as any)
              : undefined,
          }}
        >
          {items.map((card, i) => {
            <div style={{ width: TAIL_W }} aria-hidden="true" />;
            const translateY = i === activeSlide ? lift : 0;
            const moving = isVertDragging && i === activeSlide;

            return (
              <div
                key={card.id}
                className="snap-center shrink-0 w-full px-4 [scroll-snap-stop:always]"
              >
                {/* ★ 슬롯 컨테이너: 버튼 기준이 되는 '바닥' */}
                <div className="relative mx-4" style={{ height: SLOT_H }}>
                  {/* 움직이는 카드 */}
                  <div
                    className={`
                      absolute inset-x-0 bottom-2 h-[160px] rounded-xl
                      bg-gray-100 shadow-md overflow-hidden
                      ${
                        moving
                          ? 'transition-none'
                          : 'transition-transform duration-300 ease-[cubic-bezier(.22,.61,.36,1)]'
                      }
                    `}
                    style={{
                      transform: `translate3d(0, ${translateY}px, 0)`,
                      willChange: 'transform',
                    }}
                    onPointerDown={(e) => {
                      tapRef.current = {
                        x: e.clientX,
                        y: e.clientY,
                        t: Date.now(),
                      };
                    }}
                    onPointerUp={(e) => {
                      // 드래그가 아니고 빠른 탭일 때만
                      const dx = Math.abs(e.clientX - tapRef.current.x);
                      const dy = Math.abs(e.clientY - tapRef.current.y);
                      const dt = Date.now() - tapRef.current.t;
                      if (dx < 8 && dy < 8 && dt < 300 && onCardClick) {
                        onCardClick(card);
                      }
                    }}
                  >
                    <img
                      src={card.imageUrl}
                      alt={card.name}
                      className="h-full w-full object-cover"
                      draggable={false}
                    />
                  </div>

                  {/* ★ 바닥 중앙 버튼 */}
                  <div
                    className={`pointer-events-none absolute inset-x-0 bottom-2 z-10 flex justify-center
                                transition-opacity duration-150
                                ${i === activeSlide && liftOpen ? 'opacity-100' : 'opacity-0'}`}
                  >
                    <div className="pointer-events-auto">
                      <UseCheckBtn
                        floating={false}
                        onClick={() => current && onUse?.(current)}
                      />
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>
      <section className="flex flex-col pt-[6px]">
        {/* 도트(고정) */}
        {items.length > 1 && (
          <div className="flex w-full justify-center">
            <div className="flex items-center gap-2 rounded-full bg-white/80 px-3 py-1">
              {dots}
            </div>
          </div>
        )}

        {/* ===== 고정 본문(현재 카드 데이터만 표시) ===== */}
        {current && (
          <div className="px-5 py-4">
            <div className="flex justify-center mt-1 text-[15px] font-semibold text-gray-900">
              {current.name}
            </div>

            {typeof current.price === 'number' && (
              <div className="flex justify-center mt-2 text-[20px] fw-400">
                <span className="text-green-600">
                  {(current.remain ?? current.price).toLocaleString()}
                </span>
                원
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  );
};

export default GiftCarousel;
