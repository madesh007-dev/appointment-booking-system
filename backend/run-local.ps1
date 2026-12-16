$ErrorActionPreference = "Stop"
$envFile = Join-Path $PSScriptRoot ".env.local"

if (-not (Test-Path $envFile)) {
    throw "Create backend\.env.local from backend\.env.example before starting the API."
}

$allowedNames = @(
    "DB_URL",
    "DB_USERNAME",
    "DB_PASSWORD",
    "JWT_SECRET",
    "APP_CORS_ALLOWED_ORIGINS"
)

foreach ($line in Get-Content $envFile) {
    $trimmedLine = $line.Trim()
    if ($trimmedLine.Length -eq 0 -or $trimmedLine.StartsWith("#")) {
        continue
    }

    $separator = $trimmedLine.IndexOf("=")
    if ($separator -lt 1) {
        throw "Invalid environment entry in backend\.env.local."
    }

    $name = $trimmedLine.Substring(0, $separator).Trim()
    $value = $trimmedLine.Substring($separator + 1).Trim()
    if ($name -notin $allowedNames) {
        throw "Unsupported environment variable name in backend\.env.local."
    }

    if ($value.Length -ge 2 -and $value.StartsWith('"') -and $value.EndsWith('"')) {
        $value = $value.Substring(1, $value.Length - 2)
    }
    [Environment]::SetEnvironmentVariable($name, $value, "Process")
}

foreach ($name in @("DB_URL", "DB_USERNAME", "DB_PASSWORD", "JWT_SECRET")) {
    if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($name, "Process"))) {
        throw "Required environment variable $name is missing from backend\.env.local."
    }
}

try {
    $jwtKey = [Convert]::FromBase64String($env:JWT_SECRET)
} catch {
    throw "JWT_SECRET must contain a Base64-encoded key."
}
if ($jwtKey.Length -lt 32) {
    throw "JWT_SECRET must decode to at least 32 bytes."
}

Set-Location $PSScriptRoot
mvn spring-boot:run
