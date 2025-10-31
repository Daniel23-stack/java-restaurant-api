# Script to check service status
Write-Host "=== Restaurant Microservices Status ===" -ForegroundColor Cyan
Write-Host ""

# Check MySQL
Write-Host "1. MySQL Database:" -ForegroundColor Yellow
docker ps --filter "name=restaurant-mysql" --format "   Status: {{.Status}}"
Write-Host ""

# Check Table Service
Write-Host "2. Table Service (Port 8080):" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/tables/T001" -Method GET -TimeoutSec 3 -ErrorAction Stop
    Write-Host "   ✓ RUNNING" -ForegroundColor Green
    Write-Host "   Sample response:" -ForegroundColor Gray
    $response | ConvertTo-Json
} catch {
    Write-Host "   ✗ Not yet available" -ForegroundColor Red
    Write-Host "   $($_.Exception.Message)" -ForegroundColor Gray
}
Write-Host ""

# Check Reservation Service
Write-Host "3. Reservation Service (Port 8081):" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/swagger-ui.html" -Method GET -TimeoutSec 3 -UseBasicParsing -ErrorAction Stop
    Write-Host "   ✓ RUNNING" -ForegroundColor Green
    Write-Host "   Swagger UI: http://localhost:8081/swagger-ui.html" -ForegroundColor Gray
} catch {
    Write-Host "   ✗ Not yet available" -ForegroundColor Red
    Write-Host "   $($_.Exception.Message)" -ForegroundColor Gray
}
Write-Host ""

Write-Host "=== API Endpoints ===" -ForegroundColor Cyan
Write-Host "   Table Service:      http://localhost:8080/tables/{tableId}" -ForegroundColor White
Write-Host "   Reservation Service: http://localhost:8081/reservations" -ForegroundColor White
Write-Host "   Swagger (Table):    http://localhost:8080/swagger-ui.html" -ForegroundColor White
Write-Host "   Swagger (Reservation): http://localhost:8081/swagger-ui.html" -ForegroundColor White

