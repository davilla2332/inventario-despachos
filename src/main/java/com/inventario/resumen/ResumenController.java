package com.inventario.resumen;

import com.inventario.despacho.DespachoRepository;
import com.inventario.despacho.EstadoDespacho;
import com.inventario.producto.ProductoRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Totales que se muestran en la parte superior de la página. */
@RestController
public class ResumenController {

    public record Resumen(long productos, long unidades, long stockBajo, long despachosPendientes) {
    }

    private final ProductoRepository productos;
    private final DespachoRepository despachos;

    public ResumenController(ProductoRepository productos, DespachoRepository despachos) {
        this.productos = productos;
        this.despachos = despachos;
    }

    @GetMapping("/api/resumen")
    public Resumen resumen() {
        return new Resumen(productos.count(), productos.sumarUnidades(), productos.contarConStockBajo(),
                despachos.countByEstado(EstadoDespacho.PENDIENTE));
    }
}
