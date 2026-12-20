package com.bricklayers.userservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
  @author   oleksandrHelevan
  @project   Bricklayers
  @class  OpenApiConfig
  @version  1.0.0
  @since 12.12.2026
*/
@Configuration
public class OpenApiConfig {

    static final String SECURITY_SCHEME = "keycloak";

    @Bean
    OpenAPI userServiceOpenApi(
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri) {
        OAuthFlow authorizationCodeFlow = new OAuthFlow()
                .authorizationUrl(issuerUri + "/protocol/openid-connect/auth")
                .tokenUrl(issuerUri + "/protocol/openid-connect/token")
                .refreshUrl(issuerUri + "/protocol/openid-connect/token")
                .scopes(new Scopes()
                        .addString("openid", "OpenID Connect")
                        .addString("profile", "Name")
                        .addString("email", "Email"));

        return new OpenAPI()
                .info(new Info()
                        .title("Bricklayers - user-service")
                        .version("v1")
                        .description("""
                                User profiles. Login data (email, password, roles, blocking) lives in Keycloak.

                                **How to log in:** click *Authorize*, tick the scopes and press *Authorize*. \
                                You are redirected to the Keycloak login page; after signing in the token is \
                                picked up automatically and kept across page reloads.
                                Requests then run with that user's Keycloak roles."""))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.OAUTH2)
                        .description("Keycloak login (Authorization Code + PKCE)")
                        .flows(new OAuthFlows().authorizationCode(authorizationCodeFlow))))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
    }
}
