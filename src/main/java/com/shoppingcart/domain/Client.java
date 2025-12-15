package com.shoppingcart.domain;

public sealed interface Client permits IndividualClient, ProfessionalClient {
    String clientId();
}