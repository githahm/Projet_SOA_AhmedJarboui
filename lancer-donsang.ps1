# =====================================================================
#  Lance DonSang en un clic : service SOAP, API REST, puis l'interface JavaFX.
#  - Chaque service s'ouvre dans sa propre fenêtre (fermez-la pour l'arrêter).
#  - Un service déjà démarré n'est pas relancé.
#  Utilisation : double-cliquer sur DonSang.bat (ou le raccourci du Bureau).
# =====================================================================

$ErrorActionPreference = 'Stop'
$projet = $PSScriptRoot

# --- Chemins à adapter si votre installation change -------------------
$env:JAVA_HOME = 'C:\Users\DELL\.jdks\ms-21.0.9'
$mvn = 'C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.3\plugins\maven\lib\maven3\bin\mvn.cmd'
$soapUrl = 'http://localhost:8081/donsang/ServiceDonSang?wsdl'
$restUrl = 'http://localhost:8080/donsang/api/centres'
# ----------------------------------------------------------------------

$Host.UI.RawUI.WindowTitle = 'DonSang - lanceur'
Set-Location $projet

function Test-Url([string]$url) {
    try { Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3 | Out-Null; return $true }
    catch { return $false }
}

function Start-Service-DonSang([string]$titre, [string]$goal) {
    $cmd = "`$Host.UI.RawUI.WindowTitle = '$titre'; `$env:JAVA_HOME = '$env:JAVA_HOME'; & '$mvn' -q $goal"
    Start-Process powershell -WorkingDirectory $projet -ArgumentList '-NoExit', '-NoProfile', '-Command', $cmd | Out-Null
}

Write-Host '=== DonSang ===' -ForegroundColor Red

# 0. Vérifications
if (-not (Test-Path "$env:JAVA_HOME\bin\java.exe")) { Write-Host "JDK introuvable : $env:JAVA_HOME" -ForegroundColor Yellow; Read-Host 'Entrée pour quitter'; exit 1 }
if (-not (Test-Path $mvn)) { Write-Host "Maven introuvable : $mvn" -ForegroundColor Yellow; Read-Host 'Entrée pour quitter'; exit 1 }
$mysql = Get-Service -Name 'MySQL97' -ErrorAction SilentlyContinue
if ($mysql -and $mysql.Status -ne 'Running') {
    Write-Host "Le service MySQL97 est arrêté : démarrez-le (Start-Service MySQL97 en administrateur)." -ForegroundColor Yellow
}

# 1. Compilation au premier lancement
if (-not (Test-Path "$projet\donsang-client\target\classes")) {
    Write-Host 'Première utilisation : compilation du projet (1 à 2 minutes)...'
    & $mvn -q install -DskipTests
}

# 2. Service SOAP
if (Test-Url $soapUrl) { Write-Host 'SOAP déjà démarré (port 8081).' }
else { Write-Host 'Démarrage du service SOAP (port 8081)...'; Start-Service-DonSang 'DonSang - SOAP :8081' '-pl donsang-soap exec:java' }

# 3. API REST
if (Test-Url $restUrl) { Write-Host 'REST déjà démarré (port 8080).' }
else { Write-Host "Démarrage de l'API REST (port 8080)..."; Start-Service-DonSang 'DonSang - REST :8080' '-pl donsang-rest jetty:run' }

# 4. Attente des deux services (3 minutes maximum)
Write-Host 'Attente des services' -NoNewline
$limite = (Get-Date).AddMinutes(3)
while (-not ((Test-Url $soapUrl) -and (Test-Url $restUrl))) {
    if ((Get-Date) -gt $limite) {
        Write-Host ''
        Write-Host 'Les services ne répondent pas : regardez les fenêtres SOAP et REST pour voir l''erreur.' -ForegroundColor Yellow
        Read-Host 'Entrée pour quitter'; exit 1
    }
    Write-Host '.' -NoNewline
    Start-Sleep -Seconds 2
}
Write-Host ' OK'

# 5. Interface graphique (cette fenêtre se ferme quand vous fermez l'application)
Write-Host "Ouverture de l'interface JavaFX..."
& $mvn -q -pl donsang-client javafx:run
