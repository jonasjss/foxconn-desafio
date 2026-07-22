package br.com.foxconn.desafio.controller;

import br.com.foxconn.desafio.config.JwtTokenProvider;
import br.com.foxconn.desafio.dto.request.LoginRequest;
import br.com.foxconn.desafio.dto.response.TokenResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${auth.username}")
    private String authUsername;

    @Value("${auth.password}")
    private String authPassword;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        if (!authUsername.equals(request.username()) || !authPassword.equals(request.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new TokenResponse(null, "Usuário ou senha inválidos"));
        }

        String token = jwtTokenProvider.gerarToken(request.username());

        return ResponseEntity.ok(new TokenResponse(token, "Login realizado com sucesso"));
    }
}