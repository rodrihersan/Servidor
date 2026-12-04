package com.dawes.colegioclase;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class SwaggerConfig {
    @Bean
    OpenAPI apiInfo() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("API REST Colegio")
                                .version("1.0.0")
                                .description("API de ejemplo de DAWES - 2º DAW")
                                .contact(
                                        new Contact()
                                                .name("Adrián")
                                                .email("adrian.g@calasanzsalamanca.es")
                                )
                );
    }
}
