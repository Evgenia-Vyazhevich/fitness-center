$baseUrl = 'http://127.0.0.1:8081'
$metrics = & curl.exe -fsS --max-time 5 "$baseUrl/metrics"
if ($LASTEXITCODE -ne 0) {
    throw 'Start the Java application with --monitor before running this demo.'
}
if (-not ($metrics -match '^application_operations_total 0(?:\.0+)?\s*$')) {
    throw 'Restart the Java application first so the demo starts with an empty training.'
}

function Invoke-Enrollment([string]$expectedStatus) {
    $status = & curl.exe -sS --max-time 5 -o NUL -w '%{http_code}' -X POST "$baseUrl/enroll"
    if ($LASTEXITCODE -ne 0) {
        throw 'The enrollment request failed.'
    }
    Write-Host "HTTP $status"
    if ($status -ne $expectedStatus) {
        throw "Expected HTTP $expectedStatus. Stop and check the application state."
    }
}

$null = Read-Host 'Show 0 / 0 / 0 in Grafana, then press Enter'
Invoke-Enrollment '201'
Invoke-Enrollment '201'
$null = Read-Host 'Wait for 2 / 2 / 0 in Grafana, show it, then press Enter'
Invoke-Enrollment '409'
Write-Host 'After the next refresh, Grafana should show 3 / 2 / 1.'
