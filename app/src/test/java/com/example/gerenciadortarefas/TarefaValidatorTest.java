package com.example.gerenciadortarefas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;
import com.example.gerenciadortarefas.validator.TarefaValidator;

import org.junit.Test;

public class TarefaValidatorTest {

    // RF01: cadastro com dados corretos (descrição é opcional)
    @Test
    public void deveAceitarTarefaValidaSemDescricao() throws DadosInvalidosException {
        TarefaValidator.validar(new Tarefa(0, "Entregar trabalho", "", 3));
    }

    // RF06: título obrigatório
    @Test
    public void deveRecusarTituloSomenteComEspacos() {
        assertRecusada(new Tarefa(0, "   ", "Descrição", 1));
    }

    // RF06: tamanho mínimo do título, contado sem os espaços das pontas
    @Test
    public void deveRecusarTituloComMenosDeTresCaracteres() {
        assertRecusada(new Tarefa(0, "  Ab  ", "Descrição", 2));
    }

    // RF06: limite exato aceito
    @Test
    public void deveAceitarTituloComTresCaracteres() throws DadosInvalidosException {
        TarefaValidator.validar(new Tarefa(0, "Ler", "", 1));
    }

    // RF07: faixa de prioridade
    @Test
    public void deveRecusarPrioridadeForaDaFaixa() {
        assertRecusada(new Tarefa(0, "Estudar Android", "", 0));
        assertRecusada(new Tarefa(0, "Estudar Android", "", 4));
    }

    // RF02: nome da prioridade mostrado na lista
    @Test
    public void deveTraduzirPrioridadeParaNome() throws DadosInvalidosException {
        assertEquals("Baixa", TarefaValidator.nomePrioridade(1));
        assertEquals("Média", TarefaValidator.nomePrioridade(2));
        assertEquals("Alta", TarefaValidator.nomePrioridade(3));
    }

    private void assertRecusada(Tarefa tarefa) {
        assertThrows(DadosInvalidosException.class, () -> TarefaValidator.validar(tarefa));
    }
}
