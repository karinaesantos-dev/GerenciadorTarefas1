package com.example.gerenciadortarefas.exception;

/**
 * Exceção lançada quando os dados informados para uma entidade violam as regras de negócio.
 */
public class DadosInvalidosException extends Exception {
    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}