# TransEscolar — Projeto Final de POO-II

Sistema de **transporte escolar** feito em Java, rodando no terminal (menu de texto).
Ele cadastra **alunos** (com endereço), **rotas** (com motorista e veículo) e coloca alunos dentro das rotas, respeitando a capacidade do veículo.

No semestre passado (POO-I) os dados ficavam só na memória: fechou o programa, perdeu tudo.
Neste semestre o projeto foi evoluído para **guardar os dados em um banco de dados relacional** e para aplicar os conceitos pedidos pela professora.

---

## 1. Como executar

Pré-requisito: Java 17 ou superior instalado.

**Windows:** dê dois cliques em `executar.bat` **ou**, no terminal, dentro da pasta do projeto:

```powershell
.\executar.bat
```

**Linux/macOS:** no terminal, dentro da pasta do projeto (precisa do JDK, com `javac`):

```bash
./executar.sh
```

O script compila tudo e abre o menu. Na primeira execução é criada a pasta `dados/` com o arquivo do banco (`transescolar.mv.db`). Para "zerar" o sistema, basta apagar essa pasta.

> O banco usado é o **H2** (arquivo `lib/h2-2.2.224.jar`). É um banco relacional de verdade, que entende SQL (CREATE TABLE, SELECT, JOIN, chave estrangeira...), mas não precisa instalar nada: ele roda junto com o programa e salva tudo em um arquivo.

---

## 2. Checklist dos requisitos da professora

| Requisito | Onde está no código |
|---|---|
| Persistência em banco relacional | `config/ConexaoBD.java` + pasta `model/dao/` |
| Mapeamento objeto-relacional | Tabelas em `ConexaoBD.criarTabelas()` e métodos `mapearLinha()` de cada DAO |
| Padrão DAO/Repository | `interfaces/Crud.java`, `model/dao/AbstractDAO.java` e DAOs concretos |
| Padrão DTO | `dto/AlunoDTO.java`, `dto/RotaDTO.java`, `mapper/DTOMapper.java` |
| Pattern **criacional** | **Singleton** (`ConexaoBD`) e **Builder** (`Aluno.Builder`) |
| Pattern **estrutural** | **Facade** (`facade/TransEscolarFacade.java`) |
| Pattern **comportamental** | **Template Method** (`AbstractDAO`) e **Observer** (pasta `observer/`) |
| Wrapper classes | `Long id` em todas as entidades, `Integer capacidade`, `Integer lerInteiro()` no Menu, `Map<Integer, Opcao>` |
| Generics | `Crud<T, K>`, `AbstractDAO<T, K>`, método genérico `<R> consultar(...)` |
| Classes internas | `Aluno.Builder` (estática), `Menu.Opcao` (inner class), interfaces `Parametros`/`MapeadorLinha` dentro do `AbstractDAO`, record `Relatorio` dentro da fachada |
| Funções | `Function<Aluno, AlunoDTO>` no `DTOMapper`, `Predicate` no relatório, `Runnable` no Menu |
| Lambdas | Em todos os DAOs (`ps -> ps.setLong(1, id)`), no Menu, no Observer, no relatório |
| Streams | `TransEscolarFacade.gerarRelatorio()`, `listarAlunos()`, `DTOMapper`, `RotaController` |

---

## 3. Organização das pastas (de "cima" para "baixo")

```
src/
├── main/        Main.java → ponto de partida, só abre o Menu
├── view/        Menu.java → tela de texto (o que o usuário vê)
├── facade/      TransEscolarFacade.java → "balcão de atendimento" único do sistema
├── controller/  Regras de negócio (aluno duplicado, rota lotada...)
├── mapper/      Converte entidades em DTOs
├── dto/         Objetos simples só para exibir dados
├── model/
│   ├── entities/  Aluno, Endereco, Rota, Motorista, Veiculo
│   ├── enums/     TurnoEscolar, StatusAluno
│   └── dao/       Classes que falam com o banco (SQL)
├── config/      ConexaoBD.java → conexão e criação das tabelas
├── observer/    Sistema de avisos/log
├── interfaces/  Crud.java → "contrato" de todo DAO
└── exception/   Exceções personalizadas
```

