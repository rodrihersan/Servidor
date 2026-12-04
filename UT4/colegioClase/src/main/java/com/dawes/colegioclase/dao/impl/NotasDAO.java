package com.dawes.colegioclase.dao.impl;

import com.dawes.colegioclase.dao.interfaz.INotasDAO;
import com.dawes.colegioclase.dto.NotaDTO;
import com.dawes.colegioclase.repository.NotaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class NotasDAO implements INotasDAO {
    private final NotaRepository notaRepository;

    public NotasDAO(NotaRepository notaRepository) {
        this.notaRepository = notaRepository;
    }

    @Override
    public ArrayList<NotaDTO> filtrarNotas(Integer idAlumno, String nombreAlumno, String asignatura,
                                           Double nota, String fecha, Boolean activo) {
        return notaRepository.filtrarNotas(idAlumno, nombreAlumno, asignatura, nota, fecha, activo);
    }

    @Override
    public NotaDTO obtenerNotaPorId(Integer id) {
        return notaRepository.obtenerNotaPorId(id);
    }

    @Override
    public int insertarNota(NotaDTO notaDTO) {
        return notaRepository.insertarNota(notaDTO);
    }

    @Override
    public int actualizarNota(NotaDTO notaDTO) {
        return notaRepository.actualizarNota(notaDTO);
    }

    @Override
    public int borrarNota(Integer id) {
        return notaRepository.borrarNota(id);
    }
}