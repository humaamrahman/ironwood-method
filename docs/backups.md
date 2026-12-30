# Backups

A backup is one file with everyone's accounts, sessions, credits and weekly targets. The reasons for doing it this way are in `adr/0004-backups.md`.

The files hold people's names, Google IDs and training, so keep them private. They are saved outside the project, in `Ironwood backups` in your home folder.

## Back up

Docker must be running. From the project folder, in PowerShell:

```
powershell -ExecutionPolicy Bypass -File scripts\backup.ps1
```

The script reads the database, then restores the file into a temporary one to prove that it works. It ends with the number of people and sessions, so you can see that they look right. Add `-Local` to back up the local development database instead.

**Once, before the first live backup:** copy the connection string from Neon, with "Connection pooling" turned off. Put it in a file called `.env.backup` in the project folder, which Git ignores:

```
BACKUP_DATABASE_URL=postgresql://...
```

**How often:** once a week, and before every release that changes the database. Anything logged since the last backup can't be recovered from it. Old backups are never deleted for you.

## Restore

A backup only goes into a new, empty database. Existing data is never replaced.

1. Create a new database in Neon, and add its direct connection string to `.env.backup`:

   ```
   RESTORE_DATABASE_URL=postgresql://...
   ```

2. Restore the file:

   ```
   powershell -ExecutionPolicy Bypass -File scripts\restore.ps1 "C:\path\to\the.dump"
   ```

3. Point the app at the new database in Vercel's settings, and check it before deleting the old one.

Everyone has to sign in again, because sign-ins aren't backed up.

For a mistake noticed within 6 hours, Neon's own restore is quicker and loses less.
