# Run this script from the project root after building the jars.
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
if (!(Test-Path '.env')) { throw 'Run java local/Setup.java first.' }
$services = 'eureka-server','customer-service','Inventory-Service','product-service','cart-service','order-service','notification-service','api-gateway'
$files = foreach ($service in $services) {
    $jar = "$service/target/$($service.ToLowerInvariant())-0.0.1-SNAPSHOT.jar"
    if (!(Test-Path $jar)) { throw "Missing $jar. Run .\mvnw.cmd verify first." }
    $jar
}
foreach ($jar in $files) {
    $process = Start-Process -FilePath 'java' -ArgumentList '-Xmx256m','-jar',$jar -WorkingDirectory $PWD.Path -PassThru
    Write-Host "$jar started with PID $($process.Id)"
    if ($jar.StartsWith('eureka-server')) { Start-Sleep -Seconds 12 }
}
