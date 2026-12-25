package com.hemanth.shelfwise.config;

import com.hemanth.shelfwise.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

        private final JwtAuthFilter jwtAuthFilter;

        public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
                this.jwtAuthFilter = jwtAuthFilter;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public RoleHierarchy roleHierarchy() {
                return RoleHierarchyImpl.withDefaultRolePrefix()
                                .role("ADMIN").implies("AUTHOR")
                                .role("AUTHOR").implies("USER")
                                .build();
        }

        @Bean
        public UserDetailsService userDetailsService(UserRepository userRepository) {
                return username -> userRepository.findByUsername(username)
                                .map(u -> new org.springframework.security.core.userdetails.User(
                                                u.getUsername(),
                                                u.getPasswordHash(),
                                                u.isEnabled(),
                                                true, true, true,
                                                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))))
                                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        }

        // Chain 1: Stateless JWT for /api/**
        @Bean
        @Order(1)
        public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
                return http
                                .securityMatcher("/api/**")
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/api/auth/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/books/recommendations")
                                                .authenticated()
                                                .requestMatchers(HttpMethod.GET, "/api/books", "/api/books/*",
                                                                "/api/books/*/reviews")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/books")
                                                .hasAnyRole("AUTHOR", "ADMIN")
                                                .requestMatchers(HttpMethod.PUT, "/api/books/*")
                                                .hasAnyRole("AUTHOR", "ADMIN")
                                                .requestMatchers(HttpMethod.DELETE, "/api/books/*").hasRole("ADMIN")
                                                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/api/author/**").hasRole("AUTHOR")
                                                .anyRequest().authenticated())
                                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                                .build();
        }

        // Chain 2: Session + Form Login with CSRF ON for Thymeleaf web pages
        @Bean
        @Order(2)
        public SecurityFilterChain webFilterChain(HttpSecurity http) throws Exception {
                return http
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/", "/books", "/books/*", "/login", "/register",
                                                                "/error",
                                                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                                                "/css/**", "/js/**")
                                                .permitAll()
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/author/**").hasRole("AUTHOR")
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .defaultSuccessUrl("/books", true)
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/books")
                                                .permitAll())
                                .build();
        }
}