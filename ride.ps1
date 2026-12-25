& {
  $ErrorActionPreference = "Stop"
  $u = "http://localhost:8080"
  function Auth($email) {
    $body = @{ email=$email; password="password123" } | ConvertTo-Json
    $t = (Invoke-RestMethod -Method Post -Uri "$u/auth/login" -ContentType "application/json" -Body $body).token
    @{ Authorization = "Bearer $t" }
  }

  Write-Host "1. Login"
  $rider = Auth "rider10@demo.com"
  $driver = Auth "driver5@test.com"

  Write-Host "2. Driver online"
  $null = Invoke-RestMethod -Method Patch -Uri "$u/drivers/me/status?status=AVAILABLE" -Headers $driver

  Write-Host "3. Book ride"
  $body = '{"pickupLat":18.6298,"pickupLng":73.7997,"dropLat":18.5204,"dropLng":73.8567}'
  $ride = Invoke-RestMethod -Method Post -Uri "$u/rides" -Headers $rider -ContentType "application/json" -Body $body
  $id = $ride.id

  foreach ($step in "accept", "start", "complete") {
    Write-Host "4. $step"
    $ride = Invoke-RestMethod -Method Post -Uri "$u/drivers/me/rides/$id/$step" -Headers $driver
    Write-Host "   status: $($ride.status)"
  }
}