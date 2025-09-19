package com.ssafy.fintech.gifthub.user.service;

import com.ssafy.fintech.gifthub.user.entity.User;

public interface WelcomeBonusService {

    boolean grantWelcomeBonus(User user);

    int getWelcomeBonusAmount();
}