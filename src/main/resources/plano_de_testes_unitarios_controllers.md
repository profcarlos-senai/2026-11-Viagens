# Plano de Testes Unitários — Controllers (`@WebMvcTest`)

Este plano foca exclusivamente em **testes de camada web (`@WebMvcTest`)** para os controllers REST da API de Agendamento de Viagens (versão sem autenticação), validando roteamento, serialização/desserialização JSON (incluindo `OffsetDateTime` e `camelCase`), validação de entrada (Bean Validation), códigos HTTP, cabeçalho `Location`, paginação e o mapeamento de exceções de domínio no `@RestControllerAdvice` (`ProblemDetail`).

---

## 1. Estratégia e Ferramentas

* **Anotação principal:** `@WebMvcTest(<Controller>.class)` — sobe apenas o contexto web (controllers, `ControllerAdvice`, conversores Jackson), mantendo os serviços isolados.
* **Mocking:** `@MockitoBean` (Spring Boot 3.4+/4.x) para simular as interfaces/classes da camada `service`.
* **Cliente HTTP:** `MockMvc` injetado automaticamente para simular requisições e validar status, cabeçalhos e JSON (`jsonPath`).
* **Foco do teste:** Não testar regras de negócio (como sobreposição de datas) dentro do controller; testar se o controller valida o formato do payload (`400`), repassa corretamente os argumentos ao service, formata a resposta (`200`/`201`/`204`) e traduz exceções lançadas pelo service (`404`, `409`, `422`) via `@RestControllerAdvice`.

---

## 2. Casos de Teste Transversais (`@RestControllerAdvice` e Convenções)

Antes ou em paralelo aos controllers específicos, garantir cobertura dos comportamentos globais:

* **Serialização de Datas (`OffsetDateTime`):** Validar que requisições aceitam ISO-8601 com offset (ex.: `2026-01-12T08:30:00-03:00`) e devolvem no mesmo formato sem alteração de fuso.
* **Erro de Bean Validation (`400`):** Quando um `@Valid` falha, verificar se o retorno segue RFC 7807 (`ProblemDetail`) contendo `status: 400` e a lista `erros` com `{ "campo": "...", "mensagem": "..." }`.
* **JSON malformado / Tipo inválido (`400`):** Enviar enum inexistente (ex.: `combustivel: "agua"`) ou data malformada e validar retorno `400` sem expor stack trace (`500`).
* **Exceções de Domínio (`404`, `409`, `422`):** Simular o service lançando exceções de negócio (ex.: `RecursoNaoEncontradoException`, `ConflitoException`, `RegraNegocioException`) e validar o `status` HTTP e o campo customizado `codigo` (ex.: `"RN-VI-03"`) no `ProblemDetail`.

---

## 3. Matriz de Testes por Controller

### 3.1 `UnidadeController` (`/api/v1/unidades`)

| Caso de Teste | Método & Rota | Entrada / Mock | Resultado Esperado |
|---|---|---|---|
| Criar unidade válida | `POST /api/v1/unidades` | JSON válido `{ "cidade": "Curitiba", "uf": "PR" }` | `201 Created`, header `Location` contendo `/api/v1/unidades/{id}`, JSON do DTO criado |
| Criar com campos inválidos | `POST /api/v1/unidades` | `cidade` em branco ou `uf` com 3 letras (`"PRR"`) | `400 Bad Request`, lista `erros` apontando `cidade`/`uf`; service **não** é chamado |
| Listar paginado com filtro | `GET /api/v1/unidades?uf=PR&page=0&size=10` | Mock retorna `Page<UnidadeResponse>` | `200 OK`, verifica se `uf="PR"` e `Pageable` chegaram ao service |
| Buscar por ID existente | `GET /api/v1/unidades/1` | Mock retorna DTO | `200 OK` com dados da unidade |
| Buscar por ID inexistente | `GET /api/v1/unidades/99` | Mock lança exceção de não encontrado | `404 Not Found` (`ProblemDetail`) |
| Atualizar unidade | `PUT /api/v1/unidades/1` | JSON completo válido | `200 OK` com DTO atualizado |
| Excluir unidade | `DELETE /api/v1/unidades/1` | Mock executa sem erro | `204 No Content`, corpo vazio |

---

### 3.2 `FuncionarioController` (`/api/v1/funcionarios`)

| Caso de Teste | Método & Rota | Entrada / Mock | Resultado Esperado |
|---|---|---|---|
| Criar funcionário válido | `POST /api/v1/funcionarios` | JSON válido (`cpf`, `nome`, `email`, `idUnidade`, com e sem `fone`) | `201 Created`, header `Location` |
| Validar formatos (CPF e Email) | `POST /api/v1/funcionarios` | CPF curto (`"123"`) ou e-mail inválido (`"email-invalido"`) | `400 Bad Request`, campo `erros` detalhando `cpf` / `email` |
| Listar com filtros | `GET /api/v1/funcionarios?idUnidade=1&nome=carlos` | Mock retorna `Page<FuncionarioResponse>` | `200 OK`, parâmetros repassados ao service |
| Consultar, Atualizar e Excluir | `GET`, `PUT`, `DELETE` em `/api/v1/funcionarios/{id}` | Fluxos nominais | `200 OK`, `200 OK` e `204 No Content` |

---

### 3.3 `CarroController` (`/api/v1/carros`)

