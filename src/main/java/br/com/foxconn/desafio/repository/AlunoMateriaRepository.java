package br.com.foxconn.desafio.repository;

import br.com.foxconn.desafio.entity.AlunoMateria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlunoMateriaRepository extends JpaRepository<AlunoMateria, Long> {
}