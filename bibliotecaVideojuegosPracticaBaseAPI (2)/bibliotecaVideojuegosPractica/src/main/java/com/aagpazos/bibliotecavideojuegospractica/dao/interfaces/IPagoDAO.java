package com.aagpazos.bibliotecavideojuegospractica.dao.interfaces;

import com.aagpazos.bibliotecavideojuegospractica.dto.PagoDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.PrestamoDTO;

import java.util.ArrayList;
import java.util.List;

public interface IPagoDAO {
    public PrestamoDTO buscarDatosMulta(int idPrestamo);
    public boolean existePago(int idPrestamo);
    public int insertar(PagoDTO pago);
    public PagoDTO buscarPorId(int id);
    public ArrayList<PagoDTO> buscar(Integer idSocio, String metodo, Double importeMinimo);
    public int borrar(int id);
    public ArrayList<PagoDTO> topSociosConMultas();

}
