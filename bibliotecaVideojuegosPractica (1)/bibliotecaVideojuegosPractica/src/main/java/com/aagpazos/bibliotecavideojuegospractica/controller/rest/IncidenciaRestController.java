
package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.IncidenciaDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.IncidenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaRestController {

    private final IncidenciaService incidenciaService;

    public IncidenciaRestController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    // GET: LISTAR INCIDENCIAS
    @GetMapping
    public ResponseEntity<ArrayList<IncidenciaDTO>> listar(
            @RequestParam(required = false) Integer idCopia,
            @RequestParam(required = false) Integer idSocio,
            @RequestParam(required = false) Integer gravedad,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) LocalDate fechaDesde,
            @RequestParam(required = false) LocalDate fechaHasta) {

        return ResponseEntity.ok(
                incidenciaService.listar(
                        idCopia, idSocio, gravedad, estado, fechaDesde, fechaHasta));
    }

    // GET: BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaDTO> obtenerPorId(@PathVariable int id) {

        return ResponseEntity.ok(incidenciaService.obtenerPorId(id));
    }

    // POST: REGISTRAR INCIDENCIA
    @PostMapping
    public ResponseEntity<IncidenciaDTO> registrar(
            @RequestBody IncidenciaDTO incidencia) {

        IncidenciaDTO creada = incidenciaService.registrar(incidencia);

        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    // PUT: ACTUALIZAR DATOS
    @PutMapping("/{id}")
    public ResponseEntity<IncidenciaDTO> actualizar(
            @PathVariable int id,
            @RequestBody IncidenciaDTO incidencia) {

        return ResponseEntity.ok(
                incidenciaService.actualizar(id, incidencia));
    }

    // PUT: CAMBIAR ESTADO
    @PutMapping("/{id}/estado")
    public ResponseEntity<IncidenciaDTO> actualizarEstado(
            @PathVariable int id,
            @RequestParam String estado) {

        return ResponseEntity.ok(
                incidenciaService.actualizarEstado(id, estado));
    }

    // DELETE: ELIMINAR
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {

        incidenciaService.eliminar(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
