param(
    [string]$RepositorioMaven = "",
    [switch]$SinConexion
)

$ErrorActionPreference = "Stop"
$raiz = (Resolve-Path (Join-Path $PSScriptRoot "../..")).Path
Push-Location $raiz
try {
    $argumentos = @("--batch-mode", "--no-transfer-progress")
    if ($SinConexion) { $argumentos += "--offline" }
    if ($RepositorioMaven) { $argumentos += "-Dmaven.repo.local=$RepositorioMaven" }
    $argumentos += @(
        "-Dtest=TesoreriaServiceTest,CuentaServiceTest,RubroServiceTest,EmisionComprobanteServiceTest,CertificadoServiceTest,ReporteServiceTest,DocumentoPdfTest",
        "clean",
        "org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent",
        "test",
        "org.jacoco:jacoco-maven-plugin:0.8.14:report"
    )
    if ($env:OS -eq "Windows_NT") {
        & .\mvnw.cmd @argumentos
    } else {
        & bash ./mvnw @argumentos
    }
    if ($LASTEXITCODE -ne 0) { throw "Maven terminó con código $LASTEXITCODE" }

    $config = [System.Xml.XmlReaderSettings]::new()
    $config.DtdProcessing = [System.Xml.DtdProcessing]::Ignore
    $config.XmlResolver = $null
    $lector = [System.Xml.XmlReader]::Create((Join-Path $raiz "target/site/jacoco/jacoco.xml"), $config)
    try {
        $informe = [System.Xml.XmlDocument]::new()
        $informe.XmlResolver = $null
        $informe.Load($lector)
    } finally { $lector.Dispose() }
    $prefijo = "ec/edu/ups/gestioneducativa/"
    $cubiertos = 0
    $omitidos = 0
    foreach ($paquete in $informe.report.package) {
        if (@("tesoreria", "certificacion", "reportes") | Where-Object { $paquete.name.StartsWith("$prefijo$_/") }) {
            $contador = $paquete.counter | Where-Object type -eq "METHOD"
            if ($contador) {
                $cubiertos += [int]$contador.covered
                $omitidos += [int]$contador.missed
            }
        }
    }
    $total = $cubiertos + $omitidos
    if ($total -eq 0) { throw "El reporte no contiene métodos de los módulos seleccionados" }
    $porcentaje = 100.0 * $cubiertos / $total
    Write-Output ("Métodos de Mateo {0}/{1} ({2:N2} %)" -f $cubiertos, $total, $porcentaje)
    $proyecto = $informe.report.counter | Where-Object type -eq "METHOD"
    $totalProyecto = [int]$proyecto.covered + [int]$proyecto.missed
    Write-Output ("Proyecto con estas pruebas {0}/{1} ({2:N2} %)" -f $proyecto.covered, $totalProyecto, (100.0 * [int]$proyecto.covered / $totalProyecto))
    if ($porcentaje -lt 60) { throw "La cobertura de métodos de los módulos de Mateo es inferior al 60 %" }
} finally {
    Pop-Location
}
