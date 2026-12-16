package com.example.gerenciadortarefas.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.gerenciadortarefas.exception.BancoDadosException;
import com.example.gerenciadortarefas.model.Tarefa;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para operações CRUD da entidade Tarefa no SQLite.
 * Toda falha do banco é registrada no Logcat e repassada como {@link BancoDadosException},
 * para que a tela avise o usuário.
 */
public class TarefaDAO {

    private static final String TAG = "TarefaDAO";
    private static final String FILTRO_POR_ID = DatabaseHelper.COLUMN_ID + " = ?";

    private final DatabaseHelper dbHelper;

    /**
     * Inicializa o DAO com o contexto da aplicação.
     *
     * @param context Contexto Android.
     */
    public TarefaDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    /**
     * Insere uma nova tarefa no banco de dados.
     *
     * @param tarefa Tarefa já validada.
     * @return ID gerado pelo banco.
     * @throws BancoDadosException Se a gravação falhar.
     */
    public long inserir(Tarefa tarefa) throws BancoDadosException {
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            return db.insertOrThrow(DatabaseHelper.TABLE_TAREFAS, null, preencherContentValues(tarefa));
        } catch (SQLException e) {
            throw registrarFalha("Erro ao salvar a tarefa.", e);
        }
    }

    /**
     * Lista todas as tarefas, das mais recentes para as mais antigas.
     *
     * @return Lista de tarefas (vazia se não houver registros).
     * @throws BancoDadosException Se a consulta falhar.
     */
    public List<Tarefa> listarTodas() throws BancoDadosException {
        List<Tarefa> lista = new ArrayList<>();
        String ordem = DatabaseHelper.COLUMN_ID + " DESC";

        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.query(DatabaseHelper.TABLE_TAREFAS, null, null, null, null, null, ordem)) {
            while (cursor.moveToNext()) {
                lista.add(cursorParaTarefa(cursor));
            }
            return lista;
        } catch (SQLException e) {
            throw registrarFalha("Erro ao carregar as tarefas.", e);
        }
    }

    /**
     * Busca uma tarefa pelo seu identificador.
     *
     * @param id Identificador da tarefa.
     * @return Tarefa encontrada ou null se não existir.
     * @throws BancoDadosException Se a consulta falhar.
     */
    public Tarefa buscarPorId(long id) throws BancoDadosException {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.query(DatabaseHelper.TABLE_TAREFAS, null,
                     FILTRO_POR_ID, argumentosId(id), null, null, null)) {
            return cursor.moveToFirst() ? cursorParaTarefa(cursor) : null;
        } catch (SQLException e) {
            throw registrarFalha("Erro ao carregar a tarefa.", e);
        }
    }

    /**
     * Atualiza os dados de uma tarefa existente.
     *
     * @param tarefa Tarefa já validada, com o ID do registro.
     * @return Quantidade de linhas afetadas (0 se o ID não existir).
     * @throws BancoDadosException Se a atualização falhar.
     */
    public int atualizar(Tarefa tarefa) throws BancoDadosException {
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            return db.update(DatabaseHelper.TABLE_TAREFAS, preencherContentValues(tarefa),
                    FILTRO_POR_ID, argumentosId(tarefa.getId()));
        } catch (SQLException e) {
            throw registrarFalha("Erro ao atualizar a tarefa.", e);
        }
    }

    /**
     * Exclui uma tarefa pelo seu ID.
     *
     * @param id Identificador da tarefa.
     * @return Quantidade de linhas removidas (0 se o ID não existir).
     * @throws BancoDadosException Se a exclusão falhar.
     */
    public int excluir(long id) throws BancoDadosException {
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            return db.delete(DatabaseHelper.TABLE_TAREFAS, FILTRO_POR_ID, argumentosId(id));
        } catch (SQLException e) {
            throw registrarFalha("Erro ao excluir a tarefa.", e);
        }
    }

    private BancoDadosException registrarFalha(String mensagem, SQLException causa) {
        Log.e(TAG, mensagem, causa);
        return new BancoDadosException(mensagem, causa);
    }

    private String[] argumentosId(long id) {
        return new String[]{String.valueOf(id)};
    }

    private ContentValues preencherContentValues(Tarefa tarefa) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_TITULO, tarefa.getTitulo().trim());
        values.put(DatabaseHelper.COLUMN_DESCRICAO, tarefa.getDescricao() != null ? tarefa.getDescricao().trim() : "");
        values.put(DatabaseHelper.COLUMN_PRIORIDADE, tarefa.getPrioridade());
        return values;
    }

    private Tarefa cursorParaTarefa(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String titulo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITULO));
        String descricao = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRICAO));
        int prioridade = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRIORIDADE));
        return new Tarefa(id, titulo, descricao, prioridade);
    }
}
