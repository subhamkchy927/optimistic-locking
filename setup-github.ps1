# GitHub Repository Creation and Push Script
$repoName = "optimistic-locking-demo"
$username = "shubham"

Write-Host "Step 1: Authenticating with GitHub..."
gh auth login --web --git-protocol https

Write-Host "`nStep 2: Creating repository..."
gh repo create $repoName --public --source=. --remote=origin --description="Spring Boot optimistic locking demo with JPA @Version" --push

Write-Host "`nDone! Repository created and code pushed."