**Caminho de uma ação**, por exemplo "Cadastrar aluno":

```
Menu  →  Facade  →  AlunoController  →  AlunoDAO  →  Banco H2
                         │
                         └→ GerenciadorEventos → LogConsole imprime "[LOG] Aluno cadastrado"
```

E na volta (ex.: "Listar alunos"): o DAO lê o banco e cria objetos `Aluno` → a fachada converte cada um em `AlunoDTO` → o Menu imprime.

---

## 4. Explicando cada parte (linguagem simples)

### 4.1 Banco de dados e mapeamento objeto-relacional

No Java temos **objetos** (um `Aluno` que "tem" um `Endereco`). No banco temos **tabelas** com linhas e colunas. Mapeamento objeto-relacional é fazer essa "tradução" de um lado para o outro.

Tabelas criadas automaticamente em `ConexaoBD.criarTabelas()`:

| Tabela | Corresponde a | Ligações |
|---|---|---|
| `endereco` | classe `Endereco` | — |
| `aluno` | classe `Aluno` | `endereco_id` aponta para `endereco` (1 aluno tem 1 endereço) |
| `motorista` | classe `Motorista` | — |
| `veiculo` | classe `Veiculo` | — |
| `rota` | classe `Rota` | `motorista_id` e `veiculo_id` |
| `rota_aluno` | a lista `alunos` dentro de `Rota` | tabela "de ligação": uma rota tem vários alunos e um aluno pode estar em várias rotas (N:N) |

Como cada coisa foi traduzida:
- **Atributo simples** (nome, telefone) → coluna `VARCHAR`.
- **`LocalDate`** → coluna `DATE`.
- **Enum** (`TurnoEscolar`, `StatusAluno`) → gravado como texto (`"MANHA"`), e na leitura volta com `TurnoEscolar.valueOf(...)`.
- **Objeto dentro de objeto** (`Aluno.endereco`) → chave estrangeira (`endereco_id`).
- **Lista dentro de objeto** (`Rota.alunos`) → tabela associativa `rota_aluno`.
- **Identidade do objeto** → campo `id` (chave primária gerada pelo banco com `AUTO_INCREMENT`). Por isso todas as entidades ganharam o atributo `Long id`.

O método `mapearLinha(ResultSet rs)` de cada DAO faz a volta: pega uma linha do banco e monta o objeto Java. Usamos `JOIN` no SQL para trazer, por exemplo, aluno + endereço numa consulta só.

### 4.2 DAO / Repository

**DAO = Data Access Object.** É a única camada que conhece SQL. O resto do sistema só chama `salvar`, `listar`, `buscar`, `atualizar`, `remover` — sem saber se por trás existe banco, arquivo ou lista.

- `interfaces/Crud<T, K>`: o "contrato". `T` é o tipo do objeto (Aluno, Rota...) e `K` é o tipo da chave de busca (o aluno é buscado pelo **nome** → `String`; o endereço pelo **id** → `Long`). `buscar` devolve `Optional<T>`, que é uma "caixinha" que pode estar vazia (aluno não encontrado) — evita `NullPointerException`.
- `AbstractDAO<T, K>`: classe-mãe com o código repetitivo (abrir conexão, preparar SQL, fechar).
- DAOs concretos: `AlunoDAO`, `EnderecoDAO`, `RotaDAO`, `MotoristaDAO`, `VeiculoDAO`.

Todos usam `PreparedStatement` com `?` — isso evita **SQL Injection** (o valor digitado nunca é colado direto no SQL).

### 4.3 DTO (Data Transfer Object)

DTO é um objeto "de entrega": leva só os dados que a tela precisa, já prontos. Foram feitos como `record` (classe imutável e curtinha do Java moderno).

- `AlunoDTO`: tem a **idade já calculada** (a entidade só tem a data de nascimento) e o endereço já em texto.
- `RotaDTO`: tem ocupação, capacidade, nomes dos alunos e o método `vagasRestantes()`.

Vantagem: o Menu não mexe nas entidades nem nos IDs do banco; se o banco mudar, a tela continua igual. A conversão fica em `mapper/DTOMapper.java`.

