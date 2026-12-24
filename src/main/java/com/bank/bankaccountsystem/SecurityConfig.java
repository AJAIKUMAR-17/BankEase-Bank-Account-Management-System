
package com.bank.bankaccountsystem;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    // EMPLOYEE SECURITY
    @Bean
    @Order(1)
    public SecurityFilterChain employeeSecurity(
            HttpSecurity http,
            AuthenticationManager authenticationManager)
            throws Exception {

        http
            .securityMatcher(
                "/employee/**",
                "/create-account",
                "/view-account",
                "/search-account",
                "/deposit",
                "/withdraw",
                "/transaction-control",
                "/freeze-account",
                "/unfreeze-account",
                "/transaction-history",
                "/transaction-history-search",
                "/transfer",
                "/update-account",
                "/close-account"
            )
            .authenticationManager(authenticationManager)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/employee/login").permitAll()
                .anyRequest().hasRole("EMPLOYEE")
            )
            .formLogin(login -> login
                .loginPage("/employee/login")
                .loginProcessingUrl("/employee/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/employee/dashboard", true)
                .failureUrl("/employee/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/employee/logout")
                .logoutSuccessUrl("/employee/login?logout")
                .permitAll()
            );

        return http.build();
    }

    // CUSTOMER SECURITY
    @Bean
    @Order(2)
    public SecurityFilterChain customerSecurity(
            HttpSecurity http,
            AuthenticationManager authenticationManager)
            throws Exception {

        http
            .securityMatcher(
                "/customer/**",
                "/",
                "/error",
                "/style.css",
                "/css/**",
                "/js/**",
                "/images/**",
                "/favicon.ico"
            )
            .authenticationManager(authenticationManager)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/customer/register",
                    "/customer/login",
                    "/error",
                    "/style.css",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()
                .requestMatchers("/customer/**").hasRole("CUSTOMER")
                .anyRequest().denyAll()
            )
            .formLogin(login -> login
                .loginPage("/customer/login")
                .loginProcessingUrl("/customer/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/customer/dashboard", true)
                .failureUrl("/customer/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/customer/logout")
                .logoutSuccessUrl("/customer/login?logout")
                .permitAll()
            );

        return http.build();
    }

    // BLOCK ALL OTHER UNMATCHED URLS
    @Bean
    @Order(3)
    public SecurityFilterChain fallbackSecurity(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().denyAll()
            );

        return http.build();
    }
}
