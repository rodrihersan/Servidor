package com.dawes.colegioclase.dao.implJPA;

import com.dawes.colegioclase.dao.interfaz.IAlumnoDAO;
import com.dawes.colegioclase.dto.AlumnoDTO;
import com.dawes.colegioclase.dto.DesplegableDTO;
import com.dawes.colegioclase.entidades.AlumnoEntity;
import com.dawes.colegioclase.entidades.MunicipioEntity;
import com.dawes.colegioclase.repository.jpa.AlumnoJPARepository;
import com.dawes.colegioclase.repository.jpa.MunicipioJPARepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
@Primary
public class AlumnoDAOImplJPA implements IAlumnoDAO {
    private final AlumnoJPARepository alumnoJpaRepository;
    private final MunicipioJPARepository municipioJpaRepository;

    public AlumnoDAOImplJPA(AlumnoJPARepository alumnoJpaRepository, MunicipioJPARepository municipioJpaRepository) {
        this.alumnoJpaRepository = alumnoJpaRepository;
        this.municipioJpaRepository = municipioJpaRepository;
    }

    @Override
    public ArrayList<AlumnoDTO> buscarAlumnos(String nombre, String apellido, boolean familiaNumerosa, boolean activo) {
        return null;
    }

    @Override
    public int insertarAlumno(AlumnoDTO alumno) {
        MunicipioEntity municipio = municipioJpaRepository.findById(alumno.getIdMunicipio()).orElse(null);

        if(municipio == null){
            return 0;
        }

        //Convertir booleans a int
        int famNumerosa = 0;
        if (alumno.getFamiliaNumerosa()) {
            famNumerosa = 1;
        }
        int activo = 0;
        if (alumno.getActivo()) {
            activo = 1;
        }


        AlumnoEntity alumnoEntity = new AlumnoEntity(
                alumno.getId(),
                alumno.getNombre(),
                alumno.getApellido(),
                municipio,
                famNumerosa,
                activo
        );

        AlumnoEntity alumno1 = alumnoJpaRepository.save(alumnoEntity);
        return alumno1.getId();

    }

    @Override
    public int actualizarAlumno(AlumnoDTO alumno) {
        AlumnoEntity alumnoEncontrado =
                alumnoJpaRepository.findById(alumno.getId()).orElse(null);
        if(alumnoEncontrado == null) {
            return 0;
        }

        MunicipioEntity municipio =
                municipioJpaRepository.findById(alumno.getIdMunicipio()).orElse(null);
        if (municipio == null) {
            return 0;
        }
//Convertir booleans a int
        int famNumerosa = 0;
        if (alumno.getFamiliaNumerosa()) {
            famNumerosa = 1;
        }
        int activo = 0;
        if (alumno.getActivo()) {
            activo = 1;
        }
//Convertir dto a entity
        AlumnoEntity alumnoEntity = new AlumnoEntity(
                alumno.getId(),
                alumno.getNombre(),
                alumno.getApellido(),
                municipio,
                famNumerosa,
                activo
        );
        alumnoJpaRepository.save(alumnoEntity);
        return 1;
    }

    @Override
    public int eliminarAlumno(Integer id) {

        AlumnoEntity alumno =
                alumnoJpaRepository.findById(id).orElse(null);
        if(alumno == null) {
            return 0;
        }
        alumno.setActivo(0);
        //borrado logico
        alumnoJpaRepository.save(alumno);

        //borrado FISICO
        //alumnoJpaRepository.deleteById(id);
        return 1;
    }

    @Override
    public ArrayList<AlumnoDTO> filtrarAlumnos(String nombre, String apellido, Integer idMunicipio, Boolean familiaNumerosa, Boolean activo) {
        Integer numFamilia = null;
        if (familiaNumerosa != null && familiaNumerosa) {
            numFamilia = 1;
        }else if(familiaNumerosa != null && !familiaNumerosa) {
            numFamilia = 0;
        }

        Integer numActivo = null;
        if(activo != null && activo) {
            numActivo = 1;
        }else if(activo != null && !activo) {
            numActivo = 0;
        }

        ArrayList<AlumnoEntity> alumnosEntity = alumnoJpaRepository.buscar(nombre, apellido, numFamilia, numActivo, idMunicipio);
        ArrayList<AlumnoDTO> alumnos = new ArrayList<>();
        for (AlumnoEntity a : alumnosEntity) {
            alumnos.add(alumnoEntityADTO(a));
        }
        return alumnos;
    }

    @Override
    public AlumnoDTO obtenerAlumnoPorId(Integer id) {
        AlumnoEntity alumnoEntity = alumnoJpaRepository.findById(id).orElse(null);
        if(alumnoEntity != null){
            return alumnoEntityADTO(alumnoEntity);
        }else{
            return null;
        }
    }

    @Override
    public boolean esFamiliaNumerosa(Integer idAlumno) {
        AlumnoEntity alumnoEntity =
                alumnoJpaRepository.findById(idAlumno).orElse(null);

        if(alumnoEntity == null) {
            return false;
        }else{
            AlumnoDTO alumnoDTO = alumnoEntityADTO(alumnoEntity);
            return alumnoDTO.getFamiliaNumerosa();
        }
    }

    @Override
    public ArrayList<DesplegableDTO> listarAlumnosParaDesplegable() {
        return null;
    }

    private AlumnoDTO alumnoEntityADTO(AlumnoEntity a) {
        AlumnoDTO dto = new AlumnoDTO();
        dto.setId(a.getId());
        dto.setNombre(a.getNombre());
        dto.setApellido(a.getApellidos());
        dto.setIdMunicipio(a.getMunicipio().getIdMunicipio());
        dto.setMunicipio(a.getMunicipio().getNombre());
        dto.setFamiliaNumerosa(a.getFamNumerosa() == 1);
        dto.setActivo(a.getActivo() == 1);
        return dto;
    }
}
