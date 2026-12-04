package com.dawes.colegioclase.controlador.rest;

import com.dawes.colegioclase.dto.NotaDTO;
import com.dawes.colegioclase.service.NotasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/v1")
public class NotasRestController {
    private final NotasService notasService;

    public NotasRestController(NotasService notasService) {
        this.notasService = notasService;
    }

    @PostMapping("/notas")
    public ResponseEntity<NotaDTO> insertarNota(@RequestBody NotaDTO nota) {
        return new ResponseEntity<>(notasService.insertarNotaRest(nota), HttpStatus.CREATED);
    }

    @GetMapping("/notas/{id}")
    public ResponseEntity<NotaDTO> buscarPorId(@PathVariable("id") Integer id) {
        return new ResponseEntity<>(notasService.buscarNotaPorId(id), HttpStatus.OK);
    }

    @GetMapping("/notas")
    public ResponseEntity<ArrayList<NotaDTO>> filtrar(
            @RequestParam(value = "idAlumno", required = false) Integer idAlumno,
            @RequestParam(value = "nombreAlumno", required = false) String nombreAlumno,
            @RequestParam(value = "asignatura", required = false) String asignatura,
            @RequestParam(value = "nota", required = false) Double nota,
            @RequestParam(value = "fecha", required = false) String fecha,
            @RequestParam(value = "activo", required = false) Boolean activo) {
        return new ResponseEntity<>(
                notasService.filtrarNotas(idAlumno, nombreAlumno, asignatura, nota, fecha, activo), HttpStatus.OK);
    }

    @PutMapping("/notas/{id}")
    public ResponseEntity<NotaDTO> actualizarNota(@PathVariable("id") Integer id, @RequestBody NotaDTO nota) {
        return new ResponseEntity<>(notasService.actualizarNotaRest(id, nota), HttpStatus.OK);
    }

    @DeleteMapping("/notas/{id}")
    public ResponseEntity<Void> borrarNota(@PathVariable("id") Integer id) {
        notasService.borrarNotaRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
