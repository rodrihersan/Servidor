package com.dawes.colegioclase.repository.jpa;

import com.dawes.colegioclase.entidades.AlumnoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.ArrayList;
import java.util.Optional;

public interface AlumnoJPARepository extends JpaRepository<AlumnoEntity, Integer> {
    @Query("SELECT a FROM AlumnoEntity a JOIN FETCH a.municipio WHERE a.id = :id")
    Optional<AlumnoEntity> buscarConMunicipio(@Param("id") Integer id);

    @Query("SELECT a FROM AlumnoEntity a JOIN FETCH  a.municipio "
            + "WHERE (:nombre IS NULL OR a.nombre LIKE CONCAT('%', :nombre, '%')) "
            + "AND (:apellidos IS NULL OR a.apellidos LIKE CONCAT('%', :apellidos, '%') )"
            + "AND (:famNumerosa IS NULL OR  a.famNumerosa = :famNumerosa) "
            + "AND (:activo IS NULL OR a.activo = :activo ) "
            + "AND (:municipioId IS NULL OR a.municipio.idMunicipio = :municipioId )")
    ArrayList<AlumnoEntity> buscar(@Param("nombre") String nombre,
                                   @Param("apellidos") String apellidos,
                                   @Param("famNumerosa") Integer famNumerosa,
                                   @Param("activo") Integer activo,
                                   @Param("municipioId") Integer municipioId);

}
