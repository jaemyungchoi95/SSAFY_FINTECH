import React, { useEffect, useRef, useState, useCallback } from 'react';
import MapLabel from '@/components/map/MapLabel';
import PlaceBottomSheet from '@/components/map/PlaceBottomSheet';
import {
  fetchBrandName,
  fetchMyGifticonsByBrand,
  type MyGifticonsWire,
} from '@/api/map';
import myMarkerImg from '@/assets/map/my_marker.png';
import greenMarkerImg from '@/assets/map/green_marker.png';
import ssafyMarkerImg from '@/assets/map/ssafy_marker.png';

// Kakao SDK
const KAKAO_SDK_SRC = `https://dapi.kakao.com/v2/maps/sdk.js?appkey=${
  import.meta.env.VITE_KAKAO_MAP_API_KEY
}&autoload=false&libraries=services`;

const DEFAULT_CENTER = { lat: 37.501422, lng: 127.039539 };
const RADIUS_M = 2000 as const; // 반경 2km

// 가게 상세 모달
type SelectedPlace = {
  id: string;
  name: string;
  address: string;
  phone?: string;
};

// SDK 로더
function ensureKakaoLoaded(): Promise<void> {
  return new Promise<void>((resolve) => {
    // 이미 로드되어 있으면 load만 호출
    if (window.kakao?.maps) {
      window.kakao.maps.load(() => resolve());
      return;
    }
    // 같은 src의 스크립트가 있으면 그 onload만 기다림
    const baseSrc = KAKAO_SDK_SRC.split('&autoload')[0];
    const exist = document.querySelector<HTMLScriptElement>(
      `script[src^="${baseSrc}"]`,
    );
    const script = exist ?? document.createElement('script');
    if (!exist) {
      script.src = KAKAO_SDK_SRC;
      script.async = true;
      document.head.appendChild(script);
    }
    script.addEventListener('load', () => {
      window.kakao.maps.load(() => resolve());
    });
  });
}

