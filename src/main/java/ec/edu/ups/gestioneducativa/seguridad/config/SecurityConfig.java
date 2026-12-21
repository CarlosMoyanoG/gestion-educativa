package ec.edu.ups.gestioneducativa.seguridad.config;

import ec.edu.ups.gestioneducativa.seguridad.service.SeguridadService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SessionRegistry sesiones() {
        return new SessionRegistryImpl();
    }

    @Bean
    HttpSessionEventPublisher eventosSesion() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, SessionRegistry sesiones,
            SeguridadService seguridad,
            PasswordEncoder passwordEncoder) throws Exception {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(seguridad);

        provider.setPasswordEncoder(passwordEncoder);

        http
            .authenticationProvider(provider)

            .csrf(Customizer.withDefaults())

            .requestCache(cache -> cache.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                    .maximumSessions(-1)
                    .sessionRegistry(sesiones)
                    .expiredSessionStrategy(event -> event.getResponse().setStatus(401)))

            .authorizeHttpRequests(auth -> auth

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/health",
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs",
                            "/v3/api-docs/**",
                            "/api/v1/auth/csrf"
                    ).permitAll()

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/auth/me"
                    ).access((a, c) -> new AuthorizationDecision(
                            seguridad.usuarioActual().isPresent()))

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/v1/usuarios/**",
                            "/api/v1/perfiles/**",
                            "/api/v1/permisos/**"
                    ).access((a, c) -> new AuthorizationDecision(
                            seguridad.autorizado("seguridad", "leer")))

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/v1/usuarios"
                    ).access((a, c) -> new AuthorizationDecision(
                            seguridad.autorizado("seguridad", "crear")))

                    .requestMatchers(
                            HttpMethod.PATCH,
                            "/api/v1/usuarios/*/estado"
                    ).access((a, c) -> new AuthorizationDecision(
                            seguridad.autorizado("seguridad", "editar")))

                    .requestMatchers(
                            HttpMethod.PUT,
                            "/api/v1/permisos/**"
                    ).access((a, c) -> new AuthorizationDecision(
                            seguridad.autorizado("seguridad", "editar")))

                    .requestMatchers(HttpMethod.POST, "/api/v1/matriculas/validaciones",
                            "/api/v1/matriculas/confirmaciones")
                    .access((a, c) -> new AuthorizationDecision(
                            seguridad.autorizado("matricula", "crear")))

                    .anyRequest().denyAll())

            .formLogin(login -> login
                    .loginProcessingUrl("/api/v1/auth/login")
                    .usernameParameter("identificador")
                    .passwordParameter("contrasena")
                    .successHandler((request, response, authentication) -> {
                        request.getSession(true)
                                .setMaxInactiveInterval(900);

                        response.setStatus(204);
                    })
                    .failureHandler((request, response, exception) ->
                            response.setStatus(401))
                    .permitAll())

            .logout(logout -> logout
                    .logoutUrl("/api/v1/auth/logout")
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .deleteCookies("JSESSIONID")
                    .logoutSuccessHandler((request, response, authentication) ->
                            response.setStatus(204))
                    .permitAll())

            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                    .accessDeniedHandler((request, response, exception) ->
                            response.setStatus(403)));

        return http.build();
    }
}
