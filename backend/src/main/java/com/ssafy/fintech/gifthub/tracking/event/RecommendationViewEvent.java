package com.ssafy.fintech.gifthub.tracking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
public class RecommendationViewEvent extends ApplicationEvent {

    private final String sessionId;
    private final Long userId;
    private final Integer count;
    private final String context;
    private final Map<String, Object> additionalData;
    private final LocalDateTime eventTime;

    public RecommendationViewEvent(Object source, String sessionId, Long userId,
                                  Integer count, String context, Map<String, Object> additionalData) {
        super(source);
        this.sessionId = sessionId;
        this.userId = userId;
        this.count = count;
        this.context = context;
        this.additionalData = additionalData;
        this.eventTime = LocalDateTime.now();
    }
}