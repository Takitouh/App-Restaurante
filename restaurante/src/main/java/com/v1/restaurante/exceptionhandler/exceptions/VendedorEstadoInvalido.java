package com.v1.restaurante.exceptionhandler.exceptions;

public class VendedorEstadoInvalido extends IllegalArgumentException {
    public VendedorEstadoInvalido() {
        super("No se puede editar un vendedor con estado ELIMINADO.");
    }
}
