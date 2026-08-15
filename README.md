# 🚨 CrisisHub

API REST para gerenciamento de incidentes operacionais e acompanhamento do processo de postmortem. O projeto foi desenvolvido em Java com Spring Boot e utiliza MySQL para persistência.

## Sobre o projeto

O CrisisHub centraliza informações de incidentes e acompanha seu ciclo de vida. A aplicação permite:

- cadastrar, consultar, normalizar e inativar incidentes;
- relacionar produtos e fatos usados no contexto do incidente;
- criar e consultar postmortems;
- registrar indicadores e impactos por canal de atendimento;
- calcular o custo total dos impactos;
- finalizar o processo de postmortem.

O projeto adota uma arquitetura em camadas:

```text
Controller → Service → Repository → MySQL
```

DTOs controlam os dados expostos pela API e evitam a serialização direta dos relacionamentos JPA.

## Tecnologias

- Java 21
- Spring Boot 3.5.5
- Spring Web
- Spring Data JPA e Hibernate
- MySQL
- Maven
- Jakarta Validation
- JUnit e Mockito
- SpringDoc OpenAPI / Swagger UI

## Banco de dados

O banco utilizado é `crisishub`. Entre as tabelas principais estão:

```text
tb_incidente
tb_postmortem
tb_produto
tb_bu
tb_fato_ia
tb_canal_atendimento
tb_impacto_canal
```

### Evidências de configuração e persistência

A configuração do MySQL foi concluída com sucesso:

![Configuração do MySQL concluída](docs/images/mysql-configuracao-concluida.png)

O schema `crisishub` foi criado e selecionado no Workbench:

![Schema CrisisHub criado](docs/images/mysql-schema-crisishub.png)

Os dados auxiliares necessários aos testes foram persistidos. As consultas abaixo confirmam os produtos e fatos cadastrados:

![Produtos cadastrados no MySQL](docs/images/mysql-produtos-cadastrados.png)

![Fatos cadastrados no MySQL](docs/images/mysql-fatos-cadastrados.png)

## Fluxo do incidente

```text
ABERTO → EM_CONTINGENCIA → NORMALIZADO
                         ↘ INATIVO
```

Após a normalização, o incidente pode originar um postmortem.

### 1. Primeiras tentativas de criação

Os primeiros testes expuseram duas situações importantes. A API rejeitou uma severidade inválida com `400`, porque o enum aceita `P1`, `P2`, `P3` ou `P4`:

![Erro 400 por valor inválido](docs/images/incidente-erro-400-severidade.png)

Na tentativa seguinte, o envio de texto com codificação inadequada causou erro de leitura do JSON e resposta `500`:

![Erro de UTF-8 registrado no servidor](docs/images/incidente-erro-utf8-log.png)

![Resposta 500 durante a criação](docs/images/incidente-erro-500-criacao.png)

Essas telas registram problemas encontrados durante a evolução do MVP; elas não representam o estado final da API.

### 2. Persistência do incidente

Após o ajuste da requisição, o registro foi gravado no MySQL com status `EM_CONTINGENCIA`:

![Incidente persistido no MySQL](docs/images/mysql-incidente-em-contingencia.png)

### 3. Erro de consulta e diagnóstico

A primeira versão retornava diretamente a entidade JPA. O `GET /api/incidentes/1` produziu `500` porque coleções configuradas como `LAZY` eram acessadas fora da sessão:

![GET de incidente retornando 500](docs/images/incidente-get-500.png)

![Diagnóstico de lazy loading no log](docs/images/incidente-lazy-loading-log.png)

![Reprodução do erro antes da correção](docs/images/incidente-get-500-reproducao.png)

A correção consistiu em devolver `IncidenteResponse`, com os campos necessários e os IDs dos relacionamentos.

### 4. Consulta corrigida — sucesso

Depois da adoção do DTO, a consulta retornou o incidente corretamente:

![Consulta de incidente corrigida](docs/images/incidente-get-sucesso.png)

A listagem também retornou `200` e os dados esperados:

![Listagem de incidentes com sucesso](docs/images/incidente-listagem-sucesso.png)

No Swagger UI, o mesmo endpoint foi validado com resposta `200`:

![GET de incidente no Swagger com 200](docs/images/swagger-incidente-get-200.png)

![Detalhes do GET por ID no Swagger](docs/images/swagger-incidente-id-200.png)

### 5. Normalização e inativação — sucesso

O endpoint de normalização alterou o status para `NORMALIZADO` e registrou a data/hora de término:

![Incidente normalizado com sucesso](docs/images/incidente-normalizado-sucesso.png)

O fluxo de inativação também foi validado:

![Incidente inativado com sucesso](docs/images/incidente-inativado-sucesso.png)

### 6. Tratamento de incidente inexistente — sucesso

A consulta de um ID inexistente retornou `400` com a mensagem `Incidente não encontrado`, demonstrando o tratamento global da regra de negócio:

![Erro 400 tratado para incidente inexistente](docs/images/incidente-inexistente-400.png)

## Swagger e endpoints

Com a aplicação em execução, a documentação interativa fica disponível em:

```text
http://localhost:8080/swagger-ui/index.html
```

O Swagger expõe os endpoints de postmortem, incidentes e fatos de IA:

![Endpoints de postmortem](docs/images/swagger-endpoints-postmortem.png)

![Endpoints de incidente](docs/images/swagger-endpoints-incidente.png)

![Endpoints de fatos de IA](docs/images/swagger-endpoints-fato-ia.png)

Os schemas de entrada e saída também são documentados:

