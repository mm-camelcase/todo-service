package com.mm.todo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableMethodSecurity
@Profile("!noauth")
public class SecurityConfig {

    private static final Logger logger = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, Environment environment,
            ObjectProvider<JwtDecoder> jwtDecoder) throws Exception {

        http.authorizeHttpRequests(authz -> authz
                // Allow unauthenticated OPTIONS requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll());

        http
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> {
                            jwt.jwtAuthenticationConverter(new CustomJwtAuthenticationConverter());
                            // With no profile set, start even when no token issuer is configured.
                            // A named profile must bring its own issuer, or the app does not start.
                            if (environment.acceptsProfiles(Profiles.of("default"))) {
                                jwt.decoder(jwtDecoder.getIfAvailable(SecurityConfig::refuseEveryToken));
                            }
                        }))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(cors -> cors.disable())
                .csrf(csrf -> csrf.disable());

        return http.build();

    }

    private static JwtDecoder refuseEveryToken() {
        logger.warn("No token issuer is configured, so every call to /api is refused. "
                + "For an open local run, set the profile noauth.");
        return token -> {
            throw new BadJwtException("No token issuer is configured");
        };
    }

}
