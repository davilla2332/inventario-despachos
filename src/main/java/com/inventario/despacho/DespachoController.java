package com.inventario.despacho;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/despachos")
public class DespachoController {

    private final DespachoService servicio;

    public DespachoController(DespachoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DespachoResponse> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DespachoResponse crear(@Valid @RequestBody DespachoRequest datos) {
        return servicio.crear(datos);
    }

    @PostMapping("/{id}/despachar")
    public DespachoResponse despachar(@PathVariable Long id) {
        return servicio.despachar(id);
    }

    @PostMapping("/{id}/cancelar")
    public DespachoResponse cancelar(@PathVariable Long id) {
        return servicio.cancelar(id);
    }
}