### 4.4 Padrões de projeto

**Criacional — Singleton (`ConexaoBD`)**
O construtor é `private` e a única forma de obter o objeto é `ConexaoBD.getInstancia()`, que cria a instância só na primeira vez. Garante um único "gerente de conexão" e que as tabelas sejam criadas uma vez só.

**Criacional — Builder (`Aluno.Builder`)**
O aluno tem 10 campos; um construtor com 10 parâmetros é confuso. Com o Builder:
```java
new Aluno.Builder().nome("Ana").escola("Escola A").turno(TurnoEscolar.MANHA).build();
```
O `build()` ainda valida (nome obrigatório) e coloca status `ATIVO` por padrão. Usado no Menu (cadastro) e no `AlunoDAO` (ao ler do banco).

**Estrutural — Facade (`TransEscolarFacade`)**
Fachada = "balcão de atendimento". O Menu só fala com ela. Por trás ela coordena controllers, DAOs, conversão para DTO e o sistema de eventos. Isso deixa o Menu simples e desacoplado.

**Comportamental — Template Method (`AbstractDAO`)**
Os métodos `consultar`, `executar` e `inserir` definem um roteiro fixo: *abrir conexão → preparar SQL → preencher parâmetros → executar → fechar*. A subclasse só fornece o que muda (o SQL, os parâmetros e o `mapearLinha`). Ninguém repete código de conexão.

**Comportamental — Observer (`observer/`)**
`GerenciadorEventos` mantém uma lista de "ouvintes" (`EventoListener`). Quando os controllers cadastram/removem algo, chamam `eventos.publicar("...")` e todos os ouvintes são avisados. Hoje o único ouvinte é o `LogConsole`, que imprime `[LOG 14:32:10] Aluno cadastrado: Ana`. Para adicionar outro (ex.: gravar em arquivo, mandar e-mail) não é preciso mexer nos controllers.

### 4.5 Recursos da linguagem

**Wrapper classes** — são as versões "objeto" dos tipos primitivos (`Integer` para `int`, `Long` para `long`). Diferença principal: podem ser `null`.
- `Long id`: antes de salvar o objeto ainda não tem id → `null`.
- `Integer capacidade` em `Veiculo`, e `Integer idade` no DTO (null se não houver data).
- `Menu.lerInteiro()` devolve `null` quando o usuário digita algo que não é número.
- `Map<Integer, Opcao>`: coleções não aceitam `int`, só `Integer`. Há também *boxing/unboxing* automático (`ps.setInt(3, v.getCapacidade())`).

**Generics** — permitem escrever o código uma vez para vários tipos: `Crud<T, K>`, `AbstractDAO<T, K>` (o mesmo código serve para Aluno, Rota, Veiculo...) e o método genérico `<R> List<R> consultar(...)`.

**Classes internas**
- `Aluno.Builder` → classe interna **estática**.
- `Menu.Opcao` → classe interna **não estática** (cada opção do menu: descrição + ação).
- `AbstractDAO.Parametros` e `AbstractDAO.MapeadorLinha` → interfaces internas.
- `TransEscolarFacade.Relatorio` → record interno com os números do relatório.

**Funções** (`java.util.function`) — funções guardadas em variáveis:
- `Function<Aluno, AlunoDTO> ALUNO_PARA_DTO` e `Function<LocalDate, Integer> CALCULAR_IDADE` no `DTOMapper`.
- `Predicate<Aluno> ativo` e `Predicate<RotaDTO> temVaga` no relatório.
- `Runnable` em cada opção do Menu (a ação a executar).
- Interfaces funcionais próprias: `Parametros`, `MapeadorLinha`, `EventoListener`.

**Lambdas** — funções curtas escritas "na hora": `ps -> ps.setLong(1, id)` (DAOs), `a -> a.getStatus() == StatusAluno.ATIVO`, `() -> System.out.println("Aluno não encontrado.")`. Também *method references*: `this::cadastrarAluno`, `Aluno::getNome`, `this::mapearLinha`.

