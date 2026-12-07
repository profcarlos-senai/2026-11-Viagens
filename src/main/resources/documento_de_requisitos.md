# Documento de Requisitos — API CRUD de Agendamento de Viagens

**Versão:** 1.2 (Sem Autenticação)
**Stack alvo:** Java 25+, Spring Boot 4.x, Spring Data JPA, Bean Validation, banco H2
**Escopo:** API REST aberta para cadastro e consulta de unidades, funcionários, carros, viagens, caronas e etapas, com todas as regras de negócio implementadas na camada de serviços.

---

## 1. Visão geral

O sistema controla o agendamento de viagens de uma organização com várias unidades. Cada viagem tem um motorista (funcionário), um carro, zero ou mais caronas (funcionários que viajam junto) e zero ou mais etapas (paradas intermediárias).

O banco H2 contém **apenas estrutura e integridade referencial** (PK, FK, `UNIQUE`, `NOT NULL`). Toda validação de regra de negócio é responsabilidade da API (camada de serviços), conforme a seção 6.

### 1.1 Fora de escopo

- Controle de acesso, autenticação e autorização de usuários.
- Interface gráfica.
- Cálculo de custos, quilometragem ou rotas.

---

## 2. Arquitetura

### 2.1 Camadas

| Camada | Responsabilidade |
|---|---|
| `controller` | Recebe HTTP, valida o formato do JSON (Bean Validation), delega ao serviço, devolve DTOs e status HTTP. Sem regra de negócio. |
| `service` | Implementa todas as regras de negócio (seção 6), controla transações (`@Transactional`) e lança exceções de domínio. |
| `repository` | Interfaces Spring Data JPA. Consultas customizadas (ex.: detecção de sobreposição) ficam aqui. |
| `domain` / `entity` | Entidades JPA mapeadas para as tabelas da seção 3. |
| `dto` | Objetos de entrada (`Request`) e saída (`Response`). Entidades **nunca** são expostas diretamente. |
| `exception` | Exceções de domínio e `@RestControllerAdvice` que as converte em respostas HTTP (seção 5.4). |

### 2.2 Convenções gerais

- Base path: `/api/v1`.
- Formato: JSON, `UTF-8`.
- Datas/horas: ISO-8601 com offset, por exemplo `2026-01-12T08:30:00-03:00`. Tipo Java: `OffsetDateTime`.
- Nomes de campos no JSON em `camelCase`.
- Identificadores: inteiros gerados pelo banco (`IDENTITY`).
- Listagens paginadas com `page`, `size` e `sort` (padrão do Spring Data `Pageable`; tamanho padrão 20).
- Documentação OpenAPI/Swagger UI gerada (`springdoc-openapi`) em `/swagger-ui.html`.
- Acesso aberto: todas as rotas são públicas e não exigem credenciais.

---

## 3. Modelo de dados

O banco é criado por `schema.sql` e populado por `data.sql`. Resumo das tabelas:

### 3.1 `unidades`

| Coluna | Tipo | Restrições no banco |
|---|---|---|
| id | INTEGER | PK, identity |
| cidade | VARCHAR(100) | NOT NULL |
| uf | CHAR(2) | NOT NULL |
| | | UNIQUE (cidade, uf) |

### 3.2 `funcionarios`

| Coluna | Tipo | Restrições no banco |
|---|---|---|
| id | INTEGER | PK, identity |
| cpf | CHAR(11) | NOT NULL, UNIQUE |
| nome | VARCHAR(150) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE |
| fone | VARCHAR(20) | opcional |
| id_unidade | INTEGER | NOT NULL, FK → unidades |

### 3.3 `carros`

| Coluna | Tipo | Restrições no banco |
|---|---|---|
| id | INTEGER | PK, identity |
| placa | VARCHAR(8) | NOT NULL, UNIQUE |
| fabricante | VARCHAR(60) | NOT NULL |
| modelo | VARCHAR(60) | NOT NULL |
| ano | SMALLINT | NOT NULL |
| combustivel | VARCHAR(20) | NOT NULL |
| id_unidade | INTEGER | NOT NULL, FK → unidades |

### 3.4 `viagens`

| Coluna | Tipo | Restrições no banco |
|---|---|---|
| id | INTEGER | PK, identity |
| motivo | VARCHAR(255) | NOT NULL |
| local | VARCHAR(150) | NOT NULL |
| data_inicio | TIMESTAMP WITH TIME ZONE | NOT NULL |
| data_retorno | TIMESTAMP WITH TIME ZONE | NOT NULL |
| cidade_destino | VARCHAR(100) | NOT NULL |
| uf_destino | CHAR(2) | NOT NULL |
| id_motorista | INTEGER | NOT NULL, FK → funcionarios |
| id_carro | INTEGER | NOT NULL, FK → carros |

