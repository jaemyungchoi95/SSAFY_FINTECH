package com.ssafy.fintech.gifthub.tracking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
public class PostClickEvent extends ApplicationEvent {

    private final String sessionId;
    private final Long userId;
    private final Long postId;
    private final String source;
    private final Map<String, Object> additionalData;
    private final LocalDateTime eventTime;

    public PostClickEvent(Object source, String sessionId, Long userId, Long postId,
                         String sourceType, Map<String, Object> additionalData) {
        super(source);
        this.sessionId = sessionId;
        this.userId = userId;
        this.postId = postId;
        this.source = sourceType;
        this.additionalData = additionalData;
        this.eventTime = LocalDateTime.now();
    }
}