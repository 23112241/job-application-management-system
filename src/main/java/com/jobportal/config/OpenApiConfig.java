package com.jobportal.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI jobPortalAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Job Portal API")
                        .description("REST APIs for Job Portal")
                        .version("1.0.0"))
                        .components(new Components()
                              .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                    .type(SecurityScheme.Type.HTTP)
                                    .scheme("bearer")
                                    .bearerFormat("JWT")));
    }
}
