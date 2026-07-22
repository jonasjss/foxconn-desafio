package br.com.foxconn.desafio.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record MateriaResponse(
        @Schema(description = "Identificador interno da matéria cursada pelo aluno na tabela ALUNO_MATERIA", example = "1")
        Long id,

        @Schema(description = "Nome da matéria", example = "Matemática")
        String materia,

        @Schema(description = "Nota final da matéria", example = "9.5")
        BigDecimal notaFinal
) {
}