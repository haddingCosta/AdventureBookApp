$OutputZip = Join-Path (Split-Path (Get-Location).Path -Parent) "adventure-book-app-snapshot.zip"
$DumpFileName = "snapshot-all-contents.txt"
$ExcludeDirs = @(".git", ".idea", "target", "node_modules", "dist", ".angular", ".mvn", ".vscode")
$ExcludeFiles = @("adventure-book-app-snapshot.zip", $DumpFileName, "*.log")

$TextExtensions = @(
    ".java", ".kt", ".kts", ".xml", ".yml", ".yaml", ".properties",
    ".sql", ".json", ".md", ".ps1", ".sh", ".cmd", ".bat",
    ".ts", ".html", ".scss", ".css", ".js", ".txt", ".cfg", ".conf"
)

$TextFileNames = @(
    ".gitignore", ".editorconfig", "dockerfile", "compose.yaml", "docker-compose.yml"
)

if (Test-Path $OutputZip) {
    Remove-Item $OutputZip -Force
}

$RootPath = (Get-Location).Path
$TempDir = Join-Path ([System.IO.Path]::GetTempPath()) ("snapshot_" + [Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $TempDir | Out-Null

try {
    $selectedFiles = Get-ChildItem -Path $RootPath -Recurse -Force | Where-Object {
        $relativePath = $_.FullName.Substring($RootPath.Length).TrimStart('\', '/')
        $parts = $relativePath -split '[\\/]'

        $inExcludedDir = $false
        foreach ($part in $parts) {
            if ($ExcludeDirs -contains $part) {
                $inExcludedDir = $true
                break
            }
        }

        if ($inExcludedDir) { return $false }

        if (-not $_.PSIsContainer) {
            foreach ($pattern in $ExcludeFiles) {
                if ($_.Name -like $pattern) { return $false }
            }
        }

        return $true
    }

    $dumpBuilder = New-Object System.Text.StringBuilder

    foreach ($item in $selectedFiles) {
        $relativePath = $item.FullName.Substring($RootPath.Length).TrimStart('\', '/')
        $destPath = Join-Path $TempDir $relativePath

        if ($item.PSIsContainer) {
            New-Item -ItemType Directory -Path $destPath -Force | Out-Null
        } else {
            $destParent = Split-Path $destPath -Parent
            if (-not (Test-Path $destParent)) {
                New-Item -ItemType Directory -Path $destParent -Force | Out-Null
            }
            Copy-Item $item.FullName -Destination $destPath -Force

            $ext = $item.Extension.ToLowerInvariant()
            $fileNameLower = $item.Name.ToLowerInvariant()
            if (($TextExtensions -contains $ext) -or ($TextFileNames -contains $fileNameLower)) {
                [void]$dumpBuilder.AppendLine("================================================================================")
                [void]$dumpBuilder.AppendLine("FILE: $relativePath")
                [void]$dumpBuilder.AppendLine("================================================================================")
                [void]$dumpBuilder.AppendLine((Get-Content -Path $item.FullName -Raw -Encoding UTF8))
                [void]$dumpBuilder.AppendLine("")
            }
        }
    }

    $dumpPath = Join-Path $TempDir $DumpFileName
    [System.IO.File]::WriteAllText($dumpPath, $dumpBuilder.ToString(), [System.Text.UTF8Encoding]::new($false))

    Compress-Archive -Path (Join-Path $TempDir "*") -DestinationPath $OutputZip -Force
    Write-Host "Snapshot criado com sucesso em: $OutputZip" -ForegroundColor Green
}
finally {
    if (Test-Path $TempDir) {
        Remove-Item $TempDir -Recurse -Force
    }
}