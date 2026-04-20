# Duel Simulation Backend - Architecture

## Overview

This service manages a simple 1v1 matchmaking flow:

1. Players register with a username and base ELO rating.
2. Players join a waiting queue.
3. A scheduled matcher pairs compatible players by rating tolerance.
4. A match is created and resolved asynchronously through RabbitMQ when messaging is enabled.
5. Ratings are updated and the leaderboard reflects the result.

The app is built as a Spring Boot monolith with controller -> service -> repository layering.

## Runtime Stack

- Java 17
- Spring Boot 3.2
- Spring Web, Validation, Data JPA, AMQP
- MySQL 8 for persistence
- RabbitMQ 3.13 for async match processing
- H2 for tests

## Key Packages

`src/main/java/com/duelsim/config`

- `GameProperties` exposes typed matchmaking and ELO configuration.
- `RabbitMQConfig` declares the exchange, queue, binding, and JSON message conversion.

`src/main/java/com/duelsim/controller`

- Thin REST controllers for players, queue joins, matches, leaderboard, and API info.
- `GlobalExceptionHandler` centralizes API error mapping.

`src/main/java/com/duelsim/service`

- Business rules live behind service interfaces.
- Implementations handle player registration, queueing, matchmaking, and ELO simulation.

`src/main/java/com/duelsim/domain`

- `Player`, `Match`, and `QueueEntry` are the core entities.
- `MatchStatus` and `QueueStatus` model lifecycle state.

## Matchmaking Flow

`POST /queue/join` stores a `WAITING` queue entry with the player's rating at join time.

`QueueServiceImpl.processMatchmaking()` runs on a fixed delay and:

1. Loads waiting entries oldest-first.
2. Greedily finds the first compatible opponent within the configured rating tolerance.
3. Marks both queue entries as `MATCHED`.
4. Creates a `PENDING` match.
5. Publishes a `MatchCreatedEvent`, or falls back to synchronous simulation when messaging is disabled.

To reduce duplicate queue joins during concurrent requests, queue join reads the player row using a pessimistic write lock before checking for an existing active queue entry.

## Match Resolution

`MatchServiceImpl.simulateMatch()`:

1. Loads the match and verifies it is still `PENDING`.
2. Uses `EloService` to determine the winner probabilistically from current ratings.
3. Applies rating changes to winner and loser.
4. Marks the match `COMPLETED`.
5. Persists updated players and match details.

The ELO formula uses a configurable K-factor and base rating. Ratings never drop below zero.

## Configuration

The main application uses environment-aware defaults:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_JPA_HIBERNATE_DDL_AUTO`

The default `ddl-auto` setting is `update` to avoid destructive local restarts. For real production use, database migrations should replace schema auto-management.

RabbitMQ processing is disabled by default in local development:

- `duelsim.messaging.enabled=false`

Docker Compose enables messaging and supplies MySQL and RabbitMQ connection settings for the full stack.

## Error Handling

The API now distinguishes between:

- `404 Not Found` for missing players or matches
- `409 Conflict` for duplicate usernames or duplicate queue joins
- `400 Bad Request` for validation and malformed payloads

This keeps client behavior consistent with the actual failure mode.

## Testing

Current test coverage includes:

- Unit tests for ELO math
- Unit tests for player service behavior
- Unit tests for match simulation
- Unit tests for queue join behavior
- MockMvc integration tests for player endpoints
- MockMvc integration tests for queue join conflicts and missing-player handling

Tests use the `test` profile with an in-memory H2 database and RabbitMQ auto-configuration disabled.

## Recommended Next Improvements

- Add Flyway or Liquibase migrations
- Add Maven Wrapper so the project is runnable without local Maven setup
- Add queue expiration and player match history endpoints
- Add metrics and health indicators for queue depth and simulation latency
- Harden multi-instance matchmaking with row-level claiming or distributed locking
