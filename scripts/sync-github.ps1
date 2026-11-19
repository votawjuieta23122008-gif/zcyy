$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$git = 'D:\workbuddy\resources\vendor\PortableGit\cmd\git.exe'
$expectedOrigin = 'https://github.com/votawjuieta23122008-gif/zcyy.git'
$env:GIT_TERMINAL_PROMPT = '0'
$env:GCM_INTERACTIVE = 'never'

function Invoke-RepoGit {
    & $git -C $repo -c "safe.directory=$($repo.Replace('\', '/'))" @args
    if ($LASTEXITCODE -ne 0) {
        throw "Git exited with code $LASTEXITCODE while running $($args[0])."
    }
}

$pushUrls = @(Invoke-RepoGit remote get-url --push --all origin)
if ($pushUrls.Count -ne 1 -or $pushUrls[0] -cne $expectedOrigin) {
    throw 'The origin push URL does not match the private repository.'
}
if ((Invoke-RepoGit branch --show-current) -cne 'main') { return }

$gitDir = Invoke-RepoGit rev-parse --absolute-git-dir
foreach ($operation in 'MERGE_HEAD', 'CHERRY_PICK_HEAD', 'REVERT_HEAD', 'rebase-merge', 'rebase-apply', 'sequencer', 'index.lock') {
    if (Test-Path -LiteralPath (Join-Path $gitDir $operation)) { return }
}

if (Invoke-RepoGit status --porcelain --untracked-files=normal) {
    Invoke-RepoGit add -A
    if (Invoke-RepoGit diff --cached --name-only) {
        Invoke-RepoGit -c 'user.name=GitHub Auto Sync' -c 'user.email=325309734+votawjuieta23122008-gif@users.noreply.github.com' commit -m ('Auto sync {0:yyyy-MM-dd HH:mm:ss zzz}' -f (Get-Date))
    }
}

$localHead = Invoke-RepoGit rev-parse HEAD
$pushedHead = Invoke-RepoGit for-each-ref '--format=%(objectname)' refs/remotes/origin/main
if ($localHead -ne $pushedHead) {
    Invoke-RepoGit -c 'credential.interactive=never' -c 'http.lowSpeedLimit=1' -c 'http.lowSpeedTime=20' push -u origin refs/heads/main:refs/heads/main
}
