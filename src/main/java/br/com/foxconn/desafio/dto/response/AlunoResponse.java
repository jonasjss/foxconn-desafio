package br.com.foxconn.desafio.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

public record AlunoResponse(
        @Schema(description = "Matrícula do aluno", example = "7")
        Long matricula,

        @Schema(description = "Nome completo do aluno", example = "Ana Costa")
        String nome,

        @Schema(description = "Sexo do aluno", example = "F")
        String sexo,

        @Schema(description = "Data de nascimento do aluno", example = "2002-03-10")
        LocalDate dataNascimento,

        @Schema(description = "Matérias cursadas pelo aluno")
        List<MateriaResponse> materias
) {
}