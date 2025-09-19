package com.ssafy.fintech.gifthub.forks.service;

import com.ssafy.fintech.gifthub.global.common.SliceResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.request.OfferPurchaseRequestDto;
import com.ssafy.fintech.gifthub.payments.dto.response.MyOfferResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.OfferPurchaseResponseDto;
import com.ssafy.fintech.gifthub.payments.dto.response.PaymentActionResponseDto;
import org.springframework.transaction.annotation.Transactional;

public interface ForkService {
    @Transactional
    OfferPurchaseResponseDto createOffer(Long buyerUserId, Long postId, OfferPurchaseRequestDto request);

    @Transactional
    PaymentActionResponseDto approveOffer(Long forkId, Long sellerUserId);

    @Transactional
    PaymentActionResponseDto rejectOffer(Long forkId, Long sellerUserId);

    @Transactional
    PaymentActionResponseDto cancelOffer(Long forkId, Long buyerUserId);

    SliceResponseDto<MyOfferResponseDto> getMyOffers(Long buyerUserId, String cursor, int limit);
}
