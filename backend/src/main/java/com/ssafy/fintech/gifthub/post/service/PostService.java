package com.ssafy.fintech.gifthub.post.service;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.post.dto.request.CreatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostDetailResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostSliceResponseDto;
import com.ssafy.fintech.gifthub.post.dto.response.SimplePostResponseDto;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j(topic = "PostServiceImpl")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final GifticonRepository gifticonRepository;

    @Transactional
    public PostDetailResponseDto createPost(Long userId, CreatePostRequestDto requestDto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        Gifticon gifticon = gifticonRepository.findById(requestDto.gifticonId())
                .orElseThrow(() -> new CustomException(ErrorCode.GIFTICON_NOT_FOUND));

        if (!Objects.equals(gifticon.getUser().getId(), userId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED);
        }

        if (gifticon.getStatus() != GifticonStatus.AVAILABLE) {
            throw CustomException.of(ErrorCode.GIFTICON_STATUS_UNAVAILABLE);
        }

        Post post = Post.of(requestDto.price(), user, gifticon);


        // 기프티콘 상태전환 사용가능 -> 판매중

        // Post 저장
        postRepository.save(post);

        // todo: 상세페이지 조회 중인 사람 추적 기능 구현
        int cnt = peopleCount();

        // responseDto로 변환 후 리턴
        return PostDetailResponseDto.from(post, cnt);
    }

    // todo: 상세페이지 조회 중인 사람 추적 기능 구현
    private int peopleCount() {
        return 5;
    }

    public PostSliceResponseDto<SimplePostResponseDto> getPosts(String cursor, int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Slice<Post> slice;

        // cursor 디코딩
        CursorTokenUtil.Payload payload = CursorTokenUtil.decodeOrNull(cursor);
        
        if (payload == null) {
            // 첫 페이지
            slice = postRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
        } else {
            // cursor를 기반으로 다음 페이지 조회 (createdAt 기준)
            slice = postRepository.findByIsActiveTrueAndCreatedAtLessThanOrderByCreatedAtDesc(
                    payload.k1AsDateTime(), pageable);
        }

        List<SimplePostResponseDto> items = slice.getContent().stream()
                .map(SimplePostResponseDto::from)
                .toList();

        // nextCursor 생성: 마지막 아이템의 createdAt과 id로 인코딩
        String nextCursor = null;
        if (slice.hasNext() && !slice.isEmpty()) {
            Post lastPost = slice.getContent().get(slice.getNumberOfElements() - 1);
            nextCursor = CursorTokenUtil.encodeLatest(lastPost.getCreatedAt(), lastPost.getId());
        }

        return PostSliceResponseDto.of(nextCursor, items);
    }
}