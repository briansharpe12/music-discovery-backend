# Music Discovery App — Backend

A Java 21 and Spring Boot REST API for a music discovery platform. The backend supports an interconnected music catalog, user profiles, playlists, playlist membership, and song ratings through a PostgreSQL database.

**Status:** Backend MVP complete (Version 2) · 149 automated tests passing · React and TypeScript frontend planned

## Features

- **Artists and songs:** Create, retrieve, update, and delete music catalog records, with songs linked to their artists.
- **Users:** Manage user profiles with unique usernames and email addresses.
- **Playlists:** Create and manage user-owned playlists with optional descriptions.
- **Playlist membership:** Add and remove songs, retrieve playlist contents in position order, and update individual song positions.
- **Ratings:** Create, retrieve, update, and delete ratings on a 1–5 scale; list ratings by user or song. Each user can rate a song once.
- **API validation and error handling:** Request DTO validation, entity-level validation, business rules, and centralized exception handling.

## Technology Stack

| Area | Technologies |
| --- | --- |
| Language and build | Java 21, Maven, Maven Wrapper |
| Application and REST API | Spring Boot 4.1.0, Spring Web MVC, Jackson, Jakarta Bean Validation |
| Persistence | Spring Data JPA, Jakarta Persistence, Hibernate ORM |
| Database | PostgreSQL, Flyway |
| Testing | JUnit 5, Mockito, Spring Boot Test, MockMvc |
| Development tools | IntelliJ IDEA, DataGrip, Git, GitHub |

## Architecture

The application is a modular monolith organized by feature, with a layered architecture inside each feature package. Constructor injection and repository abstractions separate business logic from persistence, while request and response DTOs define the public API contract independently of JPA entities.

```text
HTTP Client / Future React Frontend
                 |
         Controller + DTOs
                 |
             Service
                 |
       Spring Data JPA Repository
                 |
           Hibernate ORM
                 |
             PostgreSQL
```

- **Controllers and DTOs:** Handle HTTP requests, validate inputs, map entities to response records, and return appropriate HTTP status codes.
- **Services:** Coordinate business operations, enforce rules, verify referenced resources, and manage transaction boundaries for association mutations.
- **Repositories:** Provide persistence operations and derived queries through Spring Data JPA interfaces.
- **Entities:** Map domain objects and relationships to relational tables.
- **Flyway:** Manages version-controlled schema changes independently of application requests.

## Domain Model

```mermaid
erDiagram
    ARTIST ||--o{ SONG : has
    USER ||--o{ PLAYLIST : owns
    PLAYLIST ||--o{ PLAYLIST_SONG : contains
    SONG ||--o{ PLAYLIST_SONG : appears_in
    USER ||--o{ RATING : submits
    SONG ||--o{ RATING : receives
```

| Entity | Identifier | Description |
| --- | --- | --- |
| Artist | `id` | Music artist |
| Song | `id` | Song title, duration, and artist relationship |
| User | `id` | User profile with username, email, and creation timestamp |
| Playlist | `id` | User-owned playlist with name, description, and creation timestamp |
| PlaylistSong | `(playlist_id, song_id)` | Association with song position and added timestamp |
| Rating | `(user_id, song_id)` | Association with a rating from 1 to 5 |

PlaylistSong and Rating use explicit association entities with composite primary keys, mapped through `@EmbeddedId` and `@MapsId`. This design prevents duplicate associations at the database level and allows each relationship to carry additional data.

The schema also enforces foreign keys, unique usernames and email addresses, required fields, positive song durations and playlist positions, and valid rating values. Cascading deletes remove dependent association records where defined by the schema.

### Database Migrations

Flyway migrations are located in `src/main/resources/db/migration/`.

| Migration | Description |
| --- | --- |
| `V1__create_initial_schema.sql` | Creates all six domain tables, keys, relationships, and initial constraints |
| `V2__update_users.sql` | Adds unique username and email constraints |
| `V3__update_playlists.sql` | Adds playlist descriptions and an index on `user_id` |

Hibernate validates the database schema at startup (`ddl-auto=validate`); Flyway manages permanent schema changes.

## REST API Reference

Base URL for local development: `http://localhost:8080`

### Artists, Songs, and Users

Each of these resources supports the same CRUD pattern.

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/{resource}` | Create a record |
| GET | `/api/{resource}` | Retrieve all records |
| GET | `/api/{resource}/{id}` | Retrieve a record by ID |
| PUT | `/api/{resource}/{id}` | Update a record |
| DELETE | `/api/{resource}/{id}` | Delete a record |

Replace `{resource}` with `artists`, `songs`, or `users`.

### Playlists

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/playlists/user/{userId}` | Create a playlist for a user |
| GET | `/api/playlists/{id}` | Retrieve a playlist |
| GET | `/api/playlists/user/{userId}` | List a user's playlists |
| PUT | `/api/playlists/{id}` | Update a playlist |
| DELETE | `/api/playlists/{id}` | Delete a playlist |

### Playlist Songs

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/playlists/{playlistId}/songs/{songId}` | Add a song to a playlist |
| GET | `/api/playlists/{playlistId}/songs/{songId}` | Retrieve a playlist-song association |
| GET | `/api/playlists/{playlistId}/songs` | List songs in position order |
| PUT | `/api/playlists/{playlistId}/songs/{songId}` | Update a song's position |
| DELETE | `/api/playlists/{playlistId}/songs/{songId}` | Remove a song from a playlist |

### Ratings

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/ratings/user/{userId}/song/{songId}` | Create a rating |
| GET | `/api/ratings/user/{userId}/song/{songId}` | Retrieve an individual rating |
| GET | `/api/ratings/user/{userId}` | List ratings submitted by a user |
| GET | `/api/ratings/song/{songId}` | List ratings received by a song |
| PUT | `/api/ratings/user/{userId}/song/{songId}` | Update an existing rating |
| DELETE | `/api/ratings/user/{userId}/song/{songId}` | Delete a rating |

