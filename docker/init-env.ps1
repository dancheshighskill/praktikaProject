$ErrorActionPreference='Stop'
$path=Join-Path (Get-Location) '.env'
$names='POSTGRES_PASSWORD','USERS_DB_PASSWORD','CATALOG_DB_PASSWORD','PROMOTIONS_DB_PASSWORD','PUBLICATION_DB_PASSWORD','MENU_MANAGER_PASSWORD'
$values=foreach($name in $names){$name+'='+[Guid]::NewGuid().ToString('N')+[Guid]::NewGuid().ToString('N')}
$stream=[IO.File]::Open($path,[IO.FileMode]::CreateNew,[IO.FileAccess]::Write)
try{$bytes=[Text.Encoding]::ASCII.GetBytes(($values -join [Environment]::NewLine)+[Environment]::NewLine);$stream.Write($bytes,0,$bytes.Length)}finally{$stream.Dispose()}
Write-Host 'Создан .env. Логин manager. Пароль находится в MENU_MANAGER_PASSWORD.'