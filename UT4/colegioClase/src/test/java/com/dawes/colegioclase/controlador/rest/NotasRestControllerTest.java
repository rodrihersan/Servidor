package com.dawes.colegioclase.controlador.rest;

import com.dawes.colegioclase.dto.NotaDTO;
import com.dawes.colegioclase.service.NotasService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class NotasRestControllerTest {
    @Test
    void exponeElCrudYLosFiltros() throws Exception {
        NotasService service = mock(NotasService.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new NotasRestController(service)).build();
        NotaDTO nota = new NotaDTO(3, 8.0, 2, "Matemáticas", 1, "Ana", "2026-01-10");
        when(service.filtrarNotas(1, "Ana", "Mate", 8.0, "2026-01-01", true))
                .thenReturn(new ArrayList<>(List.of(nota)));
        when(service.buscarNotaPorId(3)).thenReturn(nota);
        when(service.buscarNotaPorId(4)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        when(service.insertarNotaRest(any(NotaDTO.class))).thenReturn(nota);
        when(service.actualizarNotaRest(eq(3), any(NotaDTO.class))).thenReturn(nota);
        String json = "{\"idAlumno\":1,\"idAsignatura\":2,\"nota\":8,\"fecha\":\"2026-01-10\"}";

        mvc.perform(get("/v1/notas").param("idAlumno", "1").param("nombreAlumno", "Ana")
                        .param("asignatura", "Mate").param("nota", "8")
                        .param("fecha", "2026-01-01").param("activo", "true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(3));
        mvc.perform(get("/v1/notas/3")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(3));
        mvc.perform(get("/v1/notas/4")).andExpect(status().isNotFound());
        mvc.perform(get("/v1/notas/abc")).andExpect(status().isBadRequest());
        mvc.perform(post("/v1/notas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(3));
        mvc.perform(put("/v1/notas/3").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(3));
        mvc.perform(delete("/v1/notas/3")).andExpect(status().isNoContent());
        verify(service).borrarNotaRest(3);
    }
}
