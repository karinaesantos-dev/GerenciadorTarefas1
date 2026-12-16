package com.example.gerenciadortarefas.exception;

/**
 * Exceção lançada quando uma operação no banco de dados falha.
 */
public class BancoDadosException extends Exception {
    public BancoDadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