### 3.5 `caronas`

| Coluna | Tipo | Restrições no banco |
|---|---|---|
| id | INTEGER | PK, identity |
| id_viagem | INTEGER | NOT NULL, FK → viagens, `ON DELETE CASCADE` |
| id_funcionario | INTEGER | NOT NULL, FK → funcionarios |
| | | UNIQUE (id_viagem, id_funcionario) |

### 3.6 `etapas`

| Coluna | Tipo | Restrições no banco |
|---|---|---|
| id | INTEGER | PK, identity |
| viagem_id | INTEGER | NOT NULL, FK → viagens, `ON DELETE CASCADE` |
| data_chegada | TIMESTAMP WITH TIME ZONE | NOT NULL |
| data_saida | TIMESTAMP WITH TIME ZONE | NOT NULL |
| motivo | VARCHAR(255) | NOT NULL |
| local | VARCHAR(150) | NOT NULL |
| cidade | VARCHAR(100) | NOT NULL |
| uf | CHAR(2) | NOT NULL |

### 3.7 Relacionamentos

```
unidades 1 ──< funcionarios
unidades 1 ──< carros
funcionarios 1 ──< viagens (como motorista)
carros 1 ──< viagens
viagens 1 ──< caronas >── 1 funcionarios
viagens 1 ──< etapas
```

---

## 4. Requisitos funcionais

### 4.1 Unidades

| ID | Requisito |
|---|---|
| RF-UN-01 | Cadastrar unidade (cidade, uf). |
| RF-UN-02 | Listar unidades (paginado), com filtro opcional por `uf`. |
| RF-UN-03 | Consultar unidade por id. |
| RF-UN-04 | Atualizar unidade. |
| RF-UN-05 | Excluir unidade. |

### 4.2 Funcionários

| ID | Requisito |
|---|---|
| RF-FU-01 | Cadastrar funcionário (cpf, nome, email, fone opcional, idUnidade). |
| RF-FU-02 | Listar funcionários (paginado), com filtros opcionais por `idUnidade` e por trecho de `nome` (sem diferenciar maiúsculas). |
| RF-FU-03 | Consultar funcionário por id. |
| RF-FU-04 | Atualizar funcionário. |
| RF-FU-05 | Excluir funcionário. |

### 4.3 Carros

| ID | Requisito |
|---|---|
| RF-CA-01 | Cadastrar carro (placa, fabricante, modelo, ano, combustivel, idUnidade). |
| RF-CA-02 | Listar carros (paginado), com filtros opcionais por `idUnidade` e `combustivel`. |
| RF-CA-03 | Consultar carro por id. |
| RF-CA-04 | Atualizar carro. |
| RF-CA-05 | Excluir carro. |
| RF-CA-06 | Listar carros disponíveis em um período (`inicio`, `fim`), ou seja, sem viagem sobreposta ao intervalo informado. |

### 4.4 Viagens

| ID | Requisito |
|---|---|
| RF-VI-01 | Cadastrar viagem (motivo, local, dataInicio, dataRetorno, cidadeDestino, ufDestino, idMotorista, idCarro). |
| RF-VI-02 | Listar viagens (paginado), com filtros opcionais por `idMotorista`, `idCarro`, `idUnidade` (unidade do motorista) e período (`de`, `ate`). |
| RF-VI-03 | Consultar viagem por id. |
| RF-VI-04 | Consultar **viagem completa** por id: viagem com motorista, carro, caronas (ordenadas por nome) e etapas (ordenadas por data de chegada) em uma única resposta. |
| RF-VI-05 | Atualizar viagem. |
| RF-VI-06 | Excluir viagem (remove em cascata suas caronas e etapas). |

### 4.5 Caronas (subrecurso de viagem)

| ID | Requisito |
|---|---|
| RF-CR-01 | Adicionar carona a uma viagem (idFuncionario). |
| RF-CR-02 | Listar caronas de uma viagem. |
| RF-CR-03 | Remover carona de uma viagem. |

Caronas não são atualizadas: para trocar o funcionário, remove-se e adiciona-se outro.

### 4.6 Etapas (subrecurso de viagem)

