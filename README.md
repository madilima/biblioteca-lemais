# Lê+

Sistema de gerenciamento de biblioteca: cadastre livros e usuários, controle empréstimos, renovações, devoluções e multas por atraso.

Projeto feito para praticar **modelagem de domínio**, **regras de negócio** e **persistência com banco de dados**, com uma API em Spring Boot e um front em Angular.

## Funcionalidades

- **Painel**: indicadores do dia (acervo, empréstimos em aberto, atrasos e multas pendentes), devoluções em atraso e próximas devoluções.
- **Livros**: cadastro, edição, busca com filtros (título, ISBN, categoria e status) e remoção.
- **Usuários**: cadastro, ativação/inativação e uma tela de situação com livros em mãos, multas pendentes e os motivos que impedem um novo empréstimo.
- **Empréstimos**: retirada, renovação, devolução e histórico, com prazo definido pela categoria do livro.
- **Multas**: geradas automaticamente na devolução com atraso e quitadas pelo registro de pagamento.

## Prints

![Painel com livros no acervo, empréstimos em aberto, devoluções em atraso e multas pendentes](docs/prints/painel.png)

| Livros | Usuários |
|---|---|
| ![Acervo com filtros por título, ISBN, categoria e status de cada livro](docs/prints/livros.png) | ![Leitores cadastrados com status ativo ou inativo](docs/prints/usuarios.png) |

| Empréstimos | Multas |
|---|---|
| ![Novo empréstimo e histórico com um empréstimo em atraso e a multa prevista](docs/prints/emprestimos.png) | ![Multas por atraso com o total pendente e como a multa é calculada](docs/prints/multas.png) |

## Tecnologias

| Camada | Tecnologias |
|---|---|
| API | Java 17, Spring Boot 4 (Web MVC, Data JPA, Validation), Lombok |
| Banco | PostgreSQL 17 (Docker), Flyway para versionar o schema, H2 para testes e para rodar sem Docker |
| Front | Angular 22 (componentes standalone, signals), layout de painel administrativo com menu lateral, fonte Inter e temas claro e escuro |
| Qualidade | JUnit 5 + AssertJ (domínio), MockMvc (integração), collection do Postman, GitHub Actions |

## Modelo de domínio

```mermaid
erDiagram
    LIVRO ||--o{ EMPRESTIMO : "é emprestado em"
    USUARIO ||--o{ EMPRESTIMO : "faz"
    EMPRESTIMO ||--o| MULTA : "pode gerar"

    LIVRO {
        bigint id
        string titulo
        string autor
        string isbn "único"
        string categoria "COMUM | DIDATICO | RARO"
        string status "DISPONIVEL | EMPRESTADO | INATIVO"
        bigint versao "lock otimista"
    }
    USUARIO {
        bigint id
        string nome
        string email "único, minúsculas"
        boolean ativo
    }
    EMPRESTIMO {
        bigint id
        date data_retirada
        date data_prevista_devolucao
        date data_devolucao
        int renovacoes
        string status "EM_ABERTO | CONCLUIDO"
    }
    MULTA {
        bigint id
        decimal valor
        date data_geracao
        date data_pagamento
        string status "PENDENTE | PAGA"
    }
```

As regras ficam **dentro das entidades**, e não espalhadas pelos services:

| Classe | Responsabilidade |
|---|---|
| `Livro` | Só muda para `EMPRESTADO` por meio de um empréstimo; enquanto emprestado, categoria e status ficam travados. |
| `Emprestimo` | Calcula prazo, dias de atraso e multa; controla renovação e devolução (que gera a `Multa`). |
| `Multa` | Nasce `PENDENTE` e só pode ser paga uma vez. |
| `RegrasEmprestimo` | Lista os impedimentos para um novo empréstimo (usada na retirada e na tela de situação). |
| `CategoriaLivro` | Enum com prazo, multa diária e se a categoria permite renovação. |

Os services só buscam os dados, chamam o domínio e salvam o resultado. As entidades não têm setters públicos: o estado muda apenas pelos métodos que aplicam as regras.

## Regras de negócio

### Prazos e multas

| Categoria | Prazo | Multa por dia de atraso | Renovável |
|---|---|---|---|
| COMUM | 14 dias | R$ 0,50 | sim |
| DIDATICO | 7 dias | R$ 1,00 | sim |
| RARO | 3 dias | R$ 3,00 | não |

- Data prevista = data de retirada + prazo da categoria. Devolver no dia previsto não gera multa.
- Multa = dias de atraso × valor diário, limitada a 30 dias de atraso.
- Na devolução com atraso é gerada uma multa `PENDENTE`, que é quitada pelo `PATCH /multas/{id}/pagar`.

### Empréstimo

Um usuário só pode pegar um livro se:

1. estiver ativo;
2. não tiver multa pendente;
3. não tiver livro com devolução em atraso;
4. tiver menos de 3 empréstimos em aberto;
5. e o livro estiver `DISPONIVEL`.

Quando alguma regra do usuário falha, a resposta (422) traz todos os motivos de uma vez.

### Renovação

- Uma renovação por empréstimo, estendendo o prazo por mais um período da categoria.
- Não é permitida para livros RARO, para empréstimos atrasados nem para usuários com multa pendente.

### Outras regras

- **ISBN** único, com 10 ou 13 dígitos. Não pode ser alterado depois do cadastro.
- **E-mail** único sem diferenciar maiúsculas de minúsculas (é gravado em minúsculas).
- **Remover livro**: só se ele nunca foi emprestado. Com histórico, a saída é mudar o status para `INATIVO`.
- **Inativar usuário**: só se ele não tiver livros em mãos.
- **Concorrência**: o `Livro` tem `@Version`. Se duas requisições tentarem emprestar o mesmo livro ao mesmo tempo, a segunda recebe 409 em vez de gerar dois empréstimos.
- **"Hoje"** é calculado no fuso `America/Sao_Paulo` (configurável em `app.fuso-horario`), por meio de um `Clock` injetado.

## Como executar

Pré-requisitos: **Java 17+** e **Node 22+**. O Docker é opcional.

### 1. API

**Opção A — com PostgreSQL (Docker)**

```bash
docker compose up -d
```

```bash
cd back
./mvnw spring-boot:run
```

**Opção B — sem Docker (H2 em memória)**

```bash
cd back
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Nos dois casos o Flyway cria as tabelas e os dados iniciais na subida. A API fica em `http://localhost:8080`.

Para zerar o banco do Docker e voltar aos dados iniciais:

```bash
docker compose down -v
```

A conexão pode ser trocada pelas variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`.

### 2. Front

```bash
cd front
npm install
npm start
```

O front fica em `http://localhost:4200`.

### 3. Testes

```bash
cd back
./mvnw test
```

- `domain/*Test`: testes unitários das regras (prazo, multa, renovação, devolução, impedimentos), com datas fixas.
- `api/BibliotecaApiTest`: testes de integração que sobem a aplicação com H2, aplicam as migrations e chamam a API.

### 4. Postman

Importe `docs/postman/lemais.postman_collection.json`. As pastas **Livros → Usuários → Empréstimos → Multas** rodam em ordem e cada requisição testa o status esperado. Use um banco recém-criado, pois alguns cenários usam os dados iniciais.

Pelo terminal, com o Postman CLI:

```bash
postman collection run docs/postman/lemais.postman_collection.json
```

## Dados iniciais

As datas são relativas ao dia em que o banco é criado, então os cenários de atraso e multa sempre existem.

| Usuário | Cenário |
|---|---|
| Ana Souza (`ana@email.com`) | Ativa, sem pendências |
| Carlos Lima (`carlos@email.com`) | Com "Os Lusíadas" (RARO) **7 dias atrasado** (R$ 21,00 de multa prevista) |
| Beatriz Rocha (`beatriz@email.com`) | **Inativa** |
| Daniel Alves (`daniel@email.com`) | Devolveu "Dom Casmurro" com atraso e tem **multa pendente** de R$ 2,00 |

| Livro | Categoria | Status |
|---|---|---|
| Dom Casmurro | COMUM | DISPONIVEL |
| O Pequeno Príncipe | COMUM | DISPONIVEL |
| Fundamentos de Matemática Elementar | DIDATICO | DISPONIVEL |
| Os Lusíadas - Edição de 1880 | RARO | EMPRESTADO |
| Memórias Póstumas de Brás Cubas | COMUM | INATIVO |

