package io.github.reonf.languageapp.auth;

import com.nimbusds.jose.JOSEException;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Replaces the production decoder's key source (Auth0's JWKS over the network) with {@link TestJwts#TRUSTED_KEY}.
 * The validation rules are the production ones from {@link AccessTokenValidation}.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestJwtDecoderConfiguration {

    @Bean
    @Primary
    JwtDecoder testJwtDecoder(AuthProperties properties) throws JOSEException {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(TestJwts.TRUSTED_KEY.toRSAPublicKey())
                .build();
        decoder.setJwtValidator(AccessTokenValidation.validator(properties));
        return decoder;
    }
}
