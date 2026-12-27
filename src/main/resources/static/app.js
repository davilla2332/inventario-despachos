'use strict';

const $ = (selector) => document.querySelector(selector);

const VIAS = { LOCAL: 'Local', TERRESTRE: 'Terrestre', AEREA: 'Aérea', MARITIMA: 'Marítima' };
const TIPOS = { ENTRADA: 'Entrada', SALIDA: 'Salida', MERMA: 'Merma', DEVOLUCION: 'Devolución' };
const TIPOS_QUE_SUMAN = ['ENTRADA', 'DEVOLUCION'];
const ESTADOS = {
    PENDIENTE: ['Pendiente', 'alerta'],
    DESPACHADO: ['Despachado', 'bien'],
    CANCELADO: ['Cancelado', '']
};
const formatoFecha = new Intl.DateTimeFormat('es-PA', { dateStyle: 'medium', timeStyle: 'short' });

let productos = [];
let productoActual = null; // el que se está editando o moviendo

/* ---------- Comunicación con la API ---------- */

async function api(ruta, metodo = 'GET', datos) {
    const respuesta = await fetch('/api' + ruta, {
        method: metodo,
        headers: datos ? { 'Content-Type': 'application/json' } : {},
        body: datos ? JSON.stringify(datos) : undefined
    });
    const contenido = await respuesta.json().catch(() => ({}));
    if (!respuesta.ok) {
        throw new Error(contenido.mensaje || 'No se pudo completar la operación.');
    }
    return contenido;
}

/* ---------- Ayudantes para crear elementos ---------- */

// Se usa textContent y no innerHTML: así un texto con código HTML nunca se ejecuta.
function crear(etiqueta, texto = '', clase = '') {
    const elemento = document.createElement(etiqueta);
    elemento.textContent = texto;
    elemento.className = clase;
    return elemento;
}

function fila(...celdas) {
    const tr = document.createElement('tr');
    for (const celda of celdas) {
        if (celda instanceof HTMLTableCellElement) {
            tr.append(celda);
        } else {
            const td = document.createElement('td');
            td.append(celda ?? '');
            tr.append(td);
        }
    }
    return tr;
}

function boton(texto, accion, clase = '') {
    const b = crear('button', texto, clase);
    b.type = 'button';
    b.addEventListener('click', accion);
    return b;
}

function grupo(...botones) {
    const div = crear('div', '', 'botones');
    div.append(...botones);
    return div;
}

function listaProductos(lineas) {
    const div = document.createElement('div');
    div.append(...lineas.map((l) => crear('div', `${l.cantidad} × ${l.codigo}`, 'sin-corte')));
    return div;
}

function mostrarFilas(cuerpo, filas, mensajeVacio) {
    if (filas.length === 0) {
        const td = crear('td', mensajeVacio, 'vacio');
        td.colSpan = 7;
        filas = [fila(td)];
    }
    cuerpo.replaceChildren(...filas);
}

function avisar(texto, falla = false) {
    const aviso = $('#aviso');
    aviso.textContent = texto;
    aviso.classList.toggle('falla', falla);
    aviso.hidden = false;
}

/* ---------- Mostrar datos ---------- */

async function cargarResumen() {
    const r = await api('/resumen');
    $('#total-productos').textContent = r.productos.toLocaleString('es-PA');
    $('#total-unidades').textContent = r.unidades.toLocaleString('es-PA');
    $('#total-bajo').textContent = r.stockBajo.toLocaleString('es-PA');
    $('#total-pendientes').textContent = r.despachosPendientes.toLocaleString('es-PA');
}

function rutaProductos() {
    return '/productos?' + new URLSearchParams({
        buscar: $('#buscar').value,
        stockBajo: $('#solo-bajo').checked
    });
}

