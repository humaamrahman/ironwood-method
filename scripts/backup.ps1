# Saves a copy of the whole database, then proves it works by restoring it into a temporary one.
# It only ever reads the real database. See docs/backups.md.
param(
    # Backs up the local development database instead of the live one.
    [switch]$Local,
    # Outside the project by default, because backups hold people's names and training.
    [string]$Folder = (Join-Path $HOME 'Ironwood backups')
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'common.ps1')

if ($Local) {
    $url = 'postgresql://ironwood:local-only@host.docker.internal:5432/ironwood'
    $source = 'local'
} else {
    $url = Get-BackupSetting 'BACKUP_DATABASE_URL'
    $source = 'live'
}
Assert-DirectAddress $url

$Folder = (New-Item -ItemType Directory -Force -Path $Folder).FullName
$name = "ironwood-$source-$(Get-Date -Format 'yyyy-MM-dd-HHmmss').dump"
$unchecked = "$name.unchecked"
$check = "ironwood-backup-check-$PID"
$checkStarted = $false

try {
    Write-Host "Backing up the $source database..."
    # Passed by name, so the password never appears in a command line.
    $env:DATABASE_URL = $url
    # Sign-ins are left out: they would let whoever holds the file act as someone, and people can just sign in again.
    docker run --rm -e DATABASE_URL --mount "type=bind,source=$Folder,target=/backups" $PostgresImage sh -c "set -f; pg_dump --dbname=`$DATABASE_URL --format=custom --no-owner --no-acl --exclude-table-data=spring_session* --file=/backups/$unchecked"
    Assert-LastCommand 'The backup failed. Nothing was saved.'

    Write-Host 'Checking that it can be restored...'
    docker run --rm --detach --name $check -e POSTGRES_PASSWORD=check --mount "type=bind,source=$Folder,target=/backups,readonly" $PostgresImage | Out-Null
    Assert-LastCommand 'The database for checking the backup did not start.'
    $checkStarted = $true
    # It only answers on this address once it has finished setting up.
    docker exec $check sh -c 'for i in $(seq 60); do pg_isready -q -h 127.0.0.1 && exit 0; sleep 0.5; done; exit 1'
    Assert-LastCommand 'The database for checking the backup did not start.'
    docker exec $check pg_restore -h 127.0.0.1 -U postgres -d postgres --no-owner --no-acl --single-transaction --exit-on-error "/backups/$unchecked"
    Assert-LastCommand 'The backup could not be restored.'
    $people = docker exec $check psql -h 127.0.0.1 -U postgres -tAc 'select count(*) from app_user'
    Assert-LastCommand 'The restored backup could not be read.'
    $sessions = docker exec $check psql -h 127.0.0.1 -U postgres -tAc 'select count(*) from training_session'
    Assert-LastCommand 'The restored backup could not be read.'

    Rename-Item -LiteralPath (Join-Path $Folder $unchecked) -NewName $name
    Write-Host "Saved and checked: $people people, $sessions sessions."
    Write-Host (Join-Path $Folder $name)
} finally {
    Remove-Item Env:DATABASE_URL -ErrorAction SilentlyContinue
    if ($checkStarted) { docker stop $check | Out-Null }
    # Only a backup that was restored successfully keeps its name.
    Remove-Item -LiteralPath (Join-Path $Folder $unchecked) -ErrorAction SilentlyContinue
}
