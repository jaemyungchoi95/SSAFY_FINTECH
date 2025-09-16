package com.ssafy.fintech.gifthub.post.service;

import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.gifticon.repository.GifticonRepository;
import com.ssafy.fintech.gifthub.global.common.CursorTokenUtil;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.post.dto.request.CreatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.request.UpdatePostRequestDto;
import com.ssafy.fintech.gifthub.post.dto.response.PostDetailResponseDto;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j(topic = "PostServiceImpl")
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final GifticonRepository gifticonRepository;
    // todo Offer 도메인 개발되고 주석풀기 private final OfferRepository offerRepository;

    @Transactional
    @Override
    public PostDetailResponseDto createPost(Long userId, CreatePostRequestDto requestDto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> CustomException.of(ErrorCode.USER_NOT_FOUND));

        Gifticon gifticon = gifticonRepository.findById(requestDto.gifticonId())
                .orElseThrow(() -> CustomException.of(ErrorCode.GIFTICON_NOT_FOUND));

        if (!Objects.equals(gifticon.getUser().getId(), userId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED);
        }

        if (gifticon.getStatus() != GifticonStatus.AVAILABLE) {
            throw CustomException.of(ErrorCode.GIFTICON_STATUS_UNAVAILABLE);
        }

        Post post = Post.of(requestDto.price(), user, gifticon);

        // 기프티콘 상태전환 사용가능 -> 판매중
        gifticon.makeForSale();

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

    @Override
    public SliceResponseDto<SimplePostResponseDto> getPosts(Long userId, CursorTokenUtil.SortMode sortMode, String cursor, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        CursorTokenUtil.Payload payload = CursorTokenUtil.decodeOrNull(cursor);

        Slice<Post> slice;

        if (userId != null) {
            // 사용자별 조회
            slice = fetchPostsByUserAndSort(userId, sortMode, payload, pageable);
        } else {
            // 전체 조회
            slice = fetchAllPostsBySort(sortMode, payload, pageable);
        }

        List<SimplePostResponseDto> items = convertToSimplePostDtos(slice);
        String nextCursor = generateNextCursor(slice, sortMode);

        return SliceResponseDto.of(nextCursor, items);
    }

    private Slice<Post> fetchAllPostsBySort(CursorTokenUtil.SortMode sortMode, CursorTokenUtil.Payload payload, Pageable pageable) {
        return switch (sortMode) {
            case LATEST -> {
                if (payload == null) {
                    yield postRepository.findByIsActiveTrueOrderByCreatedAtDesc(pageable);
                } else {
                    yield postRepository.findByIsActiveTrueWithCursorLatest(
                            payload.k1AsDateTime(), payload.k2(), pageable);
                }
            }
            default -> throw new IllegalArgumentException("Unsupported sort mode for all posts: " + sortMode);
        };
    }

    private Slice<Post> fetchPostsByUserAndSort(Long userId, CursorTokenUtil.SortMode sortMode, CursorTokenUtil.Payload payload, Pageable pageable) {
        return switch (sortMode) {
            case LATEST -> fetchPostsByUserLatest(userId, payload, pageable);
            case PRICE_ASC -> fetchPostsByUserPrice(userId, payload, pageable);
            case EXPIRY_ASC -> fetchPostsByUserExpiry(userId, payload, pageable);
        };
    }

    private Slice<Post> fetchPostsByUserLatest(Long userId, CursorTokenUtil.Payload payload, Pageable pageable) {
        if (payload == null) {
            return postRepository.findBySellerIdAndIsActiveTrueOrderByCreatedAtDesc(userId, pageable);
        }
        return postRepository.findBySellerIdWithCursorLatest(
                userId, payload.k1AsDateTime(), payload.k2(), pageable);
    }

    private Slice<Post> fetchPostsByUserPrice(Long userId, CursorTokenUtil.Payload payload, Pageable pageable) {
        if (payload == null) {
            return postRepository.findBySellerIdAndIsActiveTrueOrderByPriceAsc(userId, pageable);
        }
        return postRepository.findBySellerIdWithCursorPrice(
                userId, payload.k1AsInt(), payload.k2(), pageable);
    }

    private Slice<Post> fetchPostsByUserExpiry(Long userId, CursorTokenUtil.Payload payload, Pageable pageable) {
        if (payload == null) {
            return postRepository.findBySellerIdAndIsActiveTrueOrderByExpiresAtAsc(userId, pageable);
        }
        Date expiresAt = Date.from(payload.k1AsDate().atStartOfDay()
                .atZone(java.time.ZoneId.systemDefault()).toInstant());
        return postRepository.findBySellerIdWithCursorExpiry(
                userId, expiresAt, payload.k2(), pageable);
    }

    @Override
    public SliceResponseDto<SimplePostResponseDto> getPostsByBrand(Long brandId, CursorTokenUtil.SortMode sortMode, String cursor, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        CursorTokenUtil.Payload payload = CursorTokenUtil.decodeOrNull(cursor);

        Slice<Post> slice = fetchPostsByBrandAndSort(brandId, sortMode, payload, pageable);
        List<SimplePostResponseDto> items = convertToSimplePostDtos(slice);
        String nextCursor = generateNextCursor(slice, sortMode);

        return SliceResponseDto.of(nextCursor, items);
    }

    private Slice<Post> fetchPostsByBrandAndSort(Long brandId, CursorTokenUtil.SortMode sortMode, CursorTokenUtil.Payload payload, Pageable pageable) {
        return switch (sortMode) {
            case LATEST -> fetchPostsByBrandLatest(brandId, payload, pageable);
            case PRICE_ASC -> fetchPostsByBrandPrice(brandId, payload, pageable);
            case EXPIRY_ASC -> fetchPostsByBrandExpiry(brandId, payload, pageable);
        };
    }

    private Slice<Post> fetchPostsByBrandLatest(Long brandId, CursorTokenUtil.Payload payload, Pageable pageable) {
        if (payload == null) {
            return postRepository.findByBrandIdAndIsActiveTrueOrderByCreatedAtDesc(brandId, pageable);
        }
        return postRepository.findByBrandIdWithCursorLatest(
                brandId, payload.k1AsDateTime(), payload.k2(), pageable);
    }

    private Slice<Post> fetchPostsByBrandPrice(Long brandId, CursorTokenUtil.Payload payload, Pageable pageable) {
        if (payload == null) {
            return postRepository.findByBrandIdAndIsActiveTrueOrderByPriceAsc(brandId, pageable);
        }
        return postRepository.findByBrandIdWithCursorPrice(
                brandId, payload.k1AsInt(), payload.k2(), pageable);
    }

    private Slice<Post> fetchPostsByBrandExpiry(Long brandId, CursorTokenUtil.Payload payload, Pageable pageable) {
        if (payload == null) {
            return postRepository.findByBrandIdAndIsActiveTrueOrderByExpiresAtAsc(brandId, pageable);
        }
        Date expiresAt = Date.from(payload.k1AsDate().atStartOfDay()
                .atZone(java.time.ZoneId.systemDefault()).toInstant());
        return postRepository.findByBrandIdWithCursorExpiry(
                brandId, expiresAt, payload.k2(), pageable);
    }

    @Override
    public PostDetailResponseDto getPostDetail(Long userId, Long postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> CustomException.of(ErrorCode.POST_NOT_FOUND));

        if (!post.isActive()) {
            throw CustomException.of(ErrorCode.POST_NOT_ACTIVE);
        }

        // todo: 상세페이지 조회 중인 사람 추적 기능 구현
        int peopleCount = peopleCount();

        // 만약 토큰이 존재하고, 판매자와 거래글 작성자가 일치할 경우 offer[]의 값을 넣어줌.
        if (userId != null && userId.equals(post.getSeller().getId())) {
            // todo Offer 도메인 개발되고 주석풀기
//            List<SimpleOfferResponseDto> offers = offerRepository
//                    .findByPostIdAndStatus(postId, OfferStatus.PENDING)
//                    .stream()
//                    .map(SimpleOfferResponseDto::from)
//                    .toList();
//            return PostDetailResponseDto.from(post, peopleCount, offers);
        }

        return PostDetailResponseDto.from(post, peopleCount);
    }

    @Transactional
    @Override
    public PostDetailResponseDto updatePost(Long userId, Long postId, UpdatePostRequestDto requestDto) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> CustomException.of(ErrorCode.POST_NOT_FOUND));

        // 게시글 작성자 확인
        if (!Objects.equals(post.getSeller().getId(), userId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED);
        }

        // 활성 상태 확인
        if (!post.isActive()) {
            throw CustomException.of(ErrorCode.POST_NOT_ACTIVE);
        }

        // 가격 업데이트
        post.updatePrice(requestDto.price());

        // todo: 상세페이지 조회 중인 사람 추적 기능 구현
        int peopleCount = peopleCount();

        return PostDetailResponseDto.from(post, peopleCount);
    }

    // 공통 DTO 변환 로직
    private List<SimplePostResponseDto> convertToSimplePostDtos(Slice<Post> slice) {
        return slice.getContent().stream()
                .map(SimplePostResponseDto::from)
                .toList();
    }

    // 공통 커서 생성 로직
    private String generateNextCursor(Slice<Post> slice, CursorTokenUtil.SortMode sortMode) {
        if (!slice.hasNext() || slice.isEmpty()) {
            return null;
        }

        Post lastPost = slice.getContent().get(slice.getNumberOfElements() - 1);
        return switch (sortMode) {
            case LATEST -> CursorTokenUtil.encodeLatest(lastPost.getCreatedAt(), lastPost.getId());
            case PRICE_ASC -> CursorTokenUtil.encodePrice(lastPost.getPrice(), lastPost.getId());
            case EXPIRY_ASC -> CursorTokenUtil.encodeExpiry(
                    lastPost.getGifticon().getExpiresAt().toInstant()
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDate(),
                    lastPost.getId());
        };
    }


    @Transactional
    @Override
    public void deletePost(Long userId, Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> CustomException.of(ErrorCode.POST_NOT_FOUND));

        if (!post.getSeller().getId().equals(userId)) {
            throw CustomException.of(ErrorCode.UNAUTHORIZED);
        }

        postRepository.delete(post);
    }
}