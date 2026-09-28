package com.hogiabao7725.barofy.security.config;

import com.hogiabao7725.barofy.config.properties.AppProperties;
import com.hogiabao7725.barofy.security.handler.CustomAccessDeniedHandler;
import com.hogiabao7725.barofy.security.handler.CustomAuthenticationEntrypoint;
import com.hogiabao7725.barofy.security.oauth2.ClerkJwtAuthenticationConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ClerkJwtAuthenticationConverter clerkJwtAuthenticationConverter;
    private final CustomAuthenticationEntrypoint customAuthenticationEntrypoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;
    private final AppProperties appProperties;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityEndpoints.PUBLIC_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, SecurityEndpoints.PUBLIC_GET_URLS).permitAll()
                        .requestMatchers(SecurityEndpoints.ADMIN_URLS).hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                // OAuth2 Resource Server configuration with Clerk JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(clerkJwtAuthenticationConverter)
                        )
                        .authenticationEntryPoint(customAuthenticationEntrypoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                // Global exception handling for general unauthorized and forbidden requests
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(customAuthenticationEntrypoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(appProperties.cors().allowedOrigins());
        configuration.setAllowedMethods(SecurityConstants.CORS_ALLOWED_METHODS);
        configuration.setAllowedHeaders(SecurityConstants.CORS_ALLOWED_HEADERS);
        configuration.setExposedHeaders(SecurityConstants.CORS_EXPOSED_HEADERS);
        configuration.setMaxAge(SecurityConstants.CORS_MAX_AGE_SECS);
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
