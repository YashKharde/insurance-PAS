# Harbor Policy Lab

A small insurance app for realistic development practice.

**Stack:** Angular 21, Java 21, Spring Boot 3.5, JPA, H2 and Flyway.
Cache, Kafka and microservices are later work.

## Run it on Windows

You need Node.js 24 and a Java 21 JDK. Maven downloads through the included wrapper.
Open PowerShell in this folder:

```powershell
./scripts/build.ps1
./scripts/run.ps1
```

Open **http://127.0.0.1:8080**. Press Ctrl+C in the terminal to stop.
The scripts find Java 21 in JAVA_HOME or your .jdks folder.
If needed, pass -JavaHome 'C:/path/to/jdk-21' to either script.

| Account | Password | Access |
| --- | --- | --- |
| underwriter | training123 | All policies; can issue and retry documents |
| agent | training123 | Lone Star policies; can create and rate drafts |

These are local training accounts. Use only the fictional data.

## Start learning

1. Open **Project guide** and follow the workflow.
2. Open **Sprint backlog** and take **CL-241** first.
3. Make your change, add tests and prepare a small PR for review.

Records stay in backend/data/ after restart. Reloading the page asks you to sign in again.
The business date stays at **10 Dec 2026** for repeatable exercises.
To start fresh, stop the app and rename backend/data to backend/data-backup.

## Develop with live UI reload

Terminal 1: ./scripts/dev-backend.ps1

Terminal 2:

```powershell
cd frontend
npm ci
npm start
```

Open **http://127.0.0.1:4200**. Angular forwards /api calls to Spring on port 8080.
Run npm run build in frontend and ./mvnw.cmd test in backend to check changes.
The Maven command needs JAVA_HOME set to Java 21.

## Short guides

- [How the app works](docs/ARCHITECTURE.md)
- [Your first ticket](docs/FIRST-TICKET.md)
- [Later work and ownership](docs/ROADMAP.md)
- [Main API routes](docs/API.md)

The old hosted link is the earlier JavaScript demo. This version runs locally because it uses a Java server.
