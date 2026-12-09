package com.example.gerenciadortarefas;

import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;
import com.example.gerenciadortarefas.validator.TarefaValidator;

import org.junit.Test;
import static org.junit.Assert.*;

public class TarefaValidatorTest {

    // Ligado ao RF06: Validar título obrigatório
    @Test(expected = DadosInvalidosException.class)
    public void deveLancarExcecaoQuandoTituloForVazio() throws DadosInvalidosException {
        Tarefa tarefa = new Tarefa(0, "   ", "Descrição", 1);
        TarefaValidator.validar(tarefa);
    }

    // Ligado ao RF06: Validar tamanho mínimo do título
    @Test(expected = DadosInvalidosException.class)
    public void deveLancarExcecaoQuandoTituloTiverMenosDeTresCaracteres() throws DadosInvalidosException {
        Tarefa tarefa = new Tarefa(0, "Ab", "Descrição", 2);
        TarefaValidator.validar(tarefa);
    }

    // Ligado ao RF07: Validar faixa de prioridade permitida
    @Test(expected = DadosInvalidosException.class)
    public void deveLancarExcecaoQuandoPrioridadeForInvalida() throws DadosInvalidosException {
        Tarefa tarefa = new Tarefa(0, "Estudar Android", "Revisar SQLite", 5);
        TarefaValidator.validar(tarefa);
    }

    // Ligado ao RF01 e RF06: Validar cadastro com dados corretos
    @Test
    public void deveValidarComSucessoQuandoDadosForemValidos() {
        Tarefa tarefa = new Tarefa(0, "Entregar trabalho", "Subir no GitHub", 3);
        try {
            TarefaValidator.validar(tarefa);
        } catch (DadosInvalidosException e) {
            fail("Não deveria lançar exceção para dados válidos: " + e.getMessage());
        }
    }
}