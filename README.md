# JobPilot 🧭

A Java console app to track job applications: add the offers you applied to, follow each
application's status (applied → interview → offer / rejected), and see statistics.

## Features (v3)

- Add an application (title, company, city, salary; 0 = unknown salary)
- List all applications
- Change an application's status, with rules: applied → interview → offer, or rejected at any step; no going back
- Filter applications by status (applied, interview, offer, rejected)
- Statistics: count per status, response rate, average known salary, best offer
- Search applications by title, company or city, ignoring case
- Company report: the number of applications at a company and the % answered
- Duplicates are refused (same title, company and city, ignoring case)
- The menu never crashes on wrong input (letters, unknown ids, unknown statuses) or database errors
- Clear messages when something is refused (duplicate, unknown id, move not allowed)
- Persistent storage: Automatically saves applications to a PostgreSQL database and restores them with their original ID
  and status when JobPilot restarts.

## How to run

- Requirements: Java 25, Maven (included in IntelliJ) and PostgreSQL on `localhost:5432`, with the user `postgres`.

1. Create two databases, in pgAdmin or `psql`: `jobpilot` for your real data, and `jobpilot_test` for the tests (they
   delete everything in it).
2. Create the tables in **both** databases with `src/main/resources/schema.sql`:
   ```
   psql -U postgres -d jobpilot -f src/main/resources/schema.sql
   psql -U postgres -d jobpilot_test -f src/main/resources/schema.sql
   ```
3. Set the environment variable `DB_PASSWORD` to your PostgreSQL password, then restart your IDE.
4. Open the folder in IntelliJ as a Maven project and run `JobPilotApp`.
5. Run the tests with `mvn test`, or `test` in the Maven panel. Without `DB_PASSWORD`, the 11 PostgreSQL tests are
   skipped.

## Design

- `Status` is an **enum**: a fixed list of choices. A typo like `APLIED` is a compile error, not a hidden bug.
  It also owns the rule for which moves are allowed (`canMoveTo`).
- `JobOffer` is a **record**: the offer's details don't change once created, and Java generates
  `equals`, `hashCode` and `toString`.
- `Application` is a **class**: its status changes over time, but only through `moveTo`, which refuses
  illegal moves (no `setStatus`).
- `ApplicationTracker` checks status moves (`moveTo`), searches and filters applications, and calculates the statistics,
  while delegating storage (and duplicate checks) to `ApplicationRepository`. It never prints: only `JobPilotApp` does.
  In v4, a REST API will replace the menu, and the tracker won't change.
- `CompanyReport` calculates the number of applications and the % answered for one company.
- Repository interface & two implementations: `ApplicationTracker` depends only on the `ApplicationRepository` interface
  (Dependency Inversion). This allows two implementations to share the exact same business logic:
- `InMemoryApplicationRepository`: Stores data in memory for fast unit testing without a database.
- `JdbcApplicationRepository`: Persists data in PostgreSQL using JDBC.
- Transactions: Adding a job application runs inside a database transaction (`setAutoCommit(false)`). It finds or
  inserts the company in `companies` and inserts the application into `applications` as one atomic unit—rolling back if
  either step fails.
- Two database tables & database-level guarantees:
    - `companies (id, name)`: Stores each company once. The database refuses blank names
      (`CHECK (length(trim(name)) > 0)`) and duplicate company names regardless of capitalization (`UNIQUE INDEX` on
      `LOWER(name)`).
    - `applications (id, company_id, title, city, status, salary)`: Stores job offers linked to a company via
      `company_id` (`0` = unknown salary). The database refuses:
        - applications pointing to a nonexistent company (`REFERENCES companies(id)`)
        - blank job titles (`CHECK (length(trim(title)) > 0)`)
        - invalid statuses outside `'APPLIED'`, `'INTERVIEW'`, `'OFFER'`, `'REJECTED'`
        - negative salaries (`CHECK (salary >= 0)`)
        - duplicate offers at the same company with the same title and city, ignoring case (`UNIQUE INDEX` on
          `(company_id, LOWER(title), LOWER(city))`)

## Tests

- Automated testing: A suite of 80 JUnit tests covering core behavior, edge cases, PostgreSQL persistence
- the status rules (allowed moves, no going back, nothing after a final status)
- the cleaning in `JobOffer` (spaces, negative salary)
- duplicates, no capacity limit (50 000 offers), unknown ids
- the statistics, including the count by status and an empty tracker
- clear error messages (exceptions)

## Roadmap

- [x] v1: console app (OOP: enum, record, encapsulation)
- [x] v2: collections, streams, exceptions, JUnit tests, Maven, JSON file
- [x] v3: database (PostgreSQL)
- [ ] v4: REST API with Spring Boot
- [ ] v5: AI features with Spring AI