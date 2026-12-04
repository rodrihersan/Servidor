package com.dawes.colegioclase.dao.impl;

import com.dawes.colegioclase.dao.interfaz.IAsignaturaDAO;
import com.dawes.colegioclase.dto.AlumnoDTO;
import com.dawes.colegioclase.dto.AsignaturaDTO;
import com.dawes.colegioclase.dto.DesplegableDTO;
import com.dawes.colegioclase.repository.AlumnoRepository;
import com.dawes.colegioclase.repository.AsignaturaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class AsignaturaDAO implements IAsignaturaDAO {
    private final AsignaturaRepository asignaturaRepository;
    public AsignaturaDAO(AsignaturaRepository asignaturaRepository) {
        this.asignaturaRepository = asignaturaRepository;
    }

    @Override
    public double obtenerTasaAsignatura(Integer idAsignatura) {
        return asignaturaRepository.obtenerTasaAsignatura(idAsignatura);
    }

    @Override
    public ArrayList<DesplegableDTO> listarAsignaturasParaDesplegable() {
        return asignaturaRepository.listarAsignaturasParaDesplegable();
    }

    @Override
    public ArrayList<AsignaturaDTO> filtrarAsignaturas(Integer id, String nombre, Integer curso, Double tasa, Boolean activo) {
        return asignaturaRepository.filtrarAsignaturas(id, nombre, curso, tasa, activo);
    }

    @Override
    public ArrayList<AsignaturaDTO> obtenerAsignaturaPorId(Integer id) {
        return null;
    }

    @Override
    public int insertarAsignatura(AsignaturaDTO asignatura) {
        return asignaturaRepository.insertarAsignatura(asignatura);
    }

    @Override
    public int actualizarAsignatura(AsignaturaDTO asignatura) {
        return asignaturaRepository.actualizarAsignatura(asignatura);
    }

    @Override
    public int borrarAsignatura(Integer id) {
        return asignaturaRepository.borrarAsignatura(id);
    }
}
