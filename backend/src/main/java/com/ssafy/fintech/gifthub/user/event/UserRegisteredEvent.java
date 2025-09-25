package com.ssafy.fintech.gifthub.user.event;

import com.ssafy.fintech.gifthub.user.entity.User;

public record UserRegisteredEvent(User user, UserEventType type) {

    public static UserRegisteredEvent newUser(User user) {
        return new UserRegisteredEvent(user, UserEventType.NEW_USER);
    }

    public static UserRegisteredEvent existingUser(User user) {
        return new UserRegisteredEvent(user, UserEventType.EXISTING_USER);
    }

    public static UserRegisteredEvent reactivatedUser(User user) {
        return new UserRegisteredEvent(user, UserEventType.REACTIVATED_USER);
    }

    public enum UserEventType {
        NEW_USER,
        EXISTING_USER,
        REACTIVATED_USER
    }

    public boolean isNewUser() {
        return type == UserEventType.NEW_USER;
    }

    public boolean isReactivatedUser() {
        return type == UserEventType.REACTIVATED_USER;
    }
}