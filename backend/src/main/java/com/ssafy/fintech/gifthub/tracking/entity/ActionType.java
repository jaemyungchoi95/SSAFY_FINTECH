package com.ssafy.fintech.gifthub.tracking.entity;

public enum ActionType {
    RECOMMENDATION_VIEW,  // 추천 목록 조회
    POST_VIEW,           // 거래글 상세 보기
    POST_CLICK,          // 거래글 클릭
    SEARCH,              // 검색
    PURCHASE,            // 구매
    FAVORITE,            // 즐겨찾기
    SHARE                // 공유
}