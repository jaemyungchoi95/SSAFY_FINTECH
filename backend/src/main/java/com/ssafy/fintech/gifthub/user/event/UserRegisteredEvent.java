package com.ssafy.fintech.gifthub.user.event;

import com.ssafy.fintech.gifthub.user.entity.User;

public record UserRegisteredEvent(User user, boolean isNewUser) {

    public static UserRegisteredEvent newUser(User user) {
        return new UserRegisteredEvent(user, true);
    }

    public static UserRegisteredEvent existingUser(User user) {
        return new UserRegisteredEvent(user, false);
    }
}