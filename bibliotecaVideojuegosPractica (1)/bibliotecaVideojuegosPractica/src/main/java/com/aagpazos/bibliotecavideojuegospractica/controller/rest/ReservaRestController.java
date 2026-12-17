package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.ReservaDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.ReservaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class ReservaRestController {

    private final ReservaService reservaService;

    public ReservaRestController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // GET /api/reservas
    @GetMapping("/reservas")
    public ResponseEntity<ArrayList<ReservaDTO>> listar(
            @RequestParam(required = false) Integer idSocio,
            @RequestParam(required = false) Integer idVideojuego,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) LocalDate fechaDesde,
            @RequestParam(required = false) LocalDate fechaHasta) {

        ArrayList<ReservaDTO> lista = reservaService.listarRest(
                idSocio, idVideojuego, estado, fechaDesde, fechaHasta);

        return new ResponseEntity<>(lista, HttpStatus.OK);
    }

    // GET /api/reservas/{id}
    @GetMapping("/reservas/{id}")
    public ResponseEntity<ReservaDTO> obtener(@PathVariable int id) {
        return new ResponseEntity<>(reservaService.obtenerRest(id), HttpStatus.OK);
    }

    // POST /api/reservas
    @PostMapping("/reservas")
    public ResponseEntity<ReservaDTO> registrar(
            @RequestBody ReservaDTO reserva) {
        ReservaDTO creada = reservaService.registrarRest(reserva);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    // DELETE /api/reservas/{id}
    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable int id) {
        reservaService.cancelarRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // PUT /api/reservas/{id}
    @PutMapping("/reservas/{id}")
    public ResponseEntity<ReservaDTO> actualizar(@PathVariable int id, @RequestBody ReservaDTO reserva) {
        ReservaDTO actualizada = reservaService.actualizarDiasRest(id, reserva.getDiasEspera());
        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }

    // PATCH /api/reservas/{id}/atender
    @PatchMapping("/reservas/{id}/atender")
    public ResponseEntity<ReservaDTO> atender(@PathVariable int id) {
        ReservaDTO atendida = reservaService.atenderRest(id);
        return new ResponseEntity<>(atendida, HttpStatus.OK);
    }

    // POST /api/reservas/caducar
    @PostMapping("/reservas/caducar")
    public ResponseEntity<Integer> caducar() {
        int cantidad = reservaService.caducarReservas();
        return new ResponseEntity<>(cantidad, HttpStatus.OK);
    }
}


