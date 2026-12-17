
package com.aagpazos.bibliotecavideojuegospractica.dao.interfaces;

import com.aagpazos.bibliotecavideojuegospractica.dto.IncidenciaDTO;

import java.sql.Date;
import java.util.ArrayList;

public interface IIncidenciaDAO {

    ArrayList<IncidenciaDTO> buscar(
            Integer idCopia,
            Integer idSocio,
            Integer gravedad,
            String estado,
            Date fechaDesde,
            Date fechaHasta
    );

    IncidenciaDTO buscarPorId(int id);

    int insertar(IncidenciaDTO incidencia);

    int actualizar(IncidenciaDTO incidencia);

    int actualizarEstado(int id, String estado);

    int borrar(int id);

    boolean existeIncidenciaAbierta(int idCopia);

    int contarIncidenciasAbiertasSocio(int idSocio);
}