| ID | Requisito |
|---|---|
| RF-ET-01 | Cadastrar etapa em uma viagem (dataChegada, dataSaida, motivo, local, cidade, uf). |
| RF-ET-02 | Listar etapas de uma viagem, ordenadas por data de chegada. |
| RF-ET-03 | Consultar etapa por id. |
| RF-ET-04 | Atualizar etapa. |
| RF-ET-05 | Excluir etapa. |

---

## 5. Contrato da API

### 5.1 Endpoints

| Recurso | Método | Caminho | Sucesso |
|---|---|---|---|
| Unidades | POST | `/api/v1/unidades` | 201 + `Location` |
| | GET | `/api/v1/unidades` | 200 |
| | GET | `/api/v1/unidades/{id}` | 200 |
| | PUT | `/api/v1/unidades/{id}` | 200 |
| | DELETE | `/api/v1/unidades/{id}` | 204 |
| Funcionários | POST | `/api/v1/funcionarios` | 201 + `Location` |
| | GET | `/api/v1/funcionarios` | 200 |
| | GET | `/api/v1/funcionarios/{id}` | 200 |
| | PUT | `/api/v1/funcionarios/{id}` | 200 |
| | DELETE | `/api/v1/funcionarios/{id}` | 204 |
| Carros | POST | `/api/v1/carros` | 201 + `Location` |
| | GET | `/api/v1/carros` | 200 |
| | GET | `/api/v1/carros/disponiveis?inicio=&fim=` | 200 |
| | GET | `/api/v1/carros/{id}` | 200 |
| | PUT | `/api/v1/carros/{id}` | 200 |
| | DELETE | `/api/v1/carros/{id}` | 204 |
| Viagens | POST | `/api/v1/viagens` | 201 + `Location` |
| | GET | `/api/v1/viagens` | 200 |
| | GET | `/api/v1/viagens/{id}` | 200 |
| | GET | `/api/v1/viagens/{id}/completa` | 200 |
| | PUT | `/api/v1/viagens/{id}` | 200 |
| | DELETE | `/api/v1/viagens/{id}` | 204 |
| Caronas | POST | `/api/v1/viagens/{idViagem}/caronas` | 201 |
| | GET | `/api/v1/viagens/{idViagem}/caronas` | 200 |
| | DELETE | `/api/v1/viagens/{idViagem}/caronas/{idCarona}` | 204 |
| Etapas | POST | `/api/v1/viagens/{idViagem}/etapas` | 201 + `Location` |
| | GET | `/api/v1/viagens/{idViagem}/etapas` | 200 |
| | GET | `/api/v1/viagens/{idViagem}/etapas/{id}` | 200 |
| | PUT | `/api/v1/viagens/{idViagem}/etapas/{id}` | 200 |
| | DELETE | `/api/v1/viagens/{idViagem}/etapas/{id}` | 204 |

`PUT` substitui o recurso inteiro (todos os campos do corpo são obrigatórios, exceto os opcionais do modelo).

### 5.2 Exemplos de corpo

**Criar viagem** — `POST /api/v1/viagens`

```json
{
  "motivo": "Treinamento de instrutores",
  "local": "Empresa parceira",
  "dataInicio": "2026-01-12T08:30:00-03:00",
  "dataRetorno": "2026-01-14T19:00:00-03:00",
  "cidadeDestino": "Guarapuava",
  "ufDestino": "PR",
  "idMotorista": 1,
  "idCarro": 2
}
```

**Viagem completa** — `GET /api/v1/viagens/{id}/completa`

```json
{
  "id": 1,
  "motivo": "Treinamento de instrutores",
  "local": "Empresa parceira",
  "dataInicio": "2026-01-12T08:30:00-03:00",
  "dataRetorno": "2026-01-14T19:00:00-03:00",
  "destino": { "cidade": "Guarapuava", "uf": "PR" },
  "motorista": { "id": 1, "nome": "Carlos Eduardo Menezes", "email": "carlos.menezes@exemplo.com.br", "fone": "(46) 99755-7017" },
  "carro": { "id": 2, "placa": "YHV1F88", "fabricante": "Volkswagen", "modelo": "Polo", "ano": 2024, "combustivel": "flex" },
  "caronas": [
    { "id": 2, "nome": "Fernanda Lima Rocha", "email": "fernanda.rocha@exemplo.com.br", "fone": "(46) 98468-4381" }
  ],
  "etapas": [
    {
      "id": 1,
      "dataChegada": "2026-01-12T10:30:00-03:00",
      "dataSaida": "2026-01-12T11:30:00-03:00",
      "motivo": "Parada para almoço e descanso",
      "local": "Escritório parceiro",
      "cidade": "Irati",
      "uf": "PR"
    }
  ]
}
```

