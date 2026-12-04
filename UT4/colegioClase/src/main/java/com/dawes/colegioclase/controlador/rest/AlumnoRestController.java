package com.dawes.colegioclase.controlador.rest;


import com.dawes.colegioclase.dto.AlumnoDTO;
import com.dawes.colegioclase.excepcion.ReglaNegocioException;
import com.dawes.colegioclase.service.AlumnoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/v1")
public class AlumnoRestController {
    private final AlumnoService alumnoService;
    public AlumnoRestController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    @PostMapping("/alumnos")
    public ResponseEntity<AlumnoDTO> insertAlumno(@RequestBody AlumnoDTO alumno){
            AlumnoDTO alumnoInsertado =
                    alumnoService.insertarAlumnoRest(alumno);
            return new ResponseEntity<>(alumnoInsertado, HttpStatus.CREATED);
    }

    @GetMapping("/alumnos/{id}")
    public ResponseEntity<AlumnoDTO> buscarPorId(@PathVariable("id") String id){
        AlumnoDTO alumno = alumnoService.buscaAlumnoPorId(Integer.parseInt(id));
        return new ResponseEntity<>(alumno, HttpStatus.OK);
    }

    @GetMapping("/alumnos")
    public ResponseEntity<ArrayList<AlumnoDTO>> filtrar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false)  String apellido,
            @RequestParam(required = false) Integer idMunicipio,
            @RequestParam(required = false) Boolean familiaNumerosa,
            @RequestParam(required = false) Boolean activo){

        ArrayList<AlumnoDTO> alumnos = alumnoService.filtrarAlumnos(nombre, apellido, idMunicipio, familiaNumerosa, activo);
        return new ResponseEntity<>(alumnos, HttpStatus.OK);
    }


    @Operation(summary = "Actualizar un alumno", description = "Actualiza los datos de un alumno existente")
    @Parameter(name = "id", description = "Identificador del alumno", example = "1", required = true)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos del alumno a actualizar", required = true)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alumno actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos del alumno no válidos"),
            @ApiResponse(responseCode = "404", description = "Alumno no encontrado"),
    })
    @PutMapping("/alumnos/{id}")
    public ResponseEntity<AlumnoDTO> actualizarAlumno(@PathVariable Integer id, @RequestBody AlumnoDTO alumno){
        AlumnoDTO actualizado = alumnoService.actualizarAlumnoRest(id, alumno);
        return new ResponseEntity<>(actualizado, HttpStatus.OK);
    }


    @DeleteMapping("/alumnos/{id}")
    public ResponseEntity<String> borrarAlumno(@PathVariable Integer id){
        alumnoService.borrarAlumnoRest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
