package br.com.foxconn.desafio.repository;

import br.com.foxconn.desafio.entity.Aluno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Page<Aluno> findByMateriasMateriaContainingIgnoreCase(String materia, Pageable pageable);

    List<Aluno> findDistinctByMateriasNotaFinalGreaterThan(BigDecimal notaFinal);
}