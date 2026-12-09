package com.example.gerenciadortarefas.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gerenciadortarefas.R;
import com.example.gerenciadortarefas.database.TarefaDAO;
import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;
import com.example.gerenciadortarefas.validator.TarefaValidator;

public class FormTarefaActivity extends AppCompatActivity {

    private EditText edtTitulo, edtDescricao;
    private Spinner spnPrioridade;
    private TarefaDAO tarefaDAO;
    private long tarefaId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_tarefa);

        tarefaDAO = new TarefaDAO(this);
        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescricao = findViewById(R.id.edtDescricao);
        spnPrioridade = findViewById(R.id.spnPrioridade);
        Button btnSalvar = findViewById(R.id.btnSalvar);

        configurarSpinner();

        if (getIntent().hasExtra("TAREFA_ID")) {
            tarefaId = getIntent().getLongExtra("TAREFA_ID", -1);
            carregarDadosEdicao(tarefaId);
        }

        btnSalvar.setOnClickListener(v -> salvarTarefa());
    }

    private void configurarSpinner() {
        String[] opcoes = {"1 - Baixa", "2 - Média", "3 - Alta"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcoes);
        spnPrioridade.setAdapter(adapter);
    }

    private void carregarDadosEdicao(long id) {
        Tarefa tarefa = tarefaDAO.buscarPorId(id);
        if (tarefa != null) {
            edtTitulo.setText(tarefa.getTitulo());
            edtDescricao.setText(tarefa.getDescricao());
            spnPrioridade.setSelection(tarefa.getPrioridade() - 1);
        } else {
            Toast.makeText(this, "Erro ao carregar tarefa.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void salvarTarefa() {
        Tarefa tarefa = new Tarefa();
        tarefa.setId(tarefaId);
        tarefa.setTitulo(edtTitulo.getText().toString());
        tarefa.setDescricao(edtDescricao.getText().toString());
        tarefa.setPrioridade(spnPrioridade.getSelectedItemPosition() + 1);

        try {
            TarefaValidator.validar(tarefa);

            if (tarefaId == -1) {
                long idGerado = tarefaDAO.inserir(tarefa);
                if (idGerado != -1) {
                    Toast.makeText(this, "Tarefa cadastrada!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Falha ao salvar no banco de dados.", Toast.LENGTH_SHORT).show();
                }
            } else {
                int linhas = tarefaDAO.atualizar(tarefa);
                if (linhas > 0) {
                    Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Falha ao atualizar no banco de dados.", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (DadosInvalidosException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}