package com.example.gerenciadortarefas.validator;

import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;

/**
 * Classe responsável por validar os dados e regras de negócio de uma Tarefa.
 */
public class TarefaValidator {

    private static final int TAMANHO_MINIMO_TITULO = 3;
    private static final String[] NOMES_PRIORIDADE = {"Baixa", "Média", "Alta"};

    private TarefaValidator() {}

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
        if (tarefa.getTitulo().trim().length() < TAMANHO_MINIMO_TITULO) {
            throw new DadosInvalidosException("O título deve ter pelo menos 3 caracteres.");
        }
        nomePrioridade(tarefa.getPrioridade());
    }

    /**
     * Traduz o código de prioridade para o nome exibido nas telas.
     *
     * @param prioridade Código de 1 (Baixa) a 3 (Alta).
     * @return Nome da prioridade.
     * @throws DadosInvalidosException Se o código estiver fora da faixa.
     */
    public static String nomePrioridade(int prioridade) throws DadosInvalidosException {
        if (prioridade < 1 || prioridade > NOMES_PRIORIDADE.length) {
            throw new DadosInvalidosException("A prioridade deve estar entre 1 (Baixa) e 3 (Alta).");
        }
        return NOMES_PRIORIDADE[prioridade - 1];
    }
}
