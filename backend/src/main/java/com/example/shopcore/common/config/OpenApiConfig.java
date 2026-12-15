package com.example.shopcore.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
public class OpenApiConfig {
    @Bean
    public OpenAPI shopcoreOpenApi() {
        String bearerScheme = "bearerAuth";
        SecurityScheme bearer = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(new Info().title("Shopcore API").version("v1"))
                .components(new Components().addSecuritySchemes(bearerScheme, bearer))
                .addSecurityItem(new SecurityRequirement().addList(bearerScheme));
    }
}
