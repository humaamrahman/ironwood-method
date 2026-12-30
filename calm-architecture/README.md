# Architecture under version control

**How does this project use architecture as code?** The architecture of [Ironwood Method](../README.md) is one JSON model, kept in Git next to the code:

- **The diagrams are generated** from the model, never drawn by hand. [`calm-views`](https://github.com/Architecture-Squad/calm-views), our open-source Claude Code skill, adds a technical view that CALM's standard output doesn't have.
- **[Decision records](../docs/adr/)** (ADRs) hold the reasons behind it.
- **Claude compares each change** with the model and the decision records, and flags any difference.
- **A person decides** what to do about it.

To see the result, open the [diagrams](diagrams.md). To run it yourself, go to [Try it](#try-it).

## What's in this folder

| File | What it is | Edit by hand? |
|---|---|---|
| [`training-tracker.architecture.json`](training-tracker.architecture.json) | The model, and the only source for the diagrams | Yes |
| [`diagrams.template.hbs`](diagrams.template.hbs) | How the diagrams and tables are laid out | Yes |
| [`diagrams.md`](diagrams.md) | The generated diagrams and tables | No, it is overwritten |

The model is written in CALM, the [Common Architecture Language Model](https://calm.finos.org) from FINOS. CALM describes an architecture as JSON, so it can be checked by a tool, compared between versions and reviewed like code.

## What the model describes

| CALM term | Here |
|---|---|
| **Nodes** | The API, database, web client, Google Sign-In, hosting platforms, edge networks, container and backup script |
| **Interfaces** | The protocol and port each part is reached on |
| **Relationships** | Who connects to what, and what runs where |
| **Flows** | Signing in and logging a session, step by step |
| **ADRs** | Links to the [decision records](../docs/adr/), which hold the reasons |

The official web client is closed source, so the model shows it as a black box: what it calls, but not how it is built.

The layers inside the API, such as controllers and services, are not in the model yet. They are described in [ADR 0001](../docs/adr/0001-architecture.md).

## The method

| Part | Job |
|---|---|
| CALM model | Holds the architecture |
| [`calm-views`](https://github.com/Architecture-Squad/calm-views) | Supplies the diagram template, the extra fields and a checker that finds gaps |
| CALM CLI | Validates the model and generates the diagrams |
| Claude | Compares each change with the model and the decision records, and flags drift |
| A person | Decides what to do about it |

One model produces two views of the same system:

- **High-level view:** the main parts and what they do for each other.
- **Technical view:** where each part runs, with every network hop, protocol, port and form of access.

The standard output of CALM's `docify` command doesn't include the technical view. `calm-views` adds it, with a template and a few extra fields. We then follow five habits.

### 1. Start from what is really there

Read the code, configuration and hosting before the model. Ask about anything that is only assumed. Never put a password or key in the model, only where it is kept.

### 2. Put the detail in the model

The diagrams are overwritten each time, so detail added there is lost. These `metadata` fields carry it instead:

| Field | Meaning |
|---|---|
| `technology` | What a part is built with |
| `region` | Where it is hosted |
| `access` | How the caller proves who it is |
| `view` | Limits a relationship to the `high-level` or `detailed` view. Without it, the relationship is in both |

They are the `calm-views` convention, not part of the CALM standard. Protocols and ports go on each part's interfaces. FINOS's guidance recommends this for protocols, but the CALM 1.4 schema doesn't define either field.

### 3. Show the hidden hops

"The web client calls the API" is true, but each request really passes through two edge networks: the client's and the API's. The model holds both versions:

| Relationship | View |
|---|---|
| `web-app-calls-training-api` | `high-level` |
| `web-app-sends-to-web-client-edge` | `detailed` |
| `web-client-edge-forwards-to-vercel-edge` | `detailed` |
| `vercel-edge-forwards-to-training-api` | `detailed` |

This is the last of them, as it appears in the model:

```json
{
  "unique-id": "vercel-edge-forwards-to-training-api",
  "description": "Forwards every request to",
  "metadata": {
    "view": "detailed",
    "access": "Passes on the cookie and token, which the API checks"
  },
  "relationship-type": {
    "connects": {
      "source": { "node": "vercel-edge" },
      "destination": {
        "node": "training-api",
        "interfaces": ["training-api-http"]
      }
    }
  }
}
```

### 4. Model where things run

`deployed-in` relationships say what runs where. The API runs in a container, and the container runs on Vercel, so the technical view draws them as nested boxes.

### 5. Check, generate, then look

Validate the model, generate the diagrams and look at them as drawn. A valid model can still make a confusing picture.

## How a change is made

The project's own instructions, in [`CLAUDE.md`](../CLAUDE.md#check-for-architecture-drift), tell Claude to check for drift on every change. Nobody has to remember to ask.

1. **Compare.** Claude compares the change with the decision records and the model three times: before coding, while coding and before finishing. It reports the result even if there is no drift.
2. **Flag.** If they disagree, or the code has already drifted, it stops that part, explains the difference and recommends what to do.
3. **Decide.** A person chooses one of three outcomes:
   - stop the change
   - correct the code to fit the architecture
   - change the architecture.
4. **Record.** An agreed architecture change updates the decision record, model and diagrams along with the code. Git then shows what changed, when and why.

### One change, start to finish

The app's first load took 16 to 19 seconds when the server had been idle. This is how the fix went through the architecture:

| Step | What happened |
|---|---|
| **Decide** | Six options were compared. Caching the page and speeding up Java's start were chosen, partly as trials. Moving host was kept for later |
| **Change together** | The caching code, its tests, the model and the diagrams changed in one commit |
| **Learn** | Tests on Vercel showed that caching worked. The faster Java start didn't, so it was dropped and the reason recorded |

In the second step, the model's description of how the edge network reaches the API changed by one line:

```diff
-      "description": "Forwards every request to",
+      "description": "Forwards every request it has no copy for to",
```

The connections table in the diagrams changed with it, because it is generated from that line. [ADR 0005](../docs/adr/0005-faster-first-load.md) has the options, measurements and reasons.

Those commits were made before this repository began, so they aren't in its history. [ADR 0006](../docs/adr/0006-split-repositories.md) explains why, and is itself the next example: it moved the page to its own host, so the API's edge forwards every request again.

### Two examples of drift

Both come from the first architecture review, on 29 December 2026.

| Drift found | Decision |
|---|---|
| The model still said "planned" after the app went live. It also left out sign-in and the browser's trip to Google | Correct the model |
| One controller read the database directly, against the layers in ADR 0001 | Correct the code. The API's responses didn't change |

The model had passed CALM's strict validation the whole time. Validation shows that a model is well formed, not that it is true.

## Try it

You need Git and Node 24. You don't need Claude, Java or Docker.

1. Get the project:

   ```
   git clone https://github.com/humaamrahman/ironwood-method.git
   cd ironwood-method
   ```

2. Validate the model:

   ```
   npx --yes @finos/calm-cli@1.77.0 validate -a calm-architecture/training-tracker.architecture.json --strict -f pretty
   ```

3. Change something small in the model, such as the `description` of `backup-script-reads-training-database`, then generate the diagrams:

   ```
   npx --yes @finos/calm-cli@1.77.0 docify -a calm-architecture/training-tracker.architecture.json --template calm-architecture/diagrams.template.hbs -o calm-architecture/diagrams.md
   ```

4. Run `git diff` to see the change in both the model and the diagrams.

A new relationship also has to be added to the list in the template's high-level view, unless it belongs only in the technical view. The checker below can do that for you.

## The tools

| Tool | What it does | Where it is |
|---|---|---|
| CALM CLI 1.77.0 | Validates the model and generates the diagrams | Run with `npx`, as above |
| [`calm-views`](https://github.com/Architecture-Squad/calm-views) skill | Packages the method above for Claude Code, with a reusable template and a checker | Its own repository, so other projects can use it. Install it once |
| `calm` skill | General CALM guidance from FINOS | Created by the CALM CLI. Not included here, because it is FINOS's work |

### Install `calm-views`

You need this to change the model with Claude Code the way we do:

```
git clone https://github.com/Architecture-Squad/calm-views.git "$HOME/.claude/skills/calm-views"
```

Its checker finds gaps that validation doesn't, such as a connection with no protocol. Run it from the project root before validating:

```
node "$HOME/.claude/skills/calm-views/scripts/check-views.mjs" calm-architecture/training-tracker.architecture.json calm-architecture/diagrams.template.hbs
```

Add `--fix` to update the template's high-level list.

### Install `calm`

This is optional. Run it from the project root, and don't commit the result:

```
npx --yes @finos/calm-cli@1.77.0 init-ai -p claude
```

### Schema version

The model uses CALM schema 1.4. The `calm` skill still says 1.3 in most places, because that is what CALM's `init-ai` command generates, as of CLI 1.78.1. For this model, 1.4 is right.

## What is checked automatically

[A pipeline](../.github/workflows/checks.yml) runs on every push:

| Check | Automatic? |
|---|---|
| The model is valid CALM | Yes |
| The diagrams match the model | Yes. They are generated again, and the check fails if they differ |
| The API's tests pass | Yes |
| No secrets in the history | Yes, and again before each push from the owner's computer |
| Both views have the detail they need | Not yet. Run by hand, with the `calm-views` checker |
| The code follows the layer rules in ADR 0001 | Not yet. Claude checks, as instructed in `CLAUDE.md` |
| The model tells the truth about the code and hosting | Only in part. Claude checks, and a person decides what to do about any drift |

The last row matters most. The model passed validation the whole time that the drift described above was there, so the pipeline supports Claude's drift check and doesn't replace it.

## Limits and open questions

- **Drift checks are instructed, not enforced.** Claude makes them because `CLAUDE.md` says to, and it can still miss something. The section above says which checks are automatic.
- **How should versions be marked?** Git records every change, but there are no tagged architecture versions yet.
- **Does it scale?** This is one small app with one owner. Several teams or systems would need more, such as shared models and agreed reviewers.
