
package com.aagpazos.bibliotecavideojuegospractica.dto;

import java.time.LocalDate;

public class ReservaDTO {

    private Integer id;
    private Integer idSocio;
    private String nombreSocio;
    private Integer idVideojuego;
    private String tituloVideojuego;
    private Integer diasEspera;
    private LocalDate fechaReserva;
    private LocalDate fechaCaducidad;
    private String estado;

    public ReservaDTO() {}

    public ReservaDTO(Integer id, Integer idSocio, String nombreSocio,
                      Integer idVideojuego, String tituloVideojuego,
                      Integer diasEspera, LocalDate fechaReserva,
                      LocalDate fechaCaducidad, String estado) {
        this.id = id;
        this.idSocio = idSocio;
        this.nombreSocio = nombreSocio;
        this.idVideojuego = idVideojuego;
        this.tituloVideojuego = tituloVideojuego;
        this.diasEspera = diasEspera;
        this.fechaReserva = fechaReserva;
        this.fechaCaducidad = fechaCaducidad;
        this.estado = estado;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getIdSocio() { return idSocio; }
    public void setIdSocio(Integer idSocio) { this.idSocio = idSocio; }

    public String getNombreSocio() { return nombreSocio; }
    public void setNombreSocio(String nombreSocio) { this.nombreSocio = nombreSocio; }

    public Integer getIdVideojuego() { return idVideojuego; }
    public void setIdVideojuego(Integer idVideojuego) { this.idVideojuego = idVideojuego; }

    public String getTituloVideojuego() { return tituloVideojuego; }
    public void setTituloVideojuego(String tituloVideojuego) { this.tituloVideojuego = tituloVideojuego; }

    public Integer getDiasEspera() { return diasEspera; }
    public void setDiasEspera(Integer diasEspera) { this.diasEspera = diasEspera; }

    public LocalDate getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDate fechaReserva) { this.fechaReserva = fechaReserva; }

    public LocalDate getFechaCaducidad() { return fechaCaducidad; }
    public void setFechaCaducidad(LocalDate fechaCaducidad) { this.fechaCaducidad = fechaCaducidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
