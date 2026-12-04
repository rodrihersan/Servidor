package com.dawes.colegioclase.controlador.rest;

import com.dawes.colegioclase.dto.AsignaturaDTO;
import com.dawes.colegioclase.service.AsignaturaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/v1")
public class AsignaturaRestController {
    private final AsignaturaService asignaturaService;

    public AsignaturaRestController(AsignaturaService asignaturaService) {
        this.asignaturaService = asignaturaService;
    }

    @PostMapping("/asignaturas")
    public ResponseEntity<AsignaturaDTO> insertarAsignatura(@RequestBody AsignaturaDTO asignatura) {
        return new ResponseEntity<>(asignaturaService.insertarAsignaturaRest(asignatura), HttpStatus.CREATED);
    }

    @GetMapping("/asignaturas/{id}")
    public ResponseEntity<AsignaturaDTO> buscarPorId(@PathVariable("id") Integer id) {
        return new ResponseEntity<>(asignaturaService.buscarAsignaturaPorId(id), HttpStatus.OK);
    }

    @GetMapping("/asignaturas")
    public ResponseEntity<ArrayList<AsignaturaDTO>> filtrar(
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "curso", required = false) Integer curso,
            @RequestParam(value = "tasa", required = false) Double tasa,
            @RequestParam(value = "activo", required = false) Boolean activo) {
        return new ResponseEntity<>(
                asignaturaService.filtrarAsignaturas(id, nombre, curso, tasa, activo), HttpStatus.OK);
    }

    @PutMapping("/asignaturas/{id}")
    public ResponseEntity<AsignaturaDTO> actualizarAsignatura(
            @PathVariable("id") Integer id, @RequestBody AsignaturaDTO asignatura) {
        return new ResponseEntity<>(asignaturaService.actualizarAsignaturaRest(id, asignatura), HttpStatus.OK);
    }

    @DeleteMapping("/asignaturas/{id}")
    public ResponseEntity<Void> borrarAsignatura(@PathVariable("id") Integer id) {
        asignaturaService.borrarAsignaturaRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
