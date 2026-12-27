package com.inventario.comun;

/** La petición es válida, pero rompe una regla del almacén. Responde 409. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
