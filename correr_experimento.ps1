# Corre el experimento del frigorífico: compila y ejecuta cada configuración con
# las semillas indicadas. Cada corrida agrega una fila al CSV de resultados.
#
# Uso (desde la carpeta del repo):
#   .\correr_experimento.ps1                     # cribado 2^3 (cámara 200/300), semillas 1 a 10
#   .\correr_experimento.ps1 -Diseno multifactorial -Salida resultados_multifactorial.csv
#   .\correr_experimento.ps1 -Diseno base -Semillas 1..3
#
# Factores: capacidad de cámara (animales), puestos de desposte y factor de carga.

param(
    [ValidateSet("cribado", "multifactorial", "base")]
    [string]$Diseno = "cribado",
    [int[]]$Semillas = (1..10),
    [string]$Salida = "resultados_experimento.csv"
)

$ErrorActionPreference = "Stop"
$repo = $PSScriptRoot
$build = Join-Path $repo "bin"

Write-Host "Compilando..."
New-Item -ItemType Directory -Force $build | Out-Null
$fuentes = Get-ChildItem -Path (Join-Path $repo "des"), (Join-Path $repo "frigorifico") -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -d $build $fuentes
if ($LASTEXITCODE -ne 0) { throw "Error de compilación" }

# Configuraciones: nombre, cámara, desposte, carga
$configs = switch ($Diseno) {
    "base" { @(, @("base", 600, 2, 1.0)) }
    "cribado" {
        $lista = @()
        # 2^3: cámara 200 y 300 (con 400 nunca hay espera; con 100 el sistema se satura)
        foreach ($camara in 200, 300) {
            foreach ($desposte in 2, 3) {
                foreach ($carga in 1.0, 1.5) {
                    $lista += , @("c$camara-d$desposte-x$carga", $camara, $desposte, $carga)
                }
            }
        }
        $lista
    }
    "multifactorial" {
        $lista = @()
        # 5 x 2 x 3 = 30 configuraciones (mismos niveles que en Simio)
        foreach ($camara in 200, 250, 300, 350, 400) {
            foreach ($desposte in 2, 3) {
                foreach ($carga in 1.0, 1.25, 1.5) {
                    $lista += , @("c$camara-d$desposte-x$carga", $camara, $desposte, $carga)
                }
            }
        }
        $lista
    }
}

$csv = Join-Path $repo $Salida
if (Test-Path $csv) { Remove-Item $csv }
$total = $configs.Count * $Semillas.Count
$n = 0
Push-Location $repo
try {
    foreach ($c in $configs) {
        foreach ($s in $Semillas) {
            $n++
            Write-Host ("[{0}/{1}] {2} semilla {3}" -f $n, $total, $c[0], $s)
            $argumentos = @(
                "-Dconfig=$($c[0])", "-Dcamara=$($c[1])", "-Ddesposte=$($c[2])",
                "-Dcarga=$($c[3].ToString([Globalization.CultureInfo]::InvariantCulture))",
                "-Dsemilla=$s", "-Dcsv=$csv", "-cp", $build, "des.ProgramaPrincipal"
            )
            & java @argumentos | Out-Null
            if ($LASTEXITCODE -ne 0) { throw "Falló la corrida $($c[0]) semilla $s" }
        }
    }
}
finally {
    Pop-Location
}
Write-Host "Listo: $total corridas en $csv"
