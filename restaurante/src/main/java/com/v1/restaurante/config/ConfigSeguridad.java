package com.v1.restaurante.config;

import com.v1.restaurante.config.filterSecurity.JWTFilter;
import com.v1.restaurante.utils.JWTUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity()
public class ConfigSeguridad {

    private final JWTUtils jwtUtils;
    @Value("${ruta.imagenes}")
    private String rutaCarpetaImagenes;

    public ConfigSeguridad(JWTUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(this.passwordEncoder());
        return authenticationProvider;
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable).sessionManagement(sessionManag -> {
            sessionManag.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        }).authorizeHttpRequests(httpRequest -> {
            httpRequest
                    /* VENDEDOR */
                    .requestMatchers("/api/v1/venta/**", "/api/v1/mesa/get-activas").hasRole("VENDEDOR")
                    /* ADMIN */
                    .requestMatchers("/api/v1/vendedor/**", "/api/v1/categoria-plato/**", "/api/v1/plato/**", "/api/v1/mesa/**"
                    ).hasRole("ADMIN")
                    /* Publico */
                    .requestMatchers("/login", "/menu", "/index.html", "/assets/**", "/*.js", "/*.css", "/imgs/**",
                            "/api/v1/auth/log-in", "/api/v1/menu/**").permitAll()
                    .anyRequest().denyAll();
        }).exceptionHandling(excep -> {
            excep.authenticationEntryPoint(((request, response, authException) -> {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No autorizado");
            }));
        }).addFilterBefore(new JWTFilter(jwtUtils), UsernamePasswordAuthenticationFilter.class).build();
    }
}
