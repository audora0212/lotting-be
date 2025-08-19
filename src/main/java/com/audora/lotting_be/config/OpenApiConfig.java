package com.audora.lotting_be.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI lottingOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Lotting API")
                        .description("Lotting Backend OpenAPI")
                        .version("v1"))
                .externalDocs(new ExternalDocumentation().description("README")
                        .url("https://example.com"));
    }
}



