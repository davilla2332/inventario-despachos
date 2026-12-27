package com.inventario.producto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.inventario.comun.ReglaNegocioException;

import org.junit.jupiter.api.Test;

/** Pruebas unitarias: comprueban las reglas del stock sin Spring ni base de datos. */
class ProductoTest {

    private final Producto producto = new Producto("TV-55", "Televisor", "A-01", 10);

    @Test
    void sumaYRestaStock() {
        producto.agregarStock(30);
        producto.retirarStock(12);

        assertThat(producto.getStock()).isEqualTo(18);
    }

    @Test
    void noPermiteRetirarMasDeLoQueHay() {
        producto.agregarStock(5);

        assertThatThrownBy(() -> producto.retirarStock(6))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("hay 5 y se piden 6");
        assertThat(producto.getStock()).isEqualTo(5);
    }

    @Test
    void rechazaCantidadesCeroONegativas() {
        assertThatThrownBy(() -> producto.agregarStock(0)).isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> producto.retirarStock(-3)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void rechazaUnaEntradaQueDesborda() {
        producto.agregarStock(Integer.MAX_VALUE);

        assertThatThrownBy(() -> producto.agregarStock(1)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void avisaCuandoElStockLlegaAlMinimo() {
        producto.agregarStock(11);
        assertThat(producto.tieneStockBajo()).isFalse();

        producto.retirarStock(1);
        assertThat(producto.tieneStockBajo()).isTrue();
    }
}
