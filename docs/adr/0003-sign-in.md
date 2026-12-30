# ADR 0003: How people sign in and stay signed in

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

ADR 0001 chose Google sign-in with a session cookie. The server stops when idle, so it can't keep sign-ins in memory. The app is used on a phone a few times a week.

## Decision

- **What is stored:** Google's ID for the person, their name and their time zone. The app doesn't ask Google for an email address.
- **What a sign-in holds:** while someone is signed in, Spring Security also keeps Google's sign-in token, the basic profile that comes with it and the IP address they signed in from. It is deleted when they sign out or the sign-in ends.
- **Staying signed in:** a sign-in ends 30 days after the last visit. Spring Session keeps sign-ins in Postgres.
- **Time zone:** follows the person's device. Sessions are saved with a date, so a new time zone never moves them.
- **Access:** everything under `/api` needs a sign-in, except the health check. Without one, the API answers 401 and the web app shows the sign-in button.
- **Changes need a CSRF token**, which the web app copies from a cookie into a header.

## Options considered

- **Store email too:** makes accounts easier to recognise, but it is more personal data to protect.
- **Sign out when the browser closes:** safer on shared devices, but means signing in often.
- **Fix the time zone at the first sign-in:** simpler, but "today" would be wrong after a move.

## Consequences

- The cookie is only sent at sign-in, so it is set to last 400 days, the most browsers allow. The server applies the 30-day limit. Someone who never stops using the app signs in again after 400 days.
- Every signed-in request reads the session from the database.
- Someone using a shared device has to sign out themselves.
- Accounts can't be matched to an email address if someone loses access to their Google account.
- Anyone with a Google account can sign in. Google's testing mode doesn't limit it to listed test users, because the app asks only for basic sign-in details. (Corrected on 2026-12-30: this ADR first said that it did.)
