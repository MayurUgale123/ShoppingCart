package com.shoppingcart;

import com.shoppingcart.config.PricingConfig;
import com.shoppingcart.domain.*;
import com.shoppingcart.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CartServiceTest {

    private CartService cartService;

    @BeforeEach
    void setUp() {
        var thresholds = new PricingConfig.Thresholds(new BigDecimal("10000000"));
        var rates = Map.of(
                "individual", Map.of(ProductType.HIGH_END_PHONE, new BigDecimal("1500")),
                "professional-high-rev", Map.of(ProductType.HIGH_END_PHONE, new BigDecimal("1000")),
                "professional-low-rev", Map.of(ProductType.HIGH_END_PHONE, new BigDecimal("1150"))
        );
        var config = new PricingConfig(thresholds, rates);

        cartService = new CartService(config);
    }

    @Test
    void shouldCalculateCorrectPriceForIndividual() {
        Client client = new IndividualClient("1", "John", "Doe");
        var items = List.of(new CartItem(ProductType.HIGH_END_PHONE, 2)); // 2 * 1500 = 3000

        BigDecimal total = cartService.calculateTotal(new CartRequest(client, items));

        assertEquals(new BigDecimal("3000"), total);
    }

    @Test
    void shouldCalculatePriceForProfessionalHighRevenue() {
        Client client = new ProfessionalClient("2", "TechCorp", "VAT123", "REG123", new BigDecimal("15000000"));
        var items = List.of(new CartItem(ProductType.HIGH_END_PHONE, 1));

        BigDecimal total = cartService.calculateTotal(new CartRequest(client, items));

        assertEquals(new BigDecimal("1000"), total);
    }

    @Test
    void shouldCalculatePriceForProfessionalLowRevenue() {
        Client client = new ProfessionalClient("3", "SmallBiz", "VAT456", "REG456", new BigDecimal("500000"));
        var items = List.of(new CartItem(ProductType.HIGH_END_PHONE, 1));

        BigDecimal total = cartService.calculateTotal(new CartRequest(client, items));

        assertEquals(new BigDecimal("1150"), total);
    }
}