const MapMainPage: React.FC = () => {
  const mapElRef = useRef<HTMLDivElement>(null);
  const mapRef = useRef<kakao.maps.Map | null>(null);
  const placesRef = useRef<kakao.maps.services.Places | null>(null);
  const poiMarkersRef = useRef<kakao.maps.Marker[]>([]);

  const myMarkerRef = useRef<kakao.maps.Marker | null>(null);
  const geoWatchIdRef = useRef<number | null>(null);

  const [label, setLabel] = useState<'gifticon' | 'affiliate'>('gifticon');
  const [sheetOpen, setSheetOpen] = useState(false);
  const [selectedPlace, setSelectedPlace] = useState<SelectedPlace | null>(
    null,
  );
  const [myBrands, setMyBrands] = useState<string[]>([]);
  const [myPos, setMyPos] = useState<kakao.maps.LatLng | null>(null);
  const [gifticons, setGifticons] = useState<MyGifticonsWire[]>([]);

  // 컴포넌트 최상단 state 아래에
  const sheetOpenRef = useRef(sheetOpen);
  const selectedPlaceRef = useRef<SelectedPlace | null>(null);

  useEffect(() => { sheetOpenRef.current = sheetOpen; }, [sheetOpen]);
  useEffect(() => { selectedPlaceRef.current = selectedPlace; }, [selectedPlace]);


  // 마커 전부 제거
  const clearPoiMarkers = useCallback(() => {
    if (poiMarkersRef.current.length === 0) return;
    poiMarkersRef.current.forEach((mk) => mk.setMap(null));
    poiMarkersRef.current = [];
  }, []);

  // 마커 이미지 선택
  const getMarkerImage = useCallback(
    () =>
      new window.kakao.maps.MarkerImage(
        label === 'affiliate' ? ssafyMarkerImg : greenMarkerImg,
        label === 'affiliate'
          ? new window.kakao.maps.Size(30, 23)
          : new window.kakao.maps.Size(32, 36),
      ),
    [label],
  );

  // 내가 가진 기프티콘 브랜드
  const searchAndDraw = useCallback(
    (keywords: string | string[], location: kakao.maps.LatLng) => {
      const places = placesRef.current;
      const map = mapRef.current;
      if (!places || !map) return;

      clearPoiMarkers();

      const opt: kakao.maps.services.KeywordSearchOptions = {
        location,
        radius: RADIUS_M,
      };
      const arr = Array.isArray(keywords) ? keywords : [keywords];

      arr.forEach((keyword) => {
        places.keywordSearch(
          keyword,
          (data, status) => {
            if (status !== 'OK') return;

            data.forEach((place) => {
              const pos = new window.kakao.maps.LatLng(
                Number(place.y),
                Number(place.x),
              );

              const marker = new window.kakao.maps.Marker({
                position: pos,
                image: getMarkerImage(),
              });

              marker.setMap(map);
              poiMarkersRef.current.push(marker);

              // 마커 클릭 → 바텀시트
              window.kakao.maps.event.addListener(marker, 'click', () => {
                // 브랜드명을 포함하는 가게명
                const brand =
                  myBrands.find((b) => place.place_name.includes(b)) ?? '';

                setSelectedPlace({
                  id: place.id,
                  name: place.place_name,
                  address: place.road_address_name ?? place.address_name ?? '',
                  phone: place.phone,
                });
                setSheetOpen(true);

                if (brand) {
                  fetchMyGifticonsByBrand(brand)
                    .then((list) => setGifticons(list))
                    .catch(() => setGifticons([]));
                } else {
                  setGifticons([]);
                }
              });
            });
          },
          opt,
        );
      });
    },
    [clearPoiMarkers, getMarkerImage, myBrands],
  );

  // 라벨 상태별 검색 실행
  const runSearchForLabel = useCallback(() => {
    const base = myPos ?? mapRef.current?.getCenter();
    if (!base) return;
    if (label === 'gifticon') {
      if (myBrands.length === 0) return;
      searchAndDraw(myBrands, base);
    } else {
      searchAndDraw(
        [
          '요술포차역삼점',
          '토즈 역삼점',
          '바른커피',
          '아우어베이커리 역삼점',
          '카페루스터',
        ],
        base,
      );
    }
  }, [label, myBrands, myPos, searchAndDraw]);

  // Kakao SDK 로드 & 지도 초기화
  useEffect(() => {
    let destroyed = false;
    ensureKakaoLoaded().then(() => {
      if (destroyed || !mapElRef.current) return;

      // 지도 생성
      const center = new window.kakao.maps.LatLng(
        DEFAULT_CENTER.lat,
        DEFAULT_CENTER.lng,
      );
      const map = new window.kakao.maps.Map(mapElRef.current, {
        center,
        level: 1,
      });
      mapRef.current = map;

      // 빈 지도 클릭 → 시트 닫기
      window.kakao.maps.event.addListener(map, 'click', () => {
        setSheetOpen(false);
      });

      // 지도 드래그 시작 → 시트 닫기
      window.kakao.maps.event.addListener(map, 'dragstart', () => {
        setSheetOpen(false);
      });

      // 장소 검색 객체
      placesRef.current = new window.kakao.maps.services.Places(map);

      // 내 위치 성공/실패 핸들러
      const onLocateSuccess = (pos: GeolocationPosition) => {
        if (!mapRef.current) return;
        const { latitude, longitude } = pos.coords;
        const here = new window.kakao.maps.LatLng(latitude, longitude);
        setMyPos(here);
        mapRef.current.setCenter(here);

        // 내 위치 마커 생성/갱신
        if (!myMarkerRef.current) {
          myMarkerRef.current = new window.kakao.maps.Marker({
            position: here,
            image: new window.kakao.maps.MarkerImage(
              myMarkerImg,
              new window.kakao.maps.Size(40, 40),
            ),
          });
          myMarkerRef.current.setMap(mapRef.current);
        } else {
          myMarkerRef.current.setPosition(here);
        }
      };

      // 내 위치를 가져오지 못했을 때
      const onLocateError = () => {
        // 기본(멀캠)
        const fallback = new window.kakao.maps.LatLng(
          DEFAULT_CENTER.lat,
          DEFAULT_CENTER.lng,
        );
        setMyPos(fallback);

        // 내 위치 마커가 없으면 새로 생성
        if (!myMarkerRef.current) {
          myMarkerRef.current = new window.kakao.maps.Marker({
            position: fallback,
          });
          myMarkerRef.current.setMap(mapRef.current!);
        } else {
          myMarkerRef.current.setPosition(fallback);
        }
      };

      // 현재 위치
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          onLocateSuccess,
          onLocateError,
          {
            enableHighAccuracy: true,
            timeout: 8000,
            maximumAge: 0,
          },
        );

        // 위치 추적
        geoWatchIdRef.current = navigator.geolocation.watchPosition(
          (pos) => {
            const { latitude, longitude } = pos.coords;
            const here = new window.kakao.maps.LatLng(latitude, longitude);
            setMyPos(here);
            if (myMarkerRef.current) myMarkerRef.current.setPosition(here);
          },
          () => undefined,
          { enableHighAccuracy: true, maximumAge: 5000, timeout: 8000 },
        );
      } else {
        onLocateError();
      }
    });

    return () => {
      destroyed = true;

      // 검색 마커 제거
      poiMarkersRef.current.forEach((mk) => mk.setMap(null));
      poiMarkersRef.current = [];

      // 내 위치 마커 제거
      if (myMarkerRef.current) myMarkerRef.current.setMap(null);
      // 위치 추적 제거
      if (geoWatchIdRef.current !== null && navigator.geolocation?.clearWatch) {
        navigator.geolocation.clearWatch(geoWatchIdRef.current);
      }
      mapRef.current = null;
      placesRef.current = null;
      myMarkerRef.current = null;
      setMyPos(null);
    };
  }, []);

  // 브랜드 불러오기
  useEffect(() => {
    fetchBrandName()
      .then((list) => setMyBrands(list.map((b) => b.name)))
      .catch(() => setMyBrands([]));
  }, []);

  // 위치/브랜드 준비되면 검색 실행
  useEffect(() => {
    if (!mapRef.current) return;
    if (!myPos) return;
    if (label === 'gifticon' && myBrands.length === 0) return;
    runSearchForLabel();
  }, [label, myBrands, myPos, runSearchForLabel]);

  // 라벨 선택의 변경에 따라 바텀시트를 닫는다
  const handleSelectLabel = useCallback((next: 'gifticon' | 'affiliate') => {
    setSheetOpen(false);         // 바텀시트 닫기
    setSelectedPlace(null);      // 선택 해제
    setLabel(prev => {
      // 같은 걸 다시 눌러도 닫기만 하고 상태는 그대로 두거나,
      // 필요하면 prev와 달라질 때만 바꿔도 OK
      return next === prev ? prev : next;
    });
  }, []);

  return (
    <div className="relative w-full" style={{ height: '85dvh' }}>
      <div ref={mapElRef} className="absolute inset-0 z-0" />
      <div
        className="absolute left-0 right-0 flex justify-center z-20 pointer-events-none"
        style={{ top: 'calc(env(safe-area-inset-top) + 16px)' }}
      >
        <div className="pointer-events-auto">
          <MapLabel selected={label} 
          onSelect={handleSelectLabel} 
          />
        </div>
      </div>

      {/* 바텀시트 */}
      <PlaceBottomSheet
        open={sheetOpen}
        setOpen={setSheetOpen}
        place={selectedPlace}
        gifticons={gifticons}
      />
    </div>
  );
};

export default MapMainPage;
