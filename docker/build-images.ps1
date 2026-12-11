$ErrorActionPreference='Stop'
Push-Location (Join-Path $PSScriptRoot '..')
try {
    Push-Location frontend
    try {
        npm.cmd ci
        if($LASTEXITCODE){throw 'Ошибка установки зависимостей React'}
        npm.cmd run build
        if($LASTEXITCODE){throw 'Ошибка сборки React'}
    }finally{Pop-Location}
    mvn.cmd package
    if($LASTEXITCODE){throw 'Ошибка сборки Maven'}
    foreach($name in 'users','catalog','promotions','publication'){
        docker build --platform linux/amd64 -f docker/service.Dockerfile --build-arg "MODULE=$name" -t "cafe-menu/${name}:2.1.0" .
        if($LASTEXITCODE){throw "Ошибка сборки $name"}
    }
    foreach($name in 'web','db'){
        docker build --platform linux/amd64 -f "docker/$name.Dockerfile" -t "cafe-menu/${name}:2.1.0" .
        if($LASTEXITCODE){throw "Ошибка сборки $name"}
    }
}finally{Pop-Location}