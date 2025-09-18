package com.ssafy.fintech.gifthub.notification.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ForkRejectedEvent {
    private final Long forkId;
    private final Long postId;
    private final Long buyerUserId;
    private final Long sellerUserId;
}
