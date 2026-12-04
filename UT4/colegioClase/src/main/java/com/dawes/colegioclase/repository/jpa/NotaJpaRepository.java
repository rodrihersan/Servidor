package com.dawes.colegioclase.repository.jpa;

import com.dawes.colegioclase.entidades.NotasEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotaJpaRepository extends JpaRepository<NotasEntity, Integer> {
    long countByAlumnoId(int idAlumno);
    List<NotasEntity> findByAsignaturaId(int idAsignatura);

}
