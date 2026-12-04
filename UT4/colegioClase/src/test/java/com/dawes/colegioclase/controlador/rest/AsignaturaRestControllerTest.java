package com.dawes.colegioclase.controlador.rest;

import com.dawes.colegioclase.dto.AsignaturaDTO;
import com.dawes.colegioclase.service.AsignaturaService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AsignaturaRestControllerTest {
    @Test
    void devuelveLosResultadosYEstadosDelCrud() {
        AsignaturaService service = mock(AsignaturaService.class);
        AsignaturaRestController controller = new AsignaturaRestController(service);
        AsignaturaDTO asignatura = new AsignaturaDTO(1, "Matemáticas", 1, 50.0, true);
        ArrayList<AsignaturaDTO> lista = new ArrayList<>(List.of(asignatura));
        when(service.insertarAsignaturaRest(asignatura)).thenReturn(asignatura);
        when(service.buscarAsignaturaPorId(1)).thenReturn(asignatura);
        when(service.filtrarAsignaturas(null, "Mate", 1, 50.0, true)).thenReturn(lista);
        when(service.actualizarAsignaturaRest(1, asignatura)).thenReturn(asignatura);

        assertEquals(HttpStatus.CREATED, controller.insertarAsignatura(asignatura).getStatusCode());
        assertSame(asignatura, controller.buscarPorId(1).getBody());
        assertSame(lista, controller.filtrar(null, "Mate", 1, 50.0, true).getBody());
        assertSame(asignatura, controller.actualizarAsignatura(1, asignatura).getBody());
        assertEquals(HttpStatus.NO_CONTENT, controller.borrarAsignatura(1).getStatusCode());
        verify(service).borrarAsignaturaRest(1);
    }

    @Test
    void exponeLasRutasYParametrosRest() throws Exception {
        AsignaturaService service = mock(AsignaturaService.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new AsignaturaRestController(service)).build();
        AsignaturaDTO asignatura = new AsignaturaDTO(1, "Matemáticas", 1, 50.0, true);
        when(service.filtrarAsignaturas(1, "Mate", 1, 50.0, true))
                .thenReturn(new ArrayList<>(List.of(asignatura)));
        when(service.buscarAsignaturaPorId(2))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la asignatura"));
        when(service.insertarAsignaturaRest(any(AsignaturaDTO.class))).thenReturn(asignatura);

        mvc.perform(get("/v1/asignaturas")
                        .param("id", "1").param("nombre", "Mate").param("curso", "1")
                        .param("tasa", "50").param("activo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
        mvc.perform(get("/v1/asignaturas/2")).andExpect(status().isNotFound());
        mvc.perform(get("/v1/asignaturas/no-es-numero")).andExpect(status().isBadRequest());
        mvc.perform(post("/v1/asignaturas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nombre\":\"Matemáticas\",\"curso\":1,\"tasa\":50,\"activo\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
        mvc.perform(delete("/v1/asignaturas/1")).andExpect(status().isNoContent());
    }
}
