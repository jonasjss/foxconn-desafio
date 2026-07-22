package br.com.foxconn.desafio.exception;

public class MatriculaJaCadastradaException extends RuntimeException {

    public MatriculaJaCadastradaException(Long matricula) {
        super("Já existe um aluno cadastrado com a matrícula: " + matricula);
    }
}