# Shared by backup.ps1 and restore.ps1.

# The same Postgres version as compose.yaml. The tools must not be older than the database they read.
$PostgresImage = 'postgres:18-alpine'

# Reads one setting from .env.backup, which Git ignores.
function Get-BackupSetting([string]$Name) {
    $file = Join-Path (Split-Path $PSScriptRoot -Parent) '.env.backup'
    if (Test-Path -LiteralPath $file) {
        foreach ($line in Get-Content -LiteralPath $file) {
            if ($line -match "^\s*$Name\s*=\s*(.+?)\s*$") { return $Matches[1].Trim('"', "'") }
        }
    }
    throw "$Name is not set. Add it to $file. See docs/backups.md."
}

function Assert-DirectAddress([string]$Url) {
    if ($Url -match '-pooler\.') {
        throw 'This is a pooled Neon address. Turn off "Connection pooling" in Neon and copy the direct one.'
    }
}

function Assert-LastCommand([string]$Problem) {
    if ($LASTEXITCODE -ne 0) { throw $Problem }
}