### Example Request and Response

Create a rating for an existing user and song:

```http
POST /api/ratings/user/1/song/2
Content-Type: application/json
```

```json
{
  "rating": 5
}
```

Example response (`201 Created`):

```json
{
  "userId": 1,
  "songId": 2,
  "username": "MusicFan",
  "songTitle": "Blinding Lights",
  "artistName": "The Weeknd",
  "rating": 5
}
```

### HTTP Status Codes

| Status | Meaning |
| --- | --- |
| `200 OK` | Successful retrieval or update |
| `201 Created` | Successful creation |
| `204 No Content` | Successful deletion |
| `400 Bad Request` | Invalid input or rejected business operation |
| `404 Not Found` | Requested resource does not exist |

`GlobalExceptionHandler` maps `ResourceNotFoundException` to 404 and `IllegalArgumentException` to 400. These custom exception responses use an `error` field. Request validation also rejects invalid DTOs with a 400 response.

## Automated Testing

The backend MVP has **149 passing automated tests across 18 test classes**, as of December 15, 2026.

| Test layer | Test classes | Passing tests | Focus |
| --- | ---: | ---: | --- |
| Repository integration | 6 | 11 | PostgreSQL persistence, relationships, queries, composite IDs |
| Service unit | 6 | 70 | Business logic, validation, duplicates, missing resources, repository interactions |
| Controller | 6 | 68 | HTTP routing, request validation, JSON responses, status codes |
| **Total** | **18** | **149** | |

Repository tests exercise real PostgreSQL persistence through Spring Boot. Service tests isolate business logic with Mockito. Controller tests use MockMvc and mocked services to verify API behavior without requiring a running HTTP server.

## Local Setup

### Prerequisites

- JDK 21
- PostgreSQL running locally
- Git (Maven is available through the included wrapper)

Clone the repository:

```bash
git clone https://github.com/briansharpe12/music-discovery-backend.git
cd music-discovery-backend
```

In PostgreSQL, provision a login role named `music_app_user` with a password and a database named `music_discovery` owned by that role. The default datasource URL is `jdbc:postgresql://localhost:5432/music_discovery`.

Set the `DB_PASSWORD` environment variable to the actual local database password. Do not commit credentials to Git. For a different PostgreSQL setup, override `SPRING_DATASOURCE_URL` and `SPRING_DATASOURCE_USERNAME` as needed.

Run the backend (Windows PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

Alternatively, run `MusicDiscoveryBackendApplication` from IntelliJ with the same environment configuration. Flyway applies pending migrations during startup.

### Running the Tests

Use a separate PostgreSQL database named `music_discovery_test`, owned by `music_app_user`, to keep integration test data separate from development data. The repository tests use the configured datasource and perform real database writes.

In a dedicated test terminal (Windows PowerShell), with `DB_PASSWORD` configured:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/music_discovery_test"
.\mvnw.cmd clean test
```

To run only the mock-based Rating service and controller tests:

```powershell
.\mvnw.cmd "-Dtest=RatingServiceTest,RatingControllerTest" test
```

Close the test terminal or restore the development datasource before running the application again.

## Project Structure

```text
src/
├── main/
│   ├── java/com/briansharpe/musicdiscovery/
│   │   ├── MusicDiscoveryBackendApplication.java
│   │   ├── artist/
│   │   ├── song/
│   │   ├── user/
│   │   ├── playlist/
│   │   ├── playlistsong/
│   │   ├── rating/
│   │   └── exception/
│   └── resources/
│       ├── application.properties
│       └── db/migration/
└── test/java/com/briansharpe/musicdiscovery/
    ├── artist/
    ├── song/
    ├── user/
    ├── playlist/
    ├── playlistsong/
    └── rating/
```

Each domain package contains its entity, repository, service, controller, and DTOs. Composite identifier classes are included for PlaylistSong and Rating. Corresponding test packages contain repository, service, and controller tests.

## Development Roadmap

- [x] **Version 1:** Artist and Song vertical slices; REST API, relational persistence, and automated testing.
- [x] **Version 2:** Users, Playlists, PlaylistSong, and Ratings; composite identifiers, additional business rules, and expanded automated testing.
- [ ] **Frontend:** React and TypeScript interface for music browsing, playlist management, and ratings.
- [ ] **Full-stack release:** Integration testing, security hardening, deployment, and portfolio documentation.
- [ ] **Future development:** Search, pagination, and machine learning-based music recommendations using user preference data.

### Current Scope and Limitations

This is a backend MVP intended for local development and frontend integration, not a production-ready public service. User records do not provide authentication or ownership authorization; these controls are required before public user-specific write access. Playlist positions support ordering but do not automatically shift other entries. Broader duplicate enforcement, consistent database-conflict responses, stricter JSON numeric validation, and further test isolation improvements are planned stabilization work.

---

Developed by **Brian Sharpe** as an evolving software engineering portfolio project focused on backend architecture, relational data modeling, automated testing, full-stack integration, and future machine learning applications.
