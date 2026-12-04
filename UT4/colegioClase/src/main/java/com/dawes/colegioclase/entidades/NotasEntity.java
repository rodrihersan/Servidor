package com.dawes.colegioclase.entidades;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "notas")
public class NotasEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_alumnos")
    private AlumnoEntity alumno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_asignaturas")
    private AsignaturasEntity asignatura;

    @Column(name = "nota")
    private String nota;
    @Column(name = "fecha")
    private LocalDate fecha;

    public NotasEntity() {
    }

    public NotasEntity(Integer id, AlumnoEntity alumno, AsignaturasEntity asignatura, String nota, LocalDate fecha) {
        this.id = id;
        this.alumno = alumno;
        this.asignatura = asignatura;
        this.nota = nota;
        this.fecha = fecha;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public AlumnoEntity getAlumno() {
        return alumno;
    }

    public void setAlumno(AlumnoEntity alumno) {
        this.alumno = alumno;
    }

    public AsignaturasEntity getAsignatura() {
        return asignatura;
    }

    public void setAsignatura(AsignaturasEntity asignatura) {
        this.asignatura = asignatura;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
