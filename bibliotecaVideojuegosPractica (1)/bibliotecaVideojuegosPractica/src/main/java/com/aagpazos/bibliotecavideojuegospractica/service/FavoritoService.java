
package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IFavoritoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IVideojuegoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.FavoritoDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.SocioDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.VideojuegoDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class FavoritoService {

    private static final int MAX_FAVORITOS = 20;

    private final IFavoritoDAO favoritoDAO;
    private final ISocioDAO socioDAO;
    private final IVideojuegoDAO videojuegoDAO;

    public FavoritoService(IFavoritoDAO favoritoDAO,
                           ISocioDAO socioDAO,
                           IVideojuegoDAO videojuegoDAO) {

        this.favoritoDAO = favoritoDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
    }

    // GET: LISTAR CON FILTROS
    public ArrayList<FavoritoDTO> listar(Integer idSocio, Integer idVideojuego) {

        if (idSocio != null && idSocio <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID del socio debe ser mayor que cero"); // HTTP 400
        }

        if (idVideojuego != null && idVideojuego <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID del videojuego debe ser mayor que cero"); // HTTP 400
        }

        if (idSocio != null && socioDAO.buscarPorId(idSocio) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el socio indicado"); // HTTP 404
        }

        if (idVideojuego != null && videojuegoDAO.buscarPorId(idVideojuego) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el videojuego indicado"); // HTTP 404
        }

        return favoritoDAO.buscar(idSocio, idVideojuego);
    }

    // GET: BUSCAR POR ID
    public FavoritoDTO obtenerPorId(int id) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        FavoritoDTO favorito = favoritoDAO.buscarPorId(id);

        if (favorito == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el favorito con ID " + id); // HTTP 404
        }

        return favorito;
    }

    // POST: REGISTRAR FAVORITO
    public FavoritoDTO registrar(FavoritoDTO favorito) {

        if (favorito == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los datos del favorito son obligatorios"); // HTTP 400
        }

        if (favorito.getIdSocio() <= 0 || favorito.getIdVideojuego() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los IDs deben ser mayores que cero"); // HTTP 400
        }

        // RN-F1: el socio debe existir
        SocioDTO socio = socioDAO.buscarPorId(favorito.getIdSocio());

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el socio indicado"); // HTTP 404
        }

        // RN-F2: el videojuego debe existir
        VideojuegoDTO videojuego = videojuegoDAO.buscarPorId(favorito.getIdVideojuego());

        if (videojuego == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el videojuego indicado"); // HTTP 404
        }

        // RN-F3: el socio debe estar activo
        if (!socio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no está activo"); // HTTP 422
        }

        // RN-F4: el videojuego debe estar publicado
        if (videojuego.getAñoLanzamiento() == null
                || videojuego.getAñoLanzamiento() > LocalDate.now().getYear()) {

            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El videojuego todavía no ha sido publicado"); // HTTP 422
        }

        // RN-F5: no puede existir el mismo favorito
        if (favoritoDAO.existeFavorito(
                favorito.getIdSocio(), favorito.getIdVideojuego(), 0)) {

            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El videojuego ya está en los favoritos del socio"); // HTTP 409
        }

        // RN-F6: máximo 20 favoritos por socio
        if (favoritoDAO.contarPorSocio(favorito.getIdSocio()) >= MAX_FAVORITOS) {

            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no puede tener más de 20 favoritos"); // HTTP 422
        }

        favorito.setFecha(LocalDate.now());

        int id = favoritoDAO.insertar(favorito);

        return favoritoDAO.buscarPorId(id);
    }

    // PUT: ACTUALIZAR FAVORITO
    public FavoritoDTO actualizar(int id, FavoritoDTO favorito) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        if (favorito == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los datos del favorito son obligatorios"); // HTTP 400
        }

        if (favorito.getIdSocio() <= 0 || favorito.getIdVideojuego() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los IDs deben ser mayores que cero"); // HTTP 400
        }

        FavoritoDTO favoritoActual = favoritoDAO.buscarPorId(id);

        if (favoritoActual == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el favorito indicado"); // HTTP 404
        }

        SocioDTO socio = socioDAO.buscarPorId(favorito.getIdSocio());

        if (socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el socio indicado"); // HTTP 404
        }

        VideojuegoDTO videojuego = videojuegoDAO.buscarPorId(favorito.getIdVideojuego());

        if (videojuego == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el videojuego indicado"); // HTTP 404
        }

        if (!socio.isActivo()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no está activo"); // HTTP 422
        }

        if (videojuego.getAñoLanzamiento() == null
                || videojuego.getAñoLanzamiento() > LocalDate.now().getYear()) {

            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El videojuego todavía no ha sido publicado"); // HTTP 422
        }

        if (favoritoDAO.existeFavorito(
                favorito.getIdSocio(), favorito.getIdVideojuego(), id)) {

            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El socio ya tiene ese videojuego en favoritos"); // HTTP 409
        }

        // Comprobar el límite si se cambia el socio
        if (favoritoActual.getIdSocio() != favorito.getIdSocio()
                && favoritoDAO.contarPorSocio(favorito.getIdSocio()) >= MAX_FAVORITOS) {

            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "El socio no puede tener más de 20 favoritos"); // HTTP 422
        }

        favorito.setId(id);

        favoritoDAO.actualizar(favorito);

        return favoritoDAO.buscarPorId(id);
    }

    // DELETE: ELIMINAR FAVORITO
    public void eliminar(int id) {

        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El ID debe ser mayor que cero"); // HTTP 400
        }

        if (favoritoDAO.buscarPorId(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe el favorito indicado"); // HTTP 404
        }

        favoritoDAO.borrar(id);
    }
}
