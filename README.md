# comunicacao-api

API REST para gerenciamento de comunicações agendadas, permitindo cadastro, consulta, alteração de status e cancelamento de mensagens.

## Tecnologias

- Java 17
- Spring Boot 2.7.18
- Spring Web
- Spring Data JPA
- MySQL
- OpenFeign
- MapStruct
- Lombok
- Swagger/OpenAPI
- JUnit 5 e Mockito
- Docker

## Melhorias implementadas

- Documentação com Swagger
- Conversão DTO ↔ Entity com MapStruct
- GlobalExceptionHandler
- Integração com API externa de envio de e-mail
- Testes unitários de Controller, Service e Mapper
- Suporte a Docker e Docker Compose

## Endpoints

| Método | Endpoint | Responsabilidade |
|--------|----------|------------------|
| POST | `/comunicacao/agendar` | Agendar uma nova comunicação |
| GET | `/comunicacao` | Consultar status por e-mail |
| GET | `/comunicacao/periodo` | Buscar comunicações pendentes por período |
| PATCH | `/comunicacao/cancelar` | Cancelar comunicação |
| PATCH | `/comunicacao` | Alterar status da comunicação |

## Tratamento de exceções

- `ResourceNotFoundException` → 404
- `ConflictException` → 409
- `IllegalArgumentException` → 400
- `GlobalExceptionHandler` → padronização das respostas de erro

## Testes

- Controller
- Service
- Converter / Mapper
- Regras de negócio

## Docker

```bash
docker-compose up -d
```

## Como executar

```bash
mvn spring-boot:run
```

## Swagger

```
http://localhost:8080/swagger-ui/index.html
```

## Autor

**Kristian Pessoa**
