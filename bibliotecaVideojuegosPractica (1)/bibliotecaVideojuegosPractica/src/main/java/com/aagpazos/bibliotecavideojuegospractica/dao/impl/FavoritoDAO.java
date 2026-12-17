
package com.aagpazos.bibliotecavideojuegospractica.dao.impl;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IFavoritoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.FavoritoDTO;
import com.aagpazos.bibliotecavideojuegospractica.repository.FavoritoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class FavoritoDAO implements IFavoritoDAO {

    private final FavoritoRepository favoritoRepository;

    public FavoritoDAO(FavoritoRepository favoritoRepository) {
        this.favoritoRepository = favoritoRepository;
    }

    @Override
    public ArrayList<FavoritoDTO> buscar(Integer idSocio, Integer idVideojuego) {
        return favoritoRepository.buscar(idSocio, idVideojuego);
    }

    @Override
    public FavoritoDTO buscarPorId(int id) {
        return favoritoRepository.buscarPorId(id);
    }

    @Override
    public boolean existeFavorito(int idSocio, int idVideojuego, int idExcluir) {
        return favoritoRepository.existeFavorito(idSocio, idVideojuego, idExcluir);
    }

    @Override
    public int contarPorSocio(int idSocio) {
        return favoritoRepository.contarPorSocio(idSocio);
    }

    @Override
    public int insertar(FavoritoDTO favorito) {
        return favoritoRepository.insertar(favorito);
    }

    @Override
    public int actualizar(FavoritoDTO favorito) {
        return favoritoRepository.actualizar(favorito);
    }

    @Override
    public int borrar(int id) {
        return favoritoRepository.borrar(id);
    }
}
