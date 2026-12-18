package com.aagpazos.bibliotecavideojuegospractica.dao.impl;

import com.aagpazos.bibliotecavideojuegospractica.dao.interfaces.IPagoDAO;
import com.aagpazos.bibliotecavideojuegospractica.dto.PagoDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.PrestamoDTO;
import com.aagpazos.bibliotecavideojuegospractica.repository.PagoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PagoDAO implements IPagoDAO {
    private final PagoRepository pagoRepository;

    public PagoDAO(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }

    @Override
    public PrestamoDTO buscarDatosMulta(int idPrestamo) {
        return pagoRepository.buscarDatosMulta(idPrestamo);
    }

    @Override
    public boolean existePago(int idPrestamo) {
        return pagoRepository.existePago(idPrestamo);
    }

    @Override
    public int insertar(PagoDTO pago) {
        return pagoRepository.insertar(pago);
    }

    @Override
    public PagoDTO buscarPorId(int id) {
        return pagoRepository.buscarPorId(id);
    }

    @Override
    public ArrayList<PagoDTO> buscar(Integer idSocio, String metodo, Double importeMinimo) {
        return pagoRepository.buscar(idSocio, metodo, importeMinimo);
    }

    @Override
    public int borrar(int id) {
        return pagoRepository.borrar(id);
    }

    @Override
    public ArrayList<PagoDTO> topSociosConMultas() {
        return pagoRepository.topSociosConMultas();
    }
}