| Caso de Teste | Método & Rota | Entrada / Mock | Resultado Esperado |
|---|---|---|---|
| Criar carro válido | `POST /api/v1/carros` | JSON com `ano` entre 1990–2100 e `combustivel` válido (`"flex"`) | `201 Created`, header `Location` |
| Validar ano fora da faixa | `POST /api/v1/carros` | `ano: 1985` ou `ano: 2105` | `400 Bad Request`, erro no campo `ano` |
| Validar enum de combustível | `POST /api/v1/carros` | `combustivel: "agua"` | `400 Bad Request` |
| Listar carros disponíveis | `GET /api/v1/carros/disponiveis?inicio=...&fim=...` | `inicio` e `fim` em ISO-8601 com offset | `200 OK`, valida conversão correta dos query params para `OffsetDateTime` |
| Disponíveis sem parâmetros | `GET /api/v1/carros/disponiveis` | Sem `inicio` ou `fim` | `400 Bad Request` (parâmetros obrigatórios ausentes) |
| CRUD padrão | `GET`, `PUT`, `DELETE` em `/api/v1/carros/{id}` | Fluxos nominais e ID inexistente | `200`, `200`, `204` e `404` |

---

### 3.4 `ViagemController` (`/api/v1/viagens`)

| Caso de Teste | Método & Rota | Entrada / Mock | Resultado Esperado |
|---|---|---|---|
| Criar viagem válida | `POST /api/v1/viagens` | JSON completo com `dataInicio`, `dataRetorno`, `idMotorista`, `idCarro` | `201 Created`, header `Location` |
| Validar campos obrigatórios | `POST /api/v1/viagens` | Payload sem `motivo`, `ufDestino` inválido ou `idCarro` nulo | `400 Bad Request` |
| Listar com múltiplos filtros | `GET /api/v1/viagens?idMotorista=1&idCarro=2&idUnidade=1&de=...&ate=...` | Filtros opcionais na URL | `200 OK`, repasse exato dos filtros e `Pageable` ao service |
| Consultar viagem simples | `GET /api/v1/viagens/1` | Mock retorna DTO resumido | `200 OK` |
| Consultar viagem completa | `GET /api/v1/viagens/1/completa` | Mock retorna DTO aninhado (`destino`, `motorista`, `carro`, `caronas`, `etapas`) | `200 OK`, valida estrutura JSON aninhada conforme contrato 5.2 |
| Consultar completa inexistente | `GET /api/v1/viagens/9999/completa` | Mock lança exceção de não encontrado | `404 Not Found` |
| Conflito ou regra violada no service | `POST` ou `PUT` `/api/v1/viagens` | Mock lança exceção com código `RN-VI-03` (`409`) ou `RN-VI-01` (`422`) | Status HTTP correspondente e `codigo` no JSON de erro |
| Excluir viagem | `DELETE /api/v1/viagens/1` | Mock executa exclusão | `204 No Content` |

---

### 3.5 `CaronaController` (`/api/v1/viagens/{idViagem}/caronas`)

| Caso de Teste | Método & Rota | Entrada / Mock | Resultado Esperado |
|---|---|---|---|
| Adicionar carona | `POST /api/v1/viagens/1/caronas` | `{ "idFuncionario": 2 }` | `201 Created` (sem obrigatoriedade de `Location`, conforme tabela 5.1) |
| Adicionar sem `idFuncionario` | `POST /api/v1/viagens/1/caronas` | `{}` | `400 Bad Request` |
| Listar caronas da viagem | `GET /api/v1/viagens/1/caronas` | Mock retorna lista de caronas | `200 OK` com array JSON |
| Remover carona | `DELETE /api/v1/viagens/1/caronas/2` | `idViagem=1` e `idCarona=2` | `204 No Content` |
| Viagem pai inexistente | `POST` ou `GET` em `/api/v1/viagens/999/caronas` | Mock lança exceção de não encontrado | `404 Not Found` |

---

### 3.6 `EtapaController` (`/api/v1/viagens/{idViagem}/etapas`)

| Caso de Teste | Método & Rota | Entrada / Mock | Resultado Esperado |
|---|---|---|---|
| Cadastrar etapa válida | `POST /api/v1/viagens/1/etapas` | JSON com `dataChegada`, `dataSaida`, `motivo`, `local`, `cidade`, `uf` | `201 Created`, header `Location` contendo `/api/v1/viagens/1/etapas/{id}` |
| Validar campos da etapa | `POST /api/v1/viagens/1/etapas` | `uf` com tamanho errado ou datas ausentes | `400 Bad Request` |
| Listar etapas da viagem | `GET /api/v1/viagens/1/etapas` | Mock retorna lista ordenada | `200 OK` |
| Consultar etapa por ID | `GET /api/v1/viagens/1/etapas/10` | Mock retorna DTO da etapa | `200 OK` |
| Atualizar etapa | `PUT /api/v1/viagens/1/etapas/10` | JSON completo da etapa | `200 OK` |
| Excluir etapa | `DELETE /api/v1/viagens/1/etapas/10` | Mock executa exclusão | `204 No Content` |

---

## 4. Estrutura Recomendada de Pacotes e Nomenclatura

Organize os testes espelhando a estrutura de pacotes do código-fonte em `src/test/java`:

```text
src/test/java/br/com/exemplo/viagens/controller/
├── UnidadeControllerTest.java
├── FuncionarioControllerTest.java
├── CarroControllerTest.java
├── ViagemControllerTest.java
├── CaronaControllerTest.java
└── EtapaControllerTest.java
```

* **Padrão de nome dos métodos de teste:** `deveRetornar<Status>_quando<Cenario>()` (ex.: `deveRetornar201ComLocation_quandoCriarViagemValida()`, `deveRetornar400ComListaDeErros_quandoCpfForInvalido()`).
* **Independência:** Cada classe de teste deve instanciar payloads válidos via métodos auxiliares privados (ou builders/records de teste) para evitar duplicação e facilitar a alteração de um único campo inválido por caso de teste.