package com.shoppingcart.controller;

import com.shoppingcart.domain.CartRequest;
import com.shoppingcart.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<BigDecimal> calculateCartTotal(@RequestBody CartRequest request) {
        BigDecimal total = cartService.calculateTotal(request);
        return ResponseEntity.ok(total);
    }
}
