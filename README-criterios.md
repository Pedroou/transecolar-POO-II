# TransEscolar — Critérios de Avaliação

**Disciplina:** Programação Orientada a Objetos II
**Integrantes:** João Vitor e Pedro Ourique

Este documento lista cada critério pedido no enunciado, **onde** ele foi implementado e **como**.

| # | Critério | Onde |
|---|---|---|
| 1 | Persistência em banco de dados relacional | `config/ConexaoBD.java`, `model/dao/*` |
| 2 | Correto mapeamento objeto-relacional | `ConexaoBD.criarTabelas()`, `mapearLinha()` de cada DAO |
| 3 | Padrão DAO/Repository | `interfaces/Crud.java`, `model/dao/*` |
| 4 | Padrão DTO | `dto/*`, `mapper/DTOMapper.java` |
| 5 | Pattern criacional | `config/ConexaoBD.java` (Singleton), `Aluno.Builder` (Builder) |
| 6 | Pattern estrutural | `facade/TransEscolarFacade.java` (Facade) |
| 7 | Pattern comportamental | `model/dao/AbstractDAO.java` (Template Method), `observer/*` (Observer) |
| 8 | Wrapper classes | Entidades, `Menu.java`, `AlunoDTO` |
| 9 | Generics | `Crud<T, K>`, `AbstractDAO<T, K>` |
| 10 | Classes internas | `Aluno.Builder`, `Menu.Opcao`, `AbstractDAO.Parametros`, `TransEscolarFacade.Relatorio` |
| 11 | Funções | `DTOMapper`, `TransEscolarFacade`, `Menu` |
| 12 | Lambdas | DAOs, `Menu`, `GerenciadorEventos`, Facade |
| 13 | Streams | `TransEscolarFacade.gerarRelatorio()`, `listarAlunos()`, `DTOMapper`, `RotaController` |
| 14 | Correto funcionamento | Testado: cadastro, vínculo, regras e persistência entre execuções |

---

## 1. Persistência em banco de dados relacional

**Onde:** `src/config/ConexaoBD.java` e `src/model/dao/`

**Como:**
- Usamos o banco relacional **H2** (`lib/h2-2.2.224.jar`), salvo em arquivo na pasta `dados/`. Ele entende SQL padrão e não precisa ser instalado.
- O acesso é feito via **JDBC** (`DriverManager.getConnection`) com `PreparedStatement`, o que também protege contra SQL Injection.
- As tabelas são criadas automaticamente na primeira execução (`CREATE TABLE IF NOT EXISTS`).
- Antes (POO-I) os dados ficavam num `ArrayList` e se perdiam ao fechar. Agora continuam salvos depois de fechar e abrir o programa.

---

## 2. Correto mapeamento objeto-relacional

**Onde:** `ConexaoBD.criarTabelas()` (estrutura) e o método `mapearLinha()` de cada DAO (conversão)

**Como:**

| Classe (Java) | Tabela (banco) | Relacionamento |
|---|---|---|
| `Endereco` | `endereco` | — |
| `Aluno` | `aluno` | 1:1 com `endereco` (`endereco_id`, FK) |
| `Motorista` | `motorista` | — |
| `Veiculo` | `veiculo` | — |
| `Rota` | `rota` | N:1 com `motorista` e `veiculo` (FKs) |
| `Rota.alunos` (lista) | `rota_aluno` | N:N entre rota e aluno (tabela associativa) |

Regras de tradução:
- **Identidade:** cada entidade ganhou `Long id`, que é a chave primária `AUTO_INCREMENT`.
- **Tipos:** `String` vira `VARCHAR`, `LocalDate` vira `DATE` e `Integer` vira `INT`.
- **Enums** (`TurnoEscolar`, `StatusAluno`): gravados como texto com `name()` e lidos com `valueOf()`.
- **Associação entre objetos** (`aluno.endereco`): vira uma chave estrangeira.
- **Coleção** (`rota.alunos`): vira uma tabela associativa. `ON DELETE CASCADE` apaga os vínculos quando a rota ou o aluno é removido.
- **Volta do banco para objeto:** `mapearLinha(ResultSet)` monta o objeto. Os relacionamentos são trazidos com `JOIN` (ex.: aluno + endereço numa consulta só).

---

## 3. Padrão DAO / Repository

**Onde:**
- `src/interfaces/Crud.java`: o contrato.
- `src/model/dao/AbstractDAO.java`: a base comum.
- `src/model/dao/AlunoDAO`, `EnderecoDAO`, `RotaDAO`, `MotoristaDAO`, `VeiculoDAO`: os DAOs concretos.
- `src/model/dao/DAOException.java`: o erro da camada.

