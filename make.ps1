param(
    [Parameter(Mandatory = $true)]
    [ValidateSet(
        "all", "dev", "check-formatting", "apply-formatting", "build", "full-build",
        "unit-tests", "integration-tests-all", "integration-tests-basic", "integration-tests-remote",
        "doxygen", "javadoc", "list-releases", "docs-build", "docs-serve", "start-cpu", "start-gpu"
    )]
    [string]$Target
)

$ErrorActionPreference = "Stop"
$Mvn = if (Test-Path ".\mvnw.cmd") { ".\mvnw.cmd" } else { "mvn" }
$OllamaData = Join-Path $env:USERPROFILE ".ollama"
$RemoteHost = if ($env:OLLAMA_REMOTE_HOST) { $env:OLLAMA_REMOTE_HOST } else { "http://192.168.29.224:11434" }

function Apply-Formatting {
    Write-Host "Applying code formatting..."
    & $Mvn spotless:apply
}

switch ($Target) {
    "dev" {
        foreach ($cmd in @("pre-commit", "docker")) {
            if (-not (Get-Command $cmd -ErrorAction SilentlyContinue)) {
                throw "Error: $cmd is not installed. Please install it first."
            }
        }
        pre-commit install
        pre-commit autoupdate
        pre-commit install --install-hooks
    }
    "check-formatting" { & $Mvn spotless:check }
    "apply-formatting" { Apply-Formatting }
    "build" {
        Apply-Formatting
        & $Mvn -B clean install "-Dgpg.skip=true" "-Dmaven.javadoc.skip=true"
    }
    "full-build" {
        Apply-Formatting
        & $Mvn -B clean install
    }
    "unit-tests" {
        Apply-Formatting
        & $Mvn clean test -Punit-tests
    }
    "integration-tests-all" {
        Apply-Formatting
        $env:USE_EXTERNAL_OLLAMA_HOST = "false"
        & $Mvn clean verify -Pintegration-tests
    }
    "integration-tests-basic" {
        Apply-Formatting
        $env:USE_EXTERNAL_OLLAMA_HOST = "false"
        & $Mvn clean verify -Pintegration-tests "-Dit.test=WithAuthIT"
    }
    "integration-tests-remote" {
        Apply-Formatting
        $env:USE_EXTERNAL_OLLAMA_HOST = "true"
        $env:OLLAMA_HOST = $RemoteHost
        & $Mvn clean verify -Pintegration-tests "-Dgpg.skip=true"
    }
    "doxygen" { doxygen Doxyfile }
    "javadoc" {
        & $Mvn clean javadoc:javadoc
        if (-not (Test-Path "target\reports\apidocs\index.html")) {
            throw "Failed to generate Javadocs in target\reports\apidocs"
        }
        Write-Host "Javadocs generated in target\reports\apidocs\index.html"
    }
    "list-releases" {
        $uri = "https://central.sonatype.com/api/internal/browse/component/versions?sortField=normalizedVersion&sortDirection=desc&page=0&size=20&filter=namespace%3Aio.github.ollama4j%2Cname%3Aollama4j"
        $resp = Invoke-RestMethod -Uri $uri
        $resp.components | ForEach-Object { $_.version }
    }
    "docs-build" {
        Push-Location docs
        try { npm ci --no-audit --fund=false; npm run build } finally { Pop-Location }
    }
    "docs-serve" {
        Push-Location docs
        try { npm install; npm run start } finally { Pop-Location }
    }
    "start-cpu" {
        docker run --rm -it -v "${OllamaData}:/root/.ollama" -p 11434:11434 ollama/ollama
    }
    "start-gpu" {
        docker run --rm -it --gpus=all -v "${OllamaData}:/root/.ollama" -p 11434:11434 ollama/ollama
    }
    "all" {
        & $PSCommandPath -Target dev
        & $PSCommandPath -Target build
    }
}