package com.ssafy.fintech.gifthub.forks.service;

import com.ssafy.fintech.gifthub.brand.entity.Brand;
import com.ssafy.fintech.gifthub.forks.entity.Fork;
import com.ssafy.fintech.gifthub.forks.entity.ForkStatus;
import com.ssafy.fintech.gifthub.forks.repository.ForkRepository;
import com.ssafy.fintech.gifthub.gifticon.entity.Gifticon;
import com.ssafy.fintech.gifthub.gifticon.entity.GifticonStatus;
import com.ssafy.fintech.gifthub.global.exception.CustomException;
import com.ssafy.fintech.gifthub.global.exception.ErrorCode;
import com.ssafy.fintech.gifthub.global.util.BankingSystemUtil;
import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import com.ssafy.fintech.gifthub.payments.entity.Payment;
import com.ssafy.fintech.gifthub.payments.repository.PaymentRepository;
import com.ssafy.fintech.gifthub.post.entity.Post;
import com.ssafy.fintech.gifthub.post.repository.PostRepository;
import com.ssafy.fintech.gifthub.s3image.entity.S3Image;
import com.ssafy.fintech.gifthub.user.entity.User;
import com.ssafy.fintech.gifthub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ForkService 테스트")
class ForkServiceImplTest {

    @Mock
    private ForkRepository forkRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BankingSystemUtil bankingSystemUtil;

    @InjectMocks
    private ForkServiceImpl forkService;

    private User buyer;
    private User seller;
    private Gifticon gifticon;

    @BeforeEach
    void setUp() {
        buyer = User.builder()
                .id(1L)
                .email("buyer@example.com")
                .name("구매자")
                .balance(50_000)
                .build();

        seller = User.builder()
                .id(2L)
                .email("seller@example.com")
                .name("판매자")
                .balance(10_000)
                .build();

        S3Image brandImage = S3Image.create("bucket", "brand.png");
        Brand brand = Brand.builder()
                .id(10L)
                .name("브랜드")
                .s3Image(brandImage)
                .build();

        S3Image menuImage = S3Image.create("bucket", "menu.png");
        var menu = com.ssafy.fintech.gifthub.menu.entity.Menu.builder()
                .id(20L)
                .name("메뉴")
                .description("설명")
                .price(12_000)
                .title("메뉴 타이틀")
                .s3Image(menuImage)
                .brand(brand)
                .build();

        S3Image gifticonImage = S3Image.create("bucket", "gifticon.png");
        gifticon = Gifticon.builder()
                .id(30L)
                .user(seller)
                .status(GifticonStatus.FOR_SALE)
                .expiresAt(LocalDate.now().plusDays(7))
                .menu(menu)
                .s3Image(gifticonImage)
                .build();
    }

    @Test
    @DisplayName("가격 제안 생성 성공")
    void createOffer_success() {
        // given
        Post post = buildActivePost();
        OfferPurchaseRequestDto request = OfferPurchaseRequestDto.of(11_000);

        given(postRepository.findById(post.getId())).willReturn(Optional.of(post));
        given(userRepository.findById(buyer.getId())).willReturn(Optional.of(buyer));
        given(forkRepository.existsByPostAndBuyerAndStatus(post, buyer, ForkStatus.PENDING)).willReturn(false);
        given(bankingSystemUtil.hasEnoughBalance(buyer, request.offerPrice())).willReturn(true);
        given(forkRepository.save(any(Fork.class))).willAnswer(invocation -> {
            Fork saved = invocation.getArgument(0);
            return Fork.builder()
                    .id(100L)
                    .offeredPrice(saved.getOfferedPrice())
                    .status(saved.getStatus())
                    .createdAt(LocalDateTime.now())
                    .offerExpiresAt(saved.getOfferExpiresAt())
                    .buyer(saved.getBuyer())
                    .post(saved.getPost())
                    .build();
        });
        given(bankingSystemUtil.deductBalance(buyer, request.offerPrice())).willReturn(true);

        // when
        OfferPurchaseResponseDto response = forkService.createOffer(buyer.getId(), post.getId(), request);

        // then
        assertThat(response).isNotNull();
        assertThat(response.forkId()).isEqualTo(100L);
        assertThat(response.status()).isEqualTo(ForkStatus.PENDING.name());

        verify(postRepository).save(post);
        assertThat(post.getEscrowBalance()).isEqualTo(request.offerPrice());
    }

