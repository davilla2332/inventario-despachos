package com.inventario.despacho;

import java.time.Instant;
import java.util.List;

public record DespachoResponse(
        Long id,
        String cliente,
        String destino,
        ViaDespacho via,
        EstadoDespacho estado,
        Instant creadoEn,
        Instant despachadoEn,
        List<Linea> lineas) {

    public record Linea(String codigo, String producto, int cantidad) {
    }

    static DespachoResponse de(Despacho d) {
        List<Linea> lineas = d.getLineas().stream()
                .map(l -> new Linea(l.getProducto().getCodigo(), l.getProducto().getNombre(), l.getCantidad()))
                .toList();
        return new DespachoResponse(d.getId(), d.getCliente(), d.getDestino(), d.getVia(), d.getEstado(),
                d.getCreadoEn(), d.getDespachadoEn(), lineas);
    }
}
