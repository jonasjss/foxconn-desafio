package br.com.foxconn.desafio.service;

import br.com.foxconn.desafio.dto.request.AlunoRequest;
import br.com.foxconn.desafio.dto.request.AlunoUpdateRequest;
import br.com.foxconn.desafio.dto.request.MateriaRequest;
import br.com.foxconn.desafio.dto.response.AlunoResponse;
import br.com.foxconn.desafio.dto.response.MateriaResponse;
import br.com.foxconn.desafio.entity.Aluno;
import br.com.foxconn.desafio.entity.AlunoMateria;
import br.com.foxconn.desafio.exception.AlunoNaoEncontradoException;
import br.com.foxconn.desafio.exception.MatriculaJaCadastradaException;
import br.com.foxconn.desafio.repository.AlunoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlunoService {

    private final AlunoRepository alunoRepository;

    @Transactional
    public AlunoResponse cadastrar(AlunoRequest request) {
        if (alunoRepository.existsById(request.matricula())) {
            throw new MatriculaJaCadastradaException(request.matricula());
        }

        Aluno aluno = new Aluno();
        aluno.setMatricula(request.matricula());
        aluno.setNome(request.nome());
        aluno.setSexo(request.sexo());
        aluno.setDataNascimento(request.dataNascimento());

        request.materias().forEach(materiaRequest -> {
            AlunoMateria materia = criarMateria(materiaRequest, aluno);
            aluno.getMaterias().add(materia);
        });

        Aluno alunoSalvo = alunoRepository.save(aluno);

        return converterParaResponse(alunoSalvo);
    }

    @Transactional
    public AlunoResponse atualizar(Long matricula, AlunoUpdateRequest request) {
        Aluno aluno = buscarEntidade(matricula);

        aluno.setNome(request.nome());
        aluno.setSexo(request.sexo());
        aluno.setDataNascimento(request.dataNascimento());

        aluno.getMaterias().clear();

        request.materias().forEach(materiaRequest -> {
            AlunoMateria materia = criarMateria(materiaRequest, aluno);
            aluno.getMaterias().add(materia);
        });

        Aluno alunoAtualizado = alunoRepository.save(aluno);

        return converterParaResponse(alunoAtualizado);
    }

    @Transactional(readOnly = true)
    public Page<AlunoResponse> listarTodos(String materia, int pagina, int tamanho) {
        Page<Aluno> alunos;
        PageRequest pageable = PageRequest.of(pagina, tamanho, Sort.by(Sort.Direction.ASC, "matricula"));

        if (StringUtils.hasText(materia)) {
            alunos = alunoRepository.findByMateriasMateriaContainingIgnoreCase(
                    materia, pageable);
        } else {
            alunos = alunoRepository.findAll(pageable);
        }

        return alunos.map(this::converterParaResponse);
    }

    @Transactional(readOnly = true)
    public List<AlunoResponse> listarComNotasMaioresQueOito() {
        BigDecimal notaMinima = new BigDecimal("8.00");

        return alunoRepository.findDistinctByMateriasNotaFinalGreaterThan(notaMinima)
                .stream()
                .map(aluno -> converterParaResponseComMateriasAcimaDaNota(aluno, notaMinima))
                .toList();
    }

    @Transactional
    public void excluir(Long matricula) {
        Aluno aluno = buscarEntidade(matricula);
        alunoRepository.delete(aluno);
    }

    @Transactional(readOnly = true)
    public AlunoResponse buscarPorMatricula(Long matricula) {
        return converterParaResponse(buscarEntidade(matricula));
    }

    private Aluno buscarEntidade(Long matricula) {
        return alunoRepository.findById(matricula)
                .orElseThrow(() -> new AlunoNaoEncontradoException(matricula));
    }

    private AlunoMateria criarMateria(
            MateriaRequest request,
            Aluno aluno
    ) {
        AlunoMateria materia = new AlunoMateria();

        materia.setMateria(request.materia());
        materia.setNotaFinal(request.notaFinal());
        materia.setAluno(aluno);

        return materia;
    }

    private AlunoResponse converterParaResponse(Aluno aluno) {
        List<MateriaResponse> materias = aluno.getMaterias()
                .stream()
                .map(materia -> new MateriaResponse(
                        materia.getId(),
                        materia.getMateria(),
                        materia.getNotaFinal()
                ))
                .toList();

        return new AlunoResponse(
                aluno.getMatricula(),
                aluno.getNome(),
                aluno.getSexo(),
                aluno.getDataNascimento(),
                materias
        );
    }

    private AlunoResponse converterParaResponseComMateriasAcimaDaNota(Aluno aluno, BigDecimal notaMinima) {
        List<MateriaResponse> materias = aluno.getMaterias()
                .stream()
                .filter(materia -> materia.getNotaFinal().compareTo(notaMinima) > 0)
                .map(materia -> new MateriaResponse(
                        materia.getId(),
                        materia.getMateria(),
                        materia.getNotaFinal()
                ))
                .toList();

        return new AlunoResponse(
                aluno.getMatricula(),
                aluno.getNome(),
                aluno.getSexo(),
                aluno.getDataNascimento(),
                materias
        );
    }
}