# Ironwood Method: API and architecture

The Spring Boot API for a training balance dashboard, with its decision records and architecture model.

## This repository is public

- Never add secrets, client code, links to private repositories, or business, pricing or licensing plans. This includes commit messages, issues and test data.
- Security weaknesses don't go in issues, docs or commit messages. Tell the owner.
- There is no licence. Say "All rights reserved", and never call the project open source.

## Read first

- `docs/philosophy.md`: the training principles. Features must follow from them.
- `docs/activities.md`: practices and the credits each one earns.
- `docs/domain.md`: the domain model, rules and acceptance checks.
- `docs/adr/`: architecture decisions and the reasons for them.
- `calm-architecture/`: a FINOS CALM model on schema 1.4. The JSON is the only source of truth for the diagrams, so never edit `diagrams.md` by hand. Use the `calm-views` skill to change it: see `calm-architecture/README.md`. Put `protocol` on interfaces, never on relationships.

If a request conflicts with these files, say so before building.

## Rules that are easy to break

- The user's judgment sets the score. Never question, correct, cap or auto-score it. The server refuses only malformed requests (ADR 0002).
- Targets are suggested floors, never ceilings. Never warn about going over.
- Never edit a migration that has been released, not even a comment. Flyway would stop the server from starting. Add a new one.
- Everything under `/api` says `no-store`. Personal data is never cached.
- Keep the Privacy section in `README.md` true whenever what is stored, or who hosts it, changes. The web client has a Privacy page that must change with it.

## Changing the API

- This repository defines the API. The server code and its tests are the source of truth until there is an OpenAPI document.
- Update the tests with every API change, and the CALM model where it is affected.
- Stay backward compatible: the live client may be older or newer. Release the server before the client (ADR 0006).
- `src/test/resources/catalog.json` is the catalog response. Clients keep their own copy, so say when it changes.

## The app is live

Real people's training is in the live database, and the owner's is in the local one too.

- Ask before every deployment, and check the name of the linked Vercel project first.
- Back up the live database before releasing a change to its tables. See `docs/backups.md`.
- Never clear or reset a database, including the local one, without asking.

## Check for secrets before pushing

- The hook in `scripts/pre-push` scans commits with gitleaks. If it isn't set up, set it up before pushing (see `README.md`).
- Never use `--no-verify`, and never push if the scan fails or can't run.
- If it finds something, stop and tell the user, without repeating the secret.

## How we work

- Plan before coding. Compare options and explain trade-offs.
- Record significant decisions as short ADRs in `docs/adr/`.
- Build in small, reviewable steps. Test credit mapping and weekly totals.

## Check for architecture drift

The architecture is the ADRs, including the layer rules in ADR 0001, and the CALM model. Drift is any difference between them and the code, configuration or hosting.

- **Before coding:** compare the plan with the architecture, and say whether it fits.
- **While coding:** if the work would cause drift, or you find drift that is already there, stop that part and tell the user. Never update the architecture to match without asking.
- **Before finishing:** compare the finished change with the architecture. Report the result, even if there is no drift.

Say what the architecture says, what the code does and why it matters. Recommend one of these, and let the user decide: **stop** the change, **correct** the code, or **change the architecture**, updating the ADR, model and diagrams along with the code.

## Commands

Needs Java 25 and Docker. Use `.\mvnw.cmd` in PowerShell. In Git Bash on Windows, set `JAVA_HOME` to the JDK 25 folder first.

```
./mvnw spring-boot:run    # http://localhost:8080, also starts Postgres from compose.yaml
./mvnw verify             # test and build
```

Validate the CALM model, then regenerate the diagrams:

```
npx --yes @finos/calm-cli@1.77.0 validate -a calm-architecture/training-tracker.architecture.json --strict -f pretty
npx --yes @finos/calm-cli@1.77.0 docify -a calm-architecture/training-tracker.architecture.json --template calm-architecture/diagrams.template.hbs -o calm-architecture/diagrams.md
```

Deploy to production, only when the owner has agreed:

```
npx vercel@latest deploy --prod
```
