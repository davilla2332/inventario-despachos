package com.inventario.producto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String ubicacion,
        int stock,
        int stockMinimo,
        boolean stockBajo) {

    static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getUbicacion(),
                p.getStock(), p.getStockMinimo(), p.tieneStockBajo());
    }
}
