package io.github.reonf.languageapp.security;

import io.github.reonf.languageapp.auth.AccessTokenValidation;
import io.github.reonf.languageapp.auth.AuthProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * The HTTP security baseline: every request except the health check needs a valid Auth0 access token (ADR 0009), and
 * every response carries security headers. Cross-origin calls are allowed only from our web app, and each caller is
 * rate-limited (ADR 0011).
 */
@Configuration
@EnableConfigurationProperties({AuthProperties.class, CorsProperties.class, RateLimitProperties.class})
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, RateLimitProperties rateLimit) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.GET, "/actuator/health")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                // Read the bearer token from the Authorization header and validate it with the JwtDecoder below.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                // No server-side session: each request proves itself with its token.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // CSRF attacks abuse cookies the browser sends automatically. Bearer tokens are never sent
                // automatically, so CSRF protection is not needed for this API.
                .csrf(csrf -> csrf.disable())
                // Uses the CorsConfigurationSource bean below; answers browser preflight requests before auth.
                .cors(Customizer.withDefaults())
                // Spring Security already sends X-Content-Type-Options, X-Frame-Options, Cache-Control: no-store and
                // HSTS (on HTTPS). The API only returns JSON, so its CSP forbids loading or framing anything.
                .headers(headers -> headers.contentSecurityPolicy(
                                csp -> csp.policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER)))
                // After token validation, so authenticated callers are limited per user rather than per IP.
                .addFilterAfter(new RateLimitFilter(rateLimit), BearerTokenAuthenticationFilter.class)
                .build();
    }

    /**
     * Verifies the token's RS256 signature with Auth0's public keys, then applies {@link AccessTokenValidation}. The
     * keys are fetched on first use and cached, so the app starts without contacting Auth0.
     */
    @Bean
    JwtDecoder jwtDecoder(AuthProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(properties.jwkSetUri())
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        decoder.setJwtValidator(AccessTokenValidation.validator(properties));
        return decoder;
    }

    /**
     * Browsers may call {@code /api/**} from our web app's origins only. No cookies are involved (bearer tokens), so
     * credentials stay disallowed.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(properties.allowedOrigins());
        cors.addAllowedMethod(HttpMethod.GET);
        cors.addAllowedMethod(HttpMethod.POST);
        cors.addAllowedMethod(HttpMethod.PUT);
        cors.addAllowedMethod(HttpMethod.PATCH);
        cors.addAllowedMethod(HttpMethod.DELETE);
        cors.addAllowedHeader(HttpHeaders.AUTHORIZATION);
        cors.addAllowedHeader(HttpHeaders.CONTENT_TYPE);
        cors.addExposedHeader(HttpHeaders.RETRY_AFTER);
        cors.setAllowCredentials(false);
        // Browsers may cache the preflight answer for an hour.
        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }
}
