# API de Agendamento de Viagens

Projeto didático para praticar testes unitários de controllers e services com Spring Boot. A API usa Java 25, Spring Data JPA, Bean Validation e H2 em memória.

## Pré-requisitos

- JDK 25 instalado e configurado no `JAVA_HOME`.
- Não é necessário instalar Maven: o projeto inclui o Maven Wrapper.

## Executar a aplicação

Na raiz do projeto, execute:

```powershell
./mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw spring-boot:run
```

O banco H2 é criado em memória e carregado com `schema.sql` e `data.sql` durante a inicialização. Os dados voltam ao estado inicial quando a aplicação reinicia.

## Documentação da API

Com a aplicação em execução, acesse as URLs abaixo. Como o projeto configura `server.servlet.context-path=/api/v1/`, esse prefixo faz parte dos endereços:

- Swagger UI: <http://localhost:8080/api/v1/swagger-ui/index.html>
- Especificação OpenAPI em JSON: <http://localhost:8080/api/v1/v3/api-docs>

O console do H2 fica em <http://localhost:8080/h2-console>. Use a URL JDBC `jdbc:h2:mem:viagens`, usuário `sa` e senha em branco.

## Executar os testes

Na raiz do projeto:

```powershell
./mvnw.cmd test
```

No Linux ou macOS:

```bash
./mvnw test
```

Os testes são executados com JUnit e as dependências de teste do Spring Boot. Consulte o plano para organizar os testes unitários dos controllers e services, isolando as dependências de cada camada.

## Documentos do projeto

- [Documento de requisitos](documento_de_requisitos.md): escopo, arquitetura, endpoints e regras de negócio.
- [Plano de testes unitários dos controllers](plano_de_testes_unitarios_controllers.md): orientação para estruturar e cobrir os testes da API.

