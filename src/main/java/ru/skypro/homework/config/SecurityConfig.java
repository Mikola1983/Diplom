package ru.skypro.homework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
@EnableMethodSecurity
@Profile("!test")
public class SecurityConfig {

    private static final String[] AUTH_WHITELIST = {
            "/swagger-resources/**",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/webjars/**",
            "/login",
            "/register"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource, PasswordEncoder passwordEncoder) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);

        manager.setUsersByUsernameQuery(
                "SELECT email, password, enabled FROM users WHERE email = ?"
        );
        manager.setAuthoritiesByUsernameQuery(
                "SELECT email, role FROM users WHERE email = ?"
        );
        manager.setUserExistsSql(
                "SELECT COUNT(*) FROM users WHERE email = ?"
        );

        if (!manager.userExists("admin@example.com")) {
            manager.createUser(User.builder()
                    .username("admin@example.com")
                    .password(passwordEncoder.encode("admin123"))
                    .roles("ADMIN")
                    .build());
            System.out.println("Администратор admin@example.com создан автоматически.");
        }
        return manager;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .authorizeHttpRequests(auth -> auth
                        // Только GET /ads без авторизации
                        .mvcMatchers(HttpMethod.GET, "/ads").permitAll()

                        // Остальные операции на /ads и /comments требуют роли USER или ADMIN
                        .mvcMatchers(HttpMethod.POST, "/ads/**", "/ads/{id}/image").hasAnyRole("USER", "ADMIN")
                        .mvcMatchers(HttpMethod.PUT, "/ads/**", "/users/me", "/users/me/image").hasAnyRole("USER", "ADMIN")
                        .mvcMatchers(HttpMethod.DELETE, "/ads/**").hasAnyRole("USER", "ADMIN")

                        // Если есть отдельные эндпоинты /comments/**
                        .mvcMatchers(HttpMethod.POST, "/comments").hasAnyRole("USER", "ADMIN")
                        .mvcMatchers(HttpMethod.PUT, "/comments/{id}").hasAnyRole("USER", "ADMIN")
                        .mvcMatchers(HttpMethod.DELETE, "/comments/{id}").hasAnyRole("USER", "ADMIN")

                        .mvcMatchers(AUTH_WHITELIST).permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}