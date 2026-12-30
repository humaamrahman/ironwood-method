# ADR 0002: How credits and weekly blocks are stored

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

Saved sessions must not change when a practice's defaults change. Past weeks must keep the targets they had. The user's judgment sets every score.

## Decision

### Credits

- Each credit is saved as its own row with the session: a method and a value.
- Weekly totals are added up from credits when needed. They are never stored.
- The API supplies each practice's default methods and extra question. One frontend function uses them to fill in the review.
- The server saves the final credits as the user chose them. It rejects only malformed requests, such as an unknown method, and never questions a score.
- The web app gives each new entry its own ID. If a reply is lost and the entry is sent again, the server updates the saved session instead of adding another.

### Reference data

- Modalities, methods, practices and target profiles are rows in the database, loaded by Flyway. The code doesn't name any particular modality.
- V1 still has exactly the four modalities in `docs/philosophy.md`, and no screen for changing them.

- Training that isn't listed is logged with a general entry, such as "Other core isolation". These are ordinary practices that credit one method.

### Weekly blocks

- A block runs Monday to Sunday in the user's time zone.
- It is created the first time a session is logged in that week or its profile is switched, and stores its profile and a copy of the targets. Looking at a week never creates one: its targets are worked out by the rule below.
- It starts with the profile and targets of the latest earlier block, or Balanced if there is none.
- Switching profile updates only the current block.

## Options considered

- **Store weekly totals:** faster to read, but totals could drift from the credits after an edit or delete. A few sessions a week are cheap to add up.
- **Work out credits from the practice each time:** less data, but changing a default would rewrite history.
- **Fill in the review on the server:** keeps the mapping in Java, but the review would have to wait for the network.
- **Fix the four modalities in Java:** the compiler catches a misspelled or missing one, but changing them would need a code change, and they would be handled differently from methods.
- **Let a session have a method and no practice:** closer to how people think of unlisted training, but every feature would have to handle sessions with no practice.
- **Store only the user's current profile:** simpler, but past weeks would lose their targets.

## Consequences

- Editing, deleting or moving a session to another date needs no separate update to totals.
- Default credits live in the database, but the code that applies them is in the frontend. A second client would need the same small function.
- Targets are looked up by modality, so the database and tests must make sure each profile has a target for every modality.
- Logging into an old week that has no block creates one, using the rule above.
