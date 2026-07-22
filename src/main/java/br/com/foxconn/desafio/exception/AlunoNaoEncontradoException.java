package br.com.foxconn.desafio.exception;

public class AlunoNaoEncontradoException extends RuntimeException {

    public AlunoNaoEncontradoException(Long matricula) {
        super("Aluno não encontrado para a matrícula: " + matricula);
    }
}