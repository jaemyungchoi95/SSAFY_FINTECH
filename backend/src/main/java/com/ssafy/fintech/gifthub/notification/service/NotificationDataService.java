package com.ssafy.fintech.gifthub.notification.service;

import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j(topic = "NotificationDataService")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class NotificationDataService {

    private final PostRepository postRepository;

    public PostNotificationData getPostNotificationData(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> CustomException.of(ErrorCode.POST_NOT_FOUND));

        String menuName = post.getGifticon().getMenu().getName();
        int postPrice = post.getPrice();
        
        return new PostNotificationData(menuName, postPrice);
    }

    public record PostNotificationData(
            String menuName,
            int postPrice
    ) {}
}
