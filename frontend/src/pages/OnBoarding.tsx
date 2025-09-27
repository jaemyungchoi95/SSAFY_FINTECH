import React, { useRef, useState, useCallback, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Swiper, SwiperSlide } from 'swiper/react';
import type { Swiper as SwiperType } from 'swiper';
import { A11y } from 'swiper/modules';
import confetti from 'canvas-confetti';
import Button from '../components/common/Button';
import 'swiper/css';
import 'swiper/css/pagination';

import ob1 from '@/assets/OnBoarding/onboarding1.png';
import ob2 from '@/assets/OnBoarding/onboarding2.png';
import ob3 from '@/assets/OnBoarding/onboarding3.png';
import ob4 from '@/assets/OnBoarding/onboarding4.png';
import { loadToken } from '@/lib/token';

export type Slide = {
  id: string | number;
  image: string;
  description1?: string;
  description2?: string;
};

export type Props = {
  slides?: Slide[];
  onLogin?: () => void;
  className?: string;
};

const DEFAULT_SLIDES = [
  { id: 1, image: ob1 },
  {
    id: 2,
    image: ob2,
    description1: '필요할 때 바로',
    description2: '기프티콘 사용',
  },
  {
    id: 3,
    image: ob3,
    description1: '위치 기반 지도에서',
    description2: '사용처 확인',
  },
  {
    id: 4,
    image: ob4,
    description1: '싸피생끼리',
    description2: '안전한 거래',
  },
];

const OnBoarding: React.FC<Props> = () => {
  const swiperRef = useRef<SwiperType | null>(null);
  const [activeIndex, setActiveIndex] = useState(0);
  const navigate = useNavigate();

  // 이미 토큰이 있으면 메인으로
  useEffect(() => {
    if (loadToken()) navigate('/main', { replace: true });
  }, [navigate]);

  // 컨페티
  const fireConfetti = useCallback(() => {
    confetti({
      origin: { y: 0.3 }, // 시작 위치 (상단에서 조금 아래)
      particleCount: 55, // 입자 수
      spread: 80, // 퍼짐 각도
      startVelocity: 45, // 초기 속도
      ticks: 180, // 지속 시간
      gravity: 0.8, // 중력
      colors: ['#25A36A', '#65BE92', '#FFC857', '#FFB703', '#F4A261'], // 색상 팔레트
      scalar: 0.9, // 크기 배율
    });

    setTimeout(() => {
      confetti({
        origin: { y: 0.3 },
        particleCount: 44,
        spread: 110,
        startVelocity: 45,
        ticks: 180,
        gravity: 0.8,
        colors: ['#25A36A', '#65BE92', '#FFC857', '#FFB703', '#F4A261'],
        decay: 0.92,
      });
    }, 100);

    setTimeout(() => {
      confetti({
        origin: { y: 0.3 },
        particleCount: 77,
        spread: 120,
        startVelocity: 55,
        ticks: 180,
        gravity: 0.8,
        colors: ['#25A36A', '#65BE92', '#FFC857', '#FFB703', '#F4A261'],
        scalar: 1.1,
      });
    }, 200);
  }, []);

  // 첫 슬라이드 진입 시 컨페티 발사
  useEffect(() => {
    if (activeIndex === 0) {
      const t = setTimeout(() => fireConfetti(), 200);
      return () => clearTimeout(t);
    }
  }, [activeIndex, fireConfetti]);

  return (
    <div className="fixed inset-0 flex flex-col bg-green-50">
      {/* 메인 */}
      <main className="flex-1 px-5 pt-4 pb-2 relative z-10">
        <Swiper
          modules={[A11y]}
          slidesPerView={1}
          className="w-full h-full"
          onSlideChange={(s) => setActiveIndex(s.activeIndex)}
          onSwiper={(s) => (swiperRef.current = s)}
        >
          {DEFAULT_SLIDES.map((s, idx) => {
            const isFirst = idx === 0;
            const isActive = idx === activeIndex;

            return (
              <SwiperSlide key={s.id}>
                <div className="h-full flex flex-col items-center justify-center">
                  {/* 이미지 */}
                  <div
                    className={`w-[350px]  mb-10 ${
                      isFirst && isActive ? 'float-y pop-in' : ''
                    }`}
                  >
                    <img
                      src={s.image}
                      alt={s.image}
                      className="w-full h-full object-contain"
                    />
                  </div>

                  {/* 설명 */}
                  {(s.description1 || s.description2) && (
                    <div
                      className={`text-center pt-10 mb-3 fw-900 ${isActive ? 'pop-in' : ''}`}
                    >
                      {s.description1 && (
                        <p className="title-1 font-black ">{s.description1}</p>
                      )}
                      {s.description2 && (
                        <p className="title-1 font-black">{s.description2}</p>
                      )}
                    </div>
                  )}
                </div>
              </SwiperSlide>
            );
          })}
        </Swiper>
      </main>

      {/* 푸터 */}
      <footer className="px-5 pb-10 flex-shrink-0 relative z-10">
        <div className="flex flex-col items-center gap-4">
          {/* 페이지 인디케이터 */}
          <div className="flex gap-2 p-6">
            {DEFAULT_SLIDES.map((_, index) => (
              <div
                key={index}
                className={`w-2 h-2 rounded-full ${
                  index === activeIndex
                    ? 'bg-[var(--primary)]'
                    : 'bg-black opacity-20'
                }`}
              />
            ))}
          </div>

          {/* 버튼 */}
          <div className="flex justify-between gap-[20px]">
            <Button
              variant="primary"
              size="l"
              className="w-[180px]"
              onClick={() => {
                navigate('/main');
              }}
            >
              둘러보기
            </Button>
            <Button
              variant="primary"
              size="l"
              className="w-[180px]"
              onClick={() => {
                window.location.assign(
                  '/oauth2/authorization/ssafy',
                );
              }}
            >
              로그인
            </Button>
          </div>
        </div>
      </footer>
    </div>
  );
};

export default OnBoarding;
