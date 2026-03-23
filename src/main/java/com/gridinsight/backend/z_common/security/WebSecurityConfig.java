package com.gridinsight.backend.z_common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gridinsight.backend.z_common.error.ApiErrorResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.Instant;
import java.util.UUID;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Enables @PreAuthorize on controllers/services
public class WebSecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                // Stateless REST API with JWT
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Return standard error payload for unauthenticated (401) and forbidden (403)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, resp, e) -> {
                            resp.setStatus(401);
                            resp.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            ApiErrorResponse error = ApiErrorResponse.builder()
                                    .code("UNAUTHORIZED")
                                    .message("Authentication is required to access this resource")
                                    .correlationId(UUID.randomUUID().toString())
                                    .timestamp(Instant.now())
                                    .build();
                            ObjectMapper mapper = new ObjectMapper();
                            mapper.registerModule(new JavaTimeModule());
                            mapper.writeValue(resp.getOutputStream(), error);
                        })
                        .accessDeniedHandler((req, resp, e) -> {
                            resp.setStatus(403);
                            resp.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            ApiErrorResponse error = ApiErrorResponse.builder()
                                    .code("FORBIDDEN")
                                    .message("You do not have permission to access this resource")
                                    .correlationId(UUID.randomUUID().toString())
                                    .timestamp(Instant.now())
                                    .build();
                            ObjectMapper mapper = new ObjectMapper();
                            mapper.registerModule(new JavaTimeModule());
                            mapper.writeValue(resp.getOutputStream(), error);
                        })
                )

                .authorizeHttpRequests(auth -> auth
                        // ----- CORS preflight -----
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ----- PUBLIC auth (API v1) -----
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/password/otp",
                                "/api/v1/auth/password/reset"
                        ).permitAll()

                        // (If you still expose /auth/register, lock it to ADMIN; otherwise remove this)
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register").hasRole("ADMIN")

                        // ----- Swagger / OpenAPI (optional) -----
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // ----- Admin area (API v1) -----
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                        // ----- Load module (LMDAM_4, API v1) -----
                        // Read-only: GET for any authenticated user
                        .requestMatchers(HttpMethod.GET, "/api/v1/load/**").authenticated()
                        // Mutations: POST/PUT/DELETE require ADMIN
                        .requestMatchers("/api/v1/load/**").hasRole("ADMIN")

                        // ----- Audit (API v1) -----
                        .requestMatchers("/api/v1/audit/**").hasRole("ADMIN")

                        // ----- Any other authenticated APIs you may add -----
                        .requestMatchers("/api/v1/users/**").authenticated()

                        // ----- Everything else requires authentication -----
                        .anyRequest().authenticated()
                )

                // Run JWT authentication before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // No HTTP Basic for APIs
                .httpBasic(httpBasic -> httpBasic.disable());

        // If you need CORS for a local UI, uncomment the next line and the bean below:
        // http.cors(cors -> {});

        return http.build();
    }

    /* Optional: simple CORS config for local frontends
    @Bean
    org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        var cfg = new org.springframework.web.cors.CorsConfiguration();
        cfg.setAllowCredentials(true);
        cfg.setAllowedOrigins(java.util.List.of("http://localhost:3000", "http://localhost:4200"));
        cfg.setAllowedMethods(java.util.List.of("GET","POST","PUT","DELETE","PATCH","OPTIONS"));
        cfg.setAllowedHeaders(java.util.List.of("Authorization","Content-Type","Accept","Origin","X-Requested-With"));
        var source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
    */
}