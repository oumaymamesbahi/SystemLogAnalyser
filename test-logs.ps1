# ============================================================================
# Script de Test - Système d'Analyse Intelligente de Logs
# ============================================================================
# Ce script génère différents types de logs pour tester toutes les 
# fonctionnalités du système d'analyse
# ============================================================================

Write-Host "`n================================================================" -ForegroundColor Cyan
Write-Host "   Script de Test - Analyse Intelligente de Logs" -ForegroundColor Cyan
Write-Host "================================================================`n" -ForegroundColor Cyan

# Créer les répertoires nécessaires
Write-Host "Creation des repertoires de logs..." -ForegroundColor Yellow
$directories = @(
    "C:\logs",
    "C:\logs\web",
    "C:\logs\database",
    "C:\logs\security",
    "C:\logs\system",
    "C:\logs\errors"
)

foreach ($dir in $directories) {
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Force -Path $dir | Out-Null
        Write-Host "  [OK] Cree: $dir" -ForegroundColor Green
    } else {
        Write-Host "  [INFO] Existe deja: $dir" -ForegroundColor Gray
    }
}

Start-Sleep -Seconds 1

# ============================================================================
# TEST 1: Logs normaux (INFO)
# ============================================================================
Write-Host "`n===============================================" -ForegroundColor Green
Write-Host "TEST 1: Logs normaux (INFO)" -ForegroundColor Green
Write-Host "===============================================" -ForegroundColor Green

$normalLogs = @(
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: Application started successfully user_id=1",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: User login successful user_id=42 username=john ip_address=192.168.1.10",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: User login successful user_id=43 username=alice ip_address=192.168.1.11",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: Data processing completed user_id=42",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] INFO: Report generated successfully user_id=1"
)

foreach ($log in $normalLogs) {
    Add-Content -Path 'C:\logs\test.log' -Value $log
    Write-Host "  [OK] $log" -ForegroundColor Gray
    Start-Sleep -Milliseconds 200
}

# ============================================================================
# TEST 2: Pic d'erreurs (devrait déclencher SPIKE_IN_ERRORS)
# ============================================================================
Write-Host "`n===============================================" -ForegroundColor Yellow
Write-Host "TEST 2: Pic d'erreurs (SPIKE_IN_ERRORS)" -ForegroundColor Yellow
Write-Host "Generation de 15 erreurs en moins d'une minute..." -ForegroundColor Yellow
Write-Host "===============================================" -ForegroundColor Yellow

for ($i = 1; $i -le 15; $i++) {
    $errorLog = "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: Database connection failed - Connection timeout user_id=$i"
    Add-Content -Path 'C:\logs\test.log' -Value $errorLog
    Write-Host "  [ERROR] Erreur $i/15" -ForegroundColor Red
    Start-Sleep -Milliseconds 100
}

Start-Sleep -Seconds 2

# ============================================================================
# TEST 3: Attaque Brute Force (BRUTE_FORCE_ATTACK)
# ============================================================================
Write-Host "`n===============================================" -ForegroundColor Red
Write-Host "TEST 3: Attaque Brute Force (BRUTE_FORCE_ATTACK)" -ForegroundColor Red
Write-Host "Generation de 7 tentatives de login echouees..." -ForegroundColor Red
Write-Host "===============================================" -ForegroundColor Red

for ($i = 1; $i -le 7; $i++) {
    $bruteForceLog = "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] WARN: Failed login attempt username=admin ip_address=192.168.1.100 session_id=sess_$i"
    Add-Content -Path 'C:\logs\test.log' -Value $bruteForceLog
    Write-Host "  [ATTACK] Tentative $i/7 depuis 192.168.1.100" -ForegroundColor Red
    Start-Sleep -Milliseconds 300
}

Start-Sleep -Seconds 2

# ============================================================================
# TEST 4: Menaces de sécurité (SECURITY_THREAT)
# ============================================================================
Write-Host "`n===============================================" -ForegroundColor Red
Write-Host "TEST 4: Menaces de securite (SECURITY_THREAT)" -ForegroundColor Red
Write-Host "===============================================" -ForegroundColor Red

$securityThreats = @(
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: SQL injection attempt detected: SELECT * FROM users WHERE id='1' OR '1'='1' ip_address=10.0.0.50",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: XSS attempt blocked: <script>alert('xss')</script> ip_address=10.0.0.51",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: Path traversal attempt: ../../etc/passwd ip_address=10.0.0.52",
    "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] ERROR: Command injection detected: ; rm -rf / ip_address=10.0.0.53"
)

foreach ($threat in $securityThreats) {
    Add-Content -Path 'C:\logs\test.log' -Value $threat
    Write-Host "  [THREAT] $threat" -ForegroundColor Red
    Start-Sleep -Milliseconds 500
}

Write-Host "`n================================================================" -ForegroundColor Green
Write-Host "              TESTS TERMINES AVEC SUCCES !" -ForegroundColor Green
Write-Host "================================================================" -ForegroundColor Green

Write-Host "`nResume des tests generes:" -ForegroundColor Cyan
Write-Host "  [OK] Logs normaux (5 logs INFO)" -ForegroundColor Green
Write-Host "  [WARN] Pic d'erreurs (15 erreurs)" -ForegroundColor Yellow
Write-Host "  [ATTACK] Attaque brute force (7 tentatives)" -ForegroundColor Red
Write-Host "  [THREAT] Menaces de securite (4 types d'attaques)" -ForegroundColor Red

Write-Host "`nAnomalies attendues:" -ForegroundColor Yellow
Write-Host "  1. SPIKE_IN_ERRORS (15 erreurs en <1 min)" -ForegroundColor Red
Write-Host "  2. BRUTE_FORCE_ATTACK (7 tentatives login)" -ForegroundColor Red
Write-Host "  3. SECURITY_THREAT (SQL injection, XSS, etc.)" -ForegroundColor Red

Write-Host "`nVerifiez votre application Java pour voir les anomalies detectees !" -ForegroundColor Cyan
Write-Host "Bon test !`n" -ForegroundColor Green




