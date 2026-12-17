package org.route.route;

import org.route.common.Money;
import org.route.model.Governorate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
@Service
public class ShippingQuoteService {
    private final ShippingCalculator zoneCalculator;
    private final ShippingCalculator freeCalculator;
    private final BigDecimal freeShippingThreshold;

    public ShippingQuoteService(
            ShippingCalculator zoneCalculator,                        // gets the @Primary one
            @Qualifier("freeShipping") ShippingCalculator freeCalculator,
            @Value("${store.free-shipping-threshold}") BigDecimal freeShippingThreshold) {
        this.zoneCalculator = zoneCalculator;
        this.freeCalculator = freeCalculator;
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public BigDecimal quote(Governorate governorate, BigDecimal subtotal) {
        boolean qualifies = subtotal.compareTo(freeShippingThreshold) >= 0
                && governorate.getZone().isFreeShippingEligible();
        return Money.scale(qualifies
                ? freeCalculator.calculate(governorate)
                : zoneCalculator.calculate(governorate));
    }
}