async function cargarProductos() {
    const ruta = rutaProductos();
    const lista = await api(ruta);
    if (ruta !== rutaProductos()) {
        return; // llegó tarde: el usuario ya cambió la búsqueda o el filtro
    }
    const hayFiltro = $('#buscar').value || $('#solo-bajo').checked;
    mostrarFilas($('#filas-productos'), lista.map((p) => fila(
        crear('td', p.codigo, 'codigo'),
        p.nombre,
        p.ubicacion || '–',
        crear('td', p.stock.toLocaleString('es-PA'), 'numero'),
        crear('td', p.stockMinimo.toLocaleString('es-PA'), 'numero'),
        p.stockBajo ? crear('span', 'Stock bajo', 'etiqueta alerta') : crear('span', 'Disponible', 'etiqueta bien'),
        grupo(boton('Mover stock', () => abrirMovimiento(p)), boton('Editar', () => abrirProducto(p)))
    )), hayFiltro ? 'Ningún producto coincide con la búsqueda o el filtro.' : 'Aún no hay productos. Crea el primero.');
}

async function cargarDespachos() {
    const lista = await api('/despachos');
    mostrarFilas($('#filas-despachos'), lista.map((d) => {
        const [nombre, clase] = ESTADOS[d.estado];
        const acciones = d.estado === 'PENDIENTE'
            ? grupo(boton('Cancelar', () => cambiarDespacho(d.id, 'cancelar')),
                boton('Despachar', () => cambiarDespacho(d.id, 'despachar'), 'principal'))
            : '';
        return fila(crear('td', '#' + d.id, 'codigo'), d.cliente, d.destino, VIAS[d.via],
            listaProductos(d.lineas),
            crear('span', nombre, 'etiqueta ' + clase), acciones);
    }), 'Aún no hay órdenes de despacho.');
}

async function cargarMovimientos() {
    const lista = await api('/movimientos');
    mostrarFilas($('#filas-movimientos'), lista.map((m) => fila(
        crear('td', formatoFecha.format(new Date(m.fecha)), 'sin-corte'),
        `${m.codigo} · ${m.producto}`,
        TIPOS[m.tipo],
        crear('td', (TIPOS_QUE_SUMAN.includes(m.tipo) ? '+' : '−') + m.cantidad.toLocaleString('es-PA'), 'numero'),
        crear('td', m.stockResultante.toLocaleString('es-PA'), 'numero'),
        m.motivo || '–'
    )), 'Aún no hay movimientos.');
}

async function cargarTodo() {
    try {
        await Promise.all([cargarResumen(), cargarProductos(), cargarDespachos(), cargarMovimientos()]);
    } catch (error) {
        avisar(error.message, true);
    }
}

/* ---------- Ventanas y formularios ---------- */

function abrirVentana(id) {
    const ventana = document.getElementById(id);
    ventana.querySelector('form').reset();
    ventana.querySelector('.error').hidden = true;
    ventana.showModal();
}

function abrirProducto(producto) {
    productoActual = producto;
    abrirVentana('dialogo-producto');
    $('#titulo-producto').textContent = producto ? 'Editar ' + producto.codigo : 'Nuevo producto';
    if (producto) {
        const campos = $('#form-producto').elements;
        for (const campo of ['codigo', 'nombre', 'ubicacion', 'stockMinimo']) {
            campos[campo].value = producto[campo] ?? '';
        }
    }
}

function abrirMovimiento(producto) {
    productoActual = producto;
    abrirVentana('dialogo-movimiento');
    $('#titulo-movimiento').textContent = `Mover stock de ${producto.codigo} (hay ${producto.stock})`;
}

async function abrirDespacho() {
    try {
        productos = await api('/productos');
    } catch (error) {
        avisar(error.message, true);
        return;
    }
    if (productos.length === 0) {
        avisar('Primero crea un producto para poder despacharlo.', true);
        return;
    }
    abrirVentana('dialogo-despacho');
    $('#lineas').replaceChildren();
    agregarLinea();
}

