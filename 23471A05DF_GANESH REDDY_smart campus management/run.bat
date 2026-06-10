@echo off
setlocal
cd /d "%~dp0"

if not exist "mysql-connector-j-9.7.0.jar" (
    echo MySQL connector JAR was not found.
    pause
    exit /b 1
)

if not defined DB_USER set "DB_USER=root"
if not defined DB_PASSWORD set /p "DB_PASSWORD=Enter MySQL password for %DB_USER%: "

javac -cp ".;mysql-connector-j-9.7.0.jar" *.java
if errorlevel 1 (
    pause
    exit /b 1
)

java -cp ".;mysql-connector-j-9.7.0.jar" MainMenu
pause
