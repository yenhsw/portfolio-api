package com.portfolio.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Cấu hình OpenAPI / Swagger.
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Portfolio API")
                .version("1.0.0")
                .description("""
                    REST API cho ứng dụng Portfolio.

                    ## Xác thực
                    - **Công khai:** `GET /api/public/*`, `POST /api/contact`, `POST /api/auth/login`
                    - **Admin:** Bắt buộc Bearer JWT cho `/api/admin/*`, `/api/messages/*`, `/api/upload/*`

                    ## Định dạng response
                    Mọi response theo wrapper `ApiResponse<T>`.
                    """)
                .contact(new Contact()
                    .name("Portfolio Team")
                    .email("admin@yenhs.dev"))
                .license(new License()
                    .name("MIT")
                    .url("https://opensource.org/licenses/MIT")))
            .components(new Components().addSecuritySchemes("bearerAuth",
                new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
            .servers(List.of(
                new Server()
                    .url("http://localhost:" + serverPort)
                    .description("Môi trường local"),
                new Server()
                    .url("/")
                    .description("Production")));
    }
}
