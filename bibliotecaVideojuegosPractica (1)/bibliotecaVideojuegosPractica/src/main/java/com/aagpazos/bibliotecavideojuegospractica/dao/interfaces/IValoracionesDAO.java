package com.aagpazos.bibliotecavideojuegospractica.dao.interfaces;

import com.aagpazos.bibliotecavideojuegospractica.dto.ValoracionDTO;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;


public interface IValoracionesDAO {
    ArrayList<ValoracionDTO> buscar(Integer idVideojuego, Integer idSocio, Integer puntuacionMinima);
    ValoracionDTO buscarPorId(int id);
    boolean haDevueltoVideojuego(int idSocio, int idVideojuego);
    boolean existeValoracion(int idSocio, int idVideojuego);
    int insertar(ValoracionDTO v);
    void borrar(int id);
}
