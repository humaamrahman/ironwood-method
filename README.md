# Ironwood Method

The API and architecture behind Ironwood Method, an app for keeping your training in balance. You log what you did and how hard it was, and see your week across conditioning, strength, power, and joint health and mobility.

It's a dashboard, not a workout plan. You judge your own effort, and nothing is capped or corrected.

The project also maintains its architecture under version control, using a CALM architecture model, which is documented in the [architecture folder](calm-architecture/README.md).

- **Try the app:** [ironwood-method.vercel.app](https://ironwood-method.vercel.app). Anyone with a Google account can sign in.
- **See the architecture:** start with the [diagrams](calm-architecture/diagrams.md), then [how this project uses architecture as code](calm-architecture/README.md).

> **What's here:** the API, its tests and the design records. The official web client is closed source and isn't in this repository.

## How it fits together

Training is described at three levels:

1. **Modality:** the four broad kinds of training your week is balanced across.
2. **Method:** the ways to train within a modality. These show gaps that a total can hide, such as a strong week with no knee-dominant work.
3. **Practice:** what you actually do, and what you log.

Each method belongs to one modality, but a practice can credit several methods. Mace swings, for example, train two modalities at once:

```mermaid
flowchart LR
    mace(["Mace swings"])
    mace --> neural["High neural"] --> power["Power"]
    mace --> rotational["Rotational"] --> strength["Strength"]
    mace --> pull["Pull"] --> strength
```

A full session gives 1 credit to each of its methods, and a partial session gives 0.5. The default target is 2 credits a week in each modality. It's a suggested floor, never a limit.

- [Philosophy](docs/philosophy.md): the thinking behind it
- [Activity list](docs/activities.md): every practice and its credits
- [Domain model and rules](docs/domain.md): what the API stores, and the rules it follows

## Architecture

A Spring Boot API on Java 25 stores its data in Postgres. It runs as a container on Vercel, with the database on Neon. Clients reach it over HTTPS with JSON.

| Layer | Job |
|---|---|
| Controllers | Turn JSON into calls and results into JSON |
| Services | Run one user action in one transaction |
| Domain | Plain Java rules: week dates, totals, targets. No Spring, no database |
| Repositories | Store and fetch data, always filtered by user |

### Architecture as code

The project uses **architecture as code**. The architecture is kept in Git next to the code: [decision records](docs/adr/) for the reasons, and a [FINOS CALM](https://calm.finos.org) model that the [diagrams](calm-architecture/diagrams.md) are generated from.

The diagrams are generated with CALM's own tool and a template from [`calm-views`](https://github.com/Architecture-Squad/calm-views), our open-source Claude Code skill. It gives two views of the same model: a high-level one, and a technical one with hosting, network hops, protocols and access.

Claude compares each change with the model and the decision records, and flags any drift. A person then decides whether to stop, correct the code or change the architecture. Checks on every push fail if the model is invalid or the diagrams are out of date.

[How this project uses architecture as code](calm-architecture/README.md) explains the method, follows one real change from start to finish, and shows how to try it yourself.

## Privacy

**What is stored**

| What | Why |
|---|---|
| Your name and Google account ID | To recognise you when you sign in |
| Your time zone | So "today" and your week are right where you are |
| Your sessions: date, practice, effort, credits and any note you add | They are your training log |
| Your weekly target profile and targets | To show your week against them |
| While you're signed in: Google's sign-in token, the basic profile that comes with it (your name and a link to your profile picture), and the IP address you signed in from | To keep you signed in. This is deleted when you sign out, or about 30 days after your last visit |

**What is not stored:** your Google password, email address, contacts, GPS location or payment details.

Notes are free text and are stored as you write them, so leave out anything you'd rather not have saved.

The app's owner keeps backups on their own computer. They hold accounts and training, but not sign-ins. Something you delete can stay in older backups.

The web client's own Privacy page also covers what stays on your device.

## Run it locally

You need Java 25 and Docker, with Docker running.

1. To sign in, create a Google OAuth web client with the redirect address `http://localhost:8080/login/oauth2/code/google`. Copy `.env.example` to `.env`, which Git ignores, and add the client's ID and secret. You can skip this if you only want to run the tests.

2. Start the server. This also starts a local Postgres database.

   ```
   ./mvnw spring-boot:run
   ```

   In PowerShell, use `.\mvnw.cmd` instead of `./mvnw`.

3. Check that it's running at http://localhost:8080/api/health.

4. To sign in without a web client, open http://localhost:8080/oauth2/authorization/google. You'll land on a "not found" page, because the API has no pages of its own. You're signed in, so http://localhost:8080/api/catalog now answers.

To build it and run the tests, use `./mvnw verify`. The tests start their own temporary database.

## Check for secrets before pushing

A Git hook scans your commits with [gitleaks](https://github.com/gitleaks/gitleaks) before each push, and stops the push if it finds a possible secret. Set it up once on each computer:

1. Install gitleaks. On Windows, use `winget install Gitleaks.Gitleaks`, then restart your terminal and editor.
2. From the project root, copy the hook to where Git looks for it. Do this again if the hook changes.

   ```
   cp scripts/pre-push .git/hooks/pre-push
   ```

   On Mac or Linux, also run `chmod +x .git/hooks/pre-push`.

## Contributing

Questions, ideas and bug reports are welcome as [issues](https://github.com/humaamrahman/ironwood-method/issues). Pull requests from outside aren't accepted at the moment.

## Rights

All rights reserved. You're welcome to read the code and documents here, but no licence is given to use, copy or distribute them.
