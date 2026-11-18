$ErrorActionPreference = 'Stop'
$mysqlCmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
$mysqlExe = if ($env:MYSQL_HOME) { Join-Path $env:MYSQL_HOME 'bin\mysql.exe' } elseif ($mysqlCmd) { $mysqlCmd.Source } else { 'C:\Users\31263\Documents\deepseek-harness\default-workspace\mysql\mysql8\bin\mysql.exe' }
if (-not (Test-Path -LiteralPath $mysqlExe)) { throw '找不到 mysql.exe；请设置 MYSQL_HOME 指向 MySQL 安装目录。' }
$secure = Read-Host '请输入 MySQL root 密码' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:MYSQL_PWD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$OutputEncoding = [Console]::OutputEncoding = [Text.UTF8Encoding]::new($false)
Get-Content -LiteralPath (Join-Path $PSScriptRoot '..\src\main\resources\db\schema.sql') -Raw -Encoding UTF8 | & $mysqlExe --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root
if ($LASTEXITCODE -ne 0) { throw 'schema.sql 执行失败，请确认 MySQL 正在运行。' }
Get-Content -LiteralPath (Join-Path $PSScriptRoot '..\src\main\resources\db\seed.sql') -Raw -Encoding UTF8 | & $mysqlExe --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root
if ($LASTEXITCODE -ne 0) { throw 'seed.sql 执行失败。' }
Get-Content -LiteralPath (Join-Path $PSScriptRoot '..\src\main\resources\db\migration-20261118-two-roles.sql') -Raw -Encoding UTF8 | & $mysqlExe --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root
if ($LASTEXITCODE -ne 0) { throw '两端角色迁移失败。' }
Get-Content -LiteralPath (Join-Path $PSScriptRoot '..\src\main\resources\db\migration-20261118-password-reset.sql') -Raw -Encoding UTF8 | & $mysqlExe --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root
if ($LASTEXITCODE -ne 0) { throw '密码找回字段迁移失败。' }
Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
Write-Host '数据库结构和演示数据初始化完成。'
