# RailBook - Railway Ticket Booking System

A desktop application to search trains, book seats and cancel tickets.

**Tech:** Core Java 11, JavaFX 17, SQLite (JDBC + SQL), JUnit 4, Mockito, PowerMock, Maven.

## Features
- Search trains by source and destination (case-insensitive, partial match)
- Book up to 6 seats per booking; seat inventory updates automatically
- Unique 10-digit PNR per booking
- Cancel a booking; seats are returned to the train
- Input validation and clear error messages

## Design
Layered: `ui` (JavaFX) -> `service` (business rules) -> `repository` (JDBC/SQL) -> `db` (schema + seed).

## Testing
- `BookingServiceTest`: JUnit + **Mockito** to mock repositories, **PowerMock** to mock the static `PnrGenerator`.
- `TrainRepositoryTest`: SQL queries against a temporary SQLite database.

## Run (Linux / macOS)
Requires JDK 11 and Maven. JDK 11 is recommended because PowerMock 2.0.9 has issues on JDK 17+.

```bash
java -version                 # should show 11
./run.sh test                 # run unit tests
./run.sh app                  # start the application
```
