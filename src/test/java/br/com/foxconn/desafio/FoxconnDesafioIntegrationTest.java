package br.com.foxconn.desafio;

import br.com.foxconn.desafio.dto.request.AlunoRequest;
import br.com.foxconn.desafio.dto.request.MateriaRequest;
import br.com.foxconn.desafio.dto.response.AlunoResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FoxconnDesafioIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Deve cadastrar e listar alunos via API completa")
    void testCadastroEListagem() {
        // Cadastrar
        var request = new AlunoRequest(
                9999L, "Teste Integração", "M",
                LocalDate.of(2000, 1, 1),
                List.of(new MateriaRequest("Matemática", new BigDecimal("9.5")))
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(obterToken());

        ResponseEntity<AlunoResponse> response = restTemplate.postForEntity(
                "/api/alunos", new HttpEntity<>(request, headers), AlunoResponse.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Teste Integração", response.getBody().nome());

        // Listar
        var listResponse = restTemplate.getForEntity(
                "/api/alunos?pagina=0&tamanho=10", String.class);

        assertEquals(HttpStatus.OK, listResponse.getStatusCode());
        assertTrue(listResponse.getBody().contains("Teste Integração"));
    }

    @Test
    @DisplayName("Deve retornar 404 para aluno inexistente")
    void testAlunoNaoEncontrado() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/alunos/99999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    private String obterToken() {
        Map<String, String> loginRequest = Map.of(
                "username", "admin",
                "password", "admin123"
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/auth/login", loginRequest, Map.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        return response.getBody().get("token").toString();
    }
}