$ErrorActionPreference = 'Stop'
$mysqlCmd = Get-Command mysql.exe -ErrorAction SilentlyContinue
$mysqlExe = if ($env:MYSQL_HOME) { Join-Path $env:MYSQL_HOME 'bin\mysql.exe' } elseif ($mysqlCmd) { $mysqlCmd.Source } else { 'D:\项目包和工具\mysql8\bin\mysql.exe' }
if (-not (Test-Path -LiteralPath $mysqlExe)) { throw '找不到 mysql.exe；请设置 MYSQL_HOME 指向 MySQL 安装目录。' }
$secure = Read-Host '请输入 MySQL root 密码' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:MYSQL_PWD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
try {
    $OutputEncoding = [Text.UTF8Encoding]::new($false)
    $connection = '--default-character-set=utf8mb4', '-h', '127.0.0.1', '-P', '3306', '-u', 'root'
    & $mysqlExe @connection -e 'CREATE DATABASE IF NOT EXISTS campus_exam CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci'
    if ($LASTEXITCODE -ne 0) { throw '无法创建 campus_exam，请检查 MySQL 连接和权限。' }

    $dbDirectory = Join-Path $PSScriptRoot '..\src\main\resources\db'
    foreach ($file in 'schema.sql', 'migration-20261118-two-roles.sql', 'migration-20261118-password-reset.sql', 'seed.sql') {
        Get-Content -LiteralPath (Join-Path $dbDirectory $file) -Raw -Encoding UTF8 |
            & $mysqlExe @connection --database=campus_exam
        if ($LASTEXITCODE -ne 0) { throw "$file 执行失败。" }
    }
    Write-Host '数据库结构和演示数据初始化完成。'
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
