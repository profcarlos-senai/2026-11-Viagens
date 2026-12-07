# Aula 02 — Cobertura de testes dos controllers com JaCoCo

## Contexto

Na aula anterior, a turma conheceu o papel do controller e praticou testes da camada web com `@WebMvcTest`, `MockMvc` e `@MockitoBean`. Os testes seguem o padrão Arrange, Act, Assert e verificam contrato HTTP, JSON e chamadas ao serviço mockado.

Nesta aula, vamos usar o JaCoCo para observar quais trechos dos controllers são exercitados e completar os testes dos demais controllers com apoio de IA. O objetivo é chegar a 100% de cobertura dos controllers. Regras de negócio e cobertura dos serviços ficam para outra aula.

## Resultados esperados

Ao final da aula, a turma deverá conseguir:

- explicar o que a cobertura mede e o que ela não garante;
- localizar o JaCoCo como plugin Maven e gerar o relatório HTML;
- ler cobertura por pacote, classe, método e linha;
- usar o relatório para encontrar lacunas e orientar novos testes;
- escrever testes web isolados para cada controller, mantendo os serviços mockados;
- alcançar 100% de cobertura de linha e instrução nas classes de controller.

## Roteiro sugerido para a apresentação

### 1. Retomada: o que um teste de controller verifica

Relembrar a responsabilidade da camada: receber a requisição, validar entrada, delegar ao serviço e produzir resposta HTTP. Relembrar `@WebMvcTest`, `MockMvc`, `@MockitoBean`, stubbing com Mockito e verificações de status, cabeçalhos e JSON.

Reforçar o limite da aula: o serviço é um mock. Estes testes avaliam o contrato da camada web; não provam que regras de negócio ou persistência funcionam.

### 2. O que significa cobertura

Cobertura é uma medida de quais linhas e instruções foram executadas durante a suíte de testes. Ela ajuda a localizar código ainda não exercitado, mas 100% não prova que todos os comportamentos estão corretos. Asserções relevantes e cenários adequados continuam necessários.

### 3. JaCoCo no Maven

Apresentar o `jacoco-maven-plugin` dentro de `<build><plugins>`:

- `prepare-agent` configura a coleta de dados durante a execução dos testes;
- `report`, associado à fase `verify`, transforma esses dados em relatórios legíveis;
- `mvnw clean verify` executa a compilação, os testes e a geração do relatório.

Comando no PowerShell, a partir da raiz do projeto:

```powershell
.\mvnw.cmd clean verify
```

Relatório HTML:

```text
target/site/jacoco/index.html
```

Abrir no navegador pelo PowerShell:

```powershell
Start-Process .\target\site\jacoco\index.html
```

### 4. Leitura do relatório inicial

Começar pela linha do pacote `br.senai.viagens.controller` e abrir cada classe para localizar linhas descobertas. O relatório existente neste projeto mostra `UnidadeController` com 100% de instruções e linhas. Os demais controllers ainda aparecem sem cobertura no relatório atual.

Na apresentação HTML, a visão do pacote controller e o detalhe de `UnidadeController` aparecem como capturas do relatório atual. Os arquivos estão em `aulas/aula02-cobertura-testes/imagens/`.

### 5. Completar os testes com apoio de IA

Usar `UnidadeControllerTest` como referência de estilo. Para cada controller:

1. inspecionar mappings, parâmetros, validações e retornos;
2. enumerar operações e cenários de sucesso relevantes;
3. criar um teste com `@WebMvcTest(Controller.class)` e `MockMvc`;
4. mockar somente o serviço colaborador com `@MockitoBean`;
5. configurar os retornos com Mockito e enviar requisições HTTP simuladas;
6. verificar status, cabeçalhos quando aplicável, corpo JSON e interação com o serviço;
7. incluir entradas inválidas quando houver `@Valid` e parâmetros de requisição que possam falhar na conversão;
8. rodar a suíte e consultar JaCoCo para localizar linhas ainda descobertas;
9. pedir à IA testes adicionais para as linhas descobertas, revisar o código sugerido e repetir.

Prompt de trabalho possível:

> Analise este controller e o teste de `UnidadeController` como referência. Proponha testes de controller com `@WebMvcTest`, `MockMvc` e `@MockitoBean`, cobrindo cada endpoint e as respostas HTTP relevantes. Não teste regras do serviço; mantenha o serviço mockado. Depois de comparar com o relatório JaCoCo, complete os cenários necessários para cobrir as linhas restantes. Explique o propósito de cada cenário.

Controllers a trabalhar:

- `CarroController` — inclui filtros, paginação e consulta de disponibilidade por data;
- `FuncionarioController` — criação, listagem com filtros, busca, atualização e exclusão;
- `EtapaController` — operações aninhadas em uma viagem;
- `CaronaController` — inclusão, listagem e remoção aninhadas em uma viagem;
- `ViagemController` — filtros de listagem, busca simples e completa, atualização e exclusão.

`UnidadeController` serve como exemplo já coberto. Durante a implementação, priorizar a revisão humana dos testes gerados: confirmar que cada teste exercita uma requisição real simulada e verifica o contrato esperado, em vez de apenas executar linhas.

### 6. Ciclo de feedback

Repetir o ciclo curto:

```text
escrever/ajustar teste → executar clean verify → abrir JaCoCo → investigar linhas descobertas
```

O relatório é atualizado em `target/site/jacoco/index.html`. Após alterar ou adicionar testes, consultar o relatório recém-gerado, e não uma página antiga que já estava aberta no navegador.

### 7. Critério de conclusão e fechamento

Considerar o objetivo da aula atingido quando todas as classes `*Controller` listadas no pacote estiverem com 100% de cobertura de linha e instrução, e seus testes verificarem respostas e interações relevantes. A cobertura total do projeto poderá permanecer abaixo de 100% porque serviços, modelos, DTOs e outras classes não fazem parte desta meta.

Fechar retomando a distinção entre cobertura e qualidade: cobertura mostra o que foi executado; as asserções mostram o que foi conferido. Na próxima aula, o foco será testar os serviços e suas regras de negócio.

## Materiais e referências do projeto

- Apresentação anterior: `aulas/aula01-unitário-controller/teste_unitario_controllers_spring_boot.html`.
- Teste de referência: `src/test/java/br/senai/viagens/controller/UnidadeControllerTest.java`.
- Configuração Maven do JaCoCo: `pom.xml`.
- Relatório gerado: `target/site/jacoco/index.html`.

## Imagens incluídas na apresentação HTML

1. `imagens/jacoco-controllers.png` — visão do pacote `br.senai.viagens.controller` no relatório atual.
2. `imagens/jacoco-unidade-controller.png` — detalhe de `UnidadeController` com 100% de linhas e instruções.
3. Captura final dos controllers em 100% poderá ser feita após a atividade em sala.
