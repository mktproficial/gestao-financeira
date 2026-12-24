package br.com.financeiro.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            @Value("${springdoc.swagger-ui.enabled:true}") boolean swaggerEnabled) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.cors(Customizer.withDefaults());
        http.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.authorizeHttpRequests(auth -> {
            if (swaggerEnabled) {
                auth.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
            }
            auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/actuator/health", "/api/health").permitAll();
            auth.requestMatchers("/api/**").hasRole("ADMIN");
            auth.anyRequest().denyAll();
        });
        http.httpBasic(basic -> basic.authenticationEntryPoint((request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            // Evita popup nativo do navegador quando chamado pelo SPA
            if (!"XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))) {
                response.setHeader("WWW-Authenticate", "Basic realm=\"Financeiro\"");
            }
            String body = "{\"timestamp\":\"" + OffsetDateTime.now() + "\",\"status\":401,\"error\":\"Unauthorized\"," +
                    "\"message\":\"Credenciais inválidas ou sessão não autenticada.\",\"path\":\"" +
                    request.getRequestURI().replace("\"", "") + "\",\"fieldErrors\":[]}";
            response.getWriter().write(body);
        }));
        return http.build();
    }

    @Bean
    @ConditionalOnMissingBean(UserDetailsService.class)
    UserDetailsService userDetailsService(@Value("${app.security.admin.username:admin}") String username,
                                          @Value("${app.security.admin.password:financeiro123}") String password,
                                          @Value("${app.security.viewer.username:}") String viewerUsername,
                                          @Value("${app.security.viewer.password:}") String viewerPassword,
                                          PasswordEncoder encoder) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("Configure APP_ADMIN_USERNAME e APP_ADMIN_PASSWORD para iniciar a API com segurança.");
        }
        List<UserDetails> users = new ArrayList<>();
        users.add(User.withUsername(username).password(encoder.encode(password)).roles("ADMIN").build());
        if (viewerUsername != null && !viewerUsername.isBlank() && viewerPassword != null && !viewerPassword.isBlank()) {
            users.add(User.withUsername(viewerUsername).password(encoder.encode(viewerPassword)).roles("USER").build());
        }
        return new InMemoryUserDetailsManager(users);
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:5173,http://127.0.0.1:5173}") String origins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        config.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
