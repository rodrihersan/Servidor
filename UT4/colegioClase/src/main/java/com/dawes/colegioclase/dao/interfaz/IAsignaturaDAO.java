package com.dawes.colegioclase.dao.interfaz;

import com.dawes.colegioclase.dto.AsignaturaDTO;
import com.dawes.colegioclase.dto.DesplegableDTO;

import java.util.ArrayList;

public interface IAsignaturaDAO {
    double obtenerTasaAsignatura(Integer idAsignatura);
    ArrayList<DesplegableDTO> listarAsignaturasParaDesplegable();

    ArrayList<AsignaturaDTO> filtrarAsignaturas(Integer id, String nombre, Integer curso,
                                                Double tasa, Boolean activo);
    ArrayList<AsignaturaDTO> obtenerAsignaturaPorId(Integer id);
    int insertarAsignatura(AsignaturaDTO asignatura);
    int actualizarAsignatura(AsignaturaDTO asignatura);
    int borrarAsignatura(Integer id);
}
