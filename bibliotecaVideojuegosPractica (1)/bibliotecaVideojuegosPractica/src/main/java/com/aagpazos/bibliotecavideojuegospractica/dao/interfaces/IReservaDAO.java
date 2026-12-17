package com.aagpazos.bibliotecavideojuegospractica.dao.interfaces;

import com.aagpazos.bibliotecavideojuegospractica.dto.ReservaDTO;

import java.time.LocalDate;
import java.util.ArrayList;

public interface IReservaDAO {

    ArrayList<ReservaDTO> buscar(Integer idSocio, Integer idVideojuego,
                                 String estado, LocalDate fechaDesde,
                                 LocalDate fechaHasta);

    ReservaDTO buscarPorId(int id);

    boolean existeReservaPendiente(int idSocio, int idVideojuego);

    int contarPendientesDelSocio(int idSocio);

    int contarPendientesPorDesarrolladora(int idSocio, int idDesarrolladora);

    int contarPendientesPorVideojuego(int idVideojuego);

    int contarPorSocioEntreFechas(int idSocio, LocalDate desde, LocalDate hasta);

    int contarPorSocio(int idSocio);

    int contarPorVideojuego(int idVideojuego);

    int insertar(ReservaDTO reserva);

    boolean actualizarDias(int id, int diasEspera, LocalDate fechaCaducidad);

    int contarModificaciones(int id);

    boolean actualizarEstado(int id, String estadoNuevo, String estadoActual);

    int caducarReservas(LocalDate hoy);

    void borrar(int id);
}