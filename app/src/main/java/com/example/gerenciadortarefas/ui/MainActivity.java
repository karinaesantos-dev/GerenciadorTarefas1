package com.example.gerenciadortarefas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gerenciadortarefas.R;
import com.example.gerenciadortarefas.database.TarefaDAO;
import com.example.gerenciadortarefas.exception.BancoDadosException;
import com.example.gerenciadortarefas.model.Tarefa;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TarefaDAO tarefaDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tarefaDAO = new TarefaDAO(this);
        recyclerView = findViewById(R.id.recyclerViewTarefas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnNovaTarefa = findViewById(R.id.btnNovaTarefa);
        btnNovaTarefa.setOnClickListener(v -> abrirFormulario(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTarefas();
    }

    private void carregarTarefas() {
        List<Tarefa> lista = new ArrayList<>();
        try {
            lista = tarefaDAO.listarTodas();
        } catch (BancoDadosException e) {
            mostrarMensagem(e.getMessage());
        }
        TarefaAdapter adapter = new TarefaAdapter(lista, new TarefaAdapter.OnTarefaClickListener() {
            @Override
            public void onEditarClick(Tarefa tarefa) {
                abrirFormulario(tarefa.getId());
            }

            @Override
            public void onExcluirClick(Tarefa tarefa) {
                confirmarExclusao(tarefa);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    /** Abre o formulário; com ID nulo é um cadastro, senão é uma edição. */
    private void abrirFormulario(Long tarefaId) {
        Intent intent = new Intent(this, FormTarefaActivity.class);
        if (tarefaId != null) {
            intent.putExtra(FormTarefaActivity.EXTRA_TAREFA_ID, tarefaId.longValue());
        }
        startActivity(intent);
    }

    private void confirmarExclusao(Tarefa tarefa) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar exclusão")
                .setMessage("Deseja realmente excluir a tarefa \"" + tarefa.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirTarefa(tarefa))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirTarefa(Tarefa tarefa) {
        try {
            boolean removida = tarefaDAO.excluir(tarefa.getId()) > 0;
            mostrarMensagem(removida ? "Tarefa excluída." : "Tarefa não encontrada.");
            carregarTarefas();
        } catch (BancoDadosException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    private void mostrarMensagem(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
}