## Rotas

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/livros` | Cadastrar livro | 201 |
| GET | `/livros?titulo=&isbn=&status=&categoria=` | Listar/buscar livros (filtros opcionais) | 200 |
| GET | `/livros/{id}` | Detalhar livro | 200 |
| PUT | `/livros/{id}` | Alterar livro | 200 |
| DELETE | `/livros/{id}` | Remover livro | 204 |
| POST | `/usuarios` | Cadastrar usuário | 201 |
| GET | `/usuarios` | Listar usuários | 200 |
| GET | `/usuarios/{id}` | Detalhar usuário | 200 |
| GET | `/usuarios/{id}/situacao` | Empréstimos em aberto, multas e impedimentos | 200 |
| PATCH | `/usuarios/{id}/ativar` | Ativar usuário | 200 |
| PATCH | `/usuarios/{id}/inativar` | Inativar usuário | 200 |
| POST | `/emprestimos` | Emprestar livro (`{ "livroId", "usuarioId" }`) | 201 |
| GET | `/emprestimos?status=` | Listar empréstimos | 200 |
| PATCH | `/emprestimos/{id}/renovar` | Renovar empréstimo | 200 |
| PATCH | `/emprestimos/{id}/devolver` | Devolver livro | 200 |
| GET | `/multas?status=&usuarioId=` | Listar multas | 200 |
| PATCH | `/multas/{id}/pagar` | Registrar pagamento | 200 |

### Erros

Todo erro devolve `{ "mensagem": "..." }`.

| Código | Quando |
|---|---|
| 400 | Campo obrigatório faltando ou valor inválido (ex.: categoria que não existe, ISBN fora do formato) |
| 404 | Livro, usuário, empréstimo ou multa não encontrado |
| 409 | ISBN ou e-mail já cadastrado, ou o mesmo registro alterado por duas operações ao mesmo tempo |
| 422 | Regra de negócio não atendida (ex.: livro indisponível, usuário com multa pendente) |

## Estrutura

```text
biblioteca-lemais/
├── back/                         # API Spring Boot
│   └── src/main/
│       ├── java/br/com/lemais/
│       │   ├── config/           # Clock e CORS
│       │   ├── controller/       # Rotas + DTOs de entrada (request) e saída (response)
│       │   ├── domain/           # Entidades, enums e regras de negócio
│       │   ├── exception/        # Exceções da aplicação (404, 409, 422)
│       │   ├── handler/          # Converte exceções em respostas HTTP
│       │   ├── mapper/           # Entidade -> DTO
│       │   ├── repository/       # Spring Data JPA
│       │   └── service/          # Casos de uso (orquestram domínio e repositórios)
│       └── resources/db/migration/  # Scripts do Flyway
├── front/                        # Angular
├── docs/postman/                 # Collection do Postman
├── .github/workflows/ci.yml      # Testes da API e build do front
└── docker-compose.yaml           # PostgreSQL
```

## Decisões de projeto

1. **Relacionamentos JPA com `LAZY` + `JOIN FETCH`**: as listagens trazem livro e usuário na mesma consulta, sem o problema de N+1.
2. **Flyway + `ddl-auto: validate`**: o schema é versionado em SQL e o Hibernate só confere se as entidades batem com o banco. Chaves estrangeiras, `UNIQUE` e `CHECK` garantem a integridade também no banco.
3. **Multa como entidade**: em vez de só um valor no empréstimo, a multa tem ciclo de vida próprio (pendente → paga), o que permite bloquear novos empréstimos enquanto houver dívida.
4. **Situação calculada, não gravada**: `EM_DIA`/`EM_ATRASO` depende da data de hoje, então é calculada a cada consulta. Para empréstimos concluídos, indica se a devolução foi feita com atraso.
5. **Datas como parâmetro no domínio**: os métodos recebem `hoje`, o que deixa as regras testáveis sem depender do relógio.
6. **422 para regras de negócio**: diferencia "requisição mal formada" (400) de "requisição válida que a regra não permite" (422).
7. **Records nos DTOs**: requests e responses são imutáveis e sem código repetitivo.
