@echo off
setlocal

set SRC_DIR=src
set LIB_DIR=lib
set OUT_DIR=out

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

echo Compiling...
javac -cp "%LIB_DIR%\*" -d "%OUT_DIR%" "%SRC_DIR%\*.java"
if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    exit /b %ERRORLEVEL%
)

echo Running...
java -cp "%OUT_DIR%;%LIB_DIR%\*" App %*
