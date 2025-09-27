export type PushType =
  | "EXPIRE_7D"
  | "EXPIRE_1D"
  | "PRICE_OFFER_IN"         // 판매자 : 가격 제안 수신
  | "PRICE_OFFER_ACCEPTED"   // 구매자 : 제안 수락됨
  | "PRICE_OFFER_REJECTED"   // 구매자 : 제안 거절됨
  | "SALE_COMPLETED_SELLER"; // 판매자 : 판매 완료

export type PushData = {
  type: PushType;
  url: string;        // 클릭 시 이동 경로
  itemName?: string;
  brand?: string;
  postId?: string;
  orderId?: string;
  offerPrice?: string;
  expireAt?: string;  // ISO8601
  actor?: "buyer" | "seller";
};