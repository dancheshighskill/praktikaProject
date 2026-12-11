param(
    [ValidateSet('demo','qa')][string]$Profile='demo',
    [ValidateSet('users','catalog','promotions','publication')][string[]]$Only=@('users','catalog','promotions','publication'),
    [switch]$Stop,[switch]$CopyManagerPassword
)
$ErrorActionPreference='Stop'
$varsToRestore=@("PGPASSWORD","MENU_MANAGER_PASSWORD","DB_PASSWORD","DB_USER","DB_URL","SERVICE_PORT","USERS_URL","CATALOG_URL","PROMOTIONS_URL")
$saved=@{}
foreach($key in $varsToRestore){$saved[$key]=[Environment]::GetEnvironmentVariable($key)}
Push-Location $PSScriptRoot
try {
$state=Join-Path $env:LOCALAPPDATA "LipaMenuV2-$Profile"
New-Item -ItemType Directory -Force $state | Out-Null
$modules=@('users','catalog','promotions','publication')
$dbs=@('users_db','catalog_db','promotion_db','menu_db')
$pgPort=if($Profile -eq 'qa'){55462}else{55461}
$port=if($Profile -eq 'qa'){18200}else{18000}
$webPort=if($Profile -eq 'qa'){18200}else{8088}
$bind=if($Profile -eq 'qa'){'127.0.0.1'}else{'0.0.0.0'}
function Secret($name){
    $file=Join-Path $state "$name.dpapi"
    if(!(Test-Path $file)){
        $v=[Guid]::NewGuid().ToString('N')+[Guid]::NewGuid().ToString('N')
        ConvertFrom-SecureString (ConvertTo-SecureString $v -AsPlainText -Force) | Set-Content $file
    }
    [Net.NetworkCredential]::new('',(ConvertTo-SecureString (Get-Content $file -Raw).Trim())).Password
}
function OwnProcess($name){
    $file=Join-Path $state "$name.pid"
    if(!(Test-Path $file)){return}
    $raw=Get-Content $file -Raw
    if(!$raw -or $raw.Trim() -notmatch '^[0-9]+$'){return}
    $num=[int]$raw.Trim()
    $p=Get-CimInstance Win32_Process -Filter "ProcessId=$num"
    $marker=if($name -eq 'nginx'){$state}else{Join-Path $state "$name-2.0.0.jar"}
    if($p.CommandLine -and $p.CommandLine.Contains($marker)){return $p}
}
function NginxExe{
    if($env:NGINX_EXE){return $env:NGINX_EXE}
    $found=Get-Command nginx.exe -ErrorAction SilentlyContinue
    if($found){return $found.Source}
    if(Test-Path D:/nginx-1.26.2/nginx.exe){return 'D:/nginx-1.26.2/nginx.exe'}
    throw 'Задайте путь в NGINX_EXE.'
}
if($Stop){
    $ng=OwnProcess nginx
    if($ng){& (NginxExe) -p "$state/" -c menu.conf -s quit}
    foreach($n in $Only){$p=OwnProcess $n;if($p){Stop-Process -Id $p.ProcessId}}
    return
}
if($CopyManagerPassword){Set-Clipboard (Secret manager);return}
$pg=Split-Path (Get-Command psql.exe).Source
$dir=Join-Path $state 'pgdata'
$env:PGPASSWORD=Secret admin
function Sql($db,$query){
    $value=$query | & "$pg/psql.exe" -XAt -v ON_ERROR_STOP=1 -h 127.0.0.1 -p $pgPort -U lipa_admin -d $db
    if($LASTEXITCODE){throw "Ошибка настройки PostgreSQL ($db)."}
    return $value
}
if(!(Test-Path "$dir/PG_VERSION")){
    $tmp=[IO.Path]::GetTempFileName()
    try{
        [IO.File]::WriteAllText($tmp,$env:PGPASSWORD)
        & "$pg/initdb.exe" -D $dir -U lipa_admin -A scram-sha-256 --encoding=UTF8 --locale=C "--pwfile=$tmp" |Out-Null
        if($LASTEXITCODE){throw 'Ошибка initdb'}
    }finally{Remove-Item -LiteralPath $tmp}
}
& "$pg/pg_ctl.exe" -D $dir status *> $null
if($LASTEXITCODE){
    $arguments=@('-D',('"' + $dir + '"'),'-l',('"' + $state + '/postgres.log"'),'-o',('"-h 127.0.0.1 -p ' + $pgPort + '"'),'-w','start')
    $ctl=Start-Process "$pg/pg_ctl.exe" -ArgumentList $arguments -WindowStyle Hidden -PassThru
    $ctl.WaitForExit()
    if($ctl.ExitCode){throw 'Ошибка запуска БД'}
}
$env:USERS_URL="http://127.0.0.1:$($port+1)"
$env:CATALOG_URL="http://127.0.0.1:$($port+2)"
$env:PROMOTIONS_URL="http://127.0.0.1:$($port+3)"
$env:MENU_MANAGER_PASSWORD=Secret manager
foreach($n in $Only){
    $env:PGPASSWORD=Secret admin
    $index=$modules.IndexOf($n)
    $db=$dbs[$index]
    $role="lipa_$n"
    $env:DB_PASSWORD=Secret $role
    if(!(Sql postgres "select 1 from pg_roles where rolname='$role'")){
        Sql postgres "create role $role login password '$($env:DB_PASSWORD)'" |Out-Null
    }
    if(!(Sql postgres "select 1 from pg_database where datname='$db'")){
        Sql postgres "create database $db owner $role" |Out-Null
    }
    Sql postgres "revoke connect,temporary on database $db from public" |Out-Null
    if(OwnProcess $n){continue}
    $env:DB_USER=$role
    $env:DB_URL="jdbc:postgresql://127.0.0.1:$pgPort/$db"
    $env:SERVICE_PORT=$port+1+$index
    $jar=Join-Path $state "$n-2.0.0.jar"
    Copy-Item "$PSScriptRoot/$n/target/$n-2.0.0.jar" $jar -Force
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
    if($n -eq 'users'){$env:MENU_MANAGER_PASSWORD=Secret manager}else{Remove-Item Env:MENU_MANAGER_PASSWORD -ErrorAction SilentlyContinue}
    $process=Start-Process java -ArgumentList '-Xmx160m','-jar',('"' + $jar + '"') -PassThru -WindowStyle Hidden -RedirectStandardOutput "$state/$n.log" -RedirectStandardError "$state/$n.err"
    $process.Id |Set-Content "$state/$n.pid"
}
foreach($n in $Only){
    $ready=$false
    for($attempt=0;$attempt -lt 75;$attempt++){
        if(!(OwnProcess $n)){throw "Сервис $n завершился. Журнал $state/$n.log"}
        $tcp=[Net.Sockets.TcpClient]::new()
        try{$tcp.Connect('127.0.0.1',($port+1+$modules.IndexOf($n)));$ready=$true;break}catch{Start-Sleep -Milliseconds 400}finally{$tcp.Dispose()}
    }
    if(!$ready){throw "Сервис $n не начал принимать подключения"}
}
if(!(OwnProcess nginx)){
    $cfg=[IO.File]::ReadAllText("$PSScriptRoot/nginx/menu.conf.in")
    $cfg=$cfg.Replace('@PORT@',"$webPort").Replace('@BIND@',$bind).Replace('@STATIC@',("$PSScriptRoot/frontend/dist" -replace '\\','/'))
    $upstreams=[IO.File]::ReadAllText("$PSScriptRoot/nginx/upstreams.conf.in")
    foreach($n in $modules){
        $upstreams=$upstreams.Replace(('@'+$n.ToUpperInvariant()+'@'),[string]($port+1+$modules.IndexOf($n)))
    }
    New-Item -ItemType Directory -Force "$state/conf.d","$state/logs","$state/temp" |Out-Null
    [IO.File]::WriteAllText("$state/menu.conf",$cfg)
    [IO.File]::WriteAllText("$state/conf.d/upstreams.conf",$upstreams)
    Copy-Item -LiteralPath "$PSScriptRoot/nginx/config/conf.d/locations.conf" -Destination "$state/conf.d/locations.conf" -Force
    $exe=NginxExe
    & $exe -p "$state/" -c menu.conf -t
    if($LASTEXITCODE){throw 'Ошибка конфигурации Nginx'}
    Start-Process $exe -ArgumentList '-p',('"' + $state + '/"'),'-c','menu.conf' -WorkingDirectory $state -WindowStyle Hidden
}
Write-Output "http://localhost:$webPort/"
} finally {
    foreach($key in $varsToRestore){[Environment]::SetEnvironmentVariable($key,$saved[$key])}
    Pop-Location
}
