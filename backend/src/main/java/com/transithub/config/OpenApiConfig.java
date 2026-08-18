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
                        .title("Hệ thống API TransitHub - Nền Tảng Đặt Vé & Thu Thập Chuyến Xe Liên Tỉnh")
                        .description("Tài liệu RESTful API chính thức cho hệ thống TransitHub: Thu thập dữ liệu chuyến xe, Tìm kiếm chuyến xe thông minh, Giữ ghế thời gian thực và Đặt vé trực tuyến.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Đội ngũ Kỹ thuật TransitHub")
                                .email("support@transithub.vn"))
                        .license(new License()
                                .name("Bản quyền TransitHub 2.0")
                                .url("https://transithub.vn")));
    }
}
