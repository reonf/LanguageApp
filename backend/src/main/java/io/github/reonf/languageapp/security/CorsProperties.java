package io.github.reonf.languageapp.security;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Origins (scheme + host + port) of the web app that browsers may call the API from ({@code languageapp.cors.*}).
 *
 * @param allowedOrigins exact origins, e.g. {@code http://localhost:5173}; no wildcards
 */
@Validated
@ConfigurationProperties("languageapp.cors")
public record CorsProperties(@NotEmpty List<String> allowedOrigins) {}
