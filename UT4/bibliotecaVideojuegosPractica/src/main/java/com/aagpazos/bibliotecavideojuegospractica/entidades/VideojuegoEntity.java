package com.aagpazos.bibliotecavideojuegospractica.entidades;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="videojuegos")
public class VideojuegoEntity {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "titulo")
    private String titulo;

    @Column(name = "anio_lanzamiento")
    private Integer añoLanzamiento;

    @Column(name = "pegi")
    private Integer pegi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="id_desarrolladora")
    private DesarrolladoraEntity idDesarrolladora;

    public VideojuegoEntity() {
    }

    public VideojuegoEntity(Integer id, String titulo, Integer añoLanzamiento, Integer pegi, DesarrolladoraEntity idDesarrolladora) {
        this.id = id;
        this.titulo = titulo;
        this.añoLanzamiento = añoLanzamiento;
        this.pegi = pegi;
        this.idDesarrolladora = idDesarrolladora;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getAñoLanzamiento() {
        return añoLanzamiento;
    }

    public void setAñoLanzamiento(Integer añoLanzamiento) {
        this.añoLanzamiento = añoLanzamiento;
    }

    public Integer getPegi() {
        return pegi;
    }

    public void setPegi(Integer pegi) {
        this.pegi = pegi;
    }

    public DesarrolladoraEntity getIdDesarrolladora() {
        return idDesarrolladora;
    }

    public void setIdDesarrolladora(DesarrolladoraEntity idDesarrolladora) {
        this.idDesarrolladora = idDesarrolladora;
    }
}
