package br.com.foxconn.desafio.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record TokenResponse(
        @Schema(description = "Token JWT utilizado para autenticar operações protegidas", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,

        @Schema(description = "Mensagem informativa sobre a autenticação", example = "Login realizado com sucesso")
        String mensagem
) {
}