$ErrorActionPreference = 'Stop'
$jdk = Get-ChildItem 'D:\项目包和工具\OpenJDK17' -Directory | Select-Object -First 1 -ExpandProperty FullName
if (-not $jdk) { throw '没有找到 D:\项目包和工具\OpenJDK17 下的 JDK 17。' }
$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;D:\项目包和工具\apache-maven-3.9.16\bin;$env:Path"
if (-not (Test-Path 'M:\maven-repo')) { subst M: 'D:\项目包和工具' }
$env:MAVEN_OPTS = '-Dmaven.repo.local=M:/maven-repo'
$secure = Read-Host '请输入 MySQL root 密码' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
if (-not $env:JWT_SECRET) { $env:JWT_SECRET = 'replace-this-local-development-secret-before-sharing-123456789' }
& 'D:\项目包和工具\apache-maven-3.9.16\bin\mvn.cmd' -f (Join-Path $PSScriptRoot '..\pom.xml') spring-boot:run
