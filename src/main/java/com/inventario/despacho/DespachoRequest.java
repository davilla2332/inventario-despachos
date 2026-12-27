package com.inventario.despacho;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DespachoRequest(
        @NotBlank @Size(max = 120) String cliente,
        @NotBlank @Size(max = 120) String destino,
        @NotNull ViaDespacho via,
        @NotEmpty List<@Valid @NotNull Linea> lineas) {

    public record Linea(@NotNull Long productoId, @Positive int cantidad) {
    }
}
