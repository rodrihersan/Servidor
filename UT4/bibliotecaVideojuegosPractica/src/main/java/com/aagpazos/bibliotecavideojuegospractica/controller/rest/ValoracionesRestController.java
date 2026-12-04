package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.ValoracionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class ValoracionesRestController {
    private final ValoracionService valoracionService;

    public ValoracionesRestController(ValoracionService valoracionService) {
        this.valoracionService = valoracionService;
    }

    // 2.1. 201 con la valoración completa (nombreSocio y tituloVideojuego incluidos).
    // Errores: 404 socio/videojuego, 400 puntuación, 422 RN-V1/RN-V2, 409 RN-V3.
    @PostMapping("/valoraciones")
    public ResponseEntity<ValoracionDTO> registrarValoracion(@RequestBody ValoracionDTO valoracion) {
        ValoracionDTO valoracionCreada = valoracionService.registrarValoracionRest(valoracion);
        return new ResponseEntity<>(valoracionCreada, HttpStatus.CREATED);
    }

    // 2.2. Filtros opcionales y combinables; la más reciente primero (ORDER BY fecha DESC, id DESC en el Repository).
    @GetMapping("/valoraciones")
    public ResponseEntity<ArrayList<ValoracionDTO>> listarValoraciones(
            @RequestParam(required = false) Integer idVideojuego,
            @RequestParam(required = false) Integer idSocio,
            @RequestParam(required = false) Integer puntuacionMinima) {

        ArrayList<ValoracionDTO> valoraciones = valoracionService.buscarValoraciones(
                idVideojuego, idSocio, puntuacionMinima);
        return new ResponseEntity<>(valoraciones, HttpStatus.OK);
    }

    // 2.2. 204 si se borra, 404 si no existe.
    @DeleteMapping("/valoraciones/{id}")
    public ResponseEntity<Void> borrarValoracion(@PathVariable int id) {
        valoracionService.borrarValoracionRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
