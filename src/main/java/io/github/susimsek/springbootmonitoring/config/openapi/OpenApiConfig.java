package io.github.susimsek.springbootmonitoring.config.openapi;

import io.github.susimsek.springbootmonitoring.config.ApplicationProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Shared API metadata. Endpoint contracts and groups are configured separately. */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

    @Bean
    OpenAPI observabilityLabOpenApi(ApplicationProperties properties) {
        ApplicationProperties.OpenApi openApi = properties.openApi();
        return new OpenAPI()
                .info(
                        new Info()
                                .title(openApi.title())
                                .version(openApi.version())
                                .description(openApi.description())
                                .license(new License().name(openApi.license())));
    }
}