![Schemas da API](docs/images/swagger-schemas.png)

### Criação de dados pelo Swagger — sucesso

Uma criação auxiliar foi confirmada com resposta `201 Created`:

![Criação auxiliar com 201](docs/images/swagger-criacao-auxiliar-201.png)

A criação do incidente usado no fluxo de postmortem também retornou `201`. O incidente de ID `2`, “Instabilidade no Boleto”, foi criado em `EM_CONTINGENCIA`:

![Incidente criado com 201](docs/images/swagger-incidente-criado-201.png)

## Fluxo do postmortem

Um postmortem só pode ser criado para incidente `NORMALIZADO`. Ao ser criado, começa em `AGUARDANDO_DADOS`; a aplicação calcula a disponibilidade dos dados para o próximo período útil.

### 1. Erro de resposta após a criação

O primeiro `POST /api/postmortems/incidente/2` retornou `500` no Swagger:

![Primeiro erro 500 na criação do postmortem](docs/images/postmortem-criacao-500.png)

Uma nova tentativa reproduziu o erro:

![Reprodução do erro 500 do postmortem](docs/images/postmortem-criacao-500-reproducao.png)

Apesar do erro na serialização da resposta, a transação havia sido concluída. A consulta direta confirmou o postmortem persistido no MySQL, associado ao incidente `2` e no status `AGUARDANDO_DADOS`:

![Postmortem persistido apesar do erro de resposta](docs/images/mysql-postmortem-persistido.png)

O incidente associado permaneceu corretamente em `NORMALIZADO`. Os dois status pertencem a entidades diferentes:

![Incidente associado normalizado](docs/images/swagger-incidente-associado-normalizado.png)

Uma consulta mais objetiva ao banco confirmou `id = 1`, `incidente_id = 2`, data de disponibilidade e custo total inicial `0,00`:

![Consulta detalhada do postmortem no MySQL](docs/images/mysql-postmortem-consulta.png)

### 2. Correção com DTO — sucesso

O retorno passou a usar `PostmortemResponse`. Depois da correção, `GET /api/postmortems/1` respondeu `200` com:

- postmortem `id = 1`;
- incidente associado `id = 2`;
- status `AGUARDANDO_DADOS`;
- custo total `0`;
- data de disponibilidade calculada.

![Consulta do postmortem com 200](docs/images/swagger-postmortem-get-200.png)

### 3. Regra de duplicidade — sucesso

A tentativa de criar um segundo postmortem para o mesmo incidente passou a retornar `400`, em vez de erro interno:

```json
{
  "status": 400,
  "erro": "Já existe um postmortem para este incidente.",
  "campos": {}
}
```

![Duplicidade tratada com resposta 400](docs/images/swagger-postmortem-duplicado-400.png)

Essa evidência confirma que a regra de negócio e o tratamento global de exceções estão funcionando.

## Principais endpoints

### Incidentes

```http
POST  /api/incidentes
GET   /api/incidentes
GET   /api/incidentes/{id}
GET   /api/incidentes/{id}/query
PATCH /api/incidentes/{id}/normalizar
PATCH /api/incidentes/{id}/inativar
```

### Postmortems

```http
POST  /api/postmortems/incidente/{incidenteId}
GET   /api/postmortems/{id}
PATCH /api/postmortems/{id}/iniciar
PATCH /api/postmortems/{id}/indicadores-iniciais
POST  /api/postmortems/{id}/impactos
PATCH /api/postmortems/{id}/indicadores-experiencia
PATCH /api/postmortems/{id}/finalizar
```

### Fatos IA

```http
GET   /api/fatos-ia
POST  /api/fatos-ia
GET   /api/fatos-ia/{id}
PATCH /api/fatos-ia/{id}/conteudo
PATCH /api/fatos-ia/{id}/inativar
PATCH /api/fatos-ia/{id}/reativar
```

## Como executar

### Pré-requisitos

- Java 21
- Maven
- MySQL

Configure a conexão em `src/main/resources/application.properties`. Não publique senhas reais em repositórios.

Na raiz do projeto, execute:

```bash
mvn spring-boot:run
```

A inicialização do servidor e do contexto Spring foi validada:

![Aplicação iniciada com sucesso](docs/images/aplicacao-iniciada.png)

## Testes automatizados

Execute:

```bash
mvn test
```

Resultado final validado:

```text
Tests run: 3
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

![Testes Maven concluídos com sucesso](docs/images/maven-test-build-success.png)

O aviso do Mockito sobre autoanexação do agente não representa falha dos testes.

## Gerando o arquivo executável

```bash
mvn package
```

O empacotamento gera:

```text
target/crisishub-0.0.1-SNAPSHOT.jar
```

## Estrutura do projeto

```text
src/main/java/br/com/crisishub
├── controller
├── dto
├── exception
├── model
│   └── enums
├── repository
├── service
│   └── strategy
└── CrisisHubApplication.java
```

## Resultado da validação

As evidências confirmam com sucesso:

- instalação, configuração e conexão com o MySQL;
- inicialização da aplicação;
- documentação e execução de endpoints pelo Swagger;
- persistência, consulta, normalização e inativação de incidentes;
- criação e persistência do postmortem;
- consulta do postmortem por DTO;
- tratamento de incidente inexistente e de postmortem duplicado;
- execução de 3 testes automatizados sem falhas;
- geração do pacote executável.

As telas de erro foram mantidas junto das respectivas correções para documentar a evolução técnica do MVP. As evidências marcadas como **sucesso** representam o comportamento final validado.
