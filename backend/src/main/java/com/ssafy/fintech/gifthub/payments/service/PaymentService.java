package com.ssafy.fintech.gifthub.payments.service;

import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.InstancePurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import org.springframework.transaction.annotation.Transactional;

public interface PaymentService {
    @Transactional
    InstancePurchaseResponseDto instantPurchase(Long buyerUserId, Long postId);

    @Transactional
    OfferPurchaseResponseDto createOffer(Long buyerUserId, Long postId, OfferPurchaseRequestDto request);

    @Transactional
    PaymentActionResponseDto approveOffer(Long forkId, Long sellerUserId);

    @Transactional
    PaymentActionResponseDto rejectOffer(Long forkId, Long sellerUserId);

    @Transactional
    PaymentActionResponseDto cancelOffer(Long forkId, Long buyerUserId);
}
