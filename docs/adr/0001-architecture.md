# ADR 0001: Spring Boot API with a React frontend

- **Status:** Accepted. The single image and shared deployment are replaced by [ADR 0006](0006-split-repositories.md). The rest still applies.
- **Date:** 2026-12-23

## Context

V1 is a phone-friendly web app for a few users. It works online only, uses Google sign-in, and should be free to host. The owner is using the project to learn how the layers of an app fit together. Python is the owner's most comfortable language.

## Decision

A React app in the browser exchanges JSON with a Spring Boot API, which stores data in Postgres.

- **Server:** Java 25, Spring Boot 4.2, Maven, Spring Data JPA, and Flyway for database changes.
- **Frontend:** React and TypeScript, built with Vite.
- **Deployment:** one Docker image. Spring Boot serves the built React files, so the page and the API share one address.
- **Sign-in:** Spring Security handles Google sign-in and a session cookie, with CSRF protection on.
- **Hosting:** Vercel's free Hobby plan, which builds and runs the Docker image, and Neon's free Postgres.

The main parts are modelled in `calm-architecture/training-tracker.architecture.json`.

### Layers

| Layer | Job | Must not |
|---|---|---|
| React screens | Show data, hold the unsaved review | Calculate weekly totals |
| Controllers | Turn JSON into calls and results into JSON | Contain training rules or return database entities |
| Services | Run one user action in one transaction | Know about HTTP |
| Domain | Plain Java rules: week dates, totals, targets | Import Spring or JPA |
| Repositories | Store and fetch data, always filtered by user | Decide scores |

## Options considered

| Option | For | Against |
|---|---|---|
| **Spring Boot API + React** (chosen) | Teaches API design. Taps respond instantly. Better starting point for native apps or offline logging | Two languages, neither of them Python. More code for each feature |
| **Django + HTMX** | Python throughout, least to learn, easiest to host for free | An API would have to be added for native apps |
| **Spring Boot + Thymeleaf + HTMX** | Explicit layers in one Java app | No API. Same hosting limits as the chosen option |
| **Quarkus + HTMX** | Designed for faster startup and lower memory use | Fewer learning materials. No API |
| **FastAPI + React** | Python server, and teaches API design | Still two languages |

Django was recommended as the simplest fit for V1. The owner chose the API option, accepting the extra work.

### Hosting

- **Vercel** (chosen): up to 2 GB of memory on the free plan. Its container support is in beta.
- **Render** (the first choice): simple, but its free server has 512 MB of memory, which is tight for Spring Boot, and takes about a minute to wake.
- **Google Cloud Run** (the fallback): running containers is its main job, but it needs more setup.

## Consequences

- Another client, such as a native app, can reuse the API. It would need token sign-in added, because V1 uses cookies.
- Many features will change the server, the API contract and the screens together.
- Sharing one address avoids cross-site setup, but the page can't load while the server is asleep.
- The Vercel docs we checked don't mention Java, but the skeleton built and deployed there as a preview.
- Vercel's free plan is for personal, non-commercial use. It includes 4 hours of CPU time a month, and Vercel can pause the app if limits are exceeded.
- The app stops after about 5 idle minutes in production. In a local test limited to 1 CPU and 2 GB, it took 8-9 seconds to start and used about 140 MB. Wake-up time on Vercel has not been measured.
- Sign-in sessions must be stored in the database, because anything held in memory is lost when the app stops.
- The Dockerfile is a standard one, so the app can move to another host.
- Neon's free plan keeps only 6 hours of history, so V1 needs its own backups. See ADR 0004.

Prices and limits were checked on 2026-12-23.
