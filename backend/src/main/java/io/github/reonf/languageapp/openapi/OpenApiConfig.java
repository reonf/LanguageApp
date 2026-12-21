package io.github.reonf.languageapp.openapi;

import io.github.reonf.languageapp.user.CurrentUser;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadata for the OpenAPI spec springdoc generates from the controllers. The spec is committed as
 * {@code packages/core/openapi.json} and is the contract the TypeScript client is generated from (ADR 0012).
 */
@Configuration
class OpenApiConfig {

    private static final String BEARER = "auth0";

    static {
        // CurrentUser is filled from the verified token, not sent by the client: keep it out of the spec.
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(CurrentUser.class);
    }

    @Bean
    OpenAPI languageAppOpenApi() {
        return new OpenAPI()
                .info(new Info().title("LanguageApp API").version("v1"))
                // Relative: each client sets its own base URL, and the committed spec does not depend on the host.
                .servers(List.of(new Server().url("/")))
                .components(new Components()
                        .addSecuritySchemes(
                                BEARER,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Auth0 access token for audience https://api.languageapp")))
                // Every endpoint needs a token (SecurityConfig); the health check is not part of the spec.
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
