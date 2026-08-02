package com.shopspring.shopspring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.shopspring.shopspring.service.impl.CustomUserDetailsService;

/**
 * SPRING SECURITY CONFIGURATION
 *
 * @Configuration  = contains @Bean factory methods
 * @EnableWebSecurity = activates Spring Security
 * @EnableMethodSecurity = enables @PreAuthorize on methods
 *
 * This class defines:
 *   1. Which URLs are public vs. protected
 *   2. Login page and success/failure URLs
 *   3. Logout behavior
 *   4. Password encoding (BCrypt)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
 
    private final CustomUserDetailsService userDetailsService;
 
    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }
 
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
//                .requestMatchers(
//                    "/", "/products/**",
//                    "/register", "/login",
//                    "/api/products/**",
//                    "/api/categories/**",
//                    "/api/auth/**",
//                    "/css/**", "/js/**",
//                    "/images/**", "/webjars/**",
//                    "/error"                        // FIX: permit /error so error pages load
//                ).permitAll()
            		.requestMatchers(
            			    "/", "/products/**",
            			    "/register", "/login",
            			    "/favicon.ico",          // ← add this line
            			    "/css/**", "/js/**",
            			    "/images/**", "/webjars/**"
            			).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/products").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .usernameParameter("email")
                .passwordParameter("password")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .deleteCookies("JSESSIONID")
                .invalidateHttpSession(true)
                .permitAll()
            );
 
        return http.build();
    }
 
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
 
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
}