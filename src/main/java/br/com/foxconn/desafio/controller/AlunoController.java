package br.com.foxconn.desafio.controller;

import br.com.foxconn.desafio.dto.request.AlunoRequest;
import br.com.foxconn.desafio.dto.request.AlunoUpdateRequest;
import br.com.foxconn.desafio.dto.response.AlunoResponse;
import br.com.foxconn.desafio.service.AlunoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
public class AlunoController {

    private final AlunoService alunoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResponse cadastrar(@Valid @RequestBody AlunoRequest request) {
        return alunoService.cadastrar(request);
    }

    @PutMapping("/{matricula}")
    public AlunoResponse atualizar(
            @PathVariable Long matricula,
            @Valid @RequestBody AlunoUpdateRequest request) {

        return alunoService.atualizar(matricula, request);
    }

    @GetMapping
    public Page<AlunoResponse> listarTodos(
            @RequestParam(required = false) String materia,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {

        return alunoService.listarTodos(materia, pagina, tamanho);
    }

    @GetMapping("/notas-maiores-que-oito")
    public List<AlunoResponse> listarNotasMaioresQueOito() {
        return alunoService.listarComNotasMaioresQueOito();
    }

    @DeleteMapping("/{matricula}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long matricula) {
        alunoService.excluir(matricula);
    }

    @GetMapping("/{matricula}")
    public AlunoResponse buscarPorMatricula(@PathVariable Long matricula) {
        return alunoService.buscarPorMatricula(matricula);
    }
}