package br.com.foxconn.desafio.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MateriaRequest(

        @Schema(description = "Nome da matéria cursada pelo aluno", example = "Matemática")
        @NotBlank(message = "A matéria é obrigatória")
        String materia,

        @Schema(description = "Nota final da matéria, entre 0 e 10", example = "9.5", minimum = "0", maximum = "10")
        @NotNull(message = "A nota final é obrigatória")
        @DecimalMin(value = "0.0", message = "A nota deve ser maior ou igual a 0")
        @DecimalMax(value = "10.0", message = "A nota deve ser menor ou igual a 10")
        BigDecimal notaFinal
) {
}