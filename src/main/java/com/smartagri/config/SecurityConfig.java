package com.smartagri.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import java.util.UUID;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService users(PasswordEncoder encoder,
            @Value("${app.admin.password:}") String password,
            @Value("${AGRI_VIEWER_PASSWORD:}") String viewerPassword) {
        var manager = new InMemoryUserDetailsManager();
        // Missing credentials disable predictable access rather than providing a default password.
        manager.createUser(User.withUsername("admin").password(encoder.encode(secret(password))).roles("ADMIN").build());
        manager.createUser(User.withUsername("viewer").password(encoder.encode(secret(viewerPassword))).roles("VIEWER").build());
        return manager;
    }

    private String secret(String configured) {
        return configured.isBlank() ? UUID.randomUUID().toString() : configured;
    }

    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/style.css", "/ui.js", "/report-filters.js", "/images/**", "/error").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/logout").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.HEAD, "/**").authenticated()
                .anyRequest().hasRole("ADMIN"))
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/dashboard", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .build();
    }
}
