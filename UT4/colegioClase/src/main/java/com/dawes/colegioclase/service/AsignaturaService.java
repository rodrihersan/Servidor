package com.dawes.colegioclase.service;

import com.dawes.colegioclase.dao.interfaz.IAsignaturaDAO;
import com.dawes.colegioclase.dto.AsignaturaDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;

@Service
public class AsignaturaService {
    private final IAsignaturaDAO asignaturaDAO;

    public AsignaturaService(IAsignaturaDAO asignaturaDAO) {
        this.asignaturaDAO = asignaturaDAO;
    }

    public ArrayList<AsignaturaDTO> filtrarAsignaturas(Integer id, String nombre, Integer curso,
                                                        Double tasa, Boolean activo) {
        return asignaturaDAO.filtrarAsignaturas(id, nombre, curso, tasa, activo);
    }

    public AsignaturaDTO buscarAsignaturaPorId(Integer id) {
        ArrayList<AsignaturaDTO> asignaturas = asignaturaDAO.obtenerAsignaturaPorId(id);
        if (asignaturas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la asignatura con id " + id);
        }
        return asignaturas.get(0);
    }

    public AsignaturaDTO insertarAsignaturaRest(AsignaturaDTO asignatura) {
        validarAsignatura(asignatura, true);
        if (!filtrarAsignaturas(asignatura.getId(), null, null, null, null).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una asignatura con id " + asignatura.getId());
        }
        if (asignaturaDAO.insertarAsignatura(asignatura) != 1) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo insertar la asignatura");
        }
        return buscarAsignaturaPorId(asignatura.getId());
    }

    public AsignaturaDTO actualizarAsignaturaRest(Integer id, AsignaturaDTO asignatura) {
        validarAsignatura(asignatura, false);
        buscarAsignaturaPorId(id);
        asignatura.setId(id);
        if (asignaturaDAO.actualizarAsignatura(asignatura) != 1) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo actualizar la asignatura");
        }
        return buscarAsignaturaPorId(id);
    }

    public void borrarAsignaturaRest(Integer id) {
        buscarAsignaturaPorId(id);
        if (asignaturaDAO.borrarAsignatura(id) != 1) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo borrar la asignatura");
        }
    }

    private void validarAsignatura(AsignaturaDTO asignatura, boolean idObligatorio) {
        if ((idObligatorio && asignatura.getId() == null)
                || asignatura.getNombre() == null || asignatura.getNombre().isBlank()
                || asignatura.getCurso() == null || asignatura.getTasa() == null
                || asignatura.getActivo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El id (al insertar), nombre, curso, tasa y activo son obligatorios");
        }
    }

}
