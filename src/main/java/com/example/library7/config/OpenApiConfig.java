package com.example.library7.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI libraryOpenApi() {
        return new OpenAPI().info(new Info()
                .title("实验七 图书管理系统 API")
                .description("Spring Boot + MyBatis-Plus + Thymeleaf + MySQL 实现的图书管理系统 RESTful 接口文档")
                .version("1.0.0")
                .contact(new Contact().name("library-exp7")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录接口返回的 token，填写时无需再加 Bearer 前缀")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
