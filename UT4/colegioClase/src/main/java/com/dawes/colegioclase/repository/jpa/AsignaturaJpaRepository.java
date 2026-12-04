package com.dawes.colegioclase.repository.jpa;

import com.dawes.colegioclase.entidades.AsignaturasEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.ArrayList;

public interface AsignaturaJpaRepository extends JpaRepository<AsignaturasEntity, Integer> {
    @Query("SELECT a FROM AsignaturasEntity a "
    + " WHERE (:id is NULL OR a.id = :id ) "
    + " AND (:nombre IS NULL OR a.nombre LIKE CONCAT('%', :nombre, '%')) "
    +"  AND (:curso is NULL OR a.curso = :curso )"
    + " AND (:tasa is NULL OR a.tasa >= :tasa ) "
    + "AND (:activo IS NULL OR a.activo = :activo ) ")
    ArrayList<AsignaturasEntity> buscar(@Param("id") Integer id,
                                        @Param("nombre") String nombre,
                                        @Param("curso") Integer curso,
                                        @Param("tasa") Double tasa,
                                        @Param("activo") Integer activo);

}
