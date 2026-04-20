# Duel Simulation Backend

A production-quality 1v1 turn-based duel simulation backend built with
Spring Boot, MySQL, and RabbitMQ.

Players register, join a matchmaking queue, get paired by rating proximity,
and matches are resolved asynchronously using ELO-based probability.

## Quick Start

```bash
docker-compose up --build
```

The API is available at `http://localhost:8080`.

Running the app locally without Docker starts with async messaging disabled by default,
so RabbitMQ is not required unless you explicitly enable `duelsim.messaging.enabled=true`.

Before running Docker Compose, create a local `.env` file from `.env.example`
and choose your own passwords. The `.env` file is ignored by git so you can
publish the repo safely.

Local database settings are read from environment variables when present:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_JPA_HIBERNATE_DDL_AUTO`

## Usage Examples

Register players:
```bash
curl -X POST http://localhost:8080/players \
  -H "Content-Type: application/json" \
  -d '{"username": "alice"}'

curl -X POST http://localhost:8080/players \
  -H "Content-Type: application/json" \
  -d '{"username": "bob"}'
```

Join the matchmaking queue (use the player IDs from registration):
```bash
curl -X POST http://localhost:8080/queue/join \
  -H "Content-Type: application/json" \
  -d '{"playerId": "<alice-uuid>"}'

curl -X POST http://localhost:8080/queue/join \
  -H "Content-Type: application/json" \
  -d '{"playerId": "<bob-uuid>"}'
```

After the matchmaker runs (~5 seconds), check the leaderboard:
```bash
curl http://localhost:8080/leaderboard
```

Get match details:
```bash
curl http://localhost:8080/matches/<match-uuid>
```

## Architecture

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for detailed design decisions,
matchmaking flow diagrams, and the async event pipeline.

## Tests

Use the project Maven installation or your local Maven setup:

```bash
mvn test
```

## Tech Stack

- Java 17, Spring Boot 3.2
- MySQL 8 (persistence)
- RabbitMQ 3.13 (async match processing)
- H2 (test database)
- Docker + Docker Compose
