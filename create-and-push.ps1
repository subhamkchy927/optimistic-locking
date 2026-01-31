# Automated GitHub Repository Creation and Push Script
# This script will create the repository and push your code

$repoName = "optimistic-locking-demo"
$username = "shubham"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "GitHub Repository Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Check if already authenticated
Write-Host "Checking GitHub authentication..." -ForegroundColor Yellow
gh auth status 2>&1 | Out-Null

if ($LASTEXITCODE -ne 0) {
    Write-Host "Not authenticated. Starting authentication process..." -ForegroundColor Yellow
    Write-Host "A browser window will open for GitHub authentication." -ForegroundColor Yellow
    Write-Host "Please complete the authentication in the browser." -ForegroundColor Yellow
    Write-Host ""
    
    # Start authentication in background and wait
    $authProcess = Start-Process -FilePath "gh" -ArgumentList "auth", "login", "--web", "--git-protocol", "https" -NoNewWindow -PassThru
    $authProcess.WaitForExit()
    
    Write-Host ""
    Write-Host "Checking authentication status..." -ForegroundColor Yellow
    gh auth status
}

# Step 2: Create repository and push
Write-Host ""
Write-Host "Creating repository: $repoName" -ForegroundColor Green
Write-Host ""

gh repo create $repoName `
    --public `
    --source=. `
    --remote=origin `
    --description="Spring Boot optimistic locking demo with JPA @Version" `
    --push

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "SUCCESS!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "Repository created and code pushed to:" -ForegroundColor Green
    Write-Host "https://github.com/$username/$repoName" -ForegroundColor Cyan
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "Error occurred. Please check the messages above." -ForegroundColor Red
    Write-Host ""
}

