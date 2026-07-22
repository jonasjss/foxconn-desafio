package br.com.foxconn.desafio.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(description = "Usuário configurado para autenticação", example = "admin")
        @NotBlank(message = "O usuário é obrigatório")
        String username,

        @Schema(description = "Senha configurada para autenticação", example = "admin123")
        @NotBlank(message = "A senha é obrigatória")
        String password
) {
}