**Como:**
- Toda a lógica de SQL fica **apenas** nos DAOs. Controllers, Facade e Menu não conhecem SQL.
- `Crud<T, K>` define `salvar`, `listar`, `buscar`, `atualizar` e `remover`. O `buscar` retorna `Optional<T>`, o que evita `null`.
- Cada entidade tem o seu DAO.
- Operações extras ficam no DAO responsável. Exemplos: `RotaDAO.adicionarAluno()` grava em `rota_aluno` e `AlunoDAO.listarPorRota()` busca os alunos de uma rota.
- Erros de SQL são embrulhados em `DAOException`, para não espalhar `SQLException` pelo sistema.

---

## 4. Padrão DTO

**Onde:** `src/dto/AlunoDTO.java`, `src/dto/RotaDTO.java` e `src/mapper/DTOMapper.java`

**Como:**
- Os DTOs são `record`s, ou seja, objetos imutáveis só com os dados que a tela precisa.
- `AlunoDTO` traz a **idade já calculada** (o banco só tem a data de nascimento) e o endereço já em texto.
- `RotaDTO` traz a ocupação, a capacidade, os nomes dos alunos e o método `vagasRestantes()`.
- O `DTOMapper` converte entidade em DTO.
- A Facade devolve **DTOs** ao Menu, nunca as entidades. Assim a tela não depende da estrutura do banco.

---

## 5. Pattern criacional: Singleton e Builder

### Singleton
**Onde:** `src/config/ConexaoBD.java`

**Como:** o construtor é `private`, e a única forma de obter o objeto é `ConexaoBD.getInstancia()`. Esse método cria a instância só na primeira chamada (e é `synchronized`). Assim existe um único gerenciador de conexão, e as tabelas são criadas uma vez só.

### Builder
**Onde:** `src/model/entities/Aluno.java` (classe `Aluno.Builder`)

**Como:** monta o aluno passo a passo, de forma legível:
```java
new Aluno.Builder().nome("Ana").escola("Escola A").turno(TurnoEscolar.MANHA).build();
```
O `build()` valida o nome obrigatório e define `ATIVO` como status padrão. O Builder é usado no cadastro (`Menu`) e na leitura do banco (`AlunoDAO.mapearLinha`).

---

## 6. Pattern estrutural: Facade

**Onde:** `src/facade/TransEscolarFacade.java`

**Como:** a Facade é o ponto de entrada único usado pelo `Menu`. Por trás, ela:
- coordena o `AlunoController` e o `RotaController`;
- converte as entidades em DTOs;
- monta o relatório geral;
- configura o sistema de eventos (Observer).

Com isso, o Menu não conhece controllers, DAOs nem banco, e fica desacoplado do resto do sistema.

---

## 7. Pattern comportamental: Template Method e Observer

### Template Method
**Onde:** `src/model/dao/AbstractDAO.java`

**Como:** os métodos `consultar()`, `executar()` e `inserir()` definem um roteiro fixo:
1. abrir a conexão;
2. preparar o SQL;
3. preencher os parâmetros;
4. executar;
5. fechar.

As subclasses fornecem só o que varia: o SQL, os parâmetros (por lambda) e o método abstrato `mapearLinha()`.

### Observer
**Onde:** `src/observer/EventoListener.java`, `GerenciadorEventos.java` e `LogConsole.java`

**Como:**
- Os controllers chamam `eventos.publicar("Aluno cadastrado: ...")`.
- O `GerenciadorEventos` avisa todos os ouvintes inscritos.
- O `LogConsole` imprime `[LOG hh:mm:ss] ...`.
- Para adicionar um novo ouvinte (por exemplo, um log em arquivo) não é preciso alterar os controllers.

---

## 8. Wrapper classes

**Onde e como:**
- `Long id` em todas as entidades: pode ser `null` antes de o objeto ser salvo.
- `Integer capacidade` em `Veiculo.java`, com boxing explícito em `VeiculoDAO` (`Integer.valueOf(rs.getInt(...))`) e unboxing automático em `ps.setInt(3, v.getCapacidade())`.
- `Integer idade` em `AlunoDTO`: fica `null` quando não há data de nascimento.
- `Menu.lerInteiro()` retorna `Integer`, que fica `null` quando o usuário digita algo que não é número.
- `Map<Integer, Opcao>` no `Menu`: coleções só aceitam objetos, não `int`.

