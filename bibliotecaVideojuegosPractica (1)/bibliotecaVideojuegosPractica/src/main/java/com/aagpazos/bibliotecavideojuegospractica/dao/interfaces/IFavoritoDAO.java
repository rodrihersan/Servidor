
package com.aagpazos.bibliotecavideojuegospractica.dao.interfaces;

import com.aagpazos.bibliotecavideojuegospractica.dto.FavoritoDTO;

import java.util.ArrayList;

public interface IFavoritoDAO {

    ArrayList<FavoritoDTO> buscar(Integer idSocio, Integer idVideojuego);

    FavoritoDTO buscarPorId(int id);

    boolean existeFavorito(int idSocio, int idVideojuego, int idExcluir);

    int contarPorSocio(int idSocio);

    int insertar(FavoritoDTO favorito);

    int actualizar(FavoritoDTO favorito);

    int borrar(int id);
}
