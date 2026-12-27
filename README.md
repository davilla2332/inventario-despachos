# Inventario y despachos

Aplicación web para controlar el stock de un almacén y los despachos a clientes.

![Pantalla de inventario](docs/inventario.png)

## Qué hace

- **Productos:** crear, editar, buscar y ver cuáles tienen stock bajo.
- **Movimientos:** entradas, salidas, mermas y devoluciones. Cada cambio de stock queda en un historial.
- **Despachos:** órdenes con varios productos, por vía local, terrestre, aérea o marítima.
- **Todo o nada:** si falta stock de un solo producto, la orden no sale y no se descuenta ninguno.

## Tecnologías

Java 17, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, JUnit 5, HTML, CSS y JavaScript.

## Cómo ejecutarla

Necesitas Java 17 o superior. Maven se descarga solo.

### Modo demo, sin instalar una base de datos

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Linux o macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Abre <http://localhost:8080>. Los datos de ejemplo son inventados y se borran al cerrar la aplicación.

### Con PostgreSQL

Con Docker instalado, levanta la base de datos y luego la aplicación:

```bash
docker compose up -d
```

```bash
./mvnw spring-boot:run
```

Para usar otra base de datos, define las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.

### Pruebas

```bash
./mvnw test
```

## API

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/api/productos?buscar=texto&stockBajo=true` | Lista, busca o filtra por stock bajo |
| POST | `/api/productos` | Crea un producto |
| PUT | `/api/productos/{id}` | Edita un producto |
| GET | `/api/movimientos?productoId=1` | Últimos 100 movimientos |
| POST | `/api/movimientos` | Registra una entrada, salida, merma o devolución |
| GET | `/api/despachos` | Lista las órdenes |
| POST | `/api/despachos` | Crea una orden |
| POST | `/api/despachos/{id}/despachar` | Descuenta el stock y despacha |
| POST | `/api/despachos/{id}/cancelar` | Cancela una orden pendiente |
| GET | `/api/resumen` | Totales de la página principal |

Los errores responden con `{"mensaje": "..."}` y el código 400, 404 o 409.

## Limitaciones

Es un proyecto de aprendizaje. No tiene inicio de sesión, así que no debe publicarse en internet con datos reales.
