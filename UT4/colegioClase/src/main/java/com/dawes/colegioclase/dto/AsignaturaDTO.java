package com.dawes.colegioclase.dto;

public class AsignaturaDTO {
    private Integer id;
    private String nombre;
    private Integer curso;
    private Double tasa;
    private Boolean activo;

    public AsignaturaDTO() {}

    public AsignaturaDTO(Integer id, String nombre, Integer curso, Double tasa, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.curso = curso;
        this.tasa = tasa;
        this.activo = activo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getCurso() {
        return curso;
    }

    public void setCurso(Integer curso) {
        this.curso = curso;
    }

    public Double getTasa() {
        return tasa;
    }

    public void setTasa(Double tasa) {
        this.tasa = tasa;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
