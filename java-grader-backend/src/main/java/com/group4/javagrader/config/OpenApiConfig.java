package com.group4.javagrader.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI javaGraderOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Java Grader Prototype API")
                        .description("Backend prototype powering the Java Grader UI mocks")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Group 4")
                                .email("group4@example.com")))
                .addServersItem(new Server().url("http://localhost:8080").description("Local"));
    }
}