function agregarLinea() {
    const linea = crear('div', '', 'linea');
    const select = document.createElement('select');
    select.name = 'productoId';
    select.setAttribute('aria-label', 'Producto');
    select.append(...productos.map((p) => new Option(`${p.codigo} · ${p.nombre} (hay ${p.stock})`, p.id)));
    const cantidad = document.createElement('input');
    Object.assign(cantidad, { name: 'cantidad', type: 'number', min: 1, value: 1, required: true });
    cantidad.setAttribute('aria-label', 'Cantidad');
    linea.append(select, cantidad, boton('Quitar', () => linea.remove()));
    $('#lineas').append(linea);
}

// Envía un formulario. Si la API responde con un error, lo muestra sin cerrar la ventana.
function alEnviar(idFormulario, guardar) {
    const form = document.getElementById(idFormulario);
    form.addEventListener('submit', async (evento) => {
        evento.preventDefault();
        const botonEnviar = form.querySelector('[type=submit]');
        const error = form.querySelector('.error');
        botonEnviar.disabled = true;
        error.hidden = true;
        try {
            const mensaje = await guardar(Object.fromEntries(new FormData(form)), form);
            form.closest('dialog').close();
            avisar(mensaje);
            await cargarTodo();
        } catch (e) {
            error.textContent = e.message;
            error.hidden = false;
        } finally {
            botonEnviar.disabled = false;
        }
    });
}

alEnviar('form-producto', async (datos) => {
    datos.stockMinimo = Number(datos.stockMinimo);
    if (productoActual) {
        await api('/productos/' + productoActual.id, 'PUT', datos);
        return 'Producto actualizado.';
    }
    const nuevo = await api('/productos', 'POST', datos);
    return `Producto ${nuevo.codigo} creado. Registra una entrada para agregarle stock.`;
});

alEnviar('form-movimiento', async (datos) => {
    const m = await api('/movimientos', 'POST', {
        ...datos, cantidad: Number(datos.cantidad), productoId: productoActual.id
    });
    return `Movimiento registrado. ${m.codigo} queda con ${m.stockResultante} unidades.`;
});

alEnviar('form-despacho', async (datos, form) => {
    const lineas = [...form.querySelectorAll('.linea')].map((linea) => ({
        productoId: Number(linea.querySelector('select').value),
        cantidad: Number(linea.querySelector('input').value)
    }));
    if (lineas.length === 0) {
        throw new Error('Agrega al menos un producto.');
    }
    const orden = await api('/despachos', 'POST',
        { cliente: datos.cliente, destino: datos.destino, via: datos.via, lineas });
    return `Orden #${orden.id} creada.`;
});

async function cambiarDespacho(id, accion) {
    if (accion === 'cancelar' && !confirm(`¿Cancelar la orden #${id}?`)) {
        return;
    }
    try {
        await api(`/despachos/${id}/${accion}`, 'POST');
        avisar(accion === 'despachar' ? `Orden #${id} despachada. El stock ya se descontó.` : `Orden #${id} cancelada.`);
    } catch (error) {
        avisar(error.message, true);
    }
    await cargarTodo();
}

/* ---------- Eventos ---------- */

document.querySelectorAll('.pestanas button').forEach((pestana) => {
    pestana.addEventListener('click', () => {
        document.querySelectorAll('.pestanas button').forEach((p) => p.removeAttribute('aria-current'));
        pestana.setAttribute('aria-current', 'page');
        document.querySelectorAll('.vista').forEach((v) => { v.hidden = v.id !== pestana.dataset.vista; });
        $('#aviso').hidden = true;
    });
});

$('[data-abrir="dialogo-producto"]').addEventListener('click', () => abrirProducto(null));
$('[data-abrir="dialogo-despacho"]').addEventListener('click', abrirDespacho);
$('#agregar-linea').addEventListener('click', agregarLinea);
document.querySelectorAll('[data-cerrar]').forEach((b) => {
    b.addEventListener('click', () => b.closest('dialog').close());
});

let espera;
$('#buscar').addEventListener('input', () => {
    clearTimeout(espera);
    espera = setTimeout(() => cargarProductos().catch((e) => avisar(e.message, true)), 250);
});

$('#solo-bajo').addEventListener('change', () => cargarProductos().catch((e) => avisar(e.message, true)));

cargarTodo();
