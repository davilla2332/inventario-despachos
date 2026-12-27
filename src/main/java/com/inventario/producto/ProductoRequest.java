package com.inventario.producto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Datos que envía el usuario para crear o editar un producto. */
public record ProductoRequest(
        @NotBlank @Size(max = 40) String codigo,
        @NotBlank @Size(max = 120) String nombre,
        @Size(max = 40) String ubicacion,
        @PositiveOrZero int stockMinimo) {
}
