package com.example.flowershop.config;

import com.example.flowershop.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration
public class SecurityConfig {
    @Value("${app.require-https:false}")
    private boolean requireHttps;
    @Value("${server.port:8080}")
    private int serverPort;
    @Value("${app.security.hsts-enabled:true}")
    private boolean hstsEnabled;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserService users) {
        return username -> users.byUsername(username)
                .map(u -> new User(u.getUsername(), u.getPassword(), u.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority(r.getName())).toList()))
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    // Swagger and REST clients use signed JWTs; browser session cookies do not authenticate this chain.
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurity(HttpSecurity http, JwtAuthenticationConverter converter) throws Exception {
        transport(http);
        http.securityMatcher("/api/**")
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**",
                                "/api/categories", "/api/categories/**").permitAll()
                        .requestMatchers("/api/products", "/api/products/**", "/api/categories",
                                "/api/categories/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/orders/checkout").authenticated()
                        .anyRequest().hasRole("ADMIN"))
                .oauth2ResourceServer(resource -> resource
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
                        .authenticationEntryPoint((request, response, error) -> ApiSecurityErrors.unauthorized(response)))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, error) -> ApiSecurityErrors.unauthorized(response))
                        .accessDeniedHandler((request, response, error) -> ApiSecurityErrors.forbidden(response)));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain pageSecurity(HttpSecurity http) throws Exception {
        transport(http);
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/css/**", "/images/**", "/register", "/login", "/error",
                                "/health", "/access-denied", "/swagger-ui/**", "/swagger-ui.html",
                                "/v3/api-docs/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/manager/**").hasAnyRole("MANAGER", "ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true).failureUrl("/login?error=true").permitAll())
                .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll())
                .exceptionHandling(exception -> exception.accessDeniedPage("/access-denied"));
        return http.build();
    }

    private void transport(HttpSecurity http) throws Exception {
        if (!hstsEnabled) {
            http.headers(headers -> headers.httpStrictTransportSecurity(hsts -> hsts.disable()));
        }
        if (requireHttps) {
            // A hosting-assigned backend port still has public HTTPS on port 443.
            http.portMapper(ports -> ports.http(80).mapsTo(443).http(serverPort).mapsTo(443));
            // Render probes this endpoint over HTTP inside its private network.
            http.redirectToHttps(redirect -> redirect
                    .requestMatchers(request -> !request.isSecure()
                            && !"/health".equals(request.getRequestURI())));
        }
    }
}
