# Ejecuta una prueba contra los servicios encendidos. Uso: pwsh scripts/caso.ps1 P01
param([Parameter(Mandatory)][string]$Caso, [string]$Logs = "$PSScriptRoot/logs", [switch]$Esperar)
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$ProgressPreference = 'SilentlyContinue'
$PED = 'http://localhost:8082'; $CAT = 'http://localhost:8081'

function Titulo($t, $esperado) {
    Write-Host "$Caso - $t" -ForegroundColor Cyan
    Write-Host "Esperado: $esperado" -ForegroundColor Yellow
    Write-Host "Fecha:    $(Get-Date -Format 'dd/MM/yyyy HH:mm:ss')`n"
}
function Llamar($metodo, $url, $cuerpo, $token, [switch]$Corto, [switch]$Mudo) {
    $h = @{}; if ($token) { $h.Authorization = "Bearer $token" }
    if (-not $Mudo) {
        Write-Host "> $metodo $url" -ForegroundColor White
        if ($token) { Write-Host "  Authorization: Bearer $($token.Substring(0,30))..." -ForegroundColor DarkGray }
        if ($cuerpo) { Write-Host "  $cuerpo" -ForegroundColor DarkGray }
    }
    $p = @{ Uri = $url; Method = $metodo; Headers = $h; SkipHttpErrorCheck = $true; TimeoutSec = 20 }
    if ($cuerpo) { $p.Body = $cuerpo; $p.ContentType = 'application/json' }
    $reloj = [Diagnostics.Stopwatch]::StartNew()
    try { $r = Invoke-WebRequest @p } catch {
        Write-Host "  SIN CONEXION: $($_.Exception.Message)`n" -ForegroundColor Red; return
    }
    $txt = if ($r.Content -is [byte[]]) { [Text.Encoding]::UTF8.GetString($r.Content) } else { $r.Content }
    if (-not $Mudo) {
        $color = if ($r.StatusCode -lt 300) { 'Green' } else { 'Magenta' }
        Write-Host "  HTTP $($r.StatusCode)  ($($reloj.ElapsedMilliseconds) ms)" -ForegroundColor $color
        if ($Corto) { Write-Host "  $txt`n" } else { Write-Host "$(($txt | ConvertFrom-Json) | ConvertTo-Json -Depth 6)`n" }
    }
    return ($txt | ConvertFrom-Json)
}
function Token($u, $c) { (Llamar POST "$PED/auth/login" "{`"username`":`"$u`",`"password`":`"$c`"}" -Mudo).token }
function Pedido($cli, $prod, $cant) { "{`"cliente`":`"$cli`",`"productoId`":$prod,`"cantidad`":$cant}" }
function Guardados { Write-Host 'Pedidos guardados (consulta de ADMIN):' -ForegroundColor White
    $null = Llamar GET "$PED/pedidos" $null (Token admin admin123) -Corto }
function Circuito { $c = (Llamar GET "$PED/actuator/circuitbreakers" -Mudo).circuitBreakers.catalogo
    Write-Host "/actuator/circuitbreakers -> estado=$($c.state) fallos=$($c.failedCalls) bloqueadas=$($c.notPermittedCalls) tasa=$($c.failureRate)`n" -ForegroundColor Yellow }

switch ($Caso) {
    P01 { Titulo 'Login ADMIN correcto' 'HTTP 200 y JWT'
        $null = Llamar POST "$PED/auth/login" '{"username":"admin","password":"admin123"}' }
    P02 { Titulo 'Login con credenciales incorrectas' 'HTTP 401'
        $null = Llamar POST "$PED/auth/login" '{"username":"admin","password":"incorrecta"}' }
    P03 { Titulo 'Registrar pedido con JWT válido' 'HTTP 201, total 5000.00, REGISTRADO'
        $null = Llamar POST "$PED/pedidos" (Pedido cliente1 1 2) (Token cliente1 cliente123) }
    P04 { Titulo 'Registrar pedido sin JWT' 'HTTP 401'
        $null = Llamar POST "$PED/pedidos" (Pedido cliente1 1 2) }
    P05 { Titulo 'CLIENTE consulta todos los pedidos' 'HTTP 403'
        $t = Token cliente1 cliente123
        $null = Llamar GET "$PED/pedidos" $null $t
        Write-Host 'Lo que sí puede consultar:' -ForegroundColor White
        $null = Llamar GET "$PED/pedidos/mis-pedidos" $null $t }
    P06 { Titulo 'Pedido con producto inexistente' 'HTTP 404 y no se guarda'
        $null = Llamar POST "$PED/pedidos" (Pedido cliente1 99 1) (Token cliente1 cliente123); Guardados }
    P07 { Titulo 'Pedido de producto sin stock' 'HTTP 409 y no se guarda'
        $null = Llamar POST "$PED/pedidos" (Pedido cliente1 3 1) (Token cliente1 cliente123); Guardados }
    P08 { Titulo 'Perfiles dev y test' 'Configuraciones diferenciadas'
        foreach ($f in 'catalogo-dev','pedidos-dev','catalogo-test','pedidos-test') {
            Write-Host "== $f" -ForegroundColor White
            Get-Content "$Logs/$f.log" -Encoding utf8 | Select-String 'profile is active|Tomcat started|perfil=' |
                ForEach-Object { '  ' + ($_.Line -replace '^.*? : ', '') } }
        Write-Host ''
        foreach ($p in 8081, 8082, 9081, 9082) {
            $r = Invoke-WebRequest "http://localhost:$p/actuator/health" -SkipHttpErrorCheck
            Write-Host "GET http://localhost:$p/actuator/health -> HTTP $($r.StatusCode)" -ForegroundColor Green }
        foreach ($b in 8082, 9082) {
            $l = Invoke-RestMethod "http://localhost:$b/auth/login" -Method Post -ContentType application/json -Body '{"username":"admin","password":"admin123"}'
            Write-Host "Login en puerto ${b}: el token expira en $($l.expiraEnSegundos) segundos" -ForegroundColor Green } }
    P09 { Titulo 'Catálogo detenido' 'HTTP 503 CATALOGO_NO_DISPONIBLE y no se guarda'
        $null = Llamar GET "$CAT/productos"
        $null = Llamar POST "$PED/pedidos" (Pedido cliente1 1 1) (Token cliente1 cliente123); Guardados }
    P10 { Titulo 'Fallos repetidos en el catálogo' 'Llamadas 1-3 fallan, 4-5 bloqueadas, circuito OPEN'
        $t = Token cliente1 cliente123; Circuito
        1..5 | ForEach-Object { Write-Host "Llamada $_" -ForegroundColor White
            $r = Llamar POST "$PED/pedidos" (Pedido cliente1 1 1) $t -Mudo
            Write-Host "  HTTP $($r.status)  $($r.codigo)`n  $($r.mensaje)" -ForegroundColor Magenta }
        Write-Host ''; Circuito
        Write-Host 'Log de pedidos-service:' -ForegroundColor White
        Get-Content "$Logs/pedidos-dev.log" -Encoding utf8 | Select-String 'Fallback|Circuit Breaker ' | Select-Object -Last 6 |
            ForEach-Object { '  ' + $_.Line.Substring(11, 8) + ' ' + ($_.Line -replace '^.*? : ', '') } }
    PX1 { Titulo 'Catálogo lento (retardo de 5000 ms)' 'HTTP 503 cerca de los 3000 ms'
        $null = Llamar GET "$CAT/productos/1/disponibilidad?cantidad=1"
        $null = Llamar POST "$PED/pedidos" (Pedido cliente1 1 1) (Token cliente1 cliente123) }
    PX2 { Titulo 'Recuperación del circuito' 'HALF_OPEN, luego CLOSED y pedido registrado'
        $t = Token cliente1 cliente123; Circuito
        1..2 | ForEach-Object { $null = Llamar POST "$PED/pedidos" (Pedido cliente1 2 1) $t -Corto }
        Circuito
        Get-Content "$Logs/pedidos-dev.log" -Encoding utf8 | Select-String "Circuit Breaker '" |
            ForEach-Object { '  ' + $_.Line.Substring(11, 8) + ' ' + ($_.Line -replace '^.*? : ', '') } }
    PX3 { Titulo 'ADMIN consulta todos los pedidos' 'HTTP 200'
        $null = Llamar GET "$PED/pedidos" $null (Token admin admin123) }
    PX4 { Titulo 'cliente2 consulta un pedido de cliente1' 'HTTP 403'
        $null = Llamar GET "$PED/pedidos/1" $null (Token cliente2 cliente123) }
    PX5 { Titulo 'Token alterado' 'HTTP 401'
        $t = Token cliente1 cliente123
        $null = Llamar GET "$PED/pedidos/mis-pedidos" $null ($t.Substring(0, $t.LastIndexOf('.') + 1) + 'firmafalsa') }
    PX6 { Titulo 'prod sin JWT_SECRET' 'pedidos-service no arranca'
        $env:SPRING_PROFILES_ACTIVE = 'prod'; $env:CATALOGO_URL = 'http://localhost:8081'; $env:PEDIDOS_PORT = '8092'
        Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
        Write-Host '> java -jar pedidos-service-1.0.0.jar   (SPRING_PROFILES_ACTIVE=prod, sin JWT_SECRET)'
        $o = & java -jar "$PSScriptRoot/../pedidos-service/target/pedidos-service-1.0.0.jar" 2>&1 | Out-String
        $cod = $LASTEXITCODE
        [regex]::Matches($o, "Could not resolve placeholder '[^']+'") | ForEach-Object Value | Select-Object -Unique | Write-Host -ForegroundColor Magenta
        Write-Host "Código de salida: $cod" -ForegroundColor Magenta }
    default { Write-Host "Caso desconocido: $Caso" -ForegroundColor Red }
}
if ($Esperar) { Write-Host '[fin]' -ForegroundColor DarkGray; Start-Sleep 120 }