### 5.3 Códigos de status

| Status | Quando |
|---|---|
| 200 / 201 / 204 | Sucesso conforme a tabela 5.1. |
| 400 | Corpo ou parâmetros inválidos: campo obrigatório ausente, formato errado (CPF, e-mail, UF, data), tamanho excedido, enum inválido. |
| 404 | Recurso solicitado não existe, ou referência a recurso inexistente no caminho (`idViagem`). |
| 409 | Conflito com o estado atual: valor duplicado, sobreposição de agenda, exclusão de registro que possui dependências. |
| 422 | Violação de regra de negócio sobre dados bem formados (ex.: retorno antes do início, etapa fora do período da viagem). |

Referência a um id inexistente **dentro do corpo** (ex.: `idMotorista` que não existe) retorna **422**; recurso inexistente **no caminho** retorna **404**.

### 5.4 Formato de erro

Usar `ProblemDetail` (RFC 7807, nativo no Spring 6) com um campo extra `codigo` para a regra violada:

```json
{
  "type": "about:blank",
  "title": "Conflito de agenda",
  "status": 409,
  "detail": "O carro 2 já está reservado entre 2026-01-12T08:30-03:00 e 2026-01-14T19:00-03:00.",
  "instance": "/api/v1/viagens",
  "codigo": "RN-VI-03"
}
```

Para erros de validação de campos (400), incluir `erros`: lista de `{ "campo": "cpf", "mensagem": "deve conter 11 dígitos" }`.

---

## 6. Regras de negócio

Todas as regras abaixo são verificadas na camada de serviços **antes** de gravar. O `codigo` correspondente é devolvido no erro.

### 6.1 Convenção para intervalos

Intervalos de tempo são **fechados nas duas pontas**. Dois intervalos se sobrepõem quando `inicioA <= fimB` **e** `inicioB <= fimA`. Portanto, uma viagem que termina às 18:00 e outra que começa às 18:00 **conflitam**.

### 6.2 Unidades

| Código | Regra | Status |
|---|---|---|
| RN-UN-01 | `cidade` é obrigatória (máx. 100 caracteres) e `uf` tem exatamente 2 letras. | 400 |
| RN-UN-02 | A `uf` é normalizada para maiúsculas antes de gravar. | — |
| RN-UN-03 | Não pode existir outra unidade com a mesma combinação (`cidade`, `uf`), ignorando diferença de maiúsculas na cidade. | 409 |
| RN-UN-04 | Não é possível excluir unidade que possua funcionários ou carros. | 409 |

### 6.3 Funcionários

| Código | Regra | Status |
|---|---|---|
| RN-FU-01 | `cpf` deve ter exatamente 11 dígitos numéricos (aceitar entrada com pontuação e armazenar só os dígitos). | 400 |
| RN-FU-02 | `email` deve ter formato válido. | 400 |
| RN-FU-03 | `cpf` e `email` são únicos (`email` comparado sem diferenciar maiúsculas). | 409 |
| RN-FU-04 | `idUnidade` deve referenciar uma unidade existente. | 422 |
| RN-FU-05 | Não é possível excluir funcionário que seja motorista ou carona em alguma viagem. | 409 |

### 6.4 Carros

| Código | Regra | Status |
|---|---|---|
| RN-CA-01 | `ano` deve estar entre 1990 e 2100. | 400 |
| RN-CA-02 | `combustivel` deve ser um de: `gasolina`, `etanol`, `flex`, `diesel`, `eletrico`, `hibrido` (modelar como `enum`). | 400 |
| RN-CA-03 | `placa` é única (normalizada para maiúsculas, sem espaços). | 409 |
| RN-CA-04 | `idUnidade` deve referenciar uma unidade existente. | 422 |
| RN-CA-05 | Não é possível excluir carro que esteja em alguma viagem. | 409 |

### 6.5 Viagens

