
package com.bank.bankaccountsystem;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/customer/register",
                    "/customer/login",
                    "/error",
                    "/style.css"
                ).permitAll()
                .requestMatchers("/customer/**").hasRole("CUSTOMER")
                .anyRequest().permitAll()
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
}
