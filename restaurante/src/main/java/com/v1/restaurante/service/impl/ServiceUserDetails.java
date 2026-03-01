package com.v1.restaurante.service.impl;

import com.v1.restaurante.dto.AuthLogIn;
import com.v1.restaurante.dto.AuthResponse;
import com.v1.restaurante.entity.Usuario;
import com.v1.restaurante.repository.IRepositoryUsuario;
import com.v1.restaurante.utils.JWTUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class ServiceUserDetails implements UserDetailsService {

    private final IRepositoryUsuario repositorioUsuario;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtils jwtUtils;

    public ServiceUserDetails(IRepositoryUsuario repositorioUsuario, PasswordEncoder passwordEncoder, JWTUtils jwtUtils) {
        this.repositorioUsuario = repositorioUsuario;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = repositorioUsuario.obtenerPorNombre(username).orElseThrow(
                () -> {
                    log.error("Usuario {} no encontrado", username);
                    return new UsernameNotFoundException("Usuario (" + username + ") no encontrado.");
                }
        );

        List<GrantedAuthority> listaAuths = new ArrayList<>();

        usuario.getRoles().forEach(rol -> {
            listaAuths.add(new SimpleGrantedAuthority("ROLE_" + rol.getRol()));
        });

        usuario.getRoles().forEach(rol -> {
            rol.getPermisos().forEach(permiso -> {
                listaAuths.add(new SimpleGrantedAuthority(permiso.getPermiso()));
            });
        });

        log.debug("Permisos del usuario {} = {}", username, listaAuths);

        return new User(usuario.getNombre(), usuario.getPassword(), usuario.getActivo(),
                usuario.getCuentaExpirada(), usuario.getCredencialExpirada(),
                usuario.getCuentaBloqueada(), listaAuths);

    }


    public Authentication autenticar(String nombreUsuario, String psw) {
        UserDetails userDetails = this.loadUserByUsername(nombreUsuario);

        if (!Objects.equals(userDetails.getUsername(), nombreUsuario) || !passwordEncoder.matches(psw, userDetails.getPassword())) {
            throw new BadCredentialsException("Usuario o contraseña invalido.");
        }

        return new UsernamePasswordAuthenticationToken(userDetails.getUsername(), userDetails.getPassword(), userDetails.getAuthorities());
    }

    public AuthResponse logIn(AuthLogIn authLogIn) {
        Authentication auth = this.autenticar(authLogIn.nombreUsuario(), authLogIn.psw());
        log.info("Solicitud de login exitoso.");
        SecurityContextHolder.getContext().setAuthentication(auth);
        return new AuthResponse(jwtUtils.crearJWT(auth));
    }


}
