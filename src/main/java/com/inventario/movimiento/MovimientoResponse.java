package com.inventario.movimiento;

import java.time.Instant;

public record MovimientoResponse(
        Long id,
        String codigo,
        String producto,
        TipoMovimiento tipo,
        int cantidad,
        int stockResultante,
        String motivo,
        Instant fecha) {

    static MovimientoResponse de(Movimiento m) {
        return new MovimientoResponse(m.getId(), m.getProducto().getCodigo(), m.getProducto().getNombre(),
                m.getTipo(), m.getCantidad(), m.getStockResultante(), m.getMotivo(), m.getFecha());
    }
}
