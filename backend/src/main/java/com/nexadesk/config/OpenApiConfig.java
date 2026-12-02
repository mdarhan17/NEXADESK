package com.nexadesk.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI nexadeskOpenAPI() {

        return new OpenAPI()
            .info(new Info()
                .title("NexaDesk API")
                .description(
                    "Enterprise IT Service Management " +
                    "and Workflow Automation Platform"
                )
                .version("1.0.0")
            );
    }
}
