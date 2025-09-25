package com.ssafy.fintech.gifthub.notification.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class OrderCompletedEvent {
    private final Long orderId;
    private final Long postId;
    private final Long buyerUserId;
    private final Long sellerUserId;
    private final Long forkId; // nullable
}
