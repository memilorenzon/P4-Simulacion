# Corre los experimentos del frigorífico: compila y ejecuta cada configuración con
# las semillas indicadas. Cada corrida agrega una fila al CSV de resultados.
#
# Uso (desde la carpeta del repo):
#   .\correr_experimento.ps1                     # exploratorio 2^5, semillas 1 a 5 (160 corridas)
#   .\correr_experimento.ps1 -Diseno multifactorial -Salida resultados_multifactorial.csv
#                                                # 5 x 2 x 2, semillas 1 a 10 (200 corridas)
#   .\correr_experimento.ps1 -Diseno base -Semillas 1..3
#
# Mismos diseños que en SIMIO:
#   Exploratorio 2^5 (carga actual 1,0): cámara 200/300, puestos de inspección 1/2,
#     puestos de desposte 2/3, cola de la inspección 20/40 y puestos de envasado 1/2.
#   Multifactorial 5 x 2 x 2: cámara 200 a 400, puestos de inspección 1/2 y carga 1,0/1,5,
#     con desposte 2, envasado 2 y cola de la inspección 5 (valores base).

param(
    [ValidateSet("exploratorio", "multifactorial", "base")]
    [string]$Diseno = "exploratorio",
    [int[]]$Semillas,
    [string]$Salida = "resultados_experimento.csv"
)

$ErrorActionPreference = "Stop"
$repo = $PSScriptRoot
$build = Join-Path $repo "bin"

if (-not $Semillas) {
    $Semillas = if ($Diseno -eq "exploratorio") { 1..5 } else { 1..10 }
}

Write-Host "Compilando..."
New-Item -ItemType Directory -Force $build | Out-Null
$fuentes = Get-ChildItem -Path (Join-Path $repo "des"), (Join-Path $repo "frigorifico") -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -d $build $fuentes
if ($LASTEXITCODE -ne 0) { throw "Error de compilación" }

# Cada configuración: nombre, cámara, inspección, desposte, cola de inspección, envasado, carga
function Nueva-Config($camara, $inspeccion, $desposte, $cola, $envasado, $carga) {
    $nombre = "c$camara-i$inspeccion-d$desposte-q$cola-e$envasado-x$carga"
    return , @($nombre, $camara, $inspeccion, $desposte, $cola, $envasado, $carga)
}

$configs = switch ($Diseno) {
    "base" { , @(, (Nueva-Config 600 1 2 5 2 1.0)) }
    "exploratorio" {
        $lista = @()
        # 2^5 con la carga actual (mismo orden de escenarios que en SIMIO)
        foreach ($envasado in 1, 2) {
            foreach ($cola in 20, 40) {
                foreach ($desposte in 2, 3) {
                    foreach ($inspeccion in 1, 2) {
                        foreach ($camara in 200, 300) {
                            $lista += , (Nueva-Config $camara $inspeccion $desposte $cola $envasado 1.0)
                        }
                    }
                }
            }
        }
        $lista
    }
    "multifactorial" {
        $lista = @()
        # 5 x 2 x 2 = 20 configuraciones (mismo orden de escenarios que en SIMIO)
        foreach ($camara in 200, 250, 300, 350, 400) {
            foreach ($inspeccion in 1, 2) {
                foreach ($carga in 1.0, 1.5) {
                    $lista += , (Nueva-Config $camara $inspeccion 2 5 2 $carga)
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
                "-Dconfig=$($c[0])", "-Dcamara=$($c[1])", "-Dinspeccion=$($c[2])",
                "-Ddesposte=$($c[3])", "-DcolaInspeccion=$($c[4])", "-Denvasado=$($c[5])",
                "-Dcarga=$($c[6].ToString([Globalization.CultureInfo]::InvariantCulture))",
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
