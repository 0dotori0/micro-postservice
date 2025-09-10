package com.example.postservice.config;

import com.example.microcore.config.AbstractSwaggerConfig;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig extends AbstractSwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return this.generateOpenAPI("유저 서비스 API", "User Service Backend API", "v1");
    }

//  @Bean
//  public GroupedOpenApi groupOpenApi(){
//    return this.generateDefaultGroupOpenApi("파츠몰 공통 부품 정보 API", new String[]{"/**"});
//  }

    @Bean
    public OpenApiCustomizer openApiCustomizer() {
        return openApi -> openApi.setServers(
                List.of(new Server().url("/user-service"))
        );
    }
}
