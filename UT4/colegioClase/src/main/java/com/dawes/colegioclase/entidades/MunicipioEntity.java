package com.dawes.colegioclase.entidades;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "municipios")
public class MunicipioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_municipio")
    private Integer idMunicipio;

    @Column(name = "id_provincia")
    private Integer idProvincia;
    @Column(name = "nombre")
    private String nombre;
    @Column(name = "cod_municipio")
    private String codMunicipio;
    @Column(name = "DC")
    private String dc;
    @OneToMany(mappedBy = "municipio")
    private List<AlumnoEntity> alumnos = new ArrayList<>();

    public MunicipioEntity() {
    }

    public MunicipioEntity(Integer idMunicipio, Integer idProvincia, String nombre, String codMunicipio, String dc) {
        this.idMunicipio = idMunicipio;
        this.idProvincia = idProvincia;
        this.nombre = nombre;
        this.codMunicipio = codMunicipio;
        this.dc = dc;
    }

    public Integer getIdMunicipio() {
        return idMunicipio;
    }

    public void setIdMunicipio(Integer idMunicipio) {
        this.idMunicipio = idMunicipio;
    }

    public Integer getIdProvincia() {
        return idProvincia;
    }

    public void setIdProvincia(Integer idProvincia) {
        this.idProvincia = idProvincia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodMunicipio() {
        return codMunicipio;
    }

    public void setCodMunicipio(String codMunicipio) {
        this.codMunicipio = codMunicipio;
    }

    public String getDc() {
        return dc;
    }

    public void setDc(String dc) {
        this.dc = dc;
    }

    public List<AlumnoEntity> getAlumnos() {
        return alumnos;
    }
}
