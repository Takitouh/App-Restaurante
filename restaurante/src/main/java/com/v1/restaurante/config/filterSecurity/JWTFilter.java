package com.v1.restaurante.config.filterSecurity;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.v1.restaurante.utils.JWTUtils;
import com.v1.restaurante.utils.UserDetailsImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.Optional;

@Slf4j
public class JWTFilter extends OncePerRequestFilter {

    private final JWTUtils jwtUtils;

    public JWTFilter(JWTUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Optional<DecodedJWT> decodedJWT = jwtUtils.obtenerDecodedJWTDeCookies(request);

        if (decodedJWT.isEmpty()) {
            log.debug("No se encontro un JWT en las cookies.");
            filterChain.doFilter(request, response);
            return;
        }

        log.debug("Se encontro un JWT en las cookies.");
        String usuario = decodedJWT.get().getSubject();
        Long idUser = decodedJWT.get().getClaim("idUser").asLong();
        String listaAuth = decodedJWT.get().getClaim("autoridades").asString();
        Collection<GrantedAuthority> listaGrantedAuthority = AuthorityUtils.commaSeparatedStringToAuthorityList(listaAuth);
        UserDetailsImpl userDetails = new UserDetailsImpl(idUser, usuario, listaGrantedAuthority, true, true, true, true, null);

        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, listaGrantedAuthority);

        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        filterChain.doFilter(request, response);
    }

}
