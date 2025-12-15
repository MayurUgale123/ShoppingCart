package com.shoppingcart;

import com.shoppingcart.config.PricingConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(PricingConfig.class)
public class ShoppingCart {
    public static void main(String[] args) {

        SpringApplication.run(ShoppingCart.class, args);
    }
}
