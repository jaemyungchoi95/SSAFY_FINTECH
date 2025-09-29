package com.ssafy.fintech.gifthub.notification.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@Getter
@RequiredArgsConstructor
public class GifticonExpireSoonEvent {
    private final Long gifticonId;
    private final Long userId;
    private final String menuName;
    private final LocalDate expiresAt;
    private final int daysUntilExpiry;
}
