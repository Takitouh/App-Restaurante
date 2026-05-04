package com.v1.restaurante.exceptionhandler.exceptions;

import lombok.Getter;

@Getter
public class NumMesaExistenteException extends EntityAlreadyExists {
    private final String numMesa;

    public NumMesaExistenteException(String numMesa) {
        super("Intento de crear una mesa con un numero de mesa existente:" + numMesa);
        this.numMesa = numMesa;
    }

}
