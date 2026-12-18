# JobPilot 🧭

A Java console app to track job applications: add the offers you applied to, follow each
application's status (applied → interview → offer / rejected), and see statistics.

## Features (v2)

- Add an application (title, company, city, salary; 0 = unknown salary)
- List all applications
- Change an application's status, with rules: applied → interview → offer, or rejected at any step; no going back
- Filter applications by status (applied, interview, offer, rejected)
- Statistics: count per status, response rate, average known salary, best offer
- Search applications by title, company or city, ignoring case
- Company report: the number of applications at a company and the % answered
- Duplicates are refused (same title, company and city, ignoring case)
- The menu never crashes on wrong input (letters, unknown ids, unknown statuses)
- Clear messages when something is refused (duplicate, unknown id, move not allowed)
- Persistent storage: Automatically saves applications to data/applications.json and restores them with their original ID and status when JobPilot restarts.

## How to run

- Requirements: Java 25 and Maven (IntelliJ includes Maven).
- Open the folder in IntelliJ as a Maven project, then run `JobPilotApp`.
- Tests: run `test` in the Maven panel (or `mvn test`).

## Design

- `Status` is an **enum**: a fixed list of choices. A typo like `APLIED` is a compile error, not a hidden bug.
  It also owns the rule for which moves are allowed (`canMoveTo`).
- `JobOffer` is a **record**: the offer's details don't change once created, and Java generates
  `equals`, `hashCode` and `toString`.
- `Application` is a **class**: its status changes over time, but only through `moveTo`, which refuses
  illegal moves (no `setStatus`).
- `ApplicationTracker` stores the applications and calculates the statistics. It never prints:
  only `JobPilotApp` does. In v4, a REST API will replace the menu, and the tracker won't change.
- `CompanyReport` calculates the number of applications and the % answered for one company.
- `ApplicationStore` is a **class** with one job: saving the applications to a JSON file and loading them back.
- `SavedApplication` is a **DTO** that holds an application's id, status, and offer for clean JSON serialization and deserialization in `ApplicationStore`.

## Tests

A suite of 78 JUnit tests covering core behavior, edge cases, saving and loading JSON file and validation:

- the status rules (allowed moves, no going back, nothing after a final status)
- the cleaning in `JobOffer` (spaces, negative salary)
- duplicates, no capacity limit (50 000 offers), unknown ids
- the statistics, including the count by status and an empty tracker
- clear error messages (exceptions)

## Roadmap

- [x] v1: console app (OOP: enum, record, encapsulation)
- [x] v2: collections, streams, exceptions, JUnit tests, Maven, JSON file
- [ ] v3: database (PostgreSQL)
- [ ] v4: REST API with Spring Boot
- [ ] v5: AI features with Spring AI