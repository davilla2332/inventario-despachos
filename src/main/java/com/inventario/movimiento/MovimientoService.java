package com.inventario.movimiento;

import java.util.List;

import com.inventario.producto.Producto;
import com.inventario.producto.ProductoService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoService {

    private final MovimientoRepository movimientos;
    private final ProductoService productos;

    public MovimientoService(MovimientoRepository movimientos, ProductoService productos) {
        this.movimientos = movimientos;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(Long productoId) {
        List<Movimiento> lista = productoId == null
                ? movimientos.findTop100ByOrderByIdDesc()
                : movimientos.findTop100ByProductoIdOrderByIdDesc(productoId);
        return lista.stream().map(MovimientoResponse::de).toList();
    }

    @Transactional
    public MovimientoResponse registrar(MovimientoRequest datos) {
        Producto producto = productos.obtener(datos.productoId());
        return MovimientoResponse.de(registrar(producto, datos.tipo(), datos.cantidad(), datos.motivo()));
    }

    /** Único lugar que cambia el stock, así cada cambio queda en el historial. */
    @Transactional
    public Movimiento registrar(Producto producto, TipoMovimiento tipo, int cantidad, String motivo) {
        switch (tipo) {
            case ENTRADA, DEVOLUCION -> producto.agregarStock(cantidad);
            case SALIDA, MERMA -> producto.retirarStock(cantidad);
        }
        return movimientos.save(new Movimiento(producto, tipo, cantidad, motivo));
    }
}
