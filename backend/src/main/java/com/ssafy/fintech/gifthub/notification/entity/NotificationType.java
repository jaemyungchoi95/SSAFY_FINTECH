package com.ssafy.fintech.gifthub.notification.entity;

public enum NotificationType {
    FORK_CREATED("찔러보기 생성"),
    FORK_ACCEPTED("찔러보기 수락"),
    FORK_REJECTED("찔러보기 거절"),
    GIFTICON_EXPIRE_SOON("기프티콘 만료 임박"),
    ORDER_COMPLETED("거래 완료");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
