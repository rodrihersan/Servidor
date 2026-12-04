package com.dawes.colegioclase.entidades;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="alumnos")
public class AlumnoEntity {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre")
    private  String nombre;

    @Column(name = "apellidos")
    private  String apellidos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_municipio")
    private MunicipioEntity municipio;

    @Column(name = "familia_numerosa")
    private int famNumerosa;

    @Column(name = "activo")
    private int activo;

    @OneToMany(mappedBy = "alumno")
    private Set<NotasEntity> notas = new HashSet<>();

    public AlumnoEntity() {
    }

    public AlumnoEntity(Integer id, String nombre, String apellidos, MunicipioEntity municipio, int famNumerosa, int activo) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.municipio = municipio;
        this.famNumerosa = famNumerosa;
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

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public int getFamNumerosa() {
        return famNumerosa;
    }

    public void setFamNumerosa(int famNumerosa) {
        this.famNumerosa = famNumerosa;
    }

    public MunicipioEntity getMunicipio() {
        return municipio;
    }

    public void setMunicipio(MunicipioEntity municipio) {
        this.municipio = municipio;
    }

    public int getActivo() {
        return activo;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }

    public Set<NotasEntity> getNotas() {
        return notas;
    }
}
