package com.shoppingcart.domain;

public record CartRequest(Client client, java.util.List<CartItem> items) {}
