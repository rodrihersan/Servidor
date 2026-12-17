
package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.FavoritoDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.FavoritoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/favoritos")
public class FavoritoRestController {

    private final FavoritoService favoritoService;

    public FavoritoRestController(FavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    // GET: LISTAR FAVORITOS CON FILTROS
    @GetMapping
    public ResponseEntity<ArrayList<FavoritoDTO>> listar(
            @RequestParam(required = false) Integer idSocio,
            @RequestParam(required = false) Integer idVideojuego) {

        return ResponseEntity.ok(
                favoritoService.listar(idSocio, idVideojuego));
    }

    // GET: BUSCAR FAVORITO POR ID
    @GetMapping("/{id}")
    public ResponseEntity<FavoritoDTO> obtenerPorId(@PathVariable int id) {

        return ResponseEntity.ok(favoritoService.obtenerPorId(id));
    }

    // POST: REGISTRAR FAVORITO
    @PostMapping
    public ResponseEntity<FavoritoDTO> registrar(
            @RequestBody FavoritoDTO favorito) {

        FavoritoDTO creado = favoritoService.registrar(favorito);

        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // PUT: ACTUALIZAR FAVORITO
    @PutMapping("/{id}")
    public ResponseEntity<FavoritoDTO> actualizar(
            @PathVariable int id,
            @RequestBody FavoritoDTO favorito) {

        return ResponseEntity.ok(favoritoService.actualizar(id, favorito));
    }

    // DELETE: ELIMINAR FAVORITO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {

        favoritoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