/*BRUNO

2. GET — Listar todas las reservas
Primera petición
- Método: GET
- URL: http://localhost:8080/api/reservas
- Body: ninguno.
- Query Params: ninguno.
Resultado esperado: 200 OK.

Si no hay reservas, devolverá:
[]


Si ya existen, devolverá un array con los datos de las reservas: identificador, socio, videojuego, días de espera, fechas y estado.

Esta petición ya la probaste anteriormente y te devolvió 200 OK con [].


3. GET — Filtrar reservas
El código permite filtrar por socio, videojuego, estado y fechas.

No necesitas enviar todos los parámetros: puedes combinar los que quieras.


3.1. Filtrar por socio
- Método: GET
- URL: http://localhost:8080/api/reservas
- Query Params:
Key	Value
idSocio	1
Esperado: 200 OK, con las reservas del socio 1.


3.2. Filtrar por videojuego
Key	Value
idVideojuego	5
Esperado: 200 OK, con las reservas del videojuego 5.


3.3. Filtrar por estado
Key	Value
estado	PENDIENTE
Esperado: 200 OK, con las reservas pendientes.

Los estados que hemos utilizado son:
- PENDIENTE
- CUMPLIDA
- CANCELADA
- EXPIRADA


3.4. Combinar filtros
Por ejemplo, para buscar las reservas pendientes del socio 1:
Key	Value
idSocio	1
estado	PENDIENTE
Esperado: 200 OK.


3.5. Filtrar por fechas
Key	Value
fechaDesde	2026-12-01
fechaHasta	2026-12-31
Esperado: 200 OK, con las reservas comprendidas en ese intervalo.

Importante: las fechas deben enviarse en formato AAAA-MM-DD.


4. GET — Obtener una reserva por ID
- Método: GET
- URL: http://localhost:8080/api/reservas/1
- Body: ninguno.
Resultado esperado: 200 OK, con los datos de la reserva 1.

Para comprobar que funciona el error de recurso inexistente:

- URL: http://localhost:8080/api/reservas/9999

Esperado: 404 NOT FOUND.


5. POST — Registrar una reserva
Prueba de creación
- Método: POST
- URL: http://localhost:8080/api/reservas
- Headers:
Key	Value
Content-Type	application/json
- Body → JSON:
{
    "idSocio": 1,
    "idVideojuego": 5,
    "diasEspera": 7
}


Resultado esperado: 201 CREATED.

El servicio establece automáticamente:
- fechaReserva: fecha actual.
- fechaCaducidad: fecha actual + 7 días.
- estado: PENDIENTE.
No tienes que enviar ni el ID ni las fechas ni el estado.

Ojo: esta combinación ya la probamos y funcionó, así que no vuelvas a enviarla si sigue existiendo esa reserva.
Puedes consultar primero el GET para elegir otra combinación válida.


5.1. POST — Días de espera inferiores al mínimo
{
    "idSocio": 1,
    "idVideojuego": 5,
    "diasEspera": 0
}


Esperado: 400 BAD REQUEST por incumplir el rango de días permitido (1–14).


5.2. POST — Días de espera superiores al máximo
{
    "idSocio": 1,
    "idVideojuego": 5,
    "diasEspera": 15
}


Esperado: 400 BAD REQUEST.


5.3. POST — Socio inexistente
{
    "idSocio": 9999,
    "idVideojuego": 5,
    "diasEspera": 7
}


Esperado: 404 NOT FOUND.


5.4. POST — Videojuego inexistente
{
    "idSocio": 1,
    "idVideojuego": 9999,
    "diasEspera": 7
}


Esperado: 404 NOT FOUND.


5.5. POST — Socio inactivo
En nuestras pruebas utilizamos el socio 6 como socio inactivo.
{
    "idSocio": 6,
    "idVideojuego": 5,
    "diasEspera": 7
}


Esperado: 422 UNPROCESSABLE CONTENT.


5.6. POST — Videojuego con copias disponibles
{
    "idSocio": 1,
    "idVideojuego": 1,
    "diasEspera": 7
}


Esperado: 422 UNPROCESSABLE CONTENT.

Esta prueba ya la realizaste y te devolvió ese código. La regla es que no se puede reservar un videojuego que ya tiene copias disponibles.


5.7. POST — Videojuego todavía no publicado
En nuestras pruebas utilizamos el videojuego 22, con año de lanzamiento 2027.
{
    "idSocio": 1,
    "idVideojuego": 22,
    "diasEspera": 7
}


Esperado: 422 UNPROCESSABLE CONTENT.


5.8. POST — Reserva duplicada
Vuelve a enviar exactamente los datos de una reserva pendiente que ya exista para el mismo socio y videojuego.

Por ejemplo, si sigue existiendo la reserva del socio 2 para el videojuego 5:
{
    "idSocio": 2,
    "idVideojuego": 5,
    "diasEspera": 7
}


Esperado: 409 CONFLICT.

La regla impide que un socio tenga dos reservas pendientes del mismo videojuego.


6. PUT — Modificar los días de espera
- Método: PUT
- URL: http://localhost:8080/api/reservas/2
- Headers:
Key	Value
Content-Type	application/json
- Body → JSON:
{
    "diasEspera": 5
}


Resultado que debería devolver el código si la modificación es válida: 200 OK.

El servicio debe actualizar los días de espera y recalcular la fecha de caducidad.
Pruebas de errores
ID inexistente

URL:
http://localhost:8080/api/reservas/9999


Esperado: 404 NOT FOUND.

Días de espera inválidos
{
    "diasEspera": 0
}


Esperado: 400 BAD REQUEST.

Reserva que no se puede modificar

Si está en un estado distinto de PENDIENTE, esperamos 409 CONFLICT.
Error conocido
Problema pendiente en nuestro código

Ya probamos el PUT de la reserva 2 y devolvió 500 INTERNAL SERVER ERROR.

El motivo fue:

Unknown column 'modificaciones' in 'field list'

El método contarModificaciones() consulta una columna modificaciones que no existe en tu tabla reservas.

Como no quieres modificar la BBDD para adaptar las pruebas, no considero que el PUT esté validado todavía. No repitas esta petición esperando un 200 hasta que corrijamos esa incompatibilidad en el código.

7. DELETE — Eliminar una reserva
- Método: DELETE
- URL: http://localhost:8080/api/reservas/1
- Body: ninguno.
Resultado esperado: 204 NO CONTENT, si el controlador está configurado para devolver ese código.

Para probar un ID inexistente:
http://localhost:8080/api/reservas/9999


Esperado: 404 NOT FOUND.

Antes de borrar, consulta el GET para asegurarte de que estás eliminando una reserva que realmente quieres quitar.


GET

Listar reservas

/api/reservas


GET

Filtrar por socio

/api/reservas?idSocio=1


GET

Filtrar por videojuego

/api/reservas?idVideojuego=5


GET

Filtrar por estado

/api/reservas?estado=PENDIENTE


GET

Obtener por ID

/api/reservas/1


POST

Registrar reserva

/api/reservas


PUT

Modificar días de espera

/api/reservas/2


DELETE

Eliminar reserva

/api/reservas/1
 */