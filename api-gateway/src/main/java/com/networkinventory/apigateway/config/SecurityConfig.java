package com.networkinventory.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import jakarta.servlet.DispatcherType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // PASSWORD ENCODER

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // DATABASE AUTHENTICATION

    @Bean
    public JdbcUserDetailsManager userDetailsManager(
            DataSource dataSource
    ) {

        JdbcUserDetailsManager manager =
                new JdbcUserDetailsManager(dataSource);

        manager.setUsersByUsernameQuery(
                "SELECT username, password, enabled " +
                        "FROM dbo.api_users WHERE username = ?"
        );

        manager.setAuthoritiesByUsernameQuery(
                "SELECT username, authority " +
                        "FROM dbo.api_authorities WHERE username = ?"
        );

        manager.setUserExistsSql(
                "SELECT COUNT(*) FROM dbo.api_users WHERE username = ?"
        );

        manager.setCreateUserSql(
                "INSERT INTO dbo.api_users " +
                        "(username, password, enabled) VALUES (?, ?, ?)"
        );

        manager.setCreateAuthoritySql(
                "INSERT INTO dbo.api_authorities " +
                        "(username, authority) VALUES (?, ?)"
        );

        manager.setDeleteUserAuthoritiesSql(
                "DELETE FROM dbo.api_authorities " +
                        "WHERE username = ?"
        );

        manager.setDeleteUserSql(
                "DELETE FROM dbo.api_users WHERE username = ?"
        );

        return manager;
    }

    // SECURITY FILTER CHAIN

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Allow internal error dispatches
                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()

                        // User management: ADMIN only
                        .requestMatchers(
                                "/api/v1/users",
                                "/api/v1/users/**"
                        )
                        .hasRole("ADMIN")

                        // Read operations: USER and ADMIN
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/**"
                        )
                        .hasAnyRole("USER", "ADMIN")

                        // Write operations: ADMIN only
                        .requestMatchers("/api/v1/**")
                        .hasRole("ADMIN")

                        // Deny everything else
                        .anyRequest()
                        .denyAll()
                )

                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}