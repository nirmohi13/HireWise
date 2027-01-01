
package com.hirewise.config;

import java.util.List;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.hirewise.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public authentication endpoints
                .requestMatchers("/api/auth/**").permitAll()

                // Recruiter-only personal job listings
                .requestMatchers(HttpMethod.GET, "/api/jobs/my")
                .hasRole("RECRUITER")
                
                // Public job browsing
                .requestMatchers(HttpMethod.GET, "/api/jobs/**").permitAll()

                // Recruiter-only job management
                .requestMatchers(HttpMethod.POST, "/api/jobs/**")
                    .hasRole("RECRUITER")
                .requestMatchers(HttpMethod.PUT, "/api/jobs/**")
                    .hasRole("RECRUITER")
                .requestMatchers(HttpMethod.DELETE, "/api/jobs/**")
                    .hasRole("RECRUITER")

                // Candidate-only application operations
                .requestMatchers(HttpMethod.POST, "/api/applications/*/apply")
                    .hasRole("CANDIDATE")
                .requestMatchers(HttpMethod.GET, "/api/applications/my")
                    .hasRole("CANDIDATE")

                // Recruiter-only application management
                .requestMatchers(HttpMethod.GET, "/api/applications/job/**")
                    .hasRole("RECRUITER")
                .requestMatchers(HttpMethod.PATCH, "/api/applications/**")
                    .hasRole("RECRUITER")

                // Candidate profile and skill management
                .requestMatchers("/api/candidates/**")
                    .hasRole("CANDIDATE")

                // AI matching
                .requestMatchers("/api/matching/**")
                    .hasRole("RECRUITER")

                // All remaining endpoints require authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        );

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
            jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
            new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