| Código | Regra | Status |
|---|---|---|
| RN-VI-01 | `dataRetorno` deve ser maior ou igual a `dataInicio`. | 422 |
| RN-VI-02 | `idMotorista` e `idCarro` devem referenciar registros existentes. | 422 |
| RN-VI-03 | **Carro sem sobreposição:** o mesmo carro não pode estar em duas viagens cujos intervalos se sobreponham (6.1). Na atualização, a própria viagem é ignorada na comparação. | 409 |
| RN-VI-04 | **Motorista sem sobreposição:** o mesmo motorista não pode dirigir duas viagens cujos intervalos se sobreponham. Na atualização, a própria viagem é ignorada. | 409 |
| RN-VI-05 | `ufDestino` tem 2 letras e é normalizada para maiúsculas. | 400 |
| RN-VI-06 | Ao alterar `dataInicio` ou `dataRetorno`, nenhuma etapa existente pode ficar fora do novo período. | 422 |
| RN-VI-07 | O motorista não pode constar como carona na mesma viagem. Se `idMotorista` for alterado para um funcionário que já é carona dela, a alteração é rejeitada. | 422 |
| RN-VI-08 | Ao alterar `dataInicio` ou `dataRetorno`, nenhuma carona da viagem pode passar a conflitar com outra viagem em que o mesmo funcionário já seja carona (ver RN-CR-04). | 409 |

### 6.6 Caronas

| Código | Regra | Status |
|---|---|---|
| RN-CR-01 | `idFuncionario` deve referenciar funcionário existente. | 422 |
| RN-CR-02 | O mesmo funcionário não pode ser adicionado duas vezes à mesma viagem. | 409 |
| RN-CR-03 | O motorista da viagem não pode ser adicionado como carona (ver RN-VI-07). | 422 |
| RN-CR-04 | Um funcionário não pode ser carona em duas viagens cujos intervalos se sobreponham (6.1). A comparação ignora a própria viagem. | 409 |
| RN-CR-05 | Um funcionário não pode ser motorista e carona em viagens cujos intervalos se sobreponham (6.1). A comparação ignora a própria viagem. | 409 |

### 6.7 Etapas

| Código | Regra | Status |
|---|---|---|
| RN-ET-01 | `dataSaida` deve ser maior ou igual a `dataChegada`. | 422 |
| RN-ET-02 | A etapa deve estar contida no período da viagem: `dataChegada >= viagem.dataInicio` e `dataSaida <= viagem.dataRetorno`. | 422 |
| RN-ET-03 | Etapas da mesma viagem não podem se sobrepor no tempo (6.1). Na atualização, a própria etapa é ignorada. | 409 |
| RN-ET-04 | `uf` tem 2 letras e é normalizada para maiúsculas. | 400 |
| RN-ET-05 | A viagem informada no caminho deve existir. | 404 |

### 6.8 Exclusões e integridade

| Código | Regra |
|---|---|
| RN-EX-01 | Excluir uma viagem remove em cascata suas caronas e etapas (comportamento do banco). |
| RN-EX-02 | A API verifica as dependências **antes** de excluir unidade, funcionário ou carro e devolve 409 com mensagem clara, em vez de deixar a violação de FK do banco estourar como erro 500. |
| RN-EX-03 | Como proteção adicional, `DataIntegrityViolationException` é tratada no `@RestControllerAdvice` e convertida em 409 (cobre corrida entre requisições simultâneas). |

---

## 7. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF-01 | Toda operação de escrita que envolve verificação + gravação (ex.: checar sobreposição e inserir viagem) executa em **uma única transação** (`@Transactional`). |
| RNF-02 | Nenhuma entidade JPA é retornada pelos controllers; usar DTOs. |
| RNF-03 | Nenhum erro deve resultar em 500 por causa de dados do cliente. Todo cenário de 4xx previsto neste documento é tratado de forma explícita. |
| RNF-04 | Consultas de listagem não podem causar N+1 (usar `JOIN FETCH` ou `@EntityGraph`, em especial em `viagens/{id}/completa`). |
| RNF-05 | A API inicia com o H2 em memória (`jdbc:h2:mem:viagens`) e carrega `schema.sql` + `data.sql` na subida. Console H2 habilitado em `/h2-console`. |
| RNF-06 | Cobertura mínima de testes: 100% das regras da seção 6 com testes unitários da camada de serviço. |
| RNF-07 | Fuso horário: a API aceita e devolve datas com offset; internamente nada é convertido para o fuso do servidor. |
| RNF-08 | Código e mensagens de erro em português. |

### 7.1 Configuração sugerida (`application.properties`)

```properties
spring.datasource.url=jdbc:h2:mem:viagens;DB_CLOSE_DELAY=-1
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=none
spring.sql.init.mode=always
spring.jpa.open-in-view=false

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### 7.2 Dependências

`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `h2`, `springdoc-openapi-starter-webmvc-ui`, `spring-boot-starter-test`.

---

## 8. Dados iniciais

