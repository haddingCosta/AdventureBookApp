# ==========================================
# Script de Automação: Keycloak + API
# ==========================================

# 1. Configurações do Keycloak e da API
$tokenUrl = "http://localhost:8080/realms/adventure-realm/protocol/openid-connect/token"
$apiUrl   = "http://localhost:8081/api/adventure/progress?userId=1&bookId=1"

# Credenciais do utilizador de teste no Keycloak
$body = @{
    client_id  = "adventure-client"
    username   = "jogador"     # Altera para o teu username do Keycloak
    password   = "test123" # Altera para a tua password
    grant_type = "password"
}

Write-Host "1. A pedir o token JWT ao Keycloak..." -ForegroundColor Cyan

try {
    # Executa o pedido POST para obter o token (o PowerShell converte automaticamente o JSON de resposta)
    $tokenResponse = Invoke-RestMethod -Uri $tokenUrl -Method Post -Body $body
    $accessToken = $tokenResponse.access_token

    if (-not $accessToken) {
        Write-Host "Erro: O token não foi retornado pelo Keycloak." -ForegroundColor Red
        exit
    }

    Write-Host "Token obtido com sucesso!" -ForegroundColor Green

    # 2. Fazer a chamada à API protegida usando o token extraído
    Write-Host "2. A chamar o endpoint protegido na API..." -ForegroundColor Cyan

    $headers = @{
        "Authorization" = "Bearer $accessToken"
    }

    $apiResponse = Invoke-RestMethod -Uri $apiUrl -Method Get -Headers $headers

    Write-Host "Resposta da API:" -ForegroundColor Green
    $apiResponse | ConvertTo-Json -Depth 5

} catch {
    Write-Host "Ocorreu um erro durante a execução: $_" -ForegroundColor Red
}