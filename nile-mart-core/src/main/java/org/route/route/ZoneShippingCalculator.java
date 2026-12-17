package org.route.route;

import org.route.model.Governorate;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("zoneShipping")
@Primary
public class ZoneShippingCalculator implements  ShippingCalculator{
    @Override
    public BigDecimal calculate(Governorate governorate) {
        return governorate.getZone().getFee();
    }
}
