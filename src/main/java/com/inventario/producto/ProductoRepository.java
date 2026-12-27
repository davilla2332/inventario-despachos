package com.inventario.producto;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigo(String codigo);

    @Query("""
            select p from Producto p
            where lower(p.codigo) like lower(concat('%', :texto, '%'))
               or lower(p.nombre) like lower(concat('%', :texto, '%'))
            order by p.codigo
            """)
    List<Producto> buscar(String texto);

    @Query("select count(p) from Producto p where p.stock <= p.stockMinimo")
    long contarConStockBajo();

    @Query("select coalesce(sum(p.stock), 0) from Producto p")
    long sumarUnidades();
}
