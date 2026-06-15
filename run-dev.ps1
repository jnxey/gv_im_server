# 加载 .env 并启动 Spring Boot 开发服务
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$envFile = Join-Path $root ".env"

if (-not (Test-Path $envFile)) {
    Write-Error ".env 不存在，请先复制 .env.example 为 .env 并填写配置"
}

Get-Content $envFile | Where-Object { $_ -match '^\s*[^#]' -and $_ -match '=' } | ForEach-Object {
    $name, $value = $_ -split '=', 2
    Set-Item -Path "Env:$($name.Trim())" -Value $value.Trim()
}

Write-Host "Loaded env from .env (PORT=$env:PORT, DB=$env:DB_DATABASE@$env:DB_HOST)"
Set-Location (Join-Path $root "im-app")
mvn spring-boot:run
