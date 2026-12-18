package com.mps.tgserviceplus.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TG Service Plus API")
                        .version("1.0.0")
                        .description(
                                "API documentation for Telegram media "
                                        + "management, gallery, thumbnails, "
                                        + "downloads and streaming."
                        )
                        .contact(new Contact()
                                .name("Mohit Prakash")
                        )
                );
    }
}