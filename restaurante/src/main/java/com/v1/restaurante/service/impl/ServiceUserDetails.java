package com.v1.restaurante.service.impl;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.v1.restaurante.dto.AuthLogIn;
import com.v1.restaurante.dto.AuthResponse;
import com.v1.restaurante.dto.CrearVendedorDTO;
import com.v1.restaurante.dto.EditarVendedorDTO;
import com.v1.restaurante.entity.Rol;
import com.v1.restaurante.entity.Usuario;
import com.v1.restaurante.exceptionhandler.exceptions.UserNonEnabledException;
import com.v1.restaurante.repository.IRepositoryRol;
import com.v1.restaurante.repository.IRepositoryUsuario;
import com.v1.restaurante.utils.JWTUtils;
import com.v1.restaurante.utils.UserDetailsImpl;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.security.auth.login.AccountLockedException;
import java.util.*;

@Service
@Slf4j
public class ServiceUserDetails implements UserDetailsService {

    private final IRepositoryUsuario repositoryUsuario;
    private final IRepositoryRol repositoryRol;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtils jwtUtils;

    public ServiceUserDetails(IRepositoryUsuario repositoryUsuario, IRepositoryRol repositoryRol, PasswordEncoder passwordEncoder, JWTUtils jwtUtils) {
        this.repositoryUsuario = repositoryUsuario;
        this.repositoryRol = repositoryRol;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Transactional
    public Usuario createUserDetailsVendedor(CrearVendedorDTO vendedorDTO) throws BadRequestException {
        // Throw if psw and confirmPsw are different.
        if (!Objects.equals(vendedorDTO.password(), vendedorDTO.confirmPassword())){
            throw new BadRequestException("La contraseña y la confirmacion no coincinden.");
        }

        Rol rolVendedor = repositoryRol.findByRol("VENDEDOR");
        Set<Rol> rolList = new HashSet<>();
        rolList.add(rolVendedor);

        boolean estado = vendedorDTO.estado().equals("ACTIVO");

        Usuario usuario = new Usuario(null, vendedorDTO.nombre(), passwordEncoder.encode(vendedorDTO.password()), estado, true, true, true, null, null, rolList);
        repositoryUsuario.save(usuario);
        return usuario;
    }

    @Transactional
    public Usuario editUserDetailsVendedor(EditarVendedorDTO vendedorDTO, Long idUser) {
        Usuario usuario = repositoryUsuario.findById(idUser).orElseThrow(() -> new EntityNotFoundException("No se encontro las credenciales de usuario con ID: " + idUser));
        boolean estado = vendedorDTO.estado().equals("ACTIVO");

        usuario.setEnabled(estado);
        usuario.setNombre(Objects.equals(vendedorDTO.nombre(), usuario.getNombre()) ? usuario.getNombre() : vendedorDTO.nombre());

        if (!Objects.equals(vendedorDTO.password(), "")) {
            log.debug("Actualizada la contraseña de las credenciales de usuario con ID: {} correctamente", idUser);
            usuario.setPassword(passwordEncoder.encode(vendedorDTO.password()));
        }

        repositoryUsuario.save(usuario);
        return usuario;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = repositoryUsuario.obtenerPorNombre(username).orElseThrow(
                () -> {
                    log.error("Usuario {} no encontrado", username);
                    return new UsernameNotFoundException("Usuario (" + username + ") no encontrado.");
                }
        );

        if (!usuario.getEnabled()){
            throw new UserNonEnabledException("El usuario " + usuario.getNombre() + " no esta activo actualmente.");
        }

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

        return new UserDetailsImpl(usuario.getId(), usuario.getNombre(), listaAuths,
                usuario.getAccountNonExpired(), usuario.getAccountNonLocked(), usuario.getCredentialsNonExpired(),
                usuario.getEnabled(), usuario.getPassword());

    }


    public Authentication autenticar(String nombreUsuario, String psw) {
        UserDetails userDetails = this.loadUserByUsername(nombreUsuario);

        if (!Objects.equals(userDetails.getUsername(), nombreUsuario) || !passwordEncoder.matches(psw, userDetails.getPassword())) {
            throw new BadCredentialsException("Usuario o contraseña invalido.");
        }

        return new UsernamePasswordAuthenticationToken(userDetails, userDetails.getPassword(), userDetails.getAuthorities());
    }

    public AuthResponse logIn(AuthLogIn authLogIn) {
        Authentication auth = this.autenticar(authLogIn.nombreUsuario(), authLogIn.psw());
        log.info("Solicitud de login exitoso.");
        SecurityContextHolder.getContext().setAuthentication(auth);

        String jwtString = jwtUtils.crearJWT(auth);
        DecodedJWT decodedJWT = jwtUtils.stringJWTADecodedJWT(jwtString);

        String[] rolesArray = jwtUtils.obtenerClaimEspecifico(decodedJWT, "autoridades").asString().split(",");
        List<String> rolesList = Arrays.stream(rolesArray).filter(rol -> rol.contains("ROLE_")).toList();

        return new AuthResponse(jwtString, rolesList);
    }


}
