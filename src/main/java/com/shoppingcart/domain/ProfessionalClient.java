package com.shoppingcart.domain;

import java.math.BigDecimal;

public record ProfessionalClient(
        String clientId,
        String companyName,
        String vatNumber, // Optional
        String registrationNumber,
        BigDecimal annualRevenue
) implements Client {}
