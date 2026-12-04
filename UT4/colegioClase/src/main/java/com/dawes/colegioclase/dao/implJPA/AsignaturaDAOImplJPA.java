package com.dawes.colegioclase.dao.implJPA;


import com.dawes.colegioclase.dao.interfaz.IAsignaturaDAO;
import com.dawes.colegioclase.dto.AlumnoDTO;
import com.dawes.colegioclase.dto.AsignaturaDTO;
import com.dawes.colegioclase.dto.DesplegableDTO;
import com.dawes.colegioclase.entidades.AlumnoEntity;
import com.dawes.colegioclase.entidades.AsignaturasEntity;
import com.dawes.colegioclase.repository.jpa.AlumnoJPARepository;
import com.dawes.colegioclase.repository.jpa.AsignaturaJpaRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
@Primary
public class AsignaturaDAOImplJPA implements IAsignaturaDAO {
    private final AsignaturaJpaRepository asignaturaJpaRepository;

    public AsignaturaDAOImplJPA(AsignaturaJpaRepository asignaturaJpaRepository) {
        this.asignaturaJpaRepository = asignaturaJpaRepository;
    }


    @Override
    public double obtenerTasaAsignatura(Integer idAsignatura) {
        return 0;
    }

    @Override
    public ArrayList<DesplegableDTO> listarAsignaturasParaDesplegable() {
        return null;
    }

    @Override
    public ArrayList<AsignaturaDTO> filtrarAsignaturas(Integer id, String nombre, Integer curso, Double tasa, Boolean activo) {
        Integer numActivo = null;
        if(activo != null && activo) {
            numActivo = 1;
        }else if(activo != null && !activo) {
            numActivo = 0;
        }

        ArrayList<AsignaturasEntity> asignaturasEntities = asignaturaJpaRepository.buscar(id, nombre, curso, tasa, numActivo);
        ArrayList<AsignaturaDTO> asignaturasDTOS = new ArrayList<>();
        for(AsignaturasEntity a: asignaturasEntities){
            asignaturasDTOS.add(asignaturaEntityADTO(a));
        }

        return asignaturasDTOS;

    }

    @Override
    public ArrayList<AsignaturaDTO> obtenerAsignaturaPorId(Integer id) {
        AsignaturasEntity asignaturasEntity = asignaturaJpaRepository.findById(id).orElse(null);
        ArrayList<AsignaturaDTO> asignaturaDTOS = new ArrayList<>();
        if(asignaturasEntity == null)
            return null;
        else {
            AsignaturaDTO asignaturaDTO = asignaturaEntityADTO(asignaturasEntity);
            asignaturaDTOS.add(asignaturaDTO);
            return asignaturaDTOS;
        }
    }

    @Override
    public int insertarAsignatura(AsignaturaDTO asignatura) {
        return 0;
    }

    @Override
    public int actualizarAsignatura(AsignaturaDTO asignatura) {
        return 0;
    }

    @Override
    public int borrarAsignatura(Integer id) {
        return 0;
    }

    private AsignaturaDTO asignaturaEntityADTO(AsignaturasEntity asig){
        AsignaturaDTO asignaturaDTO = new AsignaturaDTO();
        asignaturaDTO.setId(asig.getId());
        asignaturaDTO.setNombre(asig.getNombre());
        asignaturaDTO.setCurso(asig.getCurso());
        asignaturaDTO.setTasa(asig.getTasa());
        asignaturaDTO.setActivo(asig.getActivo() == 1);
        return asignaturaDTO;
    }


}
