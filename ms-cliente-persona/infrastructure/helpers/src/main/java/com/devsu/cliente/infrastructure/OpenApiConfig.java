package com.devsu.cliente.infrastructure.config;

import com.devsu.cliente.infrastructure.constants.OpenApiConstants;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI clienteOpenApi() {
        return new OpenAPI().info(new Info()
                .title(OpenApiConstants.API_TITLE)
                .version(OpenApiConstants.API_VERSION)
                .description(OpenApiConstants.API_DESCRIPTION));
    }
}

