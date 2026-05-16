package com.homelyhaat.aiassist.web.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import com.evxperio.auth.common.config.BaseSecurityConfig;
import com.homelyhaat.aiassist.web.filter.InternalServiceApiKeyFilter;
import com.homelyhaat.aiassist.web.filter.JwtAuthenticationFilter;
import com.homelyhaat.aiassist.web.filter.JwtCookieAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends BaseSecurityConfig {

    private final InternalServiceApiKeyFilter internalServiceApiKeyFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtCookieAuthenticationFilter jwtCookieAuthenticationFilter,
                          InternalServiceApiKeyFilter internalServiceApiKeyFilter) {
        super(jwtAuthenticationFilter, jwtCookieAuthenticationFilter);
        this.internalServiceApiKeyFilter = internalServiceApiKeyFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    configurePublicEndpoints(auth);
                    auth.requestMatchers("/actuator/health", "/actuator/info").permitAll();
                    auth.requestMatchers("/internal/**").hasAuthority(InternalServiceApiKeyFilter.INTERNAL_ROLE);
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(internalServiceApiKeyFilter,
                        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtCookieAuthenticationFilter,
                        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtAuthenticationFilter, JwtCookieAuthenticationFilter.class)
                .logout(logout -> logout.disable());
        return http.build();
    }
}
