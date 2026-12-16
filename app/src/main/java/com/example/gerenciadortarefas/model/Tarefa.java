package com.example.gerenciadortarefas.model;

/**
 * Entidade principal do app: uma tarefa.
 */
public class Tarefa {
    private long id;
    private String titulo;
    private String descricao;
    private int prioridade; // 1 = Baixa, 2 = Média, 3 = Alta

    public Tarefa() {}

    public Tarefa(long id, String titulo, String descricao, int prioridade) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public int getPrioridade() { return prioridade; }
    public void setPrioridade(int prioridade) { this.prioridade = prioridade; }
}
