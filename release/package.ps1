# Membuat dua file ZIP yang dibagikan di halaman rilis:
#   dist/java-2d-game-windows.zip   game untuk Windows, Java sudah ada di dalamnya
#   dist/java-2d-game-jar.zip       file JAR, untuk komputer yang sudah punya Java 17 ke atas
#
# Dijalankan otomatis oleh .github/workflows/release.yml. Bisa juga dijalankan di laptop (butuh JDK 25):
#   powershell -ExecutionPolicy Bypass -File release/package.ps1 -Version 1.0.0
param([string]$Version = "1.0.0")

$ErrorActionPreference = "Stop"
$Version = $Version -replace "^v", "" # tag bernama v1.0.0, tetapi jpackage meminta 1.0.0
if ($Version -notmatch "^\d+\.\d+\.\d+$") {
    throw "Versi harus seperti 1.0.0, yang diterima: $Version"
}

# Program seperti javac tidak melempar error PowerShell saat gagal, jadi kode keluarnya diperiksa sendiri
function Assert-Success([string]$Step) {
    if ($LASTEXITCODE -ne 0) {
        throw "$Step gagal dengan kode $LASTEXITCODE"
    }
}

Push-Location (Split-Path $PSScriptRoot) # folder utama repository
try {
    if (Test-Path dist) {
        Remove-Item dist -Recurse -Force # hasil pembuatan sebelumnya
    }
    New-Item -ItemType Directory -Force dist/build/input, dist/build/jar/java-2d-game | Out-Null

    # --release 17: hasilnya bisa dijalankan Java 17 ke atas, walaupun dikompilasi dengan JDK 25
    javac --release 17 -d dist/build/classes src/game/*.java
    Assert-Success "Kompilasi"
    jar --create --file dist/build/input/java-2d-game.jar --main-class game.Main -C dist/build/classes .
    Assert-Success "Pembuatan JAR"

    # JPACKAGE membungkus JAR bersama Java yang sudah diperkecil, sehingga pemain tidak perlu memasang Java
    jpackage --type app-image --name "Java 2D Game" --app-version $Version --dest dist/build/windows `
        --input dist/build/input --main-jar java-2d-game.jar --main-class game.Main --icon release/icon.ico `
        --add-modules java.desktop --jlink-options "--strip-debug --no-man-pages --no-header-files"
    Assert-Success "jpackage"

    # Game membaca folder maps dari folder tempat ia dijalankan, jadi peta diletakkan di sebelah programnya
    Copy-Item dist/build/input/java-2d-game.jar dist/build/jar/java-2d-game
    foreach ($folder in "dist/build/jar/java-2d-game", "dist/build/windows/Java 2D Game") {
        Copy-Item maps $folder -Recurse
        Copy-Item release/BACA-DULU.txt $folder
    }

    # File JAR sebenarnya adalah ZIP. Dengan --no-manifest, perintah jar menghasilkan ZIP biasa
    jar --create --no-manifest --file dist/java-2d-game-jar.zip -C dist/build/jar .
    Assert-Success "ZIP untuk JAR"
    jar --create --no-manifest --file dist/java-2d-game-windows.zip -C dist/build/windows .
    Assert-Success "ZIP untuk Windows"

    Get-ChildItem dist -Filter *.zip | ForEach-Object { "{0}  {1:N1} MB" -f $_.Name, ($_.Length / 1MB) }
} finally {
    Pop-Location
}
