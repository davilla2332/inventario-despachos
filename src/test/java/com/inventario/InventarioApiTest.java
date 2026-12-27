package com.inventario;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.inventario.despacho.DespachoRepository;
import com.inventario.movimiento.MovimientoRepository;
import com.inventario.producto.ProductoRepository;
import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Pruebas de integración: llaman a la API como lo haría la página web. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventarioApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private MovimientoRepository movimientos;
    @Autowired
    private DespachoRepository despachos;
    @Autowired
    private ProductoRepository productos;

    @BeforeEach
    void limpiar() {
        movimientos.deleteAll();
        despachos.deleteAll();
        productos.deleteAll();
    }

    @Test
    void creaUnProductoSinStockYNormalizaElCodigo() throws Exception {
        enviar("/api/productos", "{\"codigo\":\" tv-55 \",\"nombre\":\"Televisor\",\"stockMinimo\":10}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("TV-55"))
                .andExpect(jsonPath("$.stock").value(0))
                .andExpect(jsonPath("$.stockBajo").value(true));
    }

    @Test
    void rechazaCodigosRepetidosYDatosInvalidos() throws Exception {
        crearProducto("TV-55", 0);

        enviar("/api/productos", "{\"codigo\":\"tv-55\",\"nombre\":\"Otro\",\"stockMinimo\":0}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("TV-55")));
        enviar("/api/productos", "{\"codigo\":\"\",\"nombre\":\"Otro\",\"stockMinimo\":-1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("codigo")));
    }

    @Test
    void editarUnProductoNoCambiaSuStock() throws Exception {
        long id = crearProducto("TV-55", 8);

        mvc.perform(put("/api/productos/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"TV-55\",\"nombre\":\"Televisor nuevo\",\"stockMinimo\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Televisor nuevo"))
                .andExpect(jsonPath("$.stock").value(8));
    }

    @Test
    void cadaMovimientoQuedaEnElHistorial() throws Exception {
        long id = crearProducto("TV-55", 20);

        enviar("/api/movimientos", "{\"productoId\":" + id + ",\"tipo\":\"MERMA\",\"cantidad\":3,\"motivo\":\"Golpe\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stockResultante").value(17));

        mvc.perform(get("/api/movimientos").param("productoId", String.valueOf(id)))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].tipo").value("MERMA"))
                .andExpect(jsonPath("$[1].tipo").value("ENTRADA"));
    }

    @Test
    void unaDevolucionSumaStock() throws Exception {
        long id = crearProducto("TV-55", 20);

        enviar("/api/movimientos", "{\"productoId\":" + id + ",\"tipo\":\"DEVOLUCION\",\"cantidad\":3}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("DEVOLUCION"))
                .andExpect(jsonPath("$.stockResultante").value(23));
        verificarStock("TV-55", 23);
    }

    @Test
    void despacharDescuentaElStockUnaSolaVez() throws Exception {
        long tv = crearProducto("TV-55", 20);
        long orden = crearOrden(linea(tv, 5));
        verificarStock("TV-55", 20);

        enviar("/api/despachos/" + orden + "/despachar", "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DESPACHADO"));
        verificarStock("TV-55", 15);

        enviar("/api/despachos/" + orden + "/despachar", "").andExpect(status().isConflict());
        verificarStock("TV-55", 15);
    }

    /** La prueba más importante: si falta un producto, no se descuenta ninguno. */
    @Test
    void siFaltaStockDeUnProductoNoSaleNada() throws Exception {
        long tv = crearProducto("TV-55", 20);
        long lavadora = crearProducto("LAV-18", 2);
        long orden = crearOrden(linea(tv, 5) + "," + linea(lavadora, 3));

        enviar("/api/despachos/" + orden + "/despachar", "")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("LAV-18")));

        verificarStock("TV-55", 20);
        verificarStock("LAV-18", 2);
        mvc.perform(get("/api/despachos")).andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
        mvc.perform(get("/api/movimientos")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void unaOrdenCanceladaNoSePuedeDespachar() throws Exception {
        long orden = crearOrden(linea(crearProducto("TV-55", 20), 5));

        enviar("/api/despachos/" + orden + "/cancelar", "").andExpect(jsonPath("$.estado").value("CANCELADO"));
        enviar("/api/despachos/" + orden + "/despachar", "").andExpect(status().isConflict());
        verificarStock("TV-55", 20);
    }

    @Test
    void rechazaOrdenesVaciasRepetidasOConProductosInexistentes() throws Exception {
        long tv = crearProducto("TV-55", 20);

        enviar("/api/despachos", orden("")).andExpect(status().isBadRequest());
        enviar("/api/despachos", orden(linea(tv, 0))).andExpect(status().isBadRequest());
        enviar("/api/despachos", orden(linea(tv, 1) + "," + linea(tv, 2))).andExpect(status().isConflict());
        enviar("/api/despachos", orden(linea(999999, 1))).andExpect(status().isNotFound());
    }

    @Test
    void filtraSoloLosProductosConStockBajo() throws Exception {
        crearProducto("TV-55", 20);
        crearProducto("LAV-18", 0);

        mvc.perform(get("/api/productos").param("stockBajo", "true"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].codigo").value("LAV-18"));
        mvc.perform(get("/api/productos").param("stockBajo", "true").param("buscar", "tv"))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/productos")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void elResumenCuentaTotales() throws Exception {
        long tv = crearProducto("TV-55", 20);
        crearProducto("LAV-18", 0);
        crearOrden(linea(tv, 1));

        mvc.perform(get("/api/resumen"))
                .andExpect(jsonPath("$.productos").value(2))
                .andExpect(jsonPath("$.unidades").value(20))
                .andExpect(jsonPath("$.stockBajo").value(1))
                .andExpect(jsonPath("$.despachosPendientes").value(1));
    }

    // --- ayudantes ---

    private ResultActions enviar(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long crearProducto(String codigo, int stock) throws Exception {
        long id = leerId(enviar("/api/productos",
                "{\"codigo\":\"" + codigo + "\",\"nombre\":\"Producto\",\"stockMinimo\":0}"));
        if (stock > 0) {
            enviar("/api/movimientos", "{\"productoId\":" + id + ",\"tipo\":\"ENTRADA\",\"cantidad\":" + stock + "}")
                    .andExpect(status().isCreated());
        }
        return id;
    }

    private long crearOrden(String lineas) throws Exception {
        return leerId(enviar("/api/despachos", orden(lineas)));
    }

    private static String orden(String lineas) {
        return "{\"cliente\":\"Tienda\",\"destino\":\"Panamá\",\"via\":\"LOCAL\",\"lineas\":[" + lineas + "]}";
    }

    private static String linea(long productoId, int cantidad) {
        return "{\"productoId\":" + productoId + ",\"cantidad\":" + cantidad + "}";
    }

    private static long leerId(ResultActions respuesta) throws Exception {
        String json = respuesta.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    private void verificarStock(String codigo, int esperado) throws Exception {
        mvc.perform(get("/api/productos").param("buscar", codigo))
                .andExpect(jsonPath("$[0].stock").value(esperado));
    }
}
