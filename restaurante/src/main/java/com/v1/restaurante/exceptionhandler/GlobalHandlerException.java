package com.v1.restaurante.exceptionhandler;

import com.v1.restaurante.exceptionhandler.exceptions.EntityAlreadyExists;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;

@ControllerAdvice
public class GlobalHandlerException {
    @ExceptionHandler(exception = {BadCredentialsException.class, UsernameNotFoundException.class})
    public ProblemDetail ExceptionHandlerBadCredentials() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Usuario o contraseña invalidos.");
        problemDetail.setTitle("Error de autenticacion");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }
    @ExceptionHandler(exception = EntityAlreadyExists.class)
    public ProblemDetail ExceptionHandlerEntityAlreadyExists(EntityAlreadyExists e) {
        final String msj = e.getMessage();
        final int separador = msj.indexOf(':');
        // Se suma 2 para que la substring empiece luego del : y un espacio
        final String nombre = msj.substring(separador + 2);
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe una entidad con el nombre:" + nombre);
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

    @ExceptionHandler(exception = {HttpClientErrorException.UnsupportedMediaType.class})
    public ProblemDetail ExceptionHandlerInvalidImage() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El archivo de imagen no es valido.");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

}
