package com.v1.restaurante.controller;

import com.v1.restaurante.dto.AuthLogIn;
import com.v1.restaurante.dto.AuthResponse;
import com.v1.restaurante.service.impl.ServiceUserDetails;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/v1/auth")
@RestController
public class AuthController {

    private final ServiceUserDetails serviceUserDetails;

    public AuthController(ServiceUserDetails serviceUserDetails) {
        this.serviceUserDetails = serviceUserDetails;
    }

    @PostMapping("/log-in")
    public ResponseEntity<AuthResponse> logIn(@RequestBody AuthLogIn authLogIn) {
        AuthResponse authResponse = serviceUserDetails.logIn(authLogIn);
        ResponseCookie cookieJWT = ResponseCookie.from("COOKIE_JWT", authResponse.JWT())
                .httpOnly(true)
                .sameSite("lax")
                .secure(false)
                .maxAge(7200)
                .path("/")
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, cookieJWT.toString());
        return ResponseEntity.ok().headers(headers).body(authResponse);
    }

}
