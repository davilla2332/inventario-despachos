package com.inventario;

import java.util.List;

import com.inventario.despacho.DespachoRequest;
import com.inventario.despacho.DespachoService;
import com.inventario.despacho.ViaDespacho;
import com.inventario.movimiento.MovimientoRequest;
import com.inventario.movimiento.MovimientoService;
import com.inventario.movimiento.TipoMovimiento;
import com.inventario.producto.ProductoRequest;
import com.inventario.producto.ProductoService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Carga datos inventados al arrancar en modo demo. */
@Component
@Profile("demo")
public class DatosDemo implements CommandLineRunner {

    private final ProductoService productos;
    private final MovimientoService movimientos;
    private final DespachoService despachos;

    public DatosDemo(ProductoService productos, MovimientoService movimientos, DespachoService despachos) {
        this.productos = productos;
        this.movimientos = movimientos;
        this.despachos = despachos;
    }

    @Override
    public void run(String... args) {
        Long televisor = crear("TV-55", "Televisor 55 pulgadas", "A-01", 10, 42);
        Long telefono = crear("TEL-128", "Teléfono 128 GB", "B-03", 25, 180);
        Long audifonos = crear("AUD-BT", "Audífonos Bluetooth", "B-07", 40, 36);
        Long tablet = crear("TAB-10", "Tablet 10 pulgadas", "B-04", 15, 60);
        Long lavadora = crear("LAV-18", "Lavadora 18 kg", "C-02", 5, 4);

        movimientos.registrar(new MovimientoRequest(tablet, TipoMovimiento.MERMA, 2, "Empaque dañado"));

        Long enviado = despachos.crear(new DespachoRequest("Tienda Central", "Ciudad de Panamá", ViaDespacho.LOCAL,
                List.of(new DespachoRequest.Linea(televisor, 6), new DespachoRequest.Linea(tablet, 10)))).id();
        despachos.despachar(enviado);
        despachos.crear(new DespachoRequest("Distribuidora del Istmo", "San José, Costa Rica", ViaDespacho.TERRESTRE,
                List.of(new DespachoRequest.Linea(telefono, 50), new DespachoRequest.Linea(audifonos, 20))));
        despachos.crear(new DespachoRequest("Hogar y Más", "Bogotá, Colombia", ViaDespacho.AEREA,
                List.of(new DespachoRequest.Linea(televisor, 5), new DespachoRequest.Linea(lavadora, 6))));
    }

    private Long crear(String codigo, String nombre, String ubicacion, int minimo, int cantidad) {
        Long id = productos.crear(new ProductoRequest(codigo, nombre, ubicacion, minimo)).id();
        movimientos.registrar(new MovimientoRequest(id, TipoMovimiento.ENTRADA, cantidad, "Carga inicial"));
        return id;
    }
}