**Streams** — "esteira" para processar listas sem `for`:
- `listarAlunos()` na fachada: `.stream().map(DTOMapper.ALUNO_PARA_DTO).toList()`.
- `RotaController`: `.anyMatch(...)` para saber se o aluno já está na rota.
- **Relatório geral (opção 11)** em `gerarRelatorio()`:
  - `filter(ativo).count()` → quantos alunos ativos;
  - `groupingBy(Aluno::getTurno, counting())` → alunos por turno;
  - `groupingBy(escola, mapping(Aluno::getNome, toList()))` → nomes por escola;
  - `filter(temVaga)` → rotas com vaga;
  - `mapToDouble(...).average()` → ocupação média (%);
  - `max(Comparator.comparing(RotaDTO::ocupacao))` → rota mais cheia.

---

## 5. O que mudou em relação ao projeto de POO-I

| Antes (POO-I) | Agora (POO-II) |
|---|---|
| DAOs guardavam tudo em `ArrayList` (perdia ao fechar) | DAOs usam JDBC + banco H2 (dados ficam salvos) |
| `Crud<T>` com `buscar` retornando `null` | `Crud<T, K>` genérico com dois tipos e `Optional<T>` |
| Entidades sem identificador | Todas têm `Long id` (chave primária) |
| `int capacidade` | `Integer capacidade` (wrapper) |
| Aluno criado só com setters | `Aluno.Builder` |
| Menu falava direto com os controllers e entidades | Menu fala só com a Facade e recebe DTOs |
| Menu com `switch` gigante | Mapa de `Opcao` (classe interna) com method references |
| Sem log | Observer imprime log de cada ação |
| Rota guardava alunos só em memória | Tabela `rota_aluno` (N:N) |
| 8 opções no menu | +3: **Remover rota**, **Ativar/Inativar aluno** (usa `atualizar`) e **Relatório geral** (streams) |
| Sem verificação de duplicidade de rota / aluno repetido na rota / aluno inativo | Essas regras foram adicionadas nos controllers/fachada |

Arquivos **novos**: `config/ConexaoBD`, `model/dao/AbstractDAO`, `model/dao/DAOException`, `model/dao/MotoristaDAO`, `model/dao/VeiculoDAO`, `dto/*`, `mapper/DTOMapper`, `facade/TransEscolarFacade`, `observer/*`, `executar.bat`, `executar.sh`, `lib/h2-2.2.224.jar`.
Arquivos **reescritos**: os DAOs antigos, os controllers, `Crud` e `Menu`. Entidades ganharam `id` (e o `Aluno` ganhou o Builder).

---

## 6. Roteiro sugerido para a apresentação

1. Rodar `executar.bat` (ou `./executar.sh` no Linux), cadastrar 2 alunos e 1 rota com capacidade 1. Mostrar o `[LOG ...]` aparecendo (Observer).
2. Adicionar um aluno à rota e tentar adicionar o segundo → "Rota sem vagas disponíveis" (exceção personalizada).
3. **Fechar o programa e abrir de novo** → listar rotas/alunos: os dados continuam lá (persistência).
4. Mostrar a opção 11 (relatório) e abrir `gerarRelatorio()` para explicar os streams.
5. Abrir o código na ordem: `ConexaoBD` (tabelas + Singleton) → `AbstractDAO` (Template Method, generics, lambdas) → `AlunoDAO.mapearLinha` (mapeamento + Builder) → `DTOMapper` (DTO + Function) → `TransEscolarFacade` (Facade) → `observer/`.

### Perguntas que a professora pode fazer
- **Por que DTO se já existe a entidade?** Para a tela não depender do formato do banco e receber dados já prontos (ex.: idade calculada).
- **Qual a diferença entre DAO e Controller?** O DAO só sabe *guardar e buscar*; o Controller sabe *as regras* (não pode aluno repetido, rota lotada...).
- **Por que `Optional`?** Para obrigar quem chama a tratar o caso "não encontrado", em vez de arriscar um `null`.
- **Por que `PreparedStatement`?** Segurança contra SQL Injection e tratamento correto de tipos (datas, números).
- **Como funciona o N:N?** A tabela `rota_aluno` guarda pares (rota_id, aluno_id). Ao remover uma rota ou aluno, o `ON DELETE CASCADE` apaga os vínculos automaticamente.
