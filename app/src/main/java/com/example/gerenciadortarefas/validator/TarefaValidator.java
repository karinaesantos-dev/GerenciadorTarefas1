package com.example.gerenciadortarefas.validator;

import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;

/**
 * Classe responsável por validar os dados e regras de negócio de uma Tarefa.
 */
public class TarefaValidator {

    /**
     * Valida todos os campos obrigatórios e limites de uma tarefa antes da persistência.
     *
     * @param tarefa Objeto Tarefa a ser validado.
     * @throws DadosInvalidosException Caso algum campo não atenda às regras de negócio.
     */
    public static void validar(Tarefa tarefa) throws DadosInvalidosException {
        if (tarefa == null) {
            throw new DadosInvalidosException("A tarefa não pode ser nula.");
        }
        if (tarefa.getTitulo() == null || tarefa.getTitulo().trim().isEmpty()) {
            throw new DadosInvalidosException("O título da tarefa é obrigatório.");
        }
        if (tarefa.getTitulo().trim().length() < 3) {
            throw new DadosInvalidosException("O título deve ter pelo menos 3 caracteres.");
        }
        if (tarefa.getPrioridade() < 1 || tarefa.getPrioridade() > 3) {
            throw new DadosInvalidosException("A prioridade deve estar entre 1 (Baixa) e 3 (Alta).");
        }
    }
}