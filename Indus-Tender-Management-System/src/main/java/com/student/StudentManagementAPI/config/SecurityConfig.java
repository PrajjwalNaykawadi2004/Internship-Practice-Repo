package com.student.StudentManagementAPI.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()

                        .requestMatchers("/activity-logs/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/students/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/students/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/students/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/tenders/**")
                        .hasRole("PROCUREMENT_OFFICER")

                        .requestMatchers(HttpMethod.GET, "/api/tenders/**")
                        .authenticated()

                        .requestMatchers(HttpMethod.PUT, "/api/tenders/**").hasRole("PROCUREMENT_OFFICER")

                        .requestMatchers(HttpMethod.POST, "/api/vendors/**")
                        .hasRole("PROCUREMENT_OFFICER")

                        .requestMatchers(HttpMethod.GET, "/api/vendors/**")
                        .hasRole("PROCUREMENT_OFFICER")

                        .requestMatchers(HttpMethod.POST, "/api/bids/**")
                        .hasRole("VENDOR")

                        .requestMatchers(HttpMethod.GET, "/api/bids/**")
                        .hasRole("PROCUREMENT_OFFICER")

                        .requestMatchers(HttpMethod.POST, "/api/emd-payments/**")
                        .hasRole("VENDOR")

                        .anyRequest().permitAll()
                )
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}