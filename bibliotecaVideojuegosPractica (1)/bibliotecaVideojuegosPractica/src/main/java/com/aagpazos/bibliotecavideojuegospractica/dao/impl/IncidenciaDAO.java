
package com.aagpazos.bibliotecavideojuegospractica.dao.impl;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IIncidenciaDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.IncidenciaDTO;
import com.aagpazos.bibliotecavideojuegospractica.repository.IncidenciaRepository;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.ArrayList;

@Repository
public class IncidenciaDAO implements IIncidenciaDAO {

    private final IncidenciaRepository incidenciaRepository;

    public IncidenciaDAO(IncidenciaRepository incidenciaRepository) {
        this.incidenciaRepository = incidenciaRepository;
    }

    @Override
    public ArrayList<IncidenciaDTO> buscar(
            Integer idCopia,
            Integer idSocio,
            Integer gravedad,
            String estado,
            Date fechaDesde,
            Date fechaHasta) {

        return incidenciaRepository.buscar(
                idCopia, idSocio, gravedad, estado, fechaDesde, fechaHasta);
    }

    @Override
    public IncidenciaDTO buscarPorId(int id) {
        return incidenciaRepository.buscarPorId(id);
    }

    @Override
    public int insertar(IncidenciaDTO incidencia) {
        return incidenciaRepository.insertar(incidencia);
    }

    @Override
    public int actualizar(IncidenciaDTO incidencia) {
        return incidenciaRepository.actualizar(incidencia);
    }

    @Override
    public int actualizarEstado(int id, String estado) {
        return incidenciaRepository.actualizarEstado(id, estado);
    }

    @Override
    public int borrar(int id) {
        return incidenciaRepository.borrar(id);
    }

    @Override
    public boolean existeIncidenciaAbierta(int idCopia) {
        return incidenciaRepository.existeIncidenciaAbierta(idCopia);
    }

    @Override
    public int contarIncidenciasAbiertasSocio(int idSocio) {
        return incidenciaRepository.contarIncidenciasAbiertasSocio(idSocio);
    }
}
