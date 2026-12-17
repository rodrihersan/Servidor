
package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IValoracionesDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IVideojuegoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IPrestamoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.SocioDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class ValoracionService {

    private final IValoracionesDAO valoracionesDAO;
    private final ISocioDAO socioDAO;
    private final IVideojuegoDAO videojuegoDAO;
    private final IPrestamoDAO prestamoDAO;

    public ValoracionService(IValoracionesDAO valoracionesDAO,
                             ISocioDAO socioDAO,
                             IVideojuegoDAO videojuegoDAO,
                             IPrestamoDAO prestamoDAO) {
        this.valoracionesDAO = valoracionesDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
        this.prestamoDAO = prestamoDAO;
    }

    // REGISTRAR VALORACION
    public ValoracionDTO registrarValoracionRest(ValoracionDTO valoracion) {

        if (valoracion == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La valoración no puede estar vacía"); // HTTP 400
        }

        if (valoracion.getIdSocio() == null || valoracion.getIdSocio() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID del socio debe ser positivo"); // HTTP 400
        }

        if (valoracion.getIdVideojuego() == null || valoracion.getIdVideojuego() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID del videojuego debe ser positivo"); // HTTP 400
        }

        if (valoracion.getPuntuacion() == null
                || valoracion.getPuntuacion() < 1
                || valoracion.getPuntuacion() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La puntuación debe estar entre 1 y 5"); // HTTP 400
        }

        SocioDTO socio = socioDAO.buscarPorId(valoracion.getIdSocio());

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Socio no encontrado"); // HTTP 404
        }

        if (videojuegoDAO.buscarPorId(valoracion.getIdVideojuego()) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Videojuego no encontrado"); // HTTP 404
        }

        if (!socio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio tiene que estar activo"); // HTTP 422
        }

        if (!prestamoDAO.haDevueltoVideojuego(
                valoracion.getIdSocio(), valoracion.getIdVideojuego())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no ha devuelto ninguna copia de ese videojuego"); // HTTP 422
        }

        if (valoracionesDAO.existeValoracion(
                valoracion.getIdSocio(), valoracion.getIdVideojuego())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El socio ya ha valorado este videojuego"); // HTTP 409
        }

        valoracion.setFecha(LocalDate.now());

        int id = valoracionesDAO.insertar(valoracion);

        return valoracionesDAO.buscarPorId(id);
    }

    // BUSCAR VALORACIONES CON FILTROS
    public ArrayList<ValoracionDTO> buscarValoraciones(
            Integer idVideojuego, Integer idSocio, Integer puntuacionMinima) {

        return valoracionesDAO.buscar(idVideojuego, idSocio, puntuacionMinima);
    }

    // BORRAR VALORACION
    public void borrarValoracionRest(int id) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser positivo"); // HTTP 400
        }

        if (valoracionesDAO.buscarPorId(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Valoración no encontrada"); // HTTP 404
        }

        valoracionesDAO.borrar(id);
    }
}
