package com.example.quizmaster.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/student/login", "/admin/login", "/register", "/css/**", "/js/**", "/images/**", "/error").permitAll()
                .requestMatchers("/admin/**", "/admin/quizzes/**", "/admin/quizzes/edit/**", "/admin/quizzes/*/results").hasAuthority("admin")
                .requestMatchers("/student/**", "/quiz/**").hasAnyAuthority("student", "admin")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {
                    // Redirect based on user role
                    if (authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("admin"))) {
                        response.sendRedirect("/admin/dashboard");
                    } else {
                        response.sendRedirect("/student/dashboard");
                    }
                })
                .failureHandler((request, response, exception) -> {
                    // Get the referer to redirect back to the correct login page
                    String referer = request.getHeader("Referer");
                    String redirectUrl = "/student/login?error";
                    
                    if (referer != null && referer.contains("/admin/login")) {
                        redirectUrl = "/admin/login?error";
                    }
                    
                    response.sendRedirect(redirectUrl);
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/student/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**")); // For potential API endpoints

        return http.build();
    }
}
