package com.inventario.producto;

import java.util.List;

import com.inventario.comun.NoEncontradoException;
import com.inventario.comun.ReglaNegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productos;

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> buscar(String texto, boolean soloStockBajo) {
        return productos.buscar(texto.trim(), soloStockBajo).stream().map(ProductoResponse::de).toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest datos) {
        String codigo = normalizar(datos.codigo());
        validarCodigoLibre(codigo, null);
        Producto producto = new Producto(codigo, datos.nombre().trim(), datos.ubicacion(), datos.stockMinimo());
        return ProductoResponse.de(productos.save(producto));
    }

    @Transactional
    public ProductoResponse editar(Long id, ProductoRequest datos) {
        Producto producto = obtener(id);
        String codigo = normalizar(datos.codigo());
        validarCodigoLibre(codigo, id);
        // No hace falta llamar a save(): JPA guarda los cambios al terminar la transacción.
        producto.actualizar(codigo, datos.nombre().trim(), datos.ubicacion(), datos.stockMinimo());
        return ProductoResponse.de(producto);
    }

    @Transactional(readOnly = true)
    public Producto obtener(Long id) {
        return productos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el producto " + id));
    }

    private void validarCodigoLibre(String codigo, Long idActual) {
        productos.findByCodigo(codigo)
                .filter(existente -> !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new ReglaNegocioException("Ya existe un producto con el código " + codigo);
                });
    }

    private static String normalizar(String codigo) {
        return codigo.trim().toUpperCase();
    }
}
