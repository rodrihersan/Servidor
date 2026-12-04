package com.dawes.colegioclase.dao.interfaz;

import com.dawes.colegioclase.dto.NotaDTO;

import java.util.ArrayList;

public interface INotasDAO {
    ArrayList<NotaDTO> filtrarNotas(Integer idAlumno, String nombreAlumno, String asignatura,
                                    Double nota, String fecha, Boolean activo);
    NotaDTO obtenerNotaPorId(Integer id);
    int insertarNota(NotaDTO notaDTO);
    int actualizarNota(NotaDTO notaDTO);
    int borrarNota(Integer id);
}
