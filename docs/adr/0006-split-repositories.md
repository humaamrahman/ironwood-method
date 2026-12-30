# ADR 0006: Why we split, and how the repositories stay in sync

- **Status:** Accepted
- **Date:** 2026-12-30
- **Changes:** ADR 0001 (one image, one deployment) and ADR 0005 (the API caches the page)

## Context

The API, the web client and the design records shared one repository, and one container served both the page and the API. We want the API and the thinking behind it to be public, so that others can read and learn from it. The web client is closed source.

A public repository shows its whole history, so removing the client's folder would not be enough.

## Decision

- **Two repositories.** This one holds the API, its tests, the ADRs and the CALM model, and starts with a fresh history. The official web client has its own, which is private.
- **Two deployments.** The API stays a container. The web client becomes static files on the host's CDN.
- **One address for the browser.** The client's host forwards `/api`, `/oauth2` and `/login/oauth2` to the API. The browser sees one site, so the cookies, the CSRF token and Google sign-in work as before, with no cross-site setup.
- **One architecture model,** here. Clients appear in it only as a black box that calls the API.
- **This repository defines the API.** Until there is an OpenAPI document, the server code and its tests are the source of truth. Clients follow the API and never define it.

### Staying in sync

1. A change that affects both starts here, with its tests.
2. API changes stay backward compatible, because the live client is always a little older or newer than the server.
3. The server is released first, then the client.
4. A feature uses the same branch name in both repositories.

## Options considered

| Option | For | Against |
|---|---|---|
| **Two repositories, two deployments** (chosen) | A clear public boundary. The page never waits for the server | Two releases to coordinate |
| **One public repository** | Nothing to keep in sync | The client would be public too |
| **One private repository, with a public copy of some folders** | One place to work | The copy goes out of date, and a mistake could publish private files |
| **Two repositories, one deployment** | No change to hosting | The build would need both, so neither could be released alone |
| **A third repository for the architecture** | Neutral ground | The model would sit away from the code it describes |

ADR 0005 turned down separate hosting, because it was no faster than caching. That still holds. The reason for changing is the boundary, not speed.

## Consequences

- The client and API can briefly be on different versions, so old and new have to work together.
- Requests for data make one more network hop. The wait while the API wakes up is no shorter.
- The API trusts its host for the address the browser used, and builds Google's redirect address from it. The forwarding has to keep that address.
- The page's own security headers and caching are now the client's job.
- The API's test copy of the catalog and the client's copy can drift apart. Nothing checks this automatically until there is an OpenAPI document.
- Earlier commits and releases are not in this repository.
