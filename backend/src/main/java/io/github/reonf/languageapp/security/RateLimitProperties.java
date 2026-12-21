package io.github.reonf.languageapp.security;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Request rate limit per caller ({@code languageapp.rate-limit.*}).
 *
 * @param requestsPerMinute how many requests one user (or one IP, before login) may make per minute; short bursts up
 *     to this number are allowed
 */
@Validated
@ConfigurationProperties("languageapp.rate-limit")
public record RateLimitProperties(@Positive int requestsPerMinute) {}
