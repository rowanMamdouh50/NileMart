package org.route.service.PricingService;

import org.springframework.beans.factory.annotation.Value;
import org.route.common.Money;
import org.route.model.Product;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PromotionPricingService implements PricingService{

    private final BigDecimal discountPercent;

    public PromotionPricingService(@Value("${store.discount-amount}") BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    @Override
    public BigDecimal getPrice(Product product, int qty) {
        BigDecimal line = product.getPrice().multiply(BigDecimal.valueOf(qty));
        BigDecimal factor = BigDecimal.ONE
                .subtract(discountPercent.divide(BigDecimal.valueOf(100)));
        return Money.scale(line.multiply(factor));
    }
}
