package com.example.gerenciadortarefas.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.gerenciadortarefas.model.Tarefa;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para operações CRUD da entidade Tarefa no SQLite.
 */
public class TarefaDAO {

    private static final String TAG = "TarefaDAO";
    private final DatabaseHelper dbHelper;

    /**
     * Inicializa o DAO com o contexto da aplicação.
     *
     * @param context Contexto Android.
     */
    public TarefaDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    public long adicionar(Tarefa tarefa) {
        return inserir(tarefa);
    }

    public List<Tarefa> listar() {
        return listarTodas();
    }

    /**
     * Insere uma nova tarefa no banco de dados.
     *
     * @param tarefa Tarefa a ser cadastrada.
     * @return ID gerado pelo banco ou -1 em caso de falha.
     */
    public long inserir(Tarefa tarefa) {
        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            ContentValues values = preencherContentValues(tarefa);
            return db.insertOrThrow(DatabaseHelper.TABLE_TAREFAS, null, values);
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao inserir tarefa no banco de dados", e);
            return -1;
        }
    }

    /**
     * Lista todas as tarefas armazenadas no banco.
     *
     * @return Lista de tarefas encontradas (vazia em caso de erro ou ausência de registros).
     */
    public List<Tarefa> listarTodas() {
        List<Tarefa> lista = new ArrayList<>();
        String sql = "SELECT * FROM " + DatabaseHelper.TABLE_TAREFAS + " ORDER BY " + DatabaseHelper.COLUMN_ID + " DESC";

        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                lista.add(cursorParaTarefa(cursor));
            }
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao listar tarefas do banco de dados", e);
        }
        return lista;
    }

    /**
     * Busca uma tarefa específica pelo seu identificador único.
     *
     * @param id Identificador da tarefa.
     * @return Objeto Tarefa encontrado ou null se não existir.
     */
    public Tarefa buscarPorId(long id) {
        String selection = DatabaseHelper.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(id) };

        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.query(DatabaseHelper.TABLE_TAREFAS, null, selection, selectionArgs, null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursorParaTarefa(cursor);
            }
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao buscar tarefa por ID: " + id, e);
        }
        return null;
    }

    /**
     * Atualiza os dados de uma tarefa existente.
     *
     * @param tarefa Tarefa com ID válido e novos valores.
     * @return Quantidade de linhas afetadas (0 em caso de falha).
     */
    public int atualizar(Tarefa tarefa) {
        String whereClause = DatabaseHelper.COLUMN_ID + " = ?";
        String[] whereArgs = { String.valueOf(tarefa.getId()) };

        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            ContentValues values = preencherContentValues(tarefa);
            return db.update(DatabaseHelper.TABLE_TAREFAS, values, whereClause, whereArgs);
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao atualizar tarefa ID: " + tarefa.getId(), e);
            return 0;
        }
    }

    /**
     * Exclui uma tarefa pelo seu ID.
     *
     * @param id Identificador da tarefa a ser removida.
     * @return Quantidade de linhas removidas (0 em caso de falha).
     */
    public int excluir(long id) {
        String whereClause = DatabaseHelper.COLUMN_ID + " = ?";
        String[] whereArgs = { String.valueOf(id) };

        try (SQLiteDatabase db = dbHelper.getWritableDatabase()) {
            return db.delete(DatabaseHelper.TABLE_TAREFAS, whereClause, whereArgs);
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao excluir tarefa ID: " + id, e);
            return 0;
        }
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