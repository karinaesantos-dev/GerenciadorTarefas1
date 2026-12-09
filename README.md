# Gerenciador de Tarefas — Persistência com SQLite

**Aluna:** Karina Emanuela Oliveira dos santos 

**Turma:** Programação de Aplicativos - Noite `G101662 - NOITE` 

**Professor:** Jonathas dos Santos Carneiro

---

## Objetivo
Aplicativo Android desenvolvido em Java que substitui o armazenamento em memória por um banco de dados local **SQLite** acessado através do padrão **DAO**, garantindo que os dados permaneçam salvos mesmo após girar a tela ou fechar o aplicativo por completo.

---

## Requisitos Implementados

### Banco de Dados (`DatabaseHelper.java`)
* Estende `SQLiteOpenHelper` com nome (`tarefas.db`) e versão (`1`) definidos.
* Método `onCreate` cria a tabela `tarefas` com `id INTEGER PRIMARY KEY AUTOINCREMENT` e colunas para todos os atributos do modelo (`titulo`, `descricao`, `prioridade`).
* Método `onUpgrade` implementado para recriação controlada da tabela.

### Acesso a Dados (`TarefaDAO.java`)
* Métodos `adicionar` / `inserir` gravam registros utilizando `ContentValues` e `insertOrThrow`.
* Métodos `listar` / `listarTodas` utilizam `rawQuery` e `Cursor`, retornando uma `List<Tarefa>` ordenada por `id DESC`.
* Uso de `try-with-resources` garantindo o fechamento automático do `Cursor` e da conexão `SQLiteDatabase` após cada operação.
* Consultas parametrizadas (`?`) sem concatenação direta de texto digitado pelo usuário em comandos SQL.

### Interface e Regras de Negócio (`ui`, `validator`, `exception`)
* Integração direta da interface (`MainActivity` e `FormTarefaActivity`) com o `TarefaDAO`.
* `TarefaValidator`, `DadosInvalidosException` e `TarefaAdapter` mantidos e integrados sem falhas.
* Persistência validada após rotação de tela e encerramento completo do aplicativo.

---

## Capturas de Tela (Execução do Aplicativo)

### 1. Tela Principal (Listagem de Tarefas)
![Tela Principal](prints/tela_principal.png)

### 2. Cadastro / Edição de Tarefa
![Formulário de Tarefa](prints/tela_formulario.png)

### 3. Persistência após Fechar e Reabrir o App
![Persistência SQLite](prints/tela_persistencia.png)