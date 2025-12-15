package com.shoppingcart.service;

import com.shoppingcart.config.PricingConfig;
import com.shoppingcart.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class CartService {

    private final PricingConfig pricingConfig;

    public CartService(PricingConfig pricingConfig) {
        this.pricingConfig = pricingConfig;
    }

    public BigDecimal calculateTotal(CartRequest cart) {
        Map<ProductType, BigDecimal> priceList = determinePriceList(cart.client());

        return cart.items().stream()
                .map(item -> {
                    BigDecimal price = priceList.getOrDefault(item.product(), BigDecimal.ZERO);
                    return price.multiply(BigDecimal.valueOf(item.quantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<ProductType, BigDecimal> determinePriceList(Client client) {
        return switch (client) {
            case IndividualClient c ->
                    pricingConfig.rates().get("individual");

            case ProfessionalClient c when c.annualRevenue().compareTo(pricingConfig.thresholds().highRevenueLimit()) > 0 ->
                    pricingConfig.rates().get("professional-high-rev");

            case ProfessionalClient c ->
                    pricingConfig.rates().get("professional-low-rev");
        };
    }
}
