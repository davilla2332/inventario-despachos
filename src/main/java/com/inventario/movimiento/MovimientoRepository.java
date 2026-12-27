package com.inventario.movimiento;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    /** EntityGraph trae el producto en la misma consulta y evita una consulta por fila. */
    @EntityGraph(attributePaths = "producto")
    List<Movimiento> findTop100ByOrderByIdDesc();

    @EntityGraph(attributePaths = "producto")
    List<Movimiento> findTop100ByProductoIdOrderByIdDesc(Long productoId);
}
