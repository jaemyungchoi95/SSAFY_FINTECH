export {};

declare global {
  namespace kakao {
    namespace maps {
      class LatLng {
        constructor(lat: number, lng: number);
        getLat(): number;
        getLng(): number;
      }

      interface MapOptions {
        center: LatLng;
        level?: number;
      }

      class Map {
        constructor(container: HTMLElement, options: MapOptions);
        setCenter(latlng: LatLng): void;
        getCenter(): LatLng;
        setLevel(level: number): void;
      }

      class Size {
        constructor(width: number, height: number);
      }

      class MarkerImage {
        constructor(src: string, size: Size);
      }

      interface MarkerOptions {
        position: LatLng;
        image?: MarkerImage;
        map?: Map | null;
      }

      class Marker {
        constructor(options: MarkerOptions);
        setMap(map: Map | null): void;
        setPosition(pos: LatLng): void;
      }

      namespace event {
        function addListener(
          target:
            | kakao.maps.Map
            | kakao.maps.Marker
            | kakao.maps.MarkerImage
            | unknown,
          type: string,
          handler: (...args: unknown[]) => void,
        ): void;
      }

      namespace services {
        type Status = 'OK' | 'ZERO_RESULT' | 'ERROR';

        interface Place {
          id: string;
          place_name: string;
          phone?: string;
          address_name?: string;
          road_address_name?: string;
          x: string;
          y: string;
        }

        interface KeywordSearchOptions {
          location?: kakao.maps.LatLng;
          radius?: number;
        }

        class Places {
          constructor(map?: kakao.maps.Map);
          keywordSearch(
            keyword: string,
            callback: (data: Place[], status: Status) => void,
            options?: KeywordSearchOptions,
          ): void;
        }
      }

      function load(cb: () => void): void;
    }
  }

  interface Window {
    kakao: typeof kakao;
  }
}
