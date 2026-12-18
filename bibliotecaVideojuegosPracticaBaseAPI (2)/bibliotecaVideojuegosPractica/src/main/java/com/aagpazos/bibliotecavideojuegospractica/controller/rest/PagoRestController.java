package com.aagpazos.bibliotecavideojuegospractica.controller.rest;

import com.aagpazos.bibliotecavideojuegospractica.dto.PagoDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.PrestamoDTO;
import com.aagpazos.bibliotecavideojuegospractica.service.PagoService;
import com.aagpazos.bibliotecavideojuegospractica.service.PrestamoService;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api")
public class PagoRestController {
    private final PagoService pagoService;

    public PagoRestController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    /*

    Sin compilar en el service
    @GetMapping
    public ResponseEntity<ArrayList<PagoDTO>> listar(
            @RequestParam(required = false) Integer idSocio,
            @RequestParam(required = false) String metodo,
            @RequestParam(required = false) Double importe) {

        return ResponseEntity.ok(pagoService.listar(idSocio, metodo, importe));
    }

    */

    @PostMapping("/pagos")
    public ResponseEntity<PagoDTO> registrarPago(
            @RequestBody PagoDTO peticion) {
        PagoDTO pagoCreado = pagoService.registrarPagoRest(peticion);
        return new ResponseEntity<>(pagoCreado, HttpStatus.CREATED);
    }


    @DeleteMapping("/pagos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        pagoService.eliminar(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}