$ErrorActionPreference = "Stop"

$jdkDir = ".\jdk"
$jdkZip = "jdk.zip"
$jdkUrl = "https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk"

# Download JDK
if (-Not (Test-Path $jdkDir)) {
    Write-Host "Downloading portable JDK (this may take a minute)..."
    Invoke-WebRequest -Uri $jdkUrl -OutFile $jdkZip
    Expand-Archive -Path $jdkZip -DestinationPath ".\jdk-temp" -Force
    $innerFolder = Get-ChildItem ".\jdk-temp" | Select-Object -First 1
    Move-Item -Path $innerFolder.FullName -Destination $jdkDir -Force
    Remove-Item $jdkZip -Force
    Remove-Item ".\jdk-temp" -Recurse -Force
}

$javac = "$PWD\$jdkDir\bin\javac.exe"
$java = "$PWD\$jdkDir\bin\java.exe"

Write-Host "Compiling Swing Application..."
# Create a bin folder for compiled classes
if (-Not (Test-Path ".\bin")) { New-Item -ItemType Directory -Path ".\bin" | Out-Null }

& $javac -d ".\bin" src\main\java\animerecommender\*.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Running Swing Application..."
    & $java -cp ".\bin" animerecommender.MainApp
} else {
    Write-Host "Compilation failed."
}

