# SICMSS Test Data Insertion via API
# This PowerShell script inserts test data using the backend API

# Configuration
$baseUrl = "http://localhost:8081/api/v1"
$adminEmail = "admin@sicmss.com"
$adminPassword = "admin123"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "SICMSS Test Data Insertion via API" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Function to login and get token
function Get-AuthToken {
    param($email, $password)
    
    $loginBody = @{
        email = $email
        password = $password
    } | ConvertTo-Json
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
        return $response.token
    } catch {
        Write-Host "Login failed: $_" -ForegroundColor Red
        return $null
    }
}

# Function to create academic year
function New-AcademicYear {
    param($token, $name, $startDate, $endDate, $status, $description)
    
    $body = @{
        name = $name
        startDate = $startDate
        endDate = $endDate
        status = $status
        description = $description
    } | ConvertTo-Json
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/academic-years" -Method Post -Body $body -ContentType "application/json" -Headers @{Authorization = "Bearer $token"}
        Write-Host "[OK] Created academic year: $name" -ForegroundColor Green
        return $response.data.id
    } catch {
        Write-Host "[FAIL] Failed to create academic year $name" -ForegroundColor Red
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

# Function to create department
function New-Department {
    param($token, $name, $code, $description, $status)
    
    $body = @{
        name = $name
        code = $code
        description = $description
        status = $status
    } | ConvertTo-Json
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/departments" -Method Post -Body $body -ContentType "application/json" -Headers @{Authorization = "Bearer $token"}
        Write-Host "[OK] Created department: $name" -ForegroundColor Green
        return $response.data.id
    } catch {
        Write-Host "[FAIL] Failed to create department $name" -ForegroundColor Red
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

# Function to create class
function New-Class {
    param($token, $name, $code, $departmentId, $capacity, $status, $description)
    
    $body = @{
        name = $name
        code = $code
        departmentId = $departmentId
        capacity = $capacity
        status = $status
        description = $description
    } | ConvertTo-Json
    
    try {
        $response = Invoke-RestMethod -Uri "$baseUrl/classes" -Method Post -Body $body -ContentType "application/json" -Headers @{Authorization = "Bearer $token"}
        Write-Host "[OK] Created class: $name" -ForegroundColor Green
        return $response.data.id
    } catch {
        Write-Host "[FAIL] Failed to create class $name" -ForegroundColor Red
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

# Main execution
Write-Host "Step 1: Logging in as admin..." -ForegroundColor Yellow
$token = Get-AuthToken -email $adminEmail -password $adminPassword

if (-not $token) {
    Write-Host "Failed to authenticate. Please check admin credentials and ensure backend is running." -ForegroundColor Red
    exit 1
}

Write-Host "[OK] Authentication successful" -ForegroundColor Green
Write-Host ""

# Store IDs for later use
$academicYearIds = @{}
$departmentIds = @{}

Write-Host "Step 2: Creating Academic Years..." -ForegroundColor Yellow
$academicYearIds['2024-2025'] = New-AcademicYear -token $token -name "2024-2025" -startDate "2024-09-01" -endDate "2025-07-31" -status "ACTIVE" -description "Current academic year 2024-2025"
$academicYearIds['2025-2026'] = New-AcademicYear -token $token -name "2025-2026" -startDate "2025-09-01" -endDate "2026-07-31" -status "UPCOMING" -description "Next academic year 2025-2026"
$academicYearIds['2023-2024'] = New-AcademicYear -token $token -name "2023-2024" -startDate "2023-09-01" -endDate "2024-07-31" -status "INACTIVE" -description "Previous academic year 2023-2024"
Write-Host ""

Write-Host "Step 3: Creating Departments..." -ForegroundColor Yellow
$departmentIds['Science'] = New-Department -token $token -name "Science" -code "SCI" -description "Science and Technology Department" -status "ACTIVE"
$departmentIds['Arts'] = New-Department -token $token -name "Arts" -code "ART" -description "Arts and Humanities Department" -status "ACTIVE"
$departmentIds['Commercial'] = New-Department -token $token -name "Commercial" -code "COM" -description "Business and Commerce Department" -status "ACTIVE"
$departmentIds['Technical'] = New-Department -token $token -name "Technical" -code "TEC" -description "Technical and Vocational Department" -status "ACTIVE"
$departmentIds['General Studies'] = New-Department -token $token -name "General Studies" -code "GEN" -description "General Studies Department" -status "ACTIVE"
Write-Host ""

Write-Host "Step 4: Creating Classes..." -ForegroundColor Yellow

# Science Department Classes
if ($departmentIds['Science']) {
    New-Class -token $token -name "Grade 10 Science" -code "G10-SCI" -departmentId $departmentIds['Science'] -capacity 40 -status "ACTIVE" -description "Grade 10 Science Class"
    New-Class -token $token -name "Grade 11 Science" -code "G11-SCI" -departmentId $departmentIds['Science'] -capacity 40 -status "ACTIVE" -description "Grade 11 Science Class"
    New-Class -token $token -name "Grade 12 Science" -code "G12-SCI" -departmentId $departmentIds['Science'] -capacity 35 -status "ACTIVE" -description "Grade 12 Science Class"
}

# Arts Department Classes
if ($departmentIds['Arts']) {
    New-Class -token $token -name "Grade 10 Arts" -code "G10-ART" -departmentId $departmentIds['Arts'] -capacity 40 -status "ACTIVE" -description "Grade 10 Arts Class"
    New-Class -token $token -name "Grade 11 Arts" -code "G11-ART" -departmentId $departmentIds['Arts'] -capacity 40 -status "ACTIVE" -description "Grade 11 Arts Class"
    New-Class -token $token -name "Grade 12 Arts" -code "G12-ART" -departmentId $departmentIds['Arts'] -capacity 35 -status "ACTIVE" -description "Grade 12 Arts Class"
}

# Commercial Department Classes
if ($departmentIds['Commercial']) {
    New-Class -token $token -name "Grade 10 Commercial" -code "G10-COM" -departmentId $departmentIds['Commercial'] -capacity 40 -status "ACTIVE" -description "Grade 10 Commercial Class"
    New-Class -token $token -name "Grade 11 Commercial" -code "G11-COM" -departmentId $departmentIds['Commercial'] -capacity 40 -status "ACTIVE" -description "Grade 11 Commercial Class"
    New-Class -token $token -name "Grade 12 Commercial" -code "G12-COM" -departmentId $departmentIds['Commercial'] -capacity 35 -status "ACTIVE" -description "Grade 12 Commercial Class"
}

# Technical Department Classes
if ($departmentIds['Technical']) {
    New-Class -token $token -name "Grade 10 Technical" -code "G10-TEC" -departmentId $departmentIds['Technical'] -capacity 30 -status "ACTIVE" -description "Grade 10 Technical Class"
    New-Class -token $token -name "Grade 11 Technical" -code "G11-TEC" -departmentId $departmentIds['Technical'] -capacity 30 -status "ACTIVE" -description "Grade 11 Technical Class"
    New-Class -token $token -name "Grade 12 Technical" -code "G12-TEC" -departmentId $departmentIds['Technical'] -capacity 25 -status "ACTIVE" -description "Grade 12 Technical Class"
}

# General Studies Department Classes
if ($departmentIds['General Studies']) {
    New-Class -token $token -name "Grade 10 General" -code "G10-GEN" -departmentId $departmentIds['General Studies'] -capacity 45 -status "ACTIVE" -description "Grade 10 General Class"
    New-Class -token $token -name "Grade 11 General" -code "G11-GEN" -departmentId $departmentIds['General Studies'] -capacity 45 -status "ACTIVE" -description "Grade 11 General Class"
    New-Class -token $token -name "Grade 12 General" -code "G12-GEN" -departmentId $departmentIds['General Studies'] -capacity 40 -status "ACTIVE" -description "Grade 12 General Class"
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test Data Insertion Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "- 3 Academic Years created" -ForegroundColor White
Write-Host "- 5 Departments created" -ForegroundColor White
Write-Host "- 15 Classes created" -ForegroundColor White
Write-Host ""
Write-Host "You can now register students via the frontend UI or API." -ForegroundColor Green
Write-Host ""
