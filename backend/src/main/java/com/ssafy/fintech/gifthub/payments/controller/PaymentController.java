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
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final ForkService forkService;

    // 즉시결제
    @PostMapping("/posts/{postId}/instant")
    public ResponseEntity<ApiResponse<InstancePurchaseResponseDto>> instantPurchase(
            @UserId Long userId,
            @PathVariable(name = "postId") Long postId) {

        InstancePurchaseResponseDto response = paymentService.instantPurchase(userId, postId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // 가격제안
    @PostMapping("/posts/{postId}/offers")
    public ResponseEntity<ApiResponse<OfferPurchaseResponseDto>> createOffer(
            @UserId Long userId,
            @PathVariable(name = "postId") Long postId,
            @RequestBody OfferPurchaseRequestDto request) {

        OfferPurchaseResponseDto response = paymentService.createOffer(userId, postId, request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // 가격제안 수락
    @PatchMapping("/offers/{forkId}/approve")
    public ResponseEntity<ApiResponse<PaymentActionResponseDto>> approveOffer(
            @PathVariable Long forkId,
            @UserId Long userId) {

        PaymentActionResponseDto response = paymentService.approveOffer(forkId, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // 가격제안 거절
    @PatchMapping("/offers/{forkId}/reject")
    public ResponseEntity<ApiResponse<PaymentActionResponseDto>> rejectOffer(
            @PathVariable Long forkId,
            @UserId Long userId) {

        PaymentActionResponseDto response = paymentService.rejectOffer(forkId, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // 가격제안 취소
    @PatchMapping("/offers/{forkId}/cancel")
    public ResponseEntity<ApiResponse<PaymentActionResponseDto>> cancelOffer(
            @PathVariable Long forkId,
            @UserId Long userId) {

        PaymentActionResponseDto response = paymentService.cancelOffer(forkId, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    // 사용자가 찔러본 제안 목록 조회
    @GetMapping("/my-offers")
    public ResponseEntity<ApiResponse<SliceResponseDto<MyOfferResponseDto>>> getMyOffers(
            @UserId Long userId,
            @RequestParam(name = "cursor", required = false) String cursor,
            @RequestParam(name="limit", defaultValue = "10") int limit) {

        SliceResponseDto<MyOfferResponseDto> offers = forkService.getMyOffers(userId, cursor, limit);
        return ResponseEntity.ok(ApiResponse.ok(offers));
    }
}