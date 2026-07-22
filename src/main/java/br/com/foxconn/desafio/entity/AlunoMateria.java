package br.com.foxconn.desafio.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ALUNO_MATERIA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlunoMateria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "MATERIA", nullable = false)
    private String materia;

    @Column(name = "NOTA_FINAL", nullable = false)
    private BigDecimal notaFinal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MATRICULA", nullable = false)
    private Aluno aluno;
}