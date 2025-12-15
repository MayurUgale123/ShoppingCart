package com.shoppingcart.domain;

public record IndividualClient(
        String clientId,
        String firstName,
        String lastName
) implements Client {}
