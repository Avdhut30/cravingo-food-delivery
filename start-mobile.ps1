param([switch]$CheckOnly)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$interfaces = [System.Net.NetworkInformation.NetworkInterface]::GetAllNetworkInterfaces() |
    Where-Object { $_.OperationalStatus -eq 'Up' -and $_.NetworkInterfaceType -ne 'Loopback' } |
    Sort-Object @{ Expression = { if ($_.NetworkInterfaceType -eq 'Wireless80211') { 0 } else { 1 } } }
$phoneAddresses = @()
foreach ($interface in $interfaces) {
    $properties = $interface.GetIPProperties()
    if ($properties.GatewayAddresses.Count -eq 0) { continue }
    foreach ($address in $properties.UnicastAddresses) {
        if ($address.Address.AddressFamily -eq 'InterNetwork' -and -not $address.Address.ToString().StartsWith('169.254.')) {
            $phoneAddresses += $address.Address.ToString()
        }
    }
}
if ($phoneAddresses.Count -eq 0) { throw 'Connect this PC to Wi-Fi or Ethernet, then retry.' }
Write-Host "`nConnect your phone to the SAME Wi-Fi, then open:" -ForegroundColor Green
foreach ($phoneAddress in $phoneAddresses) { Write-Host "  http://${phoneAddress}:4002" -ForegroundColor Cyan }
Write-Host "Keep this PC awake. Only the app port (4002) is needed; the backend is proxied."
Write-Host "GPS needs HTTPS, or Android USB localhost forwarding. Map-pin selection works on Wi-Fi HTTP.`n"

try {
    $health = Invoke-RestMethod -Uri 'http://127.0.0.1:8082/actuator/health' -TimeoutSec 5
    if ($health.status -ne 'UP') { throw 'Backend health is not UP' }
} catch { throw 'Start Docker Desktop and run bash start-backend.sh in another terminal first.' }
try {
    $proxyHealth = Invoke-RestMethod -Uri 'http://127.0.0.1:4002/backend/actuator/health' -TimeoutSec 3
    if ($proxyHealth.status -eq 'UP') {
        Write-Host 'The phone-ready frontend and backend proxy are already running.' -ForegroundColor Green
        return
    }
} catch { }
if ($CheckOnly) { Write-Host 'Backend is ready. Start the frontend with npm run dev from food-delivery-frontend.'; return }
Set-Location -LiteralPath (Join-Path $PSScriptRoot 'food-delivery-frontend')
& npm.cmd run dev
exit $LASTEXITCODE
