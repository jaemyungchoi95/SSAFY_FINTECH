package com.ssafy.fintech.gifthub.payments.controller;

import com.ssafy.fintech.gifthub.forks.service.ForkService;
import com.ssafy.fintech.gifthub.global.annotation.UserId;
import com.ssafy.fintech.gifthub.global.common.ApiResponse;
import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.InstancePurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.MyOfferResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import com.ssafy.fintech.gifthub.payments.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "결제 및 제안 관리 API")
public class PaymentController {

    private final PaymentService paymentService;
    private final ForkService forkService;

    @Operation(summary = "즉시 구매", description = "게시글의 기프티콘을 즉시 구매합니다.")
    @PostMapping("/posts/{postId}/purchase/instance")
    public ResponseEntity<ApiResponse<InstancePurchaseResponseDto>> instantPurchase(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "게시글 ID", required = true) @PathVariable(name = "postId") Long postId) {

        InstancePurchaseResponseDto response = paymentService.instantPurchase(userId, postId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Operation(summary = "가격 제안", description = "게시글에 가격을 제안합니다.")
    @PostMapping("/posts/{postId}/purchase/offers")
    public ResponseEntity<ApiResponse<OfferPurchaseResponseDto>> createOffer(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "게시글 ID", required = true) @PathVariable(name = "postId") Long postId,
            @Parameter(description = "가격 제안 정보", required = true) @RequestBody OfferPurchaseRequestDto request) {

        OfferPurchaseResponseDto response = paymentService.createOffer(userId, postId, request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Operation(summary = "가격 제안 수락", description = "받은 가격 제안을 수락합니다.")
    @PatchMapping("/offers/{forkId}/approve")
    public ResponseEntity<ApiResponse<PaymentActionResponseDto>> approveOffer(
            @Parameter(description = "제안 ID", required = true) @PathVariable Long forkId,
            @Parameter(hidden = true) @UserId Long userId) {

        PaymentActionResponseDto response = paymentService.approveOffer(forkId, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Operation(summary = "가격 제안 거절", description = "받은 가격 제안을 거절합니다.")
    @PatchMapping("/offers/{forkId}/reject")
    public ResponseEntity<ApiResponse<PaymentActionResponseDto>> rejectOffer(
            @Parameter(description = "제안 ID", required = true) @PathVariable Long forkId,
            @Parameter(hidden = true) @UserId Long userId) {

        PaymentActionResponseDto response = paymentService.rejectOffer(forkId, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Operation(summary = "가격 제안 취소", description = "내가 보낸 가격 제안을 취소합니다.")
    @PatchMapping("/offers/{forkId}/cancel")
    public ResponseEntity<ApiResponse<PaymentActionResponseDto>> cancelOffer(
            @Parameter(description = "제안 ID", required = true) @PathVariable Long forkId,
            @Parameter(hidden = true) @UserId Long userId) {

        PaymentActionResponseDto response = paymentService.cancelOffer(forkId, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Operation(summary = "내 제안 목록 조회", description = "사용자가 보낸 제안 목록을 조회합니다.")
    @GetMapping("/my-offers")
    public ResponseEntity<ApiResponse<SliceResponseDto<MyOfferResponseDto>>> getMyOffers(
            @Parameter(hidden = true) @UserId Long userId,
            @Parameter(description = "페이징을 위한 커서 토큰") @RequestParam(name = "cursor", required = false) String cursor,
            @Parameter(description = "조회할 제안 개수 (기본값: 10)") @RequestParam(name="limit", defaultValue = "10") int limit) {

        SliceResponseDto<MyOfferResponseDto> offers = forkService.getMyOffers(userId, cursor, limit);
        return ResponseEntity.ok(ApiResponse.ok(offers));
    }
}