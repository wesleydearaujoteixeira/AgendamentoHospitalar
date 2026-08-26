package com.example.demo.config;

import com.example.demo.auth2.CustomOAuth2UserService;
import com.example.demo.auth2.OAuth2SuccessHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecuirtyConfig {

    @Autowired
    private OAuth2SuccessHandler successHandler;

    @Autowired
    private CustomOAuth2UserService customOAuth2UserService;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    /** Origens liberadas no CORS, separadas por virgula (app.cors.allowed-origins). */
    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        // pré-flight CORS liberado
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // fluxo de login OAuth e WebSocket
                        .requestMatchers("/oauth2/**", "/login/**").permitAll()
                        .requestMatchers("/ws/**", "/ws-sockjs/**").permitAll()
                        // cadastro base / notificação de teste — públicos por enquanto
                        .requestMatchers(HttpMethod.POST, "/medicos", "/especialidades").permitAll()
                        .requestMatchers("/notificacoes/**").permitAll()
                        // >>> conteúdo protegido: só logado (JWT emitido no OAuth) <<<
                        .requestMatchers(HttpMethod.POST, "/consultas").authenticated()
                        .requestMatchers(HttpMethod.GET, "/consultas/minhas").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/consultas/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/exames/agendar").authenticated()
                        .requestMatchers(HttpMethod.GET, "/exames/meus").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/exames/agendamentos/**").authenticated()
                        .requestMatchers("/pacientes/**").authenticated()
                        .anyRequest().permitAll()
                )
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo ->
                                userInfo.userService(customOAuth2UserService)
                        )
                        .successHandler(successHandler)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        // Cada origem sem barra no final! Vem de APP_CORS_ALLOWED_ORIGINS em producao.
        config.setAllowedOrigins(
                Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .filter(origem -> !origem.isEmpty())
                        .toList()
        );
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
