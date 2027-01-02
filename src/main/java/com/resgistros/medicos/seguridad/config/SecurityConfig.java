package com.resgistros.medicos.seguridad.config;

import static com.resgistros.medicos.usuario.model.Rol.ADMIN;
import static com.resgistros.medicos.usuario.model.Rol.DOCTOR;
import static com.resgistros.medicos.usuario.model.Rol.SECRETARIA;
import static com.resgistros.medicos.usuario.model.Rol.TRIAJE;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.resgistros.medicos.seguridad.service.TokenService;
import com.resgistros.medicos.shared.exception.ForbiddenException;
import com.resgistros.medicos.shared.exception.UnauthorizedException;
import com.resgistros.medicos.usuario.model.Rol;

import jakarta.servlet.DispatcherType;

/**
 * Quién puede usar cada endpoint. Se aplica la primera regla que coincide, por eso
 * las más específicas van antes. Que un doctor solo trabaje con lo suyo se
 * comprueba en los servicios, porque depende de los datos.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain seguridad(HttpSecurity http, TokenService tokenService,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errores) throws Exception {

        // Envían el error a GlobalExceptionHandler, para que responda con el mismo formato que los demás
        AuthenticationEntryPoint sinSesion = (request, response, ex) -> errores.resolveException(request, response,
                null, new UnauthorizedException("Inicie sesion para continuar"));
        AccessDeniedHandler sinPermiso = (request, response, ex) -> errores.resolveException(request, response,
                null, new ForbiddenException("No tiene permiso para realizar esta accion"));

        return http
                .cors(Customizer.withDefaults())
                // CSRF protege sesiones con cookies; aquí el token va en una cabecera
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(permisos -> permisos
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        .requestMatchers("/api/v1/auth/login").permitAll()
                        .requestMatchers("/api/v1/auth/**").authenticated()

                        // Datos médicos
                        .requestMatchers("/api/v1/pacientes/*/consultas").hasAnyRole(roles(DOCTOR))
                        .requestMatchers("/api/v1/consultas/**").hasAnyRole(roles(DOCTOR))
                        .requestMatchers("/api/v1/cie10/**").hasAnyRole(roles(DOCTOR))
                        .requestMatchers("/api/v1/historias/**").hasAnyRole(roles(DOCTOR))
                        .requestMatchers("/api/v1/triajes/**").hasAnyRole(roles(TRIAJE, DOCTOR))
                        .requestMatchers("/api/v1/reportes/**").hasAnyRole(roles(DOCTOR))

                        // Pacientes, doctores, horarios y citas: todos los ven, la secretaria los modifica
                        .requestMatchers(HttpMethod.GET, "/api/v1/pacientes/**", "/api/v1/doctor/**",
                                "/api/v1/citas/**").authenticated()
                        .requestMatchers("/api/v1/pacientes/**", "/api/v1/doctor/**",
                                "/api/v1/citas/**").hasAnyRole(roles(SECRETARIA))

                        // Usuarios, y cualquier endpoint nuevo que se olvide agregar aquí
                        .anyRequest().hasRole(ADMIN.name()))
                .oauth2ResourceServer(servidor -> servidor
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(tokenService::autenticar))
                        .authenticationEntryPoint(sinSesion)
                        .accessDeniedHandler(sinPermiso))
                .exceptionHandling(e -> e.authenticationEntryPoint(sinSesion).accessDeniedHandler(sinPermiso))
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // El administrador siempre está incluido
    private static String[] roles(Rol... roles) {
        String[] nombres = new String[roles.length + 1];
        nombres[0] = ADMIN.name();
        for (int i = 0; i < roles.length; i++)
            nombres[i + 1] = roles[i].name();
        return nombres;
    }

}
