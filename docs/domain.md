# Domain Model and Rules

What the API stores, the rules it follows and how they are tested. The principles behind them are in [philosophy.md](philosophy.md), and the practices and their credits are in [activities.md](activities.md).

## Entities

| Entity | Holds |
|---|---|
| User | Google account ID, name, time zone |
| Modality | One of the four: conditioning, strength, power, joint health and mobility |
| Method | Name, modality, description |
| Practice | Name, whether it is a skill practice, default methods in order, optional extra question |
| Session | User, date, practice, effort (0.5 or 1), optional note |
| Credit | Session, method, value |
| Target profile | A target for each modality |
| Weekly block | User, start date, profile, and a copy of its targets |

## Rules

### Credits
- The trainee's judgment sets every score. The API saves the credits it is given, and refuses only a malformed request, such as an unknown method.
- There is no upper limit on a credit or a total.
- Credits are saved with the session, so changing a practice's defaults never rewrites history.
- Weekly totals are added up when needed, and never stored.
- Saving the same entry twice never logs it twice.

### Weeks and targets
- A block runs Monday to Sunday in the user's time zone. A session counts in the week of its date.
- Targets are suggested floors, never ceilings. The API sends the real total and the target, and no warning.
- Switching profile changes the current block only. Past blocks keep the targets they had.
- A new block starts with the profile of the latest earlier block, or Balanced if there is none.

| Profile | Conditioning | Strength | Power | Joint health and mobility |
|---|---|---|---|---|
| Balanced | 2 | 2 | 2 | 2 |
| Rehab | 2 | 1 | 1 | 4 |
| Warrior | 3 | 3 | 3 | 2 |

### Skill practice and insights
- Skill earns no credit and has no target. The API counts how often each skill was practised.
- "The last 4 weeks" are the 28 days up to today, or up to the end of an earlier week.
- Insights are information only. They never affect a credit.

### Accounts
- People see and change only their own data. Someone else's session looks the same as one that doesn't exist.

## Acceptance checks

| # | Check |
|---|---|
| 1 | A full sprint session adds 1 to power and 1 to conditioning |
| 2 | A full kettlebell session with overhead pressing adds 1 power, 1 conditioning and 2 strength |
| 3 | A partial mace session adds 0.5 power and 1 strength (0.5 rotational, 0.5 pull) |
| 4 | Lowering one credit changes only that credit |
| 5 | 5 credits against a target of 2 is reported as 5 |
| 6 | Changing a practice's defaults leaves saved sessions unchanged |
| 7 | Switching to Rehab changes this block's targets and no earlier block's |
| 8 | One user can't see, change or delete another user's sessions |
| 9 | A full light club session adds 1 to joint health and mobility, for shoulder, and nothing else |
| 10 | "Other joint or mobility work" adds only to the Other method |

The rules are tested in plain Java in `src/test/java/com/trainingtracker/domain`, and through the API against a real Postgres in the other test packages. A client fills in the default credits before saving, so checks 1 to 3 also depend on the client.

The comments in some early migrations mention `specs/` and `docs/taxonomy.md`. Those files are not in this repository, and what the API needs from them is above. The comments stay, because a released migration is never edited.
