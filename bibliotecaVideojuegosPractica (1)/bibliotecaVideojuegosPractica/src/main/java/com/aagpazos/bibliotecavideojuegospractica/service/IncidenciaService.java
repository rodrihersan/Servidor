
package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IIncidenciaDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ICopiasDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IPrestamoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.IncidenciaDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.SocioDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.CopiaDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class IncidenciaService {

    private static final int GRAVEDAD_MINIMA = 1;
    private static final int GRAVEDAD_MAXIMA = 3;
    private static final int MAX_DESCRIPCION = 500;
    private static final int MAX_INCIDENCIAS_ABIERTAS = 3;

    private final IIncidenciaDAO incidenciaDAO;
    private final ISocioDAO socioDAO;
    private final ICopiasDAO copiasDAO;
    private final IPrestamoDAO prestamoDAO;

    public IncidenciaService(IIncidenciaDAO incidenciaDAO,
                             ISocioDAO socioDAO,
                             ICopiasDAO copiasDAO,
                             IPrestamoDAO prestamoDAO) {

        this.incidenciaDAO = incidenciaDAO;
        this.socioDAO = socioDAO;
        this.copiasDAO = copiasDAO;
        this.prestamoDAO = prestamoDAO;
    }

    // GET: LISTAR CON FILTROS
    public ArrayList<IncidenciaDTO> listar(
            Integer idCopia,
            Integer idSocio,
            Integer gravedad,
            String estado,
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        if (idCopia != null && idCopia <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID de la copia debe ser mayor que cero"); // HTTP 400
        }

        if (idSocio != null && idSocio <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID del socio debe ser mayor que cero"); // HTTP 400
        }

        if (gravedad != null && (gravedad < GRAVEDAD_MINIMA
                || gravedad > GRAVEDAD_MAXIMA)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La gravedad debe estar entre 1 y 3"); // HTTP 400
        }

        if (estado != null && !esEstadoValido(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estado indicado no es válido"); // HTTP 400
        }

        if (fechaDesde != null && fechaHasta != null
                && fechaDesde.isAfter(fechaHasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha inicial no puede ser posterior a la final"); // HTTP 400
        }

        if (idCopia != null && copiasDAO.buscarPorId(idCopia) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe la copia indicada"); // HTTP 404
        }

        if (idSocio != null && socioDAO.buscarPorId(idSocio) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el socio indicado"); // HTTP 404
        }

        Date desde = null;
        Date hasta = null;

        if (fechaDesde != null) {
            desde = Date.valueOf(fechaDesde);
        }

        if (fechaHasta != null) {
            hasta = Date.valueOf(fechaHasta);
        }

        return incidenciaDAO.buscar(
                idCopia, idSocio, gravedad, estado, desde, hasta);
    }

    // GET: BUSCAR POR ID
    public IncidenciaDTO obtenerPorId(int id) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        IncidenciaDTO incidencia = incidenciaDAO.buscarPorId(id);

        if (incidencia == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe la incidencia indicada"); // HTTP 404
        }

        return incidencia;
    }

    // POST: REGISTRAR INCIDENCIA
    public IncidenciaDTO registrar(IncidenciaDTO incidencia) {

        if (incidencia == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los datos de la incidencia son obligatorios"); // HTTP 400
        }

        if (incidencia.getIdCopia() <= 0 || incidencia.getIdSocio() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los IDs de copia y socio deben ser mayores que cero"); // HTTP 400
        }

        // RN-I1: la copia debe existir
        CopiaDTO copia = copiasDAO.buscarPorId(incidencia.getIdCopia());

        if (copia == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe la copia indicada"); // HTTP 404
        }

        // RN-I2: el socio debe existir
        SocioDTO socio = socioDAO.buscarPorId(incidencia.getIdSocio());

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el socio indicado"); // HTTP 404
        }

        if (incidencia.getGravedad() < GRAVEDAD_MINIMA
                || incidencia.getGravedad() > GRAVEDAD_MAXIMA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La gravedad debe estar entre 1 y 3"); // HTTP 400
        }

        if (!esTipoValido(incidencia.getTipo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tipo de incidencia no es válido"); // HTTP 400
        }

        if (incidencia.getDescripcion() == null
                || incidencia.getDescripcion().isBlank()
                || incidencia.getDescripcion().length() > MAX_DESCRIPCION) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La descripción es obligatoria y no puede superar los 500 caracteres"); // HTTP 400
        }

        // RN-I3: el socio debe estar activo
        if (!socio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no está activo"); // HTTP 422
        }

        // RN-I4: la copia debe estar activa
        if (!Boolean.TRUE.equals(copia.getActiva())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "La copia no está activa"); // HTTP 422
        }

        // RN-I5: el socio debe haber tenido esa copia en préstamo
        if (!prestamoDAO.haTenidoCopia(
                incidencia.getIdSocio(), incidencia.getIdCopia())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no ha tenido esta copia en préstamo"); // HTTP 422
        }

        // RN-I6: no puede haber otra incidencia abierta en esa copia
        if (incidenciaDAO.existeIncidenciaAbierta(incidencia.getIdCopia())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La copia ya tiene una incidencia abierta"); // HTTP 409
        }

        // RN-I7: máximo de incidencias abiertas por socio
        if (incidenciaDAO.contarIncidenciasAbiertasSocio(
                incidencia.getIdSocio()) >= MAX_INCIDENCIAS_ABIERTAS) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio ya tiene el máximo de incidencias abiertas"); // HTTP 422
        }

        incidencia.setFecha(LocalDate.now());
        incidencia.setEstado("ABIERTA");

        incidenciaDAO.insertar(incidencia);

        return incidenciaDAO.buscarPorId(incidencia.getId());
    }

    // PUT: ACTUALIZAR DATOS DE UNA INCIDENCIA
    public IncidenciaDTO actualizar(int id, IncidenciaDTO datos) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        if (datos == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los datos de la incidencia son obligatorios"); // HTTP 400
        }

        IncidenciaDTO incidencia = incidenciaDAO.buscarPorId(id);

        if (incidencia == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe la incidencia indicada"); // HTTP 404
        }

        if (!"ABIERTA".equals(incidencia.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se pueden modificar incidencias abiertas"); // HTTP 409
        }

        if (datos.getGravedad() < GRAVEDAD_MINIMA
                || datos.getGravedad() > GRAVEDAD_MAXIMA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La gravedad debe estar entre 1 y 3"); // HTTP 400
        }

        if (!esTipoValido(datos.getTipo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tipo de incidencia no es válido"); // HTTP 400
        }

        if (datos.getDescripcion() == null
                || datos.getDescripcion().isBlank()
                || datos.getDescripcion().length() > MAX_DESCRIPCION) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La descripción es obligatoria y no puede superar los 500 caracteres"); // HTTP 400
        }

        incidencia.setGravedad(datos.getGravedad());
        incidencia.setTipo(datos.getTipo());
        incidencia.setDescripcion(datos.getDescripcion());

        incidenciaDAO.actualizar(incidencia);

        return incidenciaDAO.buscarPorId(id);
    }

    // PUT: CAMBIAR ESTADO
    public IncidenciaDTO actualizarEstado(int id, String estadoNuevo) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        if (!esEstadoValido(estadoNuevo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El estado indicado no es válido"); // HTTP 400
        }

        IncidenciaDTO incidencia = incidenciaDAO.buscarPorId(id);

        if (incidencia == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe la incidencia indicada"); // HTTP 404
        }

        boolean cambioPermitido = false;

        if ("ABIERTA".equals(incidencia.getEstado())
                && "EN_REVISION".equals(estadoNuevo)) {
            cambioPermitido = true;
        }

        if ("EN_REVISION".equals(incidencia.getEstado())
                && ("RESUELTA".equals(estadoNuevo)
                || "RECHAZADA".equals(estadoNuevo))) {
            cambioPermitido = true;
        }

        if (!cambioPermitido) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se permite esa transición de estado"); // HTTP 409
        }

        incidenciaDAO.actualizarEstado(id, estadoNuevo);

        return incidenciaDAO.buscarPorId(id);
    }

    // DELETE: ELIMINAR INCIDENCIA
    public void eliminar(int id) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        IncidenciaDTO incidencia = incidenciaDAO.buscarPorId(id);

        if (incidencia == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe la incidencia indicada"); // HTTP 404
        }

        if (!"ABIERTA".equals(incidencia.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se pueden eliminar incidencias abiertas"); // HTTP 409
        }

        incidenciaDAO.borrar(id);
    }

    // COMPROBAR TIPOS
    private boolean esTipoValido(String tipo) {

        return "DANIO_FISICO".equals(tipo)
                || "FALLO_LECTURA".equals(tipo)
                || "PIEZA_FALTANTE".equals(tipo)
                || "OTRO".equals(tipo);
    }

    // COMPROBAR ESTADOS
    private boolean esEstadoValido(String estado) {

        return "ABIERTA".equals(estado)
                || "EN_REVISION".equals(estado)
                || "RESUELTA".equals(estado)
                || "RECHAZADA".equals(estado);
    }
}
