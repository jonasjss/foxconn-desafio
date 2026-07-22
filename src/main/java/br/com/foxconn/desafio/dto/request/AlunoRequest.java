package br.com.foxconn.desafio.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;
import java.util.List;

public record AlunoRequest(

        @Schema(description = "Matrícula única do aluno. É a chave primária da tabela REGISTRO_ALUNO.", example = "7")
        @NotNull(message = "A matrícula é obrigatória")
        Long matricula,

        @Schema(description = "Nome completo do aluno", example = "Ana Costa")
        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @Schema(description = "Sexo do aluno", example = "F", allowableValues = {"M", "F"})
        @NotBlank(message = "O sexo é obrigatório")
        String sexo,

        @Schema(description = "Data de nascimento do aluno", example = "2002-03-10")
        @NotNull(message = "A data de nascimento é obrigatória")
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dataNascimento,

        @Schema(description = "Matérias cursadas pelo aluno com suas respectivas notas finais")
        @NotEmpty(message = "O aluno deve possuir pelo menos uma matéria")
        @Valid
        List<@Valid MateriaRequest> materias
) {
}