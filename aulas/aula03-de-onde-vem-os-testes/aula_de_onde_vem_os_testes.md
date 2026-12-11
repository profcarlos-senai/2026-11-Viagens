# De onde vêm os testes?

-   **Dos requisitos:** funcionais e não funcionais, critérios de
    aceitação, desempenho, segurança, acessibilidade e confiabilidade.

-   **Das funcionalidades e regras de negócio:** casos de uso, histórias
    de usuário, fluxos de trabalho, cálculos, condições e restrições que
    o sistema precisa respeitar.

-   **Das entradas e saídas:** diferentes valores fornecidos ao sistema
    e os resultados que ele deve produzir.

-   **Dos limites, erros e riscos:** valores mínimos e máximos, dados
    inválidos, situações excepcionais, falhas conhecidas e
    funcionalidades cujo mau funcionamento pode causar prejuízos.

-   **Do código preexistente:** comportamentos já implementados,
    dependências entre componentes, possíveis efeitos colaterais de
    alterações e funcionalidades que precisam continuar funcionando
    (testes de regressão).

-   **Da documentação da API (Swagger / OpenAPI):** endpoints
    disponíveis, métodos HTTP, parâmetros, formatos de requisição e
    resposta, códigos de status, validações e modelos de dados.

**Ideia central:** os testes vêm daquilo que esperamos que o sistema
faça e daquilo que pode dar errado quando ele tenta fazer isso.

------------------------------------------------------------------------

# O que é um plano de testes?

-   **Um documento de planejamento:** descreve o que será testado, por
    que será testado e como os testes serão realizados.

-   **Define o escopo:** identifica as funcionalidades, requisitos e
    componentes que serão testados (e aqueles que não serão).

-   **Descreve os cenários de teste:** apresenta as situações que
    precisam ser verificadas e as condições necessárias para
    executá-las.

-   **Define os resultados esperados:** estabelece o que deve acontecer
    para que cada teste seja considerado aprovado ou reprovado.

-   **Organiza a execução:** define prioridades, sequência de execução,
    dados necessários, ambiente e recursos para realizar os testes.

**Ideia central:** um plano de testes transforma aquilo que precisamos
verificar em um conjunto organizado de verificações que podem ser
executadas e cujos resultados podem ser avaliados objetivamente.

------------------------------------------------------------------------

# Como gerar e validar um plano de testes com IA?

-   **Reúna o material de referência:** requisitos, histórias de
    usuário, regras de negócio, documentação, código-fonte existente e
    documentação Swagger / OpenAPI.

-   **Peça à IA para elaborar o plano:** forneça o material e solicite
    cenários de teste, dados de entrada, resultados esperados e
    critérios de aprovação. Peça que analise também os endpoints,
    métodos HTTP, parâmetros, códigos de status e validações descritos
    no Swagger.

-   **Revise a cobertura manualmente:** verifique se todos os requisitos
    e funcionalidades importantes estão contemplados e se existem
    cenários esquecidos.

-   **Questione a consistência com IA:** peça que outra análise
    identifique lacunas, contradições, cenários ausentes, resultados
    esperados incorretos e casos extremos.

-   **Verifique os testes na prática:** confira se os cenários são
    executáveis, se os dados fazem sentido e se os resultados esperados
    correspondem às regras do sistema.

-   **Refine e consolide o plano:** corrija os problemas encontrados,
    elimine redundâncias, ajuste prioridades e produza a versão final.

**Ideia central:** a IA ajuda a produzir e revisar o plano de testes,
mas não garante que ele esteja correto. A validação exige conhecimento
do sistema, análise crítica e, sempre que possível, execução dos testes.

------------------------------------------------------------------------

# Exercício prático: do plano de testes à cobertura de código

-   **Configure o Swagger:** acrescente a dependência Springdoc OpenAPI
    ao projeto Spring Boot e disponibilize a documentação interativa da
    API.

-   **Elabore o plano de testes do seu projeto:** utilize IA para
    analisar os requisitos, funcionalidades, regras de negócio,
    entradas, saídas, limites, código preexistente e documentação
    Swagger. Gere um plano de testes para o projeto.

-   **Escolha um controller:** selecione um único controller do seu
    projeto e peça a um bot de IA para escrever os testes automatizados
    correspondentes.

-   **Valide os testes gerados:** analise manualmente se os testes
    contemplam todos os cenários previstos no plano, se os resultados
    esperados estão corretos e se existem cenários importantes ausentes.
    Peça também a outra IA para revisar a cobertura dos testes.

-   **Execute os testes:** rode os testes automatizados e corrija
    eventuais falhas. Verifique se os testes realmente verificam o
    comportamento esperado, em vez de apenas executar os métodos.

-   **Gere o relatório JaCoCo:** configure e execute o JaCoCo pela
    primeira vez no projeto. Analise o relatório de cobertura e
    identifique trechos do controller que ainda não foram exercitados.

-   **Complete e revise:** acrescente testes para cobrir os caminhos
    relevantes que ficaram de fora e gere novamente o relatório.

**Entregáveis:**

1.  Documentação Swagger / OpenAPI funcionando.
2.  Plano de testes do projeto.
3.  Classe de testes automatizados do controller escolhido.
4.  Relatório de cobertura JaCoCo (HTML).

**Ideia central:** não basta ter testes que passam. Precisamos saber se
eles verificam o que realmente importa e se cobrem adequadamente os
comportamentos que queremos garantir.
