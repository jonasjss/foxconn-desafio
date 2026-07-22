package br.com.foxconn.desafio.service;

import br.com.foxconn.desafio.dto.request.AlunoRequest;
import br.com.foxconn.desafio.dto.request.AlunoUpdateRequest;
import br.com.foxconn.desafio.dto.request.MateriaRequest;
import br.com.foxconn.desafio.dto.response.AlunoResponse;
import br.com.foxconn.desafio.entity.Aluno;
import br.com.foxconn.desafio.entity.AlunoMateria;
import br.com.foxconn.desafio.exception.AlunoNaoEncontradoException;
import br.com.foxconn.desafio.exception.MatriculaJaCadastradaException;
import br.com.foxconn.desafio.repository.AlunoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlunoServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private AlunoService alunoService;

    private AlunoRequest alunoRequest;
    private Aluno aluno;
    private final Long matriculaExistente = 1001L;
    private final Long matriculaNova = 2000L;

    @BeforeEach
    void setUp() {
        var materiasRequest = List.of(
                new MateriaRequest("Matemática", new BigDecimal("8.5"))
        );

        alunoRequest = new AlunoRequest(
                matriculaNova,
                "João Teste",
                "M",
                LocalDate.of(2000, 1, 1),
                materiasRequest
        );

        aluno = new Aluno();
        aluno.setMatricula(matriculaExistente);
        aluno.setNome("João Silva");
        aluno.setSexo("M");
        aluno.setDataNascimento(LocalDate.of(2000, 5, 15));

        var materia = new AlunoMateria();
        materia.setId(1L);
        materia.setMateria("Matemática");
        materia.setNotaFinal(new BigDecimal("8.5"));
        materia.setAluno(aluno);
        aluno.setMaterias(new ArrayList<>(List.of(materia)));
    }

    @Nested
    @DisplayName("Cadastro de aluno")
    class Cadastro {

        @Test
        @DisplayName("Deve cadastrar um novo aluno com sucesso")
        void deveCadastrar() {
            when(alunoRepository.existsById(matriculaNova)).thenReturn(false);
            when(alunoRepository.save(any(Aluno.class))).thenAnswer(invocation -> {
                Aluno a = invocation.getArgument(0);
                a.setMatricula(matriculaNova);
                return a;
            });

            AlunoResponse response = alunoService.cadastrar(alunoRequest);

            assertNotNull(response);
            assertEquals(matriculaNova, response.matricula());
            assertEquals("João Teste", response.nome());
            assertEquals("M", response.sexo());
            assertEquals(1, response.materias().size());
            assertEquals("Matemática", response.materias().getFirst().materia());

            verify(alunoRepository).existsById(matriculaNova);
            verify(alunoRepository).save(any(Aluno.class));
        }

        @Test
        @DisplayName("Deve lançar exceção ao cadastrar matrícula duplicada")
        void deveLancarExcecaoParaMatriculaDuplicada() {
            when(alunoRepository.existsById(matriculaNova)).thenReturn(true);

            assertThrows(MatriculaJaCadastradaException.class,
                    () -> alunoService.cadastrar(alunoRequest));

            verify(alunoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Atualização de aluno")
    class Atualizacao {

        @Test
        @DisplayName("Deve atualizar aluno com sucesso")
        void deveAtualizar() {
            when(alunoRepository.findById(matriculaExistente)).thenReturn(Optional.of(aluno));
            when(alunoRepository.save(any(Aluno.class))).thenReturn(aluno);

            var request = new AlunoUpdateRequest(
                    "João Atualizado",
                    "M",
                    LocalDate.of(2000, 5, 15),
                    List.of(new MateriaRequest("Matemática", new BigDecimal("9.0")))
            );

            AlunoResponse response = alunoService.atualizar(matriculaExistente, request);

            assertNotNull(response);
            assertEquals("João Atualizado", response.nome());
            assertEquals(new BigDecimal("9.0"), response.materias().getFirst().notaFinal());

            verify(alunoRepository).findById(matriculaExistente);
            verify(alunoRepository).save(any(Aluno.class));
        }

        @Test
        @DisplayName("Deve lançar exceção ao atualizar aluno inexistente")
        void deveLancarExcecaoParaAlunoInexistente() {
            when(alunoRepository.findById(9999L)).thenReturn(Optional.empty());

            var request = new AlunoUpdateRequest(
                    "Aluno Inexistente",
                    "M",
                    LocalDate.of(2000, 1, 1),
                    List.of(new MateriaRequest("Matemática", new BigDecimal("8.5")))
            );

            assertThrows(AlunoNaoEncontradoException.class,
                    () -> alunoService.atualizar(9999L, request));
        }
    }

    @Nested
    @DisplayName("Listagem de alunos")
    class Listagem {

        @Test
        @DisplayName("Deve listar todos os alunos")
        void deveListarTodos() {
            PageRequest pageable = PageRequest.of(0, 10, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "matricula"));
            when(alunoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(aluno), pageable, 1));

            Page<AlunoResponse> response = alunoService.listarTodos(null, 0, 10);

            assertNotNull(response);
            assertEquals(1, response.getTotalElements());
            assertEquals(matriculaExistente, response.getContent().getFirst().matricula());
        }

        @Test
        @DisplayName("Deve listar alunos e somente matérias com notas > 8")
        void deveListarSomenteMateriasComNotasMaioresQueOito() {
            var materiaBaixa = new AlunoMateria();
            materiaBaixa.setId(2L);
            materiaBaixa.setMateria("História");
            materiaBaixa.setNotaFinal(new BigDecimal("7.0"));
            materiaBaixa.setAluno(aluno);
            aluno.setMaterias(List.of(aluno.getMaterias().getFirst(), materiaBaixa));

            when(alunoRepository.findDistinctByMateriasNotaFinalGreaterThan(new BigDecimal("8.00")))
                    .thenReturn(List.of(aluno));

            List<AlunoResponse> response = alunoService.listarComNotasMaioresQueOito();

            assertNotNull(response);
            assertEquals(1, response.size());
            assertEquals(1, response.getFirst().materias().size());
            assertEquals("Matemática", response.getFirst().materias().getFirst().materia());
            assertTrue(response.getFirst().materias().getFirst().notaFinal().compareTo(new BigDecimal("8.00")) > 0);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando nenhum aluno tem nota > 8")
        void deveRetornarVazioQuandoNenhumTemNotaMaiorQueOito() {
            Aluno alunoNotaBaixa = new Aluno();
            alunoNotaBaixa.setMatricula(9999L);
            alunoNotaBaixa.setNome("Nota Baixa");
            alunoNotaBaixa.setSexo("M");
            alunoNotaBaixa.setDataNascimento(LocalDate.of(2000, 1, 1));

            var materiaBaixa = new AlunoMateria();
            materiaBaixa.setMateria("Matemática");
            materiaBaixa.setNotaFinal(new BigDecimal("5.0"));
            materiaBaixa.setAluno(alunoNotaBaixa);
            alunoNotaBaixa.setMaterias(List.of(materiaBaixa));

            when(alunoRepository.findDistinctByMateriasNotaFinalGreaterThan(new BigDecimal("8.00")))
                    .thenReturn(List.of());

            List<AlunoResponse> response = alunoService.listarComNotasMaioresQueOito();

            assertTrue(response.isEmpty());
        }
    }

    @Nested
    @DisplayName("Exclusão de aluno")
    class Exclusao {

        @Test
        @DisplayName("Deve excluir aluno com sucesso")
        void deveExcluir() {
            when(alunoRepository.findById(matriculaExistente)).thenReturn(Optional.of(aluno));

            alunoService.excluir(matriculaExistente);

            verify(alunoRepository).delete(aluno);
        }

        @Test
        @DisplayName("Deve lançar exceção ao excluir aluno inexistente")
        void deveLancarExcecaoParaAlunoInexistente() {
            when(alunoRepository.findById(9999L)).thenReturn(Optional.empty());

            assertThrows(AlunoNaoEncontradoException.class,
                    () -> alunoService.excluir(9999L));
        }
    }

    @Nested
    @DisplayName("Busca por matrícula")
    class Busca {

        @Test
        @DisplayName("Deve buscar aluno por matrícula com sucesso")
        void deveBuscarPorMatricula() {
            when(alunoRepository.findById(matriculaExistente)).thenReturn(Optional.of(aluno));

            AlunoResponse response = alunoService.buscarPorMatricula(matriculaExistente);

            assertNotNull(response);
            assertEquals(matriculaExistente, response.matricula());
            assertEquals("João Silva", response.nome());
        }

        @Test
        @DisplayName("Deve lançar exceção ao buscar matrícula inexistente")
        void deveLancarExcecaoParaMatriculaInexistente() {
            when(alunoRepository.findById(9999L)).thenReturn(Optional.empty());

            assertThrows(AlunoNaoEncontradoException.class,
                    () -> alunoService.buscarPorMatricula(9999L));
        }
    }
}