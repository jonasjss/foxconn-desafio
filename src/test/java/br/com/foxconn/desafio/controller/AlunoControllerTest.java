package br.com.foxconn.desafio.controller;

import br.com.foxconn.desafio.dto.request.AlunoRequest;
import br.com.foxconn.desafio.dto.request.AlunoUpdateRequest;
import br.com.foxconn.desafio.dto.request.MateriaRequest;
import br.com.foxconn.desafio.dto.response.AlunoResponse;
import br.com.foxconn.desafio.dto.response.MateriaResponse;
import br.com.foxconn.desafio.config.JwtTokenProvider;
import br.com.foxconn.desafio.exception.AlunoNaoEncontradoException;
import br.com.foxconn.desafio.exception.MatriculaJaCadastradaException;
import br.com.foxconn.desafio.service.AlunoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlunoController.class)
@AutoConfigureMockMvc(addFilters = false)
class AlunoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AlunoService alunoService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private final String baseUrl = "/api/alunos";

    @Nested
    @DisplayName("POST /api/alunos")
    class Cadastro {

        @Test
        @DisplayName("Deve cadastrar aluno com sucesso - 201")
        void deveCadastrar() throws Exception {
            var request = new AlunoRequest(
                    1001L, "João", "M", LocalDate.of(2000, 1, 1),
                    List.of(new MateriaRequest("Matemática", new BigDecimal("8.5")))
            );

            var response = new AlunoResponse(
                    1001L, "João", "M", LocalDate.of(2000, 1, 1),
                    List.of(new MateriaResponse(1L, "Matemática", new BigDecimal("8.5")))
            );

            when(alunoService.cadastrar(any())).thenReturn(response);

            mockMvc.perform(post(baseUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.matricula").value(1001))
                    .andExpect(jsonPath("$.nome").value("João"))
                    .andExpect(jsonPath("$.materias[0].materia").value("Matemática"));
        }

        @Test
        @DisplayName("Deve retornar 400 para dados inválidos")
        void deveRetornarBadRequest() throws Exception {
            var request = new AlunoRequest(
                    null, "", "", null, List.of()
            );

            mockMvc.perform(post(baseUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Deve retornar 409 para matrícula duplicada")
        void deveRetornarConflict() throws Exception {
            var request = new AlunoRequest(
                    1001L, "João", "M", LocalDate.of(2000, 1, 1),
                    List.of(new MateriaRequest("Matemática", new BigDecimal("8.5")))
            );

            when(alunoService.cadastrar(any()))
                    .thenThrow(new MatriculaJaCadastradaException(1001L));

            mockMvc.perform(post(baseUrl)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("PUT /api/alunos/{matricula}")
    class Atualizacao {

        @Test
        @DisplayName("Deve atualizar aluno com sucesso - 200")
        void deveAtualizar() throws Exception {
            var request = new AlunoUpdateRequest(
                    "João Atualizado", "M", LocalDate.of(2000, 1, 1),
                    List.of(new MateriaRequest("Matemática", new BigDecimal("9.0")))
            );

            var response = new AlunoResponse(
                    1001L, "João Atualizado", "M", LocalDate.of(2000, 1, 1),
                    List.of(new MateriaResponse(1L, "Matemática", new BigDecimal("9.0")))
            );

            when(alunoService.atualizar(eq(1001L), any())).thenReturn(response);

            mockMvc.perform(put(baseUrl + "/1001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("João Atualizado"));
        }

        @Test
        @DisplayName("Deve retornar 404 ao atualizar aluno inexistente")
        void deveRetornarNotFound() throws Exception {
            var request = new AlunoUpdateRequest(
                    "Inexistente", "M", LocalDate.of(2000, 1, 1),
                    List.of(new MateriaRequest("Matemática", new BigDecimal("5.0")))
            );

            when(alunoService.atualizar(eq(9999L), any()))
                    .thenThrow(new AlunoNaoEncontradoException(9999L));

            mockMvc.perform(put(baseUrl + "/9999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/alunos")
    class Listagem {

        @Test
        @DisplayName("Deve listar todos os alunos - 200")
        void deveListarTodos() throws Exception {
            var content = List.of(
                    new AlunoResponse(1001L, "João", "M", LocalDate.of(2000, 1, 1), List.of()),
                    new AlunoResponse(1002L, "Maria", "F", LocalDate.of(2001, 1, 1), List.of())
            );

            when(alunoService.listarTodos(null, 0, 10))
                    .thenReturn(new PageImpl<>(content, PageRequest.of(0, 10), 2));

            mockMvc.perform(get(baseUrl))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[0].matricula").value(1001))
                    .andExpect(jsonPath("$.content[1].matricula").value(1002));
        }
    }

    @Nested
    @DisplayName("GET /api/alunos/notas-maiores-que-oito")
    class NotasMaioresQueOito {

        @Test
        @DisplayName("Deve filtrar alunos com notas > 8 - 200")
        void deveFiltrar() throws Exception {
            var response = List.of(
                    new AlunoResponse(1001L, "João", "M", LocalDate.of(2000, 1, 1),
                            List.of(new MateriaResponse(1L, "Matemática", new BigDecimal("9.0"))))
            );

            when(alunoService.listarComNotasMaioresQueOito()).thenReturn(response);

            mockMvc.perform(get(baseUrl + "/notas-maiores-que-oito"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].matricula").value(1001));
        }
    }

    @Nested
    @DisplayName("DELETE /api/alunos/{matricula}")
    class Exclusao {

        @Test
        @DisplayName("Deve excluir aluno com sucesso - 204")
        void deveExcluir() throws Exception {
            doNothing().when(alunoService).excluir(1001L);

            mockMvc.perform(delete(baseUrl + "/1001"))
                    .andExpect(status().isNoContent());

            verify(alunoService).excluir(1001L);
        }

        @Test
        @DisplayName("Deve retornar 404 ao excluir aluno inexistente")
        void deveRetornarNotFound() throws Exception {
            doThrow(new AlunoNaoEncontradoException(9999L))
                    .when(alunoService).excluir(9999L);

            mockMvc.perform(delete(baseUrl + "/9999"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/alunos/{matricula}")
    class BuscaPorMatricula {

        @Test
        @DisplayName("Deve buscar aluno por matrícula - 200")
        void deveBuscar() throws Exception {
            var response = new AlunoResponse(
                    1001L, "João", "M", LocalDate.of(2000, 1, 1), List.of()
            );

            when(alunoService.buscarPorMatricula(1001L)).thenReturn(response);

            mockMvc.perform(get(baseUrl + "/1001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.matricula").value(1001))
                    .andExpect(jsonPath("$.nome").value("João"));
        }

        @Test
        @DisplayName("Deve retornar 404 para matrícula inexistente")
        void deveRetornarNotFound() throws Exception {
            when(alunoService.buscarPorMatricula(9999L))
                    .thenThrow(new AlunoNaoEncontradoException(9999L));

            mockMvc.perform(get(baseUrl + "/9999"))
                    .andExpect(status().isNotFound());
        }
    }
}