$ErrorActionPreference = 'Stop'
$redisExe = 'D:\项目包和工具\Redis-x64-5.0.14.1\redis-server.exe'
if (-not (Test-Path -LiteralPath $redisExe)) { throw '找不到 Redis；请检查 D:\项目包和工具\Redis-x64-5.0.14.1。' }
$existing = Get-NetTCPConnection -LocalPort 6379 -State Listen -ErrorAction SilentlyContinue
if ($existing) { Write-Host 'Redis 已在 6379 端口运行。'; exit 0 }
Start-Process -FilePath $redisExe -WorkingDirectory (Split-Path $redisExe) -WindowStyle Hidden
Start-Sleep -Seconds 2
if (-not (Get-NetTCPConnection -LocalPort 6379 -State Listen -ErrorAction SilentlyContinue)) { throw 'Redis 启动失败，请检查防火墙和端口占用。' }
Write-Host 'Redis 已启动：127.0.0.1:6379'
