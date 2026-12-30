# Puts a backup into a new, empty database. It never replaces existing data. See docs/backups.md.
param([Parameter(Mandatory)][string]$File)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'common.ps1')

$url = Get-BackupSetting 'RESTORE_DATABASE_URL'
Assert-DirectAddress $url
$backup = Get-Item -LiteralPath $File

try {
    $env:DATABASE_URL = $url
    # All or nothing. If the database already has these tables, it stops and changes nothing.
    docker run --rm -e DATABASE_URL --mount "type=bind,source=$($backup.DirectoryName),target=/backups,readonly" $PostgresImage sh -c "set -f; pg_restore --dbname=`$DATABASE_URL --no-owner --no-acl --single-transaction --exit-on-error '/backups/$($backup.Name)'"
    Assert-LastCommand 'Nothing was restored. The database has to be new and empty.'
    Write-Host 'Restored. Everyone will need to sign in again.'
} finally {
    Remove-Item Env:DATABASE_URL -ErrorAction SilentlyContinue
}
