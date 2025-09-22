package com.ssafy.fintech.gifthub.menu.dto.ai;

import java.util.List;

public record ChatRequest(String model, List<Message> messages) {
    public ChatRequest(String model, String prompt) {
        this(model, List.of(new Message("user", prompt)));
    }
}