---

## 9. Generics

**Onde e como:**
- `Crud<T, K>`: `T` é o tipo da entidade e `K` é o tipo da chave. O aluno é buscado por `String` (nome) e o endereço por `Long` (id).
- `AbstractDAO<T, K>`: o mesmo código serve para todas as entidades.
- O método genérico `<R> List<R> consultar(String sql, Parametros p, MapeadorLinha<R> m)` pode devolver qualquer tipo.
- As interfaces funcionais genéricas `MapeadorLinha<R>`, `Optional<T>` e `List<T>` também aparecem em todo o projeto.

---

## 10. Classes internas

**Onde e como:**
- `Aluno.Builder`: classe interna **estática**, usada no padrão Builder.
- `Menu.Opcao`: classe interna **não estática**. Representa uma opção do menu (descrição + ação).
- `AbstractDAO.Parametros` e `AbstractDAO.MapeadorLinha`: **interfaces internas** que recebem lambdas.
- `TransEscolarFacade.Relatorio`: **record interno** que agrupa os dados do relatório.

---

## 11. Funções (`java.util.function`)

**Onde e como:**
- `DTOMapper`: `Function<Aluno, AlunoDTO> ALUNO_PARA_DTO`, `Function<Rota, RotaDTO> ROTA_PARA_DTO` e `Function<LocalDate, Integer> CALCULAR_IDADE`, todas guardadas em variáveis e reutilizadas.
- `TransEscolarFacade.gerarRelatorio()`: `Predicate<Aluno> ativo` e `Predicate<RotaDTO> temVaga`.
- `Menu`: cada `Opcao` guarda um `Runnable` com a ação a executar.
- Interfaces funcionais próprias (`@FunctionalInterface`): `Parametros`, `MapeadorLinha` e `EventoListener`.

---

## 12. Lambdas

**Onde e como:**
- **DAOs:** os parâmetros do SQL são passados por lambda, por exemplo `ps -> ps.setLong(1, id)`.
- **Menu:** `ifPresentOrElse(a -> {...}, () -> System.out.println("Aluno não encontrado."))` e `opcoes.forEach((num, op) -> ...)`.
- **Observer:** `ouvintes.forEach(o -> o.notificar(evento))`.
- **Facade:** `orElseThrow(() -> new IllegalArgumentException("Rota não encontrada."))`.
- **Method references:** `this::cadastrarAluno`, `Aluno::getNome`, `this::mapearLinha` e `this::carregarAlunos`.

---

## 13. Streams

**Onde e como:**
- `TransEscolarFacade.listarAlunos()` e `listarRotas()` usam `.stream().map(DTOMapper.ALUNO_PARA_DTO).toList()`.
- `RotaController.adicionarAlunoNaRota()` usa `.anyMatch(a -> a.getId().equals(aluno.getId()))` para checar se o aluno já está na rota.
- `DTOMapper` usa `.stream().map(Aluno::getNome).toList()` para pegar os nomes dos alunos da rota.
- `AbstractDAO.consultarUm()` usa `.stream().findFirst()`.
- `TransEscolarFacade.gerarRelatorio()` (opção 11 do menu) faz o relatório:
  - `filter(ativo).count()` → quantidade de alunos ativos;
  - `groupingBy(Aluno::getTurno, counting())` → alunos por turno;
  - `groupingBy(escola, mapping(Aluno::getNome, toList()))` → alunos por escola;
  - `filter(temVaga).toList()` → rotas com vaga;
  - `mapToDouble(...).average()` → ocupação média;
  - `max(Comparator.comparing(RotaDTO::ocupacao))` → rota mais cheia.

---

## 14. Correto funcionamento do sistema

**Como executar:** rode `executar.bat` no Windows ou `./executar.sh` no Linux/macOS (requer Java 17+). Ele compila e abre o menu.

**O que foi testado:**
- Cadastro de alunos e rotas.
- Vínculo de aluno a uma rota.
- Bloqueio de rota lotada, de aluno duplicado e de aluno inativo.
- Ativar/inativar aluno.
- Relatório geral.
- Remoção de aluno e de rota.
- **Persistência:** os dados continuam lá depois de fechar e abrir o programa.

**Regras de negócio** (em `controller/` e na Facade):
- Não aceita aluno com nome repetido (`AlunoDuplicadoException`).
- Não aceita rota com código repetido.
- Não aceita aluno repetido na mesma rota.
- Não aceita aluno inativo em rota.
- Não passa da capacidade do veículo (`RotaLotadaException`).
