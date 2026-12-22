# Enciende los servicios, ejecuta cada caso en una ventana de consola real y captura esa ventana.
$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot; $logs = "$PSScriptRoot/logs"; $evid = "$raiz/evidencias"
New-Item -ItemType Directory -Force $logs, $evid | Out-Null
Add-Type -AssemblyName System.Drawing.Common
Add-Type -Namespace W -Name U -MemberDefinition @'
[DllImport("user32.dll")] public static extern bool PrintWindow(IntPtr h, IntPtr dc, uint f);
[DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
[DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out R r);
[DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern IntPtr FindWindow(string c, string t);
public struct R { public int L, T, Rr, B; }
'@
[void][W.U]::SetProcessDPIAware()
$proc = @{}
function Encender($svc, $perfil, $puerto, $vars = @{}) {
    $n = "$($svc.Split('-')[0])-$perfil"
    $e = @{ SPRING_PROFILES_ACTIVE = $perfil } + $vars
    $script:proc[$n] = Start-Process java -ArgumentList '-Dfile.encoding=UTF-8', '-jar', "`"$raiz/$svc/target/$svc-1.0.0.jar`"" -Environment $e `
        -RedirectStandardOutput "$logs/$n.log" -RedirectStandardError "$logs/$n.err" -WindowStyle Hidden -PassThru
    foreach ($i in 1..60) { Start-Sleep -Milliseconds 500
        try { if ((Invoke-WebRequest "http://localhost:$puerto/actuator/health" -TimeoutSec 2).StatusCode -eq 200) { Start-Sleep 1; return } } catch {} }
    throw "$n no arrancó"
}
function Apagar($n) { if ($proc[$n]) { Stop-Process -Id $proc[$n].Id -Force; $proc[$n].WaitForExit(); $proc.Remove($n) } }
function Capturar($caso, $lineas = 32, $espera = 25, $intentos = 3) {
    $t = "PC3 $caso"; $fin = "$logs/$caso.txt"; Remove-Item $fin -ErrorAction SilentlyContinue
    $cmd = "mode con cols=125 lines=$lineas & title $t & pwsh -NoProfile -Command `"& '$PSScriptRoot/caso.ps1' $caso; [Console]::Title='$t'; Set-Content '$fin' ok; Start-Sleep 60`""
    $p = Start-Process conhost.exe -ArgumentList "cmd /c $cmd" -PassThru
    foreach ($i in 1..($espera * 2)) { if (Test-Path $fin) { break }; Start-Sleep -Milliseconds 500 }
    Start-Sleep 1
    $h = [W.U]::FindWindow('ConsoleWindowClass', $t)
    if ($h -eq [IntPtr]::Zero) {
        # La ventana no llegó a abrir: se repite solo si el caso no se ejecutó
        Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue
        if ($intentos -gt 1 -and -not (Test-Path $fin)) { return Capturar $caso $lineas $espera ($intentos - 1) }
        throw "$caso sin ventana" }
    $r = New-Object W.U+R; [void][W.U]::GetWindowRect($h, [ref]$r)
    $b = [Drawing.Bitmap]::new($r.Rr - $r.L, $r.B - $r.T); $g = [Drawing.Graphics]::FromImage($b)
    $dc = $g.GetHdc(); [void][W.U]::PrintWindow($h, $dc, 2); $g.ReleaseHdc($dc)
    $b.Save("$evid/$caso.png"); $g.Dispose(); $b.Dispose()
    Stop-Process -Id $p.Id -Force; Remove-Item $fin -ErrorAction SilentlyContinue
    Write-Host "$caso capturado"
}
try {
    Encender catalogo-service dev 8081; Encender pedidos-service dev 8082
    foreach ($c in 'P01','P02','P03','P04','P05','P06','P07','PX3','PX4','PX5') { Capturar $c }
    Encender catalogo-service test 9081; Encender pedidos-service test 9082
    Capturar P08 34; Apagar catalogo-test; Apagar pedidos-test
    Apagar catalogo-dev; Capturar P09 36
    Apagar pedidos-dev; Encender pedidos-service dev 8082      # circuito limpio para P10
    Capturar P10 40
    Encender catalogo-service dev 8081; Start-Sleep 20
    Capturar PX2 30
    Apagar catalogo-dev; Encender catalogo-service dev 8081 @{ CATALOGO_RETARDO_MS = '5000' }
    Capturar PX1; Capturar PX6 16
} finally { @($proc.Keys) | ForEach-Object { Apagar $_ } }
