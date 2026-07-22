package br.com.foxconn.desafio.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "REGISTRO_ALUNO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Aluno {

    @Id
    @Column(name = "MATRICULA")
    private Long matricula;

    @Column(name = "NOME", nullable = false)
    private String nome;

    @Column(name = "SEXO", nullable = false)
    private String sexo;

    @Column(name = "DATA_NASCIMENTO", nullable = false)
    private LocalDate dataNascimento;

    @OneToMany(
            mappedBy = "aluno",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<AlunoMateria> materias = new ArrayList<>();
}