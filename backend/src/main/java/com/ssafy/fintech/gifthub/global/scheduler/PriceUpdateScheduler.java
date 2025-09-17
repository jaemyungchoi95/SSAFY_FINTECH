package com.ssafy.fintech.gifthub.global.scheduler;

import com.ssafy.fintech.gifthub.global.dto.PriceInfo;
import com.ssafy.fintech.gifthub.menu.entity.Menu;
import com.ssafy.fintech.gifthub.menu.entity.MenuAveragePrice;
import com.ssafy.fintech.gifthub.menu.repository.MenuAveragePriceRepository;
import com.ssafy.fintech.gifthub.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class PriceUpdateScheduler {

    private final RedisTemplate<String, Object> redisTemplate;
    private final MenuRepository menuRepository;
    private final MenuAveragePriceRepository menuAveragePriceRepository;

    @Scheduled(cron = "0 0 0 * * *")
    public void updateAveragePrices() {
        Set<String> keys = redisTemplate.keys("price:*");

        for (String key : keys) {
            PriceInfo priceInfo = (PriceInfo) redisTemplate.opsForValue().get(key);
            if (priceInfo == null || priceInfo.getTradeCount() == 0) {
                continue;
            }

            String[] parts = key.split(":");
            String brandName = parts[1];
            String menuName = parts[2];

            menuRepository.findFirstByMenuNameAndBrandName(menuName, brandName).ifPresent(menu -> {
                int averagePrice = priceInfo.getTotalPrice() / priceInfo.getTradeCount();

                MenuAveragePrice menuAveragePrice = MenuAveragePrice.builder()
                    .average_price(averagePrice)
                    .date(LocalDate.now().minusDays(1)) // Yesterday's average
                    .tradeCount(priceInfo.getTradeCount())
                    .menu(menu)
                    .build();

                menuAveragePriceRepository.save(menuAveragePrice);
            });
        }

        redisTemplate.delete(keys);
    }
}
