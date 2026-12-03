package com.mibodeguita.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración central de seguridad:
 *  - API sin estado (STATELESS): no hay sesión, cada petición trae su JWT.
 *  - CSRF desactivado (no se usan cookies de sesión).
 *  - CORS habilitado para el frontend Angular (http://localhost:4200).
 *  - Autorización por ROL en cada grupo de endpoints.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;

    @Value("${app.cors.allowed-origins}")
    private String origenesPermitidos;

    public SecurityConfig(JwtService jwtService, UserDetailsService userDetailsService,
                          JsonAuthenticationEntryPoint authenticationEntryPoint,
                          JsonAccessDeniedHandler accessDeniedHandler) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler))
            .authorizeHttpRequests(auth -> auth
                    // ---------- Público (visitantes de la tienda) ----------
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registro",
                            "/api/auth/recuperar", "/api/auth/restablecer").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/tienda/**", "/uploads/**").permitAll()
                    .requestMatchers("/error").permitAll()
                    // ---------- Documentacion Swagger ----------
                    .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                    // ---------- Cliente de la tienda en línea ----------
                    .requestMatchers("/api/mi-cuenta/**").hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.POST, "/api/pedidos").hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.GET, "/api/pedidos/mis-pedidos").hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.PUT, "/api/pedidos/*/cancelar").hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.GET, "/api/pedidos/*").authenticated() // el servicio verifica el dueño
                    // ---------- Personal: ADMIN ----------
                    .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                    .requestMatchers("/api/reportes/top-productos").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/ventas/*/anular").hasRole("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/categorias/**").hasAnyRole("ADMIN", "VENDEDOR")
                    .requestMatchers("/api/productos/**", "/api/categorias/**").hasRole("ADMIN")
                    // ---------- Personal: ADMIN y VENDEDOR ----------
                    .requestMatchers("/api/clientes/**", "/api/ventas/**", "/api/pedidos/**",
                            "/api/reportes/resumen").hasAnyRole("ADMIN", "VENDEDOR")
                    // Mi perfil y demás: cualquier usuario autenticado
                    .anyRequest().authenticated())
            .addFilterBefore(new JwtAuthenticationFilter(jwtService, userDetailsService),
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** Lo usa AuthService para validar usuario y contraseña en el login. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /** CORS: permite que Angular (otro origen/puerto) consuma la API. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origenesPermitidos.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
