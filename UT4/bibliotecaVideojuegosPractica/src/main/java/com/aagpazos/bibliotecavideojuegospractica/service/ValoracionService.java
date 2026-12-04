package com.aagpazos.bibliotecavideojuegospractica.service;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.ISocioDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IValoracionesDAO;
import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IVideojuegoDAO;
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

    public ValoracionService(IValoracionesDAO valoracionesDAO, ISocioDAO socioDAO, IVideojuegoDAO videojuegoDAO) {
        this.valoracionesDAO = valoracionesDAO;
        this.socioDAO = socioDAO;
        this.videojuegoDAO = videojuegoDAO;
    }


    public ValoracionDTO registrarValoracionRest(ValoracionDTO valoracion) {
        SocioDTO socio = socioDAO.buscarPorId(valoracion.getIdSocio());
        if(socio == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Socio no encontrado");
        }
        if(videojuegoDAO.buscarPorId(valoracion.getIdVideojuego()) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado");
        }
        if(valoracion.getPuntuacion() < 1 || valoracion.getPuntuacion() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Puntuacion no . Entre 1-5");
        }
        if(!socio.isActivo()){
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "El Socio tiene que estar activo");
        }
        if(!valoracionesDAO.haDevueltoVideojuego(valoracion.getIdSocio(), valoracion.getIdVideojuego())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "No ha devuelto una copia de ese juego");
        }
        if(valoracionesDAO.existeValoracion(valoracion.getIdSocio(), valoracion.getIdVideojuego())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Valoracion existente");
        }

        valoracion.setFecha(LocalDate.now());
        int id = valoracionesDAO.insertar(valoracion);
        return valoracionesDAO.buscarPorId(id);
    }

    public ArrayList<ValoracionDTO> buscarValoraciones(Integer idVideojuego, Integer idSocio, Integer puntuacionMinima) {
        return valoracionesDAO.buscar(idVideojuego, idSocio, puntuacionMinima);
    }

    public void borrarValoracionRest(int id) {
        if(valoracionesDAO.buscarPorId(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Valoracion no encontrada");
        }
        valoracionesDAO.borrar(id);
    }
}
