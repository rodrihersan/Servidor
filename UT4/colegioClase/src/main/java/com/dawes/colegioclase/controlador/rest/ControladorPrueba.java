package com.dawes.colegioclase.controlador.rest;

import com.dawes.colegioclase.entidades.MunicipioEntity;
import com.dawes.colegioclase.entidades.NotasEntity;
import com.dawes.colegioclase.repository.jpa.MunicipioJPARepository;
import com.dawes.colegioclase.repository.jpa.NotaJpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ControladorPrueba {
    private final MunicipioJPARepository municipioJpaRepository;
    private final NotaJpaRepository notaJpaRepository;

    public ControladorPrueba(MunicipioJPARepository municipioJpaRepository, NotaJpaRepository notaJpaRepository) {
        this.municipioJpaRepository = municipioJpaRepository;
        this.notaJpaRepository = notaJpaRepository;
    }

    @GetMapping("/pruebas/municipios/{id}")
    public MunicipioEntity municipio(@PathVariable int id) {
        return municipioJpaRepository.findById(id).orElseThrow();
    }


    @GetMapping("/pruebas/notas/asignatura/{idAsignatura}")
    public ResponseEntity<List<NotasEntity>>
    notasPorIdAsignatura(@PathVariable int idAsignatura){
        return new ResponseEntity<List<NotasEntity>>
                (notaJpaRepository.findByAsignaturaId(idAsignatura), HttpStatus.OK);
    }

    @GetMapping("/pruebas/notas/{idAlumno}")
    public ResponseEntity<Integer> numeroNotasAlumnos(@PathVariable int
                                                              idAlumno){
        return new ResponseEntity<Integer>
                ((int) notaJpaRepository.countByAlumnoId(idAlumno), HttpStatus.OK);
    }
}

