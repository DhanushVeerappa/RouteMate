$ErrorActionPreference = "Stop"

$jarSqlite = "lib\sqlite-jdbc-3.45.3.0.jar"
$jarSlf4j  = "lib\slf4j-api-1.7.36.jar"

if (-not (Test-Path $jarSqlite) -or -not (Test-Path $jarSlf4j)) {
    Write-Host "Missing JAR files in lib\ folder:" -ForegroundColor Red
    Write-Host "  1. lib\sqlite-jdbc-3.45.3.0.jar"
    Write-Host "  2. lib\slf4j-api-1.7.36.jar"
    exit 1
}

New-Item -ItemType Directory -Force -Path "out" | Out-Null

$cp = "$jarSqlite;$jarSlf4j"
$sources = @(
    "src\com\routemate\Main.java",
    "src\com\routemate\model\*.java",
    "src\com\routemate\exception\*.java",
    "src\com\routemate\util\*.java",
    "src\com\routemate\dao\*.java",
    "src\com\routemate\service\*.java",
    "src\com\routemate\ui\*.java"
)

Write-Host "Compiling RouteMate..." -ForegroundColor Cyan
javac -encoding UTF-8 --class-path $cp -d out $sources

Write-Host "Launching RouteMate..." -ForegroundColor Green
java "-Dfile.encoding=UTF-8" --class-path "out;$cp" com.routemate.Main
