package com.v1.restaurante.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class JWTUtils {

    @Value("security.jwt.user.generator")
    private String userGenerator;

    @Value("security.jwt.private.key")
    private String keyJWT;

    public String crearJWT(Authentication auth) {
        Algorithm algorithm = Algorithm.HMAC256(this.keyJWT);
        UserDetailsImpl user = (UserDetailsImpl) auth.getPrincipal();

        String usuario = user.getUsername();
        String listaAuth = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(
                Collectors.joining(",")
        );

        String jwt = JWT.create().withIssuer(this.userGenerator)
                .withSubject(usuario)
                .withIssuedAt(new Date())
                .withClaim("autoridades", listaAuth)
                .withClaim("idUser", user.getIdUser())
                // 2 horas de vida
                .withExpiresAt(new Date(System.currentTimeMillis() + 7200000))
                .withJWTId(UUID.randomUUID().toString())
                .withNotBefore(new Date())
                .sign(algorithm);

        return jwt;
    }

    public DecodedJWT verificarJWT(String jwt) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(this.keyJWT);
            JWTVerifier jwtVerifier = JWT.require(algorithm).withIssuer(this.userGenerator).build();
            return jwtVerifier.verify(jwt);
        } catch (JWTVerificationException e) {
            throw new JWTVerificationException("Verificacion de JWT fallida.", e.getCause());
        }
    }

    public DecodedJWT stringJWTADecodedJWT(String jwt) {
        return JWT.decode(jwt);
    }

    public Claim obtenerClaimEspecifico(DecodedJWT token, String nombreClaim) {
        return token.getClaim(nombreClaim);
    }

    public Map<String, Claim> obtenerClaims(DecodedJWT token) {
        return token.getClaims();
    }

    public Optional<DecodedJWT> obtenerDecodedJWTDeCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return Optional.empty();
        }

        // Obtenemos la cookie con la llave JWT_COOKIE
        Optional<Cookie> cookieJWT = Arrays.stream(cookies).filter(cookie -> cookie.getName().equals("COOKIE_JWT")
        ).findFirst();

        if (cookieJWT.isEmpty()) {
            return Optional.empty();
        }

        String stringJWT = cookieJWT.get().getValue();
        DecodedJWT decodedJWT = this.verificarJWT(stringJWT);
        return Optional.of(decodedJWT);
    }

}
