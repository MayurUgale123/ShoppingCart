package com.shoppingcart.config;

import com.shoppingcart.domain.ProductType;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;

@ConfigurationProperties(prefix = "pricing")
public record PricingConfig(Thresholds thresholds, Map<String, Map<ProductType, BigDecimal>> rates) {
    public record Thresholds(BigDecimal highRevenueLimit) {}
}
