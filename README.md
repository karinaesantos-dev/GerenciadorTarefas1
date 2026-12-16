# Gerenciador de Tarefas

**Aluna:** Karina Emanuela Oliveira dos Santos

**Turma:** Programação de Aplicativos - Noite (`G101662 - NOITE`)

**Professor:** Jonathas dos Santos Carneiro

**Tema:** gerenciamento de tarefas. App Android em Java e layouts XML, com os dados salvos em SQLite.

## Requisitos funcionais

| ID | Requisito |
|----|-----------|
| RF01 | O app deve cadastrar uma tarefa com título, descrição opcional e prioridade. |
| RF02 | O app deve listar as tarefas, das mais recentes para as mais antigas, com título, descrição e prioridade. |
| RF03 | O app deve buscar uma tarefa pelo id e permitir editá-la. |
| RF04 | O app deve excluir uma tarefa somente após a confirmação do usuário. |
| RF05 | O app deve manter os dados depois de girar a tela e de ser fechado por completo. |
| RF06 | O app deve recusar título vazio ou com menos de 3 caracteres e explicar o motivo. |
| RF07 | O app deve aceitar apenas as prioridades 1 (Baixa), 2 (Média) e 3 (Alta). |
| RF08 | O app deve avisar o usuário quando o banco falhar, registrar a falha no Logcat e continuar aberto. |

## Matriz de rastreabilidade

Os testes automatizados são testes unitários JUnit em `TarefaValidatorTest`. O que depende do
SQLite ou da tela é verificado manualmente.

| Requisito | Classes | Teste |
|-----------|---------|-------|
| RF01 | `FormTarefaActivity`, `TarefaDAO.inserir` | `deveAceitarTarefaValidaSemDescricao` |
| RF02 | `MainActivity`, `TarefaAdapter`, `TarefaDAO.listarTodas` | `deveTraduzirPrioridadeParaNome` (nome da prioridade); manual: cadastrar duas tarefas e conferir a ordem |
| RF03 | `FormTarefaActivity`, `TarefaDAO.buscarPorId` e `atualizar` | Manual: tocar numa tarefa, alterar, salvar e conferir a lista |
| RF04 | `MainActivity`, `TarefaDAO.excluir` | Manual: tocar em "Excluir", cancelar (a tarefa fica); repetir e confirmar (a tarefa sai) |
| RF05 | `DatabaseHelper`, `TarefaDAO` | Manual: cadastrar, girar a tela, encerrar o app nos recentes e reabrir |
| RF06 | `TarefaValidator`, `DadosInvalidosException` | `deveRecusarTituloSomenteComEspacos`, `deveRecusarTituloComMenosDeTresCaracteres`, `deveAceitarTituloComTresCaracteres` |
| RF07 | `TarefaValidator` | `deveRecusarPrioridadeForaDaFaixa` |
| RF08 | `TarefaDAO`, `BancoDadosException`, `MainActivity`, `FormTarefaActivity` | Revisão de código: cada operação do DAO registra com `Log.e` e a tela mostra um `Toast` |

## Organização do código

Pacote base: `com.example.gerenciadortarefas`

| Pacote | Conteúdo |
|--------|----------|
| `model` | `Tarefa` |
| `database` | `DatabaseHelper` (`SQLiteOpenHelper`) e `TarefaDAO` |
| `validator` | `TarefaValidator` |
| `exception` | `DadosInvalidosException`, `BancoDadosException` |
| `ui` | `MainActivity`, `FormTarefaActivity`, `TarefaAdapter` |

A navegação usa `Intent` explícita de `MainActivity` para `FormTarefaActivity`. Os comandos com
valores do usuário usam `ContentValues` e parâmetros `?`, sem concatenação de texto em SQL.

## Como rodar

1. Clone o repositório e abra a pasta no Android Studio (versão compatível com o Android Gradle Plugin 9.3.3).
2. Aguarde o *Gradle Sync*. O projeto usa o SDK 36.1, o JDK 21 e roda em Android 7.0 (API 24) ou superior.
3. Escolha um emulador ou celular e clique em **Run**.

Testes unitários: `./gradlew testDebugUnitTest` (no Windows, `gradlew.bat testDebugUnitTest`).

## Capturas de tela

| Lista de tarefas | Cadastro | Lista com a tela girada |
|---|---|---|
| ![Lista](prints/tela3.jpeg) | ![Cadastro](prints/tela1.jpeg) | ![Tela girada](prints/tela2.jpeg) |

## Defeito corrigido: conteúdo escondido sob a barra de status

**Sintoma:** o botão "Nova Tarefa" e o campo "Título da tarefa" apareciam por baixo do relógio e
dos ícones da barra de status (visível nas capturas acima, feitas antes da correção).

**Onde estava o problema:** em `activity_main.xml` e `activity_form_tarefa.xml`. Com
`targetSdk 36`, o Android desenha o app de borda a borda, e os layouts só tinham `padding="16dp"`,
sem considerar o espaço das barras do sistema.

**Correção:** um container externo com `android:fitsSystemWindows="true"` envolve o conteúdo, que
mantém o próprio padding. No formulário esse container é um `ScrollView`.
