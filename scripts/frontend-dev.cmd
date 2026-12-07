@echo off
rem Start the Vite dev server for the frontend.
rem Usage:  frontend-dev [vite args]     e.g.  frontend-dev --port 5180
rem Node lookup order: %%FRONTEND_NODE%% -> node.exe on PATH -> common installs.
setlocal EnableExtensions
set "FRONTEND_DIR=%~dp0..\frontend"
set "NODE_EXE="

if defined FRONTEND_NODE if exist "%FRONTEND_NODE%" set "NODE_EXE=%FRONTEND_NODE%"
if not defined NODE_EXE for %%I in (node.exe) do if not "%%~$PATH:I"=="" set "NODE_EXE=%%~$PATH:I"
if not defined NODE_EXE if exist "%LOCALAPPDATA%\Programs\nodejs\node.exe" set "NODE_EXE=%LOCALAPPDATA%\Programs\nodejs\node.exe"
if not defined NODE_EXE if exist "%ProgramFiles%\nodejs\node.exe" set "NODE_EXE=%ProgramFiles%\nodejs\node.exe"
if not defined NODE_EXE if exist "%USERPROFILE%\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\node\bin\node.exe" set "NODE_EXE=%USERPROFILE%\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\node\bin\node.exe"

if not defined NODE_EXE (
  echo [frontend-dev] Node.js not found.
  echo [frontend-dev] Install Node.js, add node.exe to PATH, or set FRONTEND_NODE=C:\path\to\node.exe
  exit /b 1
)

if not exist "%FRONTEND_DIR%\node_modules\vite\bin\vite.js" (
  echo [frontend-dev] vite not found under "%FRONTEND_DIR%\node_modules".
  exit /b 1
)

pushd "%FRONTEND_DIR%" || exit /b 1
"%NODE_EXE%" ".\node_modules\vite\bin\vite.js" %*
set "RC=%ERRORLEVEL%"
popd
exit /b %RC%