# ADR 0005: A faster first load

- **Status:** Accepted. Both trials are finished: CDN caching is kept, and the AOT cache was dropped.
- **Date:** 2026-12-29
- **Extends:** ADR 0001
- **Changed by:** [ADR 0006](0006-split-repositories.md), which hosts the page separately. The page no longer needs the server at all, so its caching rules moved out of the API. The rule that personal data is never cached, and the measurements, still apply.

## Context

The server stops after about 5 idle minutes. On 29 December 2026, the first request after that took 16 to 19 seconds in three measurements. The server also sends the page itself, and nothing is cached, so even the welcome screen waits.

There are two separate waits: seeing the page, and the server waking up. In a local test limited to 1 CPU, Java took 8 to 9 seconds to start (ADR 0001). How the wait divides between Java, the database and Vercel is under Measurements.

## Decision

The app stays in one container. Three changes work on different parts of the wait:

1. **Browser caching.** The browser keeps the page and its files. Files whose names change with their content are kept for a year. The browser checks for a new page on each visit.
2. **CDN caching.** Vercel's CDN keeps copies too, which also helps people on their first visit. Vercel doesn't document this for containers, but it worked on a preview.
3. **A page that doesn't wait.** The welcome screen shows before the server answers, and asks for the account in the background, which wakes the server while people read.

A fourth change, saving Java's startup work in an AOT cache, was tried and dropped. The reason is under Measurements.

**Personal data is never cached.** Only the page and its files are, and they are the same for everyone. Everything under `/api` and every sign-in address stays uncached.

## Options considered

| Option | For | Against |
|---|---|---|
| **Browser and CDN caching** (chosen) | The page appears without the server. Free | Doesn't shorten the wait for data |
| **AOT cache** (tried and dropped) | Shortens the wake-up for everyone. Free | Java rejected it on Vercel. A more complex image build |
| **Keep the server awake with regular requests** | Avoids most wake-ups | Uses up the free plan's limits, and Vercel can pause the app if they are exceeded |
| **Host the page separately from the API** | The page would never wait | Another deployment to manage, and no faster than caching |
| **Move to another host, or pay for a server that is always on** | Could remove the wait | A migration, and possibly a monthly cost |
| **Compile to a native program** | Very fast start | Slower, more fragile builds, and libraries need extra setup |

If the wake-up is still too long after these changes, moving host is the next option to compare.

## Consequences

- Signing in, loading data and saving still wait for the server to wake.
- After a release, people must get the new page. The page is checked on every visit, and its files get new names when they change.
- The page and its files must be sent without cookies, or the CDN won't keep them.
- The wake-up itself is no shorter. People see the welcome screen while it happens.

## Measurements

| When | First request after sleeping |
|---|---|
| Before these changes, 29 December 2026 | 16 to 19 seconds |

**CDN caching works.** On a Vercel preview on 29 December 2026, the CDN kept the page and its files. The page took about 0.13 seconds while the server was asleep. The API responses tested were not kept.

**Where the wake-up goes.** Three wake-ups on the same preview took 17 to 18 seconds, one of them after the database had been idle for over 6 minutes:

| Part | Time |
|---|---|
| Vercel starting the container | About 0.5 seconds |
| The database: connecting and checking its tables | About 1.2 seconds |
| Java | About 15 to 16 seconds |

**The AOT cache worked locally.** With 1 CPU and 2 GB of memory, the middle start time fell from about 26 seconds (3 runs) to about 12 seconds (11 runs). The times varied a lot: the slowest cached run took 25 seconds. The cache added about 150 MB to the image.

**Why it was dropped.** On two Vercel previews, Java rejected the cache at every start, because the date on the app's main file had changed since the cache was made. Giving the file a fixed date in the build didn't help, so Vercel probably sets the dates itself. The server still started normally, without the cache. Resetting the dates at every start might have worked, but it was not tried, because it would add a workaround that depends on how Vercel handles files.

The previews used a temporary, empty database of their own, with no real training data.
