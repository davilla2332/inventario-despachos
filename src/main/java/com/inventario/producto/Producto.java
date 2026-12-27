package com.inventario.producto;

import com.inventario.comun.ReglaNegocioException;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;
    private String nombre;
    private String ubicacion;
    private int stock;
    private int stockMinimo;

    /** Bloqueo optimista: evita que dos cambios simultáneos se pisen. */
    @Version
    private long version;

    protected Producto() {
        // JPA necesita un constructor vacío
    }

    public Producto(String codigo, String nombre, String ubicacion, int stockMinimo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.stockMinimo = stockMinimo;
    }

    public void actualizar(String codigo, String nombre, String ubicacion, int stockMinimo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.stockMinimo = stockMinimo;
    }

    /** El stock no tiene setter: solo cambia con estos dos métodos. */
    public void agregarStock(int cantidad) {
        validarCantidad(cantidad);
        if (cantidad > Integer.MAX_VALUE - stock) {
            throw new ReglaNegocioException("La cantidad es demasiado grande");
        }
        stock += cantidad;
    }

    public void retirarStock(int cantidad) {
        validarCantidad(cantidad);
        if (cantidad > stock) {
            throw new ReglaNegocioException(
                    "Stock insuficiente de " + codigo + ": hay " + stock + " y se piden " + cantidad);
        }
        stock -= cantidad;
    }

    public boolean tieneStockBajo() {
        return stock <= stockMinimo;
    }

    private static void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero");
        }
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public int getStock() {
        return stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }
}
