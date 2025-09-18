package com.ssafy.fintech.gifthub.payments.service;

import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.InstancePurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponse;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponse;
import org.springframework.transaction.annotation.Transactional;

public interface PaymentService {
    @Transactional
    InstancePurchaseResponseDto instantPurchase(Long buyerUserId, Long postId);

    @Transactional
    OfferPurchaseResponse createOffer(Long buyerUserId, Long postId, OfferPurchaseRequestDto request);

    @Transactional
    PaymentActionResponse approveOffer(Long forkId, Long sellerUserId);

    @Transactional
    PaymentActionResponse rejectOffer(Long forkId, Long sellerUserId);

    @Transactional
    PaymentActionResponse cancelOffer(Long forkId, Long buyerUserId);
}
