package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ICopiasDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IPrestamoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IVideojuegoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.*;
import com.aagpazos.bibliotecavideojuegospractica.exception.DatosInvalidosException;
import com.aagpazos.bibliotecavideojuegospractica.exception.ReglaNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Set;

public class PagoService {
    private static final Set<String> ESTADOS = Set.of("EFECTIVO", "TARJETA", "BIZUM");
    private static final int importe_minimo = 1;

    private final IPrestamoDAO prestamoDAO;
    private final ICopiasDAO copiaDAO;
    private final ISocioDAO socioDAO;
    private final IVideojuegoDAO videojuegoDAO;
    private final IPrestamoDAO pagoDAO;
    private int importe;
    private String metodo;


    public PagoService(IPrestamoDAO prestamoDAO, ICopiasDAO copiaDAO, ISocioDAO socioDAO, IVideojuegoDAO videojuegoDAO) {
        this.prestamoDAO = prestamoDAO;
        this.copiaDAO = copiaDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
        this.pagoDAO = prestamoDAO;
    }

    public PagoDTO registrarPagoRest(PagoDTO prestamo) {
        if (prestamo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "el prestamo no puede estar vacía");
        }

        if (prestamo.getIdSocio() == null || prestamo.getIdSocio() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID del socio debe ser positivo");
        }

        if (metodo == null || metodo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El método de pago no puede estar vacío");
        }

        SocioDTO socio = socioDAO.buscarPorId(prestamo.getIdSocio());

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Socio no encontrado");
        }

        if (!socio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio tiene que estar activo");
        }

        LocalDate hoy = LocalDate.now();
        if (prestamoDAO.contarVencidosSinDevolver(socio.getId(), hoy) > 0) {
            throw new ReglaNegocioException("RN-1", "El socio tiene préstamos vencidos sin devolver");
        }
        /* sin compilar
        if(prestamoDAO.registrarDevolucion(prestamo.getId()) != null) {
            throw new ReglaNegocioException("RN-2", "El socio tiene multas pendientes");
        }
        return prestamoDAO.buscarPorId(prestamoDAO.insertar(prestamo.getIdSocio(), prestamo.getIdCopia(), hoy, hoy.plusDays(7)));
        */
        return prestamo;
    }

    public void eliminar(int id) {

        PagoDTO pago = pagoDAO.buscarPorId(id);
        if (pago == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el pago indicado");
        }

        pagoDAO.borrar(id);
    }

    /*
    SIN COMPILAR

    public ArrayList<PagoDTO> listar(Integer idSocio, String metodo, Double importe) {Integer idSocio, String this.metodo, Double) {
    String metodo = null;
            if (idSocio != null && idSocio <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El ID del socio debe ser mayor que cero");
            }

            if (!ESTADOS.contains(metodo)) {
                throw new DatosInvalidosException("El estado debe ser EFECTIVO, TARJETA, BIZUM");
            }

            if (this.importe < importe_minimo) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La importe debe ser mayor que cero");
            }

            return pagoDAO.buscar(idSocio, metodo, importeMinimo);
        }
    }

    */
}
