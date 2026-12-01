$ErrorActionPreference = "Stop"
$base = "http://localhost:5000"

function Login($email, $role) {
  $body = @{ email = $email; password = "Password@123"; requiredRole = $role } | ConvertTo-Json
  $res = Invoke-RestMethod -Method Post -Uri "$base/api/auth/login" -ContentType "application/json" -Body $body
  if (-not $res.success) { throw "Login failed for $role" }
  return $res.token
}

function Get-Json($path, $token) {
  return Invoke-RestMethod -Method Get -Uri "$base$path" -Headers @{ Authorization = "Bearer $token" }
}

$health = Invoke-RestMethod "$base/api/health"
if ($health.status -ne "healthy") { throw "health failed" }

$admin = Login "admin@telecom.com" "ADMIN"
$support = Login "support@telecom.com" "SUPPORT"
$customer = Login "customer@telecom.com" "CUSTOMER"

$adminDash = Get-Json "/api/reports/dashboard" $admin
if ($null -eq $adminDash.data.totalRevenue) { throw "admin dashboard missing revenue" }

$supportDash = Get-Json "/api/reports/dashboard" $support
if ($null -ne $supportDash.data.totalRevenue) { throw "support dashboard must not include revenue" }

$customerDash = Get-Json "/api/reports/dashboard" $customer
if ($customerDash.data.customer.customerCode -ne "CUST1001") { throw "customer code mismatch" }

$plans = Invoke-RestMethod "$base/api/plans"
if ($plans.data.Count -lt 1) { throw "plans empty" }

$invoices = Get-Json "/api/invoices/CUST1001" $customer
if ($invoices.data.Count -lt 1) { throw "customer invoices empty" }

Write-Output "Role journeys passed"
