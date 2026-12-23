
package com.appointment.system.config;

import java.util.List;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
            )

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                // Allow CORS preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Authentication
                .requestMatchers("/api/auth/**").permitAll()

                // Public registration
                .requestMatchers(HttpMethod.POST,
                    "/api/users",
                    "/api/providers/register"
                ).permitAll()

                // Public browsing
                .requestMatchers(HttpMethod.GET,
                    "/api/categories",
                    "/api/providers",
                    "/api/services",
                    "/api/availability/provider/**"
                ).permitAll()

                // Create services - Provider or Admin
                .requestMatchers(HttpMethod.POST, "/api/services")
                    .hasAnyRole("PROVIDER", "ADMIN")

                // View individual provider - Public
                .requestMatchers(HttpMethod.GET, "/api/providers/*")
                    .permitAll()

                // Create provider profile - Admin only
                .requestMatchers(HttpMethod.POST, "/api/providers")
                    .hasRole("ADMIN")

                // All availability - Admin only
                .requestMatchers(HttpMethod.GET, "/api/availability")
                    .hasRole("ADMIN")

                // Create availability
                .requestMatchers(HttpMethod.POST, "/api/availability")
                    .hasAnyRole("PROVIDER", "ADMIN")

                // Update availability
                .requestMatchers(HttpMethod.PUT, "/api/availability/**")
                    .hasAnyRole("PROVIDER", "ADMIN")

                // Delete availability
                .requestMatchers(HttpMethod.DELETE, "/api/availability/**")
                    .hasAnyRole("PROVIDER", "ADMIN")

                // Customer appointment endpoints
                .requestMatchers(HttpMethod.GET,
                    "/api/appointments/customer/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Provider appointment endpoints
                .requestMatchers(HttpMethod.GET,
                    "/api/appointments/provider/**"
                ).hasAnyRole("PROVIDER", "ADMIN")

                // Book appointments
                .requestMatchers(HttpMethod.POST, "/api/appointments")
                    .hasAnyRole("CUSTOMER", "ADMIN")

                // Cancel appointments
                .requestMatchers(HttpMethod.PUT,
                    "/api/appointments/*/cancel"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Complete appointments
                .requestMatchers(HttpMethod.PUT,
                    "/api/appointments/*/complete"
                ).hasAnyRole("PROVIDER", "ADMIN")

                // View all appointments
                .requestMatchers(HttpMethod.GET, "/api/appointments")
                    .hasRole("ADMIN")

                // User management
                .requestMatchers("/api/users/**")
                    .hasRole("ADMIN")

                // Update services
                .requestMatchers(HttpMethod.PUT, "/api/services/**")
                    .hasAnyRole("PROVIDER", "ADMIN")

                // Delete services
                .requestMatchers(HttpMethod.DELETE, "/api/services/**")
                    .hasAnyRole("PROVIDER", "ADMIN")

                // Everything else requires authentication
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

        configuration.setAllowedOrigins(List.of(frontendUrl));

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
