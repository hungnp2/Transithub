package com.transithub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI transitHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TransitHub API Documentation")
                        .description("RESTful API Documentation for TransitHub Intercity Transport Aggregator & Booking System")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("TransitHub Team")
                                .email("support@transithub.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
