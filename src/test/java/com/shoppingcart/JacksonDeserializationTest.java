package com.shoppingcart;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoppingcart.config.JacksonConfig;
import com.shoppingcart.domain.CartRequest;
import com.shoppingcart.domain.IndividualClient;
import com.shoppingcart.domain.ProfessionalClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.context.annotation.Import;

import java.io.IOException;

@JsonTest
@Import(JacksonConfig.class)
public class JacksonDeserializationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testIndividualClientDeserialization() throws IOException {
        String json = """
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

        CartRequest request = objectMapper.readValue(json, CartRequest.class);
        Assertions.assertTrue(request.client() instanceof IndividualClient);
        Assertions.assertEquals("IND-001", request.client().clientId());
    }

    @Test
    public void testProfessionalClientDeserialization() throws IOException {
        String json = """
                    {
                        "client": {
                            "type": "PROFESSIONAL",
                            "clientId": "PROF-001",
                            "companyName": "Tech Corp",
                            "registrationNumber": "HRB98765",
                            "annualRevenue": 15000000
                        },
                        "items": []
                    }
                """;

        CartRequest request = objectMapper.readValue(json, CartRequest.class);
        Assertions.assertTrue(request.client() instanceof ProfessionalClient);
        Assertions.assertEquals("PROF-001", request.client().clientId());
    }
}
