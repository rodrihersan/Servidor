package com.aagpazos.bibliotecavideojuegospractica.dao.impl;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IReservaDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.ReservaDTO;
import com.aagpazos.bibliotecavideojuegospractica.repository.ReservasRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;

@Repository
public class ReservaDAO implements IReservaDAO {

    private final ReservasRepository reservasRepository;

    public ReservaDAO(ReservasRepository reservasRepository) {
        this.reservasRepository = reservasRepository;
    }

    @Override
    public ArrayList<ReservaDTO> buscar(Integer idSocio, Integer idVideojuego,
                                        String estado, LocalDate fechaDesde,
                                        LocalDate fechaHasta) {
        return reservasRepository.buscar(idSocio, idVideojuego, estado, fechaDesde, fechaHasta);
    }

    @Override
    public ReservaDTO buscarPorId(int id) {
        return reservasRepository.buscarPorId(id);
    }

    @Override
    public boolean existeReservaPendiente(int idSocio, int idVideojuego) {
        return reservasRepository.existeReservaPendiente(idSocio, idVideojuego);
    }

    @Override
    public int contarPendientesDelSocio(int idSocio) {
        return reservasRepository.contarPendientesDelSocio(idSocio);
    }

    @Override
    public int contarPendientesPorDesarrolladora(int idSocio, int idDesarrolladora) {
        return reservasRepository.contarPendientesPorDesarrolladora(idSocio, idDesarrolladora);
    }

    @Override
    public int contarPendientesPorVideojuego(int idVideojuego) {
        return reservasRepository.contarPendientesPorVideojuego(idVideojuego);
    }

    @Override
    public int contarPorSocioEntreFechas(int idSocio, LocalDate desde, LocalDate hasta) {
        return reservasRepository.contarPorSocioEntreFechas(idSocio, desde, hasta);
    }

    @Override
    public int contarPorSocio(int idSocio) {
        return reservasRepository.contarPorSocio(idSocio);
    }

    @Override
    public int contarPorVideojuego(int idVideojuego) {
        return reservasRepository.contarPorVideojuego(idVideojuego);
    }

    @Override
    public int insertar(ReservaDTO reserva) {
        return reservasRepository.insertar(reserva);
    }

    @Override
    public boolean actualizarDias(int id, int diasEspera, LocalDate fechaCaducidad) {
        return reservasRepository.actualizarDias(id, diasEspera, fechaCaducidad);
    }

    @Override
    public int contarModificaciones(int id) {
        return reservasRepository.contarModificaciones(id);
    }

    @Override
    public boolean actualizarEstado(int id, String estadoNuevo, String estadoActual) {
        return reservasRepository.actualizarEstado(id, estadoNuevo, estadoActual);
    }

    @Override
    public int caducarReservas(LocalDate hoy) {
        return reservasRepository.caducarReservas(hoy);
    }

    @Override
    public void borrar(int id) {
        reservasRepository.borrar(id);
    }
}