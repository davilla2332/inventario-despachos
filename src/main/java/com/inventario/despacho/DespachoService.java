package com.inventario.despacho;

import java.util.List;

import com.inventario.comun.NoEncontradoException;
import com.inventario.movimiento.MovimientoService;
import com.inventario.movimiento.TipoMovimiento;
import com.inventario.producto.ProductoService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DespachoService {

    private final DespachoRepository despachos;
    private final ProductoService productos;
    private final MovimientoService movimientos;

    public DespachoService(DespachoRepository despachos, ProductoService productos, MovimientoService movimientos) {
        this.despachos = despachos;
        this.productos = productos;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public List<DespachoResponse> listar() {
        return despachos.findAllByOrderByIdDesc().stream().map(DespachoResponse::de).toList();
    }

    /** Crear la orden no toca el stock. El stock baja cuando la mercancía sale. */
    @Transactional
    public DespachoResponse crear(DespachoRequest datos) {
        Despacho despacho = new Despacho(datos.cliente().trim(), datos.destino().trim(), datos.via());
        for (DespachoRequest.Linea linea : datos.lineas()) {
            despacho.agregarLinea(productos.obtener(linea.productoId()), linea.cantidad());
        }
        return DespachoResponse.de(despachos.save(despacho));
    }

    /**
     * Descuenta el stock de todas las líneas y marca la orden como despachada.
     * Todo ocurre en una transacción: si falta stock de un solo producto, se lanza
     * una excepción y la base de datos deshace también los descuentos anteriores.
     */
    @Transactional
    public DespachoResponse despachar(Long id) {
        Despacho despacho = obtener(id);
        despacho.marcarDespachado();
        for (DespachoLinea linea : despacho.getLineas()) {
            movimientos.registrar(linea.getProducto(), TipoMovimiento.SALIDA, linea.getCantidad(), "Despacho #" + id);
        }
        return DespachoResponse.de(despacho);
    }

    @Transactional
    public DespachoResponse cancelar(Long id) {
        Despacho despacho = obtener(id);
        despacho.cancelar();
        return DespachoResponse.de(despacho);
    }

    private Despacho obtener(Long id) {
        return despachos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la orden " + id));
    }
}
