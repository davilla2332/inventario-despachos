package com.inventario.movimiento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MovimientoRequest(
        @NotNull Long productoId,
        @NotNull TipoMovimiento tipo,
        @Positive int cantidad,
        @Size(max = 200) String motivo) {
}
