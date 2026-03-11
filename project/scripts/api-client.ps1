# PowerShell скрипт полного взаимодействия с API IT BOOK
param($BaseUrl = "http://localhost:8080")

Write-Host "=== IT BOOK API Client ==="
Write-Host "Base URL: $BaseUrl`n"

Write-Host "1. Получить все курсы"
Invoke-RestMethod -Uri "$BaseUrl/api/courses" -Method Get | ConvertTo-Json -Depth 2

Write-Host "`n2. Регистрация"
$body = @{email="newuser@test.com"; password="pass123"; fullName="New User"} | ConvertTo-Json
try { Invoke-RestMethod -Uri "$BaseUrl/api/auth/register" -Method Post -Body $body -ContentType "application/json" } catch { $_.Exception.Message }

Write-Host "`n3. Вход"
$loginBody = @{email="student@itbook.com"; password="student123"} | ConvertTo-Json
Invoke-RestMethod -Uri "$BaseUrl/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json" | ConvertTo-Json

Write-Host "`n4. Статьи"
Invoke-RestMethod -Uri "$BaseUrl/api/articles/approved" -Method Get | ConvertTo-Json -Depth 2

Write-Host "`n=== Готово ==="
