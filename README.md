# PayFlow

API de pagamentos inspirada no **Pix**: usuários, carteiras, chaves Pix e transferências entre contas, com foco em **consistência de dados** e **mensageria confiável**.

![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL_16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=flat-square&logo=apachekafka&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white)

## Destaques técnicos

- **Transferências atômicas**: débito, crédito e registro da transferência na mesma transação (`@Transactional`).
- **Idempotência**: o header `Idempotency-Key` impede que uma requisição repetida gere uma transferência duplicada.
- **Transactional Outbox**: o evento `TransferCompleted` é salvo na tabela `outbox_events` junto com a transferência, o que evita o problema de *dual write* entre banco e Kafka.
- **Relay agendado**: um job (`@Scheduled`) publica os eventos pendentes no Kafka e só os marca como publicados depois da confirmação do broker (entrega *at-least-once*).
- **Domínio rico**: o Value Object `Money` concentra as regras de valor, e as entidades validam seu próprio estado.
- **Erros padronizados**: respostas no formato `ProblemDetail` (RFC 9457).
- **Migrations versionadas** com Flyway.

## Arquitetura

```
POST /transfers
      │
      ▼
TransferService ──(mesma transação)──► transfers + wallets + outbox_events
                                                   │
                                   OutboxRelay (@Scheduled, a cada 5s)
                                                   │
                                                   ▼
                                         Kafka: tópico de transferências
```

Os pacotes são organizados por domínio: `user`, `wallet`, `pix`, `transfer`, `outbox`, `shared`.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/users` | Cadastra um usuário (e sua carteira) |
| `POST` | `/pix-keys` | Registra uma chave Pix |
| `POST` | `/transfers` | Realiza uma transferência (exige header `Idempotency-Key`) |
| `GET` | `/transfers/{id}` | Consulta uma transferência |

## Como rodar

Pré-requisitos: **Java 21** e **Docker**.

```bash
# sobe PostgreSQL e Kafka
docker compose up -d

# roda a aplicação (as migrations do Flyway rodam automaticamente)
./mvnw spring-boot:run
```

Testes:

```bash
./mvnw test
```

## Próximos passos

- [ ] Consumer idempotente para eventos de transferência
- [ ] Testes de integração com Testcontainers
- [ ] Documentação OpenAPI/Swagger
