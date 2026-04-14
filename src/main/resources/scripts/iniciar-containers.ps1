
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Cache Distribuido com Redis" -ForegroundColor Cyan
Write-Host "  Iniciando containers..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

try {
    # Verificar se Docker está rodando
    docker info > $null 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERRO: Docker Desktop nao esta rodando!" -ForegroundColor Red
        Write-Host "Por favor, inicie o Docker Desktop primeiro." -ForegroundColor Yellow
        pause
        exit 1
    }

    # Salvar diretório atual
    $originalLocation = Get-Location

    # Ir para raiz do projeto
    Write-Host "Localizando pasta docker..." -ForegroundColor Yellow
    Set-Location (Resolve-Path "..\..\..\..")

    # Validar pasta docker
    if (-not (Test-Path "docker")) {
        throw "Pasta 'docker' nao encontrada na raiz do projeto!"
    }

    # Validar docker-compose
    if (-not (Test-Path "docker\docker-compose.yml")) {
        throw "Arquivo docker-compose.yml nao encontrado em docker/"
    }

    # Entrar na pasta docker
    Set-Location "docker"

    # Parar containers antigos
    Write-Host "Parando containers antigos..." -ForegroundColor Yellow
    docker-compose down | Out-Null

    # Subir containers
    Write-Host "Subindo containers..." -ForegroundColor Green
    docker-compose up -d

    # Status
    Write-Host ""
    Write-Host "Containers em execucao:" -ForegroundColor Green
    docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "Servicos disponiveis:" -ForegroundColor Green
    Write-Host "Redis: localhost:6379" -ForegroundColor White
    Write-Host "PostgreSQL: localhost:5432" -ForegroundColor White
    Write-Host "Redis Insight: http://localhost:5540" -ForegroundColor White
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""

    Write-Host "Usuario: admin" -ForegroundColor Yellow
    Write-Host "Senha: 123456" -ForegroundColor Yellow
    Write-Host "Database: ingressos_db" -ForegroundColor Yellow
    Write-Host ""

    Write-Host "Para parar os containers, execute o script parar-containers.ps1" -ForegroundColor Gray
}
catch {
    Write-Host "ERRO: $($_.Exception.Message)" -ForegroundColor Red
}
finally {
    # Voltar para pasta original
    if ($originalLocation) {
        Set-Location $originalLocation
    }
}