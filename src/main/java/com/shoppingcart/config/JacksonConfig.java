package com.shoppingcart.config;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.shoppingcart.domain.Client;
import com.shoppingcart.domain.IndividualClient;
import com.shoppingcart.domain.ProfessionalClient;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> builder.mixIn(Client.class, ClientMixin.class);
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
    @JsonSubTypes({
            @JsonSubTypes.Type(value = IndividualClient.class, name = "INDIVIDUAL"),
            @JsonSubTypes.Type(value = ProfessionalClient.class, name = "PROFESSIONAL")
    })
    interface ClientMixin {
    }
}
