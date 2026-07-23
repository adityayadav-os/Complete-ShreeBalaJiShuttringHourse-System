package com.adi.ShreeBalaJiSettringHouseApp.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.cors.allowed-origins:*}")
    private String allowedOrigins;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler customAccessDeniedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(request -> {
                    org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
                    config.setAllowCredentials(true);
                    config.setAllowedOriginPatterns(Arrays.asList(allowedOrigins.split(",")));
                    config.addAllowedHeader("*");
                    config.addAllowedMethod("*");
                    return config;
                }))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // Static frontend files - must be public
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/static/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico",
                                "/*.js",
                                "/*.css",
                                "/*.json",
                                "/*.ico",
                                "/*.png",
                                "/assets/**")
                        .permitAll()

                        // Public endpoints
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/settings").permitAll()

                        // shop/admin contact settings - only ADMIN can change
                        .requestMatchers(HttpMethod.PUT, "/api/settings").hasRole("ADMIN")

                        // reads: both ADMIN and STAFF can view internal data
                        .requestMatchers(HttpMethod.GET, "/api/customers/**", "/api/products/**", "/api/invoices/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        // creates/updates: both ADMIN and STAFF can manage day-to-day records
                        .requestMatchers(HttpMethod.POST, "/api/customers/**", "/api/products/**", "/api/invoices/**")
                        .hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers(HttpMethod.PUT, "/api/customers/**", "/api/products/**", "/api/invoices/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        // deletes: ADMIN only
                        .requestMatchers(HttpMethod.DELETE, "/api/customers/**", "/api/products/**", "/api/invoices/**")
                        .hasRole("ADMIN")

                        // customer's own material requests (specific rules first, before the general
                        // ADMIN/STAFF ones)
                        .requestMatchers(HttpMethod.POST, "/api/requests").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.GET, "/api/requests/my").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.GET, "/api/requests/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers(HttpMethod.PUT, "/api/requests/**").hasAnyRole("ADMIN", "STAFF")

                        // dashboards
                        .requestMatchers("/api/dashboard/admin/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/api/dashboard/customer/**").hasRole("CUSTOMER")

                        // notifications: admin dashboard vs customer dashboard
                        .requestMatchers("/api/notifications/admin/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/api/notifications/me/**").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.PUT, "/api/notifications/**")
                        .hasAnyRole("ADMIN", "STAFF", "CUSTOMER")

                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}