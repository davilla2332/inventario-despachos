package com.inventario.comun;

/** El recurso pedido no existe. Responde 404. */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
