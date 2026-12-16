package com.example.gerenciadortarefas.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gerenciadortarefas.R;
import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;
import com.example.gerenciadortarefas.validator.TarefaValidator;

import java.util.List;

public class TarefaAdapter extends RecyclerView.Adapter<TarefaAdapter.TarefaViewHolder> {

    public interface OnTarefaClickListener {
        void onEditarClick(Tarefa tarefa);
        void onExcluirClick(Tarefa tarefa);
    }

    private final List<Tarefa> tarefas;
    private final OnTarefaClickListener listener;

    public TarefaAdapter(List<Tarefa> tarefas, OnTarefaClickListener listener) {
        this.tarefas = tarefas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TarefaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tarefa, parent, false);
        return new TarefaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TarefaViewHolder holder, int position) {
        Tarefa tarefa = tarefas.get(position);
        holder.txtTitulo.setText(tarefa.getTitulo());
        holder.txtDescricao.setText(tarefa.getDescricao());
        holder.txtPrioridade.setText(textoPrioridade(tarefa.getPrioridade()));

        holder.itemView.setOnClickListener(v -> listener.onEditarClick(tarefa));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluirClick(tarefa));
    }

    private String textoPrioridade(int prioridade) {
        try {
            return "Prioridade: " + TarefaValidator.nomePrioridade(prioridade);
        } catch (DadosInvalidosException e) {
            return "Prioridade: desconhecida";
        }
    }

    @Override
    public int getItemCount() {
        return tarefas.size();
    }

    static class TarefaViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtDescricao, txtPrioridade;
        Button btnExcluir;

        public TarefaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtDescricao = itemView.findViewById(R.id.txtDescricao);
            txtPrioridade = itemView.findViewById(R.id.txtPrioridade);
            btnExcluir = itemView.findViewById(R.id.btnExcluir);
        }
    }
}