---
architecture: training-tracker.architecture.json
---
# Architecture diagrams

Generated from `training-tracker.architecture.json`. Don't edit `diagrams.md` by hand: change the model or `diagrams.template.hbs`, then run the command in `CLAUDE.md`.

The layout, including the technical view, comes from [`calm-views`](https://github.com/Architecture-Squad/calm-views), a Claude Code skill for CALM models. [How this project uses it](README.md).

- [High-level view](#high-level-view): the main parts and what they do for each other.
- [Technical view](#technical-view): hosting, network hops, protocols and access.
- Flows, step by step: Sign in, Log a session.

## High-level view

```mermaid
---
config:
  theme: base
  themeVariables:
    fontFamily: -apple-system, BlinkMacSystemFont, 'Segoe WPC', 'Segoe UI', system-ui, 'Ubuntu', sans-serif
    darkMode: false
    fontSize: 14px
    edgeLabelBackground: '#d5d7e1'
    lineColor: '#000000'
---
%%{init: {"layout": "elk", "flowchart": {"htmlLabels": false}}}%%
flowchart TB
classDef boundary fill:#e1e4f0,stroke:#204485,stroke-dasharray: 5 4,stroke-width:1px,color:#000000;
classDef node fill:#eef1ff,stroke:#007dff,stroke-width:1px,color:#000000;
classDef iface fill:#f0f0f0,stroke:#b6b6b6,stroke-width:1px,font-size:10px,color:#000000;
classDef highlight fill:#fdf7ec,stroke:#f0c060,stroke-width:1px,color:#000000;
classDef actor fill:#eef1ff,stroke:#007dff,stroke-width:1px,color:#000000;
classDef database fill:#eef1ff,stroke:#2052a2,stroke-width:1px,color:#000000;
classDef webclient fill:#eef1ff,stroke:#156edf,stroke-width:1px,color:#000000;
classDef service fill:#eef1ff,stroke:#1c60c0,stroke-width:1px,color:#000000;
classDef messagebus fill:#eef1ff,stroke:#1c60c0,stroke-width:1px,color:#000000;
classDef system fill:#eef1ff,stroke:#204485,stroke-width:1px,color:#000000;


    backup-script[/"⚙️ Backup Script"/]:::service
    google-sign-in["🏢 Google Sign-In"]:::system
    trainee(["👤 Trainee"]):::actor
    training-api[/"⚙️ Training API"/]:::service
    training-database[("🗄️ Training Database")]:::database
    web-app[["💻 Web Client"]]:::webclient

    backup-script -->|"Copies everything except sign-ins from"| training-database
    trainee -->|"Logs sessions and views the week's balance using"| web-app
    web-app -->|"Signs in and out, saves, changes and deletes sessions, switches profile, sets the time zone, and reads practices, weeks and insights through"| training-api
    web-app -->|"Sends the browser to sign in with"| google-sign-in
    training-api -->|"Stores training data in and reads it from"| training-database
    training-api -->|"Confirms the trainee's identity with"| google-sign-in



```

## Technical view

Boxes show where each part runs. Arrows show each network connection, with its protocol and port.

```mermaid
flowchart TB
    web-app["<b>Web Client</b><br/>Web app in the browser"]
    training-api["<b>Training API</b><br/>Spring Boot on Java 25"]
    training-database["<b>Training Database</b><br/>Postgres"]
    google-sign-in["<b>Google Sign-In</b><br/>OpenID Connect"]
    web-client-edge["<b>Web Client Edge</b><br/>Vercel's CDN and routing"]
    vercel-edge["<b>API Edge</b><br/>Vercel's CDN and routing"]
    backup-script["<b>Backup Script</b><br/>PowerShell, with pg_dump in Docker"]
    subgraph trainee-browser["Trainee's Browser"]
        web-app
    end
    subgraph app-container["API Container (Ohio, cle1)"]
        training-api
    end
    subgraph vercel["Vercel"]
        web-client-edge
        vercel-edge
        app-container
    end
    subgraph neon["Neon"]
        training-database
    end
    backup-script -->|"PostgreSQL over TLS<br/>port 5432"| training-database
    web-app -->|"HTTPS<br/>port 443"| web-client-edge
    web-client-edge -->|"HTTPS<br/>port 443"| vercel-edge
    vercel-edge -->|"HTTP<br/>port 80"| training-api
    web-app -->|"HTTPS, with OpenID Connect<br/>port 443"| google-sign-in
    training-api -->|"PostgreSQL over TLS, through JDBC<br/>port 5432"| training-database
    training-api -->|"HTTPS, with OpenID Connect<br/>port 443"| google-sign-in
```

### Connections

| From | What it does | To | Protocol | Port | Access |
|---|---|---|---|---|---|
| Backup Script | Copies everything except sign-ins from | Training Database | PostgreSQL over TLS | 5432 | Database user name and password, never kept in the repository |
| Web Client | Loads the page and its files, and sends and receives JSON through | Web Client Edge | HTTPS | 443 | The page and its files are public. Data needs the session cookie, and changes also need the CSRF token |
| Web Client Edge | Forwards data and sign-in requests to | API Edge | HTTPS | 443 | Passes on the cookie and token. The API's address is public, and the API checks every request |
| API Edge | Forwards every request to | Training API | HTTP | 80 | Passes on the cookie and token, which the API checks |
| Web Client | Sends the browser to sign in with | Google Sign-In | HTTPS, with OpenID Connect | 443 | The trainee signs in to their Google account |
| Training API | Stores training data in and reads it from | Training Database | PostgreSQL over TLS, through JDBC | 5432 | Database user name and password, from Vercel's settings |
| Training API | Confirms the trainee's identity with | Google Sign-In | HTTPS, with OpenID Connect | 443 | Google client ID and secret, from Vercel's settings |

### Parts

| Part | What it is |
|---|---|
| Trainee | Logs training and checks the week's balance, usually on a phone. Their judgment sets every score. |
| Web Client | The official web client. Closed source, so it is shown only as a client that calls the API. Holds an entry until it is saved, and does not calculate weekly totals. |
| Training API | Spring Boot server. Saves sessions with the credits the trainee chose, works out weekly totals, and limits each user to their own data. |
| Training Database | Postgres. Stores accounts, sign-ins, sessions, credits and weekly blocks, and the shared modalities, methods, practices and target profiles. Weekly totals are not stored. |
| Google Sign-In | External service that confirms who the trainee is. Ironwood Method stores no passwords. |
| Vercel | External hosting platform. Runs two projects: one serves the web client and forwards its requests, the other builds the API's Docker image and runs it as a container in Ohio, next to the database. |
| Trainee's Browser | Usually on a phone. Downloads the web client and runs it. |
| Web Client Edge | The address people open. Serves the web client's files from Vercel's CDN without waking the API, and forwards data and sign-in requests to the API, so the browser sees one site. |
| API Edge | The API project's own address on Vercel. Carries each request to the Vercel region where the API runs, where HTTPS ends. Never keeps data or sign-in responses, which say no-store. |
| API Container | One Docker image, holding the API. Runs on Vercel's Container Runtime, which is in beta. Stops after 5 minutes without traffic, and the next request waits for it to start. |
| Neon | External Postgres hosting platform. The free plan keeps only 6 hours of history. |
| Backup Script | Run by the owner on their own computer. Saves a copy of the whole database, without sign-ins, and checks that it can be restored. |

## Sign in

A trainee signs in with Google. The first sign-in creates the account. A sign-in ends 30 days after the last visit.

```mermaid
sequenceDiagram
    Trainee ->> Web Client: Taps Sign in with Google
    Web Client ->> Training API: Opens the sign-in address
    Training API -->> Web Client: Redirects the browser to Google
    Web Client ->> Google Sign-In: Opens the Google page where the trainee confirms who they are
    Google Sign-In -->> Web Client: Redirects the browser back with a one-time code
    Web Client ->> Training API: Delivers the code
    Training API ->> Google Sign-In: Exchanges the code for the trainee's identity
    Google Sign-In -->> Training API: Returns their Google ID and name, but no email address
    Training API ->> Training Database: Creates the account or updates its name, and stores the sign-in
    Training API -->> Web Client: Sets the session cookie and opens the app
```


## Log a session

A signed-in trainee logs a session, from the first tap to the saved result. Credits are saved exactly as the trainee chose them. If the save fails, the entry stays on screen so the trainee can retry.

```mermaid
sequenceDiagram
    Trainee ->> Web Client: Taps a practice and Full or Partial, and answers the extra question if there is one
    Trainee ->> Web Client: Reviews the credits, changes any they want to, and taps Save
    Web Client ->> Training API: Sends the session and its final credits
    Training API ->> Training Database: Saves the session and credits in one transaction, and creates the weekly block if that week has none
    Training Database -->> Training API: Confirms the save
    Training API -->> Web Client: Returns the saved session
    Web Client -->> Trainee: Shows that the session is saved
```


