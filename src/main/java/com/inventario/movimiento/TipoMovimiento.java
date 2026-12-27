package com.inventario.movimiento;

public enum TipoMovimiento {
    ENTRADA,
    SALIDA,
    /** Mercancía dañada o perdida. */
    MERMA,
    /** Mercancía que un cliente devuelve en buen estado. */
    DEVOLUCION
}
