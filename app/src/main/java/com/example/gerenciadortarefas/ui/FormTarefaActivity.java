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
import com.example.gerenciadortarefas.exception.BancoDadosException;
import com.example.gerenciadortarefas.exception.DadosInvalidosException;
import com.example.gerenciadortarefas.model.Tarefa;
import com.example.gerenciadortarefas.validator.TarefaValidator;

public class FormTarefaActivity extends AppCompatActivity {

    /** Extra do Intent com o ID da tarefa a editar. Ausente no cadastro. */
    static final String EXTRA_TAREFA_ID = "TAREFA_ID";
    private static final long SEM_ID = -1;

    private EditText edtTitulo, edtDescricao;
    private Spinner spnPrioridade;
    private TarefaDAO tarefaDAO;
    private long tarefaId = SEM_ID;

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

        tarefaId = getIntent().getLongExtra(EXTRA_TAREFA_ID, SEM_ID);
        if (tarefaId != SEM_ID) {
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
        try {
            Tarefa tarefa = tarefaDAO.buscarPorId(id);
            if (tarefa == null) {
                fecharComMensagem("Tarefa não encontrada.");
                return;
            }
            edtTitulo.setText(tarefa.getTitulo());
            edtDescricao.setText(tarefa.getDescricao());
            spnPrioridade.setSelection(tarefa.getPrioridade() - 1);
        } catch (BancoDadosException e) {
            fecharComMensagem(e.getMessage());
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

            if (tarefaId == SEM_ID) {
                tarefaDAO.inserir(tarefa);
                fecharComMensagem("Tarefa cadastrada!");
            } else if (tarefaDAO.atualizar(tarefa) > 0) {
                fecharComMensagem("Tarefa atualizada!");
            } else {
                fecharComMensagem("Tarefa não encontrada.");
            }
        } catch (DadosInvalidosException | BancoDadosException e) {
            mostrarMensagem(e.getMessage());
        }
    }

    private void fecharComMensagem(String mensagem) {
        mostrarMensagem(mensagem);
        finish();
    }

    private void mostrarMensagem(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }
}
