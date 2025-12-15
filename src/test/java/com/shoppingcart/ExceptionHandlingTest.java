package com.shoppingcart;

import com.shoppingcart.config.JacksonConfig;
import com.shoppingcart.controller.CartController;
import com.shoppingcart.service.CartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
@Import(JacksonConfig.class)
public class ExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @Test
    public void testMalformedJsonShouldReturn400() throws Exception {
        String invalidJson = "{ \"client\": { \"type\": \"UNKNOWN\" } }"; // Invalid type

        mockMvc.perform(post("/api/v1/cart/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testServiceExceptionShouldReturn500() throws Exception {
        when(cartService.calculateTotal(any())).thenThrow(new RuntimeException("Unexpected error"));

        // Valid JSON to pass deserialization
        String validJson = """
                    {
                        "client": {
                            "type": "INDIVIDUAL",
                            "clientId": "IND-001",
                            "firstName": "John",
                            "lastName": "Doe"
                        },
                        "items": []
                    }
                """;

        mockMvc.perform(post("/api/v1/cart/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validJson))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }
}