O `data.sql` carrega 6 unidades, 30 funcionários (5 por unidade), 12 carros (2 por unidade), 19 viagens, 28 caronas e 25 etapas. Todos os dados são fictícios. As viagens usam ids de 1 a 19 e o contador é reiniciado em 20 para novos cadastros.

---

## 9. Critérios de aceitação (cenários principais)

Cada cenário abaixo deve virar pelo menos um teste automatizado.

| # | Dado | Quando | Então |
|---|---|---|---|
| CA-01 | Unidade Curitiba/PR existente | `POST /api/v1/unidades` com `curitiba`/`pr` | 409, código RN-UN-03 |
| CA-02 | Nenhum funcionário com o CPF | `POST /api/v1/funcionarios` com CPF `123` | 400, erro no campo `cpf` |
| CA-03 | Funcionário com CPF `30802300278` existente | `POST /api/v1/funcionarios` com o mesmo CPF | 409, código RN-FU-03 |
| CA-04 | Carro sem combustível válido | `POST /api/v1/carros` com `combustivel: "agua"` | 400 |
| CA-05 | Viagem 1 do carro 2 de 12/01 08:30 a 14/01 19:00 | `POST /api/v1/viagens` com o carro 2 de 13/01 a 15/01 | 409, código RN-VI-03 |
| CA-06 | Mesma viagem 1, motorista 1 | `POST /api/v1/viagens` com motorista 1 e carro diferente, em período sobreposto | 409, código RN-VI-04 |
| CA-07 | Viagem que termina às 18:00 | Nova viagem do mesmo carro começando às 18:00 | 409 (intervalos fechados) |
| CA-08 | — | `POST /api/v1/viagens` com `dataRetorno` anterior a `dataInicio` | 422, código RN-VI-01 |
| CA-09 | Viagem 3 com etapas | `PUT /api/v1/viagens/3` encurtando o período e deixando etapa de fora | 422, código RN-VI-06 |
| CA-10 | Viagem 1 | `POST /api/v1/viagens/1/etapas` com chegada antes do início da viagem | 422, código RN-ET-02 |
| CA-11 | Etapa 12:30–13:30 na viagem 13 | Nova etapa 13:00–14:00 na mesma viagem | 409, código RN-ET-03 |
| CA-12 | Viagem 1 com motorista 1 | `POST /api/v1/viagens/1/caronas` com `idFuncionario: 1` | 422, código RN-CR-03 |
| CA-13 | Funcionário 2 já é carona da viagem 1 | Adicionar o funcionário 2 novamente | 409, código RN-CR-02 |
| CA-14 | Viagem 1 com caronas e etapas | `DELETE /api/v1/viagens/1` | 204; caronas e etapas dela deixam de existir |
| CA-15 | Funcionário motorista de alguma viagem | `DELETE /api/v1/funcionarios/{id}` | 409, código RN-FU-05 |
| CA-16 | Unidade com funcionários | `DELETE /api/v1/unidades/{id}` | 409, código RN-UN-04 |
| CA-17 | Viagem 1 | `GET /api/v1/viagens/1/completa` | 200 com motorista, carro, caronas ordenadas por nome e etapas ordenadas por chegada |
| CA-18 | Viagem inexistente | `GET /api/v1/viagens/9999/completa` | 404 |
| CA-19 | Carros com e sem viagem em um período | `GET /api/v1/carros/disponiveis?inicio=&fim=` | Lista apenas carros sem viagem sobreposta |
| CA-20 | `PUT` de uma viagem sem alterar datas nem carro | `PUT /api/v1/viagens/{id}` | 200; a própria viagem não conta como conflito |
| CA-21 | Funcionário 2 é carona da viagem 1 (12/01 a 14/01) | Adicioná-lo como carona de outra viagem em 13/01 | 409, código RN-CR-04 |
| CA-22 | Funcionário 2 é carona da viagem 1 e de outra viagem em período vizinho | `PUT` da viagem vizinha ampliando o período até sobrepor a viagem 1 | 409, código RN-VI-08 |
| CA-23 | Carro da unidade Pato Branco e motorista de Curitiba, sem conflito de agenda | `POST /api/v1/viagens` | 201 (unidades diferentes são aceitas) |

---

## 10. Decisões tomadas

1. **Carona em viagens simultâneas:** não é permitido (RN-CR-04, RN-CR-05 e RN-VI-08).
2. **Exclusão:** física, sem campo de exclusão lógica.
3. **Acesso à API:** aberto, sem autenticação, perfis de acesso ou gerenciamento de usuários.