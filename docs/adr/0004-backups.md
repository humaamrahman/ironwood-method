# ADR 0004: How the data is backed up

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

Neon stores the data for as long as the project exists, but its free plan can only undo changes from the last 6 hours. A mistake noticed later, or a lost Neon account, would lose everyone's training history.

## Decision

- The owner runs a script on their computer that saves the whole database to a file with Postgres's own `pg_dump`.
- Every backup is restored into a temporary database before it counts as saved.
- Sign-ins are left out of the file, because they would let whoever holds it act as someone else.
- Files are saved outside the project, so they can't be committed or uploaded by accident.
- Restoring only works on an empty database, so it can't overwrite live data.

## Options considered

- **A "Download my data" button:** gives each person their own copy, but it can't rebuild the whole database, and it is more to build. It may come in V2.
- **Neon's free manual snapshot:** easy, but there is only one, and it is lost with the account.
- **A scheduled job in the cloud:** never forgotten, but it needs somewhere private to store the files and another place that holds the database password.

## Consequences

- Backups happen only when the owner runs the script. Anything logged since the last one can be lost.
- The owner's computer holds other people's data, and has to be kept secure.
- Backing up needs Docker, which development already needs.
- The script needs its own access to the database, which has to be protected like any other secret. It is never kept in the repository.