    @Test
    @DisplayName("가격 제안 생성 실패 - 중복 제안")
    void createOffer_duplicateOffer() {
        // given
        Post post = buildActivePost();
        OfferPurchaseRequestDto request = OfferPurchaseRequestDto.of(11_000);

        given(postRepository.findById(post.getId())).willReturn(Optional.of(post));
        given(userRepository.findById(buyer.getId())).willReturn(Optional.of(buyer));
        given(forkRepository.existsByPostAndBuyerAndStatus(post, buyer, ForkStatus.PENDING)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> forkService.createOffer(buyer.getId(), post.getId(), request))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DUPLICATE_OFFER);
    }

    @Test
    @DisplayName("가격 제안 승인 성공")
    void approveOffer_success() {
        // given
        Post post = buildActivePost();
        post.addOfferedPrice(11_000);

        Fork fork = buildPendingFork(post, 11_000);

        given(forkRepository.findById(fork.getId())).willReturn(Optional.of(fork));
        given(bankingSystemUtil.addBalance(seller, fork.getOfferedPrice())).willReturn(true);
        given(forkRepository.findByPostAndStatus(post, ForkStatus.PENDING)).willReturn(List.of(fork));

        // when
        PaymentActionResponseDto response = forkService.approveOffer(fork.getId(), seller.getId());

        // then
        assertThat(response.status()).isEqualTo("APPROVED");
        verify(paymentRepository).save(any(Payment.class));
        verify(postRepository).save(post);
        assertThat(post.isActive()).isFalse();
    }

    @Test
    @DisplayName("가격 제안 승인 실패 - 판매자 불일치")
    void approveOffer_unauthorized() {
        // given
        Post post = buildActivePost();
        Fork fork = buildPendingFork(post, 11_000);
        given(forkRepository.findById(fork.getId())).willReturn(Optional.of(fork));

        // when & then
        assertThatThrownBy(() -> forkService.approveOffer(fork.getId(), 999L))
                .isInstanceOf(CustomException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.UNAUTHORIZED_ACCESS);
    }

//    @Test
//    @DisplayName("내 제안 목록 조회 실패 - 사용자 없음")
//    void getMyOffers_userNotFound() {
//        // given
//        given(userRepository.findById(buyer.getId())).willReturn(Optional.empty());
//
//        // when & then
//        assertThatThrownBy(() -> forkService.getMyOffers(buyer.getId(), PageRequest.of(0, 10)))
//                .isInstanceOf(CustomException.class)
//                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.USER_NOT_FOUND);
//    }

//    @Test
//    @DisplayName("내 제안 목록 조회 성공")
//    void getMyOffers_success() {
////        // given
//        Post post = buildActivePost();
//        Fork fork = buildPendingFork(post, 11_000);
//        Slice<Fork> slice = new SliceImpl<>(List.of(fork), PageRequest.of(0, 10), false);
//
//        given(userRepository.findById(buyer.getId())).willReturn(Optional.of(buyer));
//        given(forkRepository.findByBuyer(buyer, PageRequest.of(0, 10))).willReturn(slice);
//
////        // when
//        Slice<MyOfferResponse> result = forkService.getMyOffers(buyer.getId(), PageRequest.of(0, 10));
//
////        // then
//        assertThat(result).isNotNull();
//        assertThat(result.getContent()).hasSize(1);
//        assertThat(result.getContent().get(0).offerPrice()).isEqualTo(fork.getOfferedPrice());
//    }

    private Post buildActivePost() {
        return Post.builder()
                .id(50L)
                .price(12_000)
                .isActive(true)
                .totalOfferedPrice(0)
                .seller(seller)
                .gifticon(gifticon)
                .build();
    }

    private Fork buildPendingFork(Post post, int price) {
        return Fork.builder()
                .id(200L)
                .offeredPrice(price)
                .status(ForkStatus.PENDING)
                .createdAt(LocalDateTime.now().minusHours(1))
                .offerExpiresAt(LocalDateTime.now().plusDays(3))
                .buyer(buyer)
                .post(post)
                .build();
    }
}