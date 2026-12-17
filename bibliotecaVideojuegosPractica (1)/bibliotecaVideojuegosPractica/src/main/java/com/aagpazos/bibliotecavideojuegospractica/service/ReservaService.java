
package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IReservaDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IPrestamoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IVideojuegoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.ReservaDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.SocioDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.VideojuegoDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Set;

@Service
public class ReservaService {

    private static final int MIN_DIAS_ESPERA = 1;
    private static final int MAX_DIAS_ESPERA = 14;

    private static final int ANTIGUEDAD_MINIMA_DIAS = 30;

    private static final int MAX_RESERVAS_PENDIENTES = 3;
    private static final int MAX_RESERVAS_DESARROLLADORA = 2;
    private static final int MAX_RESERVAS_VIDEOJUEGO = 5;
    private static final int MAX_RESERVAS_MENSUALES = 5;

    private static final int MAX_MODIFICACIONES = 1;
    private static final int MAX_DIAS_DESDE_RESERVA = 30;
    private static final int MAX_INTERVALO_CONSULTA = 365;

    private static final Set<String> ESTADOS =
            Set.of("PENDIENTE", "ATENDIDA", "CANCELADA", "EXPIRADA");

    private final IReservaDAO reservaDAO;
    private final ISocioDAO socioDAO;
    private final IVideojuegoDAO videojuegoDAO;
    private final IPrestamoDAO prestamoDAO;

    public ReservaService(IReservaDAO reservaDAO, ISocioDAO socioDAO,
                          IVideojuegoDAO videojuegoDAO, IPrestamoDAO prestamoDAO) {
        this.reservaDAO = reservaDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
        this.prestamoDAO = prestamoDAO;
    }

    // GET: LISTAR CON FILTROS
    public ArrayList<ReservaDTO> listar(Integer idSocio, Integer idVideojuego, String estado, LocalDate fechaDesde, LocalDate fechaHasta) {

        if (idSocio != null && idSocio <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "idSocio debe ser mayor que cero");
        }

        if (idVideojuego != null && idVideojuego <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "idVideojuego debe ser mayor que cero");
        }

        String estadoFiltro = null;

        if (estado != null && !estado.isBlank()) {
            estadoFiltro = estado.trim().toUpperCase();

            if (!ESTADOS.contains(estadoFiltro)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                        "Estado no válido. Valores: PENDIENTE, ATENDIDA, CANCELADA o EXPIRADA");
            }
        }

        if (fechaDesde != null && fechaHasta != null) {

            if (fechaDesde.isAfter(fechaHasta)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                        "fechaDesde no puede ser posterior a fechaHasta");
            }

            long dias = ChronoUnit.DAYS.between(fechaDesde, fechaHasta);

            if (dias > MAX_INTERVALO_CONSULTA) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                        "El intervalo de consulta no puede superar un año");
            }
        }

        if (idSocio != null && socioDAO.buscarPorId(idSocio) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, // HTTP 404
                    "No existe el socio con id " + idSocio);
        }

        if (idVideojuego != null && videojuegoDAO.buscarPorId(idVideojuego) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, // HTTP 404
                    "No existe el videojuego con id " + idVideojuego);
        }

        return reservaDAO.buscar(idSocio, idVideojuego, estadoFiltro,
                fechaDesde, fechaHasta);
    }

    public ArrayList<ReservaDTO> listarRest(Integer idSocio, Integer idVideojuego, String estado, LocalDate fechaDesde, LocalDate fechaHasta) {
        return listar(idSocio, idVideojuego, estado, fechaDesde, fechaHasta);
    }

    // GET: BUSCAR POR ID
    public ReservaDTO obtener(int id) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "El id debe ser mayor que cero");
        }

        ReservaDTO reserva = reservaDAO.buscarPorId(id);

        if (reserva == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, // HTTP 404
                    "No existe la reserva con id " + id);
        }

        return reserva;
    }

    public ReservaDTO obtenerRest(int id) {
        return obtener(id);
    }

    // POST: REGISTRAR RESERVA
    public ReservaDTO registrar(ReservaDTO req) {

        if (req == null || req.getIdSocio() == null
                || req.getIdVideojuego() == null || req.getDiasEspera() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "idSocio, idVideojuego y diasEspera son obligatorios");
        }

        if (req.getIdSocio() <= 0 || req.getIdVideojuego() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "Los identificadores deben ser mayores que cero");
        }

        if (req.getDiasEspera() < MIN_DIAS_ESPERA
                || req.getDiasEspera() > MAX_DIAS_ESPERA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "diasEspera debe estar entre 1 y 14");
        }

        LocalDate hoy = LocalDate.now();

        // RN-R1: EL SOCIO DEBE EXISTIR
        SocioDTO socio = socioDAO.buscarPorId(req.getIdSocio());

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, // HTTP 404
                    "RN-R1: no existe el socio con id " + req.getIdSocio());
        }

        // RN-R2: EL VIDEOJUEGO DEBE EXISTIR
        VideojuegoDTO videojuego = videojuegoDAO.buscarPorId(req.getIdVideojuego());

        if (videojuego == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, // HTTP 404
                    "RN-R2: no existe el videojuego con id " + req.getIdVideojuego());
        }

        // RN-R4: EL SOCIO DEBE ESTAR ACTIVO
        if (!socio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R4: el socio " + socio.getId() + " no está activo");
        }

        // RN-R5: NO PUEDE HABER COPIAS DISPONIBLES
        if (videojuego.getCopiasDisponibles() > 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R5: el videojuego tiene copias disponibles");
        }

        // RN-R6: DEBE TENER COPIAS REGISTRADAS
        if (videojuego.getCopiasTotales() == 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R6: el videojuego no tiene copias registradas");
        }

        // RN-R7: EL SOCIO NO PUEDE TENER PRÉSTAMOS VENCIDOS
        if (prestamoDAO.contarVencidosSinDevolver(socio.getId(), hoy) > 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R7: el socio tiene préstamos vencidos sin devolver");
        }

        // RN-R8: EDAD SEGÚN PEGI
        if (socio.getEdad() < videojuego.getPegi()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R8: el socio no cumple la edad mínima PEGI del videojuego");
        }

        // RN-R12: ANTIGÜEDAD MÍNIMA
        long diasComoSocio = ChronoUnit.DAYS.between(socio.getFechaAlta(), hoy);

        if (diasComoSocio < ANTIGUEDAD_MINIMA_DIAS) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R12: el socio debe llevar al menos 30 días registrado");
        }

        // RN-R14: EL VIDEOJUEGO YA DEBE HABER SIDO LANZADO
        if (videojuego.getAñoLanzamiento() > hoy.getYear()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R14: el videojuego todavía no se ha lanzado");
        }

        // ACTUALIZAR LAS RESERVAS CADUCADAS ANTES DE CONTAR
        reservaDAO.caducarReservas(hoy);

        // RN-R9: NO DUPLICAR RESERVA PENDIENTE
        if (reservaDAO.existeReservaPendiente(socio.getId(), videojuego.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "RN-R9: ya existe una reserva pendiente de este videojuego para el socio");
        }

        // RN-R10: MÁXIMO POR SOCIO
        if (reservaDAO.contarPendientesDelSocio(socio.getId())
                >= MAX_RESERVAS_PENDIENTES) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R10: el socio ya tiene 3 reservas pendientes");
        }

        // RN-R11: MÁXIMO POR DESARROLLADORA
        if (reservaDAO.contarPendientesPorDesarrolladora(
                socio.getId(), videojuego.getIdDesarrolladora())
                >= MAX_RESERVAS_DESARROLLADORA) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R11: el socio ya tiene 2 reservas pendientes de esta desarrolladora");
        }

        // RN-R12: MÁXIMO DE RESERVAS POR VIDEOJUEGO
        if (reservaDAO.contarPendientesPorVideojuego(videojuego.getId())
                >= MAX_RESERVAS_VIDEOJUEGO) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R12: el videojuego ya tiene 5 reservas pendientes");
        }

        // RN-R13: MÁXIMO DE RESERVAS DEL MES
        LocalDate primerDiaMes = hoy.withDayOfMonth(1);
        LocalDate ultimoDiaMes = hoy.withDayOfMonth(hoy.lengthOfMonth());

        if (reservaDAO.contarPorSocioEntreFechas(
                socio.getId(), primerDiaMes, ultimoDiaMes) >= MAX_RESERVAS_MENSUALES) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R13: el socio ya ha creado 5 reservas durante este mes");
        }

        // CREAR RESERVA
        ReservaDTO nueva = new ReservaDTO();
        nueva.setIdSocio(socio.getId());
        nueva.setIdVideojuego(videojuego.getId());
        nueva.setDiasEspera(req.getDiasEspera());
        nueva.setFechaReserva(hoy);
        nueva.setFechaCaducidad(hoy.plusDays(req.getDiasEspera()));
        nueva.setEstado("PENDIENTE");

        int id = reservaDAO.insertar(nueva);

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se ha podido registrar la reserva");
        }

        return obtener(id);
    }

    public ReservaDTO registrarRest(ReservaDTO req) {
        return registrar(req);
    }

    // DELETE: CANCELAR RESERVA
    public void cancelar(int id) {

        ReservaDTO reserva = obtener(id);

        if ("ATENDIDA".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se puede cancelar una reserva atendida");
        }

        if ("EXPIRADA".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se puede cancelar una reserva expirada");
        }

        if ("CANCELADA".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "La reserva ya está cancelada");
        }

        boolean actualizado =
                reservaDAO.actualizarEstado(id, "CANCELADA", "PENDIENTE");

        if (!actualizado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se ha podido cancelar la reserva");
        }
    }

    public void cancelarRest(int id) {
        cancelar(id);
    }

    // PUT: MODIFICAR DÍAS DE ESPERA
    public ReservaDTO actualizarDias(int id, Integer diasEspera) {

        ReservaDTO reserva = obtener(id);

        if (diasEspera == null || diasEspera < MIN_DIAS_ESPERA
                || diasEspera > MAX_DIAS_ESPERA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "diasEspera debe estar entre 1 y 14");
        }

        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "Solo se pueden modificar reservas pendientes");
        }

        LocalDate hoy = LocalDate.now();

        if (reserva.getFechaCaducidad().isBefore(hoy)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se puede modificar una reserva caducada");
        }

        // RN-R33: SOLO SE PERMITE UNA MODIFICACIÓN
        if (reservaDAO.contarModificaciones(id) >= MAX_MODIFICACIONES) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "RN-R33: la reserva ya se ha modificado anteriormente");
        }

        // RN-R34: EL NUEVO PLAZO DEBE SER DE AL MENOS UN DÍA
        if (diasEspera < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, // HTTP 400
                    "RN-R34: el plazo debe ser de al menos un día");
        }

        // RN-R35: NO SUPERAR 30 DÍAS DESDE LA CREACIÓN
        LocalDate nuevaFecha = hoy.plusDays(diasEspera);
        LocalDate fechaMaxima = reserva.getFechaReserva().plusDays(MAX_DIAS_DESDE_RESERVA);

        if (nuevaFecha.isAfter(fechaMaxima)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R35: la fecha de caducidad no puede superar 30 días desde la reserva");
        }

        boolean actualizado = reservaDAO.actualizarDias(id, diasEspera, nuevaFecha);

        if (!actualizado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se ha podido modificar la reserva");
        }

        return obtener(id);
    }

    public ReservaDTO actualizarDiasRest(int id, Integer diasEspera) {
        return actualizarDias(id, diasEspera);
    }

    // PATCH: ATENDER RESERVA
    public ReservaDTO atender(int id) {

        ReservaDTO reserva = obtener(id);

        // ACTUALIZAR LAS RESERVAS CADUCADAS
        reservaDAO.caducarReservas(LocalDate.now());
        reserva = obtener(id);

        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "Solo se pueden atender reservas pendientes");
        }

        if (reserva.getFechaCaducidad().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se puede atender una reserva caducada");
        }

        // RN-R44: DEBE HABER UNA COPIA DISPONIBLE
        VideojuegoDTO videojuego =
                videojuegoDAO.buscarPorId(reserva.getIdVideojuego());

        if (videojuego.getCopiasDisponibles() <= 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, // HTTP 422
                    "RN-R44: no hay copias disponibles para atender la reserva");
        }

        boolean actualizado =
                reservaDAO.actualizarEstado(id, "ATENDIDA", "PENDIENTE");

        if (!actualizado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se ha podido atender la reserva");
        }

        return obtener(id);
    }

    public ReservaDTO atenderRest(int id) {
        return atender(id);
    }

    // CADUCIDAD AUTOMÁTICA
    public int caducarReservas() {
        return reservaDAO.caducarReservas(LocalDate.now());
    }

    // BORRADO FÍSICO SOLO PARA ADMINISTRACIÓN
    public void borrarFisicamente(int id) {

        ReservaDTO reserva = obtener(id);

        if ("PENDIENTE".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, // HTTP 409
                    "No se puede borrar físicamente una reserva pendiente");
        }

        reservaDAO.borrar(id);
    }
}
