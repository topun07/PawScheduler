package com.paws.api.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(title = "PawScheduler API", version = "v1",
                description = "Dog grooming & boarding endpoints")
)
@Configuration
public class OpenApiConfig {}
