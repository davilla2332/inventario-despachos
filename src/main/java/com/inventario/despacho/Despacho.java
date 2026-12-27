package com.inventario.despacho;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.inventario.comun.ReglaNegocioException;
import com.inventario.producto.Producto;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;

@Entity
public class Despacho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cliente;
    private String destino;

    @Enumerated(EnumType.STRING)
    private ViaDespacho via;

    @Enumerated(EnumType.STRING)
    private EstadoDespacho estado;

    private Instant creadoEn;
    private Instant despachadoEn;

    /** Evita que dos personas despachen la misma orden a la vez. */
    @Version
    private long version;

    @OneToMany(mappedBy = "despacho", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DespachoLinea> lineas = new ArrayList<>();

    protected Despacho() {
    }

    public Despacho(String cliente, String destino, ViaDespacho via) {
        this.cliente = cliente;
        this.destino = destino;
        this.via = via;
        this.estado = EstadoDespacho.PENDIENTE;
        this.creadoEn = Instant.now();
    }

    public void agregarLinea(Producto producto, int cantidad) {
        boolean repetido = lineas.stream().anyMatch(l -> l.getProducto().getId().equals(producto.getId()));
        if (repetido) {
            throw new ReglaNegocioException("El producto " + producto.getCodigo() + " está repetido en la orden");
        }
        lineas.add(new DespachoLinea(this, producto, cantidad));
    }

    public void marcarDespachado() {
        exigirPendiente();
        estado = EstadoDespacho.DESPACHADO;
        despachadoEn = Instant.now();
    }

    public void cancelar() {
        exigirPendiente();
        estado = EstadoDespacho.CANCELADO;
    }

    private void exigirPendiente() {
        if (estado != EstadoDespacho.PENDIENTE) {
            throw new ReglaNegocioException("La orden " + id + " ya está en estado " + estado);
        }
    }

    public Long getId() {
        return id;
    }

    public String getCliente() {
        return cliente;
    }

    public String getDestino() {
        return destino;
    }

    public ViaDespacho getVia() {
        return via;
    }

    public EstadoDespacho getEstado() {
        return estado;
    }

    public Instant getCreadoEn() {
        return creadoEn;
    }

    public Instant getDespachadoEn() {
        return despachadoEn;
    }

    public List<DespachoLinea> getLineas() {
        return Collections.unmodifiableList(lineas);
    }
}
