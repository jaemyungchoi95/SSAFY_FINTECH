package com.ssafy.fintech.gifthub.menu.dto.ai;

import java.util.List;

public record ChatResponse(List<Choice> choices) {
    public record Choice(int index, Message message, String finishReason) {
    }
}
