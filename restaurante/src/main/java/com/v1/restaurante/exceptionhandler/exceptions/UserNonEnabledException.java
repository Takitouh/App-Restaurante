package com.v1.restaurante.exceptionhandler.exceptions;

import org.springframework.security.core.AuthenticationException;

public class UserNonEnabledException extends AuthenticationException {
    public UserNonEnabledException(String message) {
        super(message);
    }
}
