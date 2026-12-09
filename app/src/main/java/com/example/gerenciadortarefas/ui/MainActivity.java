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
import com.example.gerenciadortarefas.model.Tarefa;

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
        btnNovaTarefa.setOnClickListener(v -> abrirFormulario(-1));
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTarefas();
    }

    private void carregarTarefas() {
        List<Tarefa> lista = tarefaDAO.listarTodas();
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

    private void abrirFormulario(long tarefaId) {
        Intent intent = new Intent(this, FormTarefaActivity.class);
        if (tarefaId != -1) {
            intent.putExtra("TAREFA_ID", tarefaId);
        }
        startActivity(intent);
    }

    private void confirmarExclusao(Tarefa tarefa) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar exclusão")
                .setMessage("Deseja realmente excluir a tarefa \"" + tarefa.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    int removidos = tarefaDAO.excluir(tarefa.getId());
                    if (removidos > 0) {
                        Toast.makeText(this, "Tarefa excluída.", Toast.LENGTH_SHORT).show();
                        carregarTarefas();
                    } else {
                        Toast.makeText(this, "Erro ao excluir a tarefa.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}