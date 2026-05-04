package com.v1.restaurante.exceptionhandler;

import com.v1.restaurante.exceptionhandler.exceptions.EntityAlreadyExists;
import com.v1.restaurante.exceptionhandler.exceptions.NumMesaExistenteException;
import com.v1.restaurante.exceptionhandler.exceptions.UserNonEnabledException;
import com.v1.restaurante.exceptionhandler.exceptions.VendedorEstadoInvalido;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.parsing.Problem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;

@ControllerAdvice
public class GlobalHandlerException {
    @ExceptionHandler(exception = {MethodArgumentNotValidException.class})
    public ProblemDetail exceptionMethodArgumentNotValidException(MethodArgumentNotValidException e){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La solicitud del cliente no es valida porque alguno de sus campos es invalido CAUSA: " + e.getMessage());
        problemDetail.setTitle("Error en los campos de la solicitud del cliente.");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }


    @ExceptionHandler(exception = {HttpClientErrorException.BadRequest.class})
    public ProblemDetail exceptionHandlerBadRequest(BadRequestException e){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "La solicitud del cliente no es valida CAUSA:" + e.getCause().toString());
        problemDetail.setTitle("Error en la solicitud del cliente.");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }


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

    @ExceptionHandler(exception = {NumMesaExistenteException.class})
    public ProblemDetail ExceptionHandlerNumMesaDuplicado(NumMesaExistenteException numMesaExistenteException) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Ya existe una mesa con el numero:" + numMesaExistenteException.getNumMesa());
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

    @ExceptionHandler(exception = {UserNonEnabledException.class})
    public ProblemDetail exceptionMethodArgumentNotValidException(UserNonEnabledException e){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "El usuario enviado al login no esta activo, no es posible completar la autenticacion.");
        problemDetail.setTitle("Error en la autenticacion del usuario.");
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("type", "USER_NOT_ENABLED");

        return problemDetail;
    }

    @ExceptionHandler(exception = {VendedorEstadoInvalido.class})
    public ProblemDetail exceptionHandlerInvalidSellerState(VendedorEstadoInvalido e){
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "No esta permitido editar un vendedor ELIMINADO.");
        problemDetail.setTitle("Error en la solicitud para editar el vendedor.");
        problemDetail.setProperty("timestamp", Instant.now());

        return problemDetail;
    }

}
