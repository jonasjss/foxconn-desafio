package br.com.foxconn.desafio.config;

import br.com.foxconn.desafio.entity.Aluno;
import br.com.foxconn.desafio.entity.AlunoMateria;
import br.com.foxconn.desafio.repository.AlunoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AlunoRepository alunoRepository;

    @Override
    @Transactional
    public void run(String... args) {

        if (alunoRepository.count() > 0) {
            log.info("Banco de dados já contém dados. Inicialização ignorada.");
            return;
        }

        log.info("Populando banco de dados com dados iniciais...");

        // Aluno 1
        Aluno aluno1 = criarAluno(
                1L,
                "Erik Oliver",
                "M",
                LocalDate.of(1987, 10, 10)
        );
        aluno1.setMaterias(List.of(
                criarMateria("Matemática", new BigDecimal("10"), aluno1),
                criarMateria("Física", new BigDecimal("9"), aluno1)
        ));

        // Aluno 2
        Aluno aluno2 = criarAluno(
                2L,
                "Rafael Dinarzio",
                "M",
                LocalDate.of(1984, 9, 27)
        );
        aluno2.setMaterias(List.of(
                criarMateria("Geografia", new BigDecimal("8"), aluno2),
                criarMateria("Inglês", new BigDecimal("10"), aluno2)
        ));

        // Aluno 3
        Aluno aluno3 = criarAluno(
                3L,
                "Daniel Limis",
                "M",
                LocalDate.of(1982, 11, 28)
        );
        aluno3.setMaterias(List.of(
                criarMateria("Matemática", new BigDecimal("5"), aluno3),
                criarMateria("Geografia", new BigDecimal("6"), aluno3),
                criarMateria("Inglês", new BigDecimal("7"), aluno3)
        ));

        // Aluno 4 (sem matérias)
        Aluno aluno4 = criarAluno(
                4L,
                "Gustavo Zangotto",
                "M",
                LocalDate.of(1983, 7, 18)
        );

        // Aluno 5 (sem matérias)
        Aluno aluno5 = criarAluno(
                5L,
                "Gabriel Milhote",
                "M",
                LocalDate.of(1995, 9, 5)
        );

        // Aluno 6
        Aluno aluno6 = criarAluno(
                6L,
                "Bia Santos",
                "F",
                LocalDate.of(1998, 7, 8)
        );
        aluno6.setMaterias(List.of(
                criarMateria("Matemática", new BigDecimal("10"), aluno6)
        ));

        alunoRepository.saveAll(List.of(
                aluno1,
                aluno2,
                aluno3,
                aluno4,
                aluno5,
                aluno6
        ));

        log.info("Dados iniciais inseridos com sucesso!");
    }

    private Aluno criarAluno(
            Long matricula,
            String nome,
            String sexo,
            LocalDate dataNascimento) {

        Aluno aluno = new Aluno();
        aluno.setMatricula(matricula);
        aluno.setNome(nome);
        aluno.setSexo(sexo);
        aluno.setDataNascimento(dataNascimento);

        return aluno;
    }

    private AlunoMateria criarMateria(
            String materia,
            BigDecimal notaFinal,
            Aluno aluno) {

        AlunoMateria alunoMateria = new AlunoMateria();
        alunoMateria.setMateria(materia);
        alunoMateria.setNotaFinal(notaFinal);
        alunoMateria.setAluno(aluno);

        return alunoMateria;
    }
}