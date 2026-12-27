package com.inventario.despacho;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DespachoRepository extends JpaRepository<Despacho, Long> {

    /** Trae las líneas y sus productos en una sola consulta. */
    @EntityGraph(attributePaths = {"lineas", "lineas.producto"})
    List<Despacho> findAllByOrderByIdDesc();

    long countByEstado(EstadoDespacho estado);
}
