@echo off
setlocal
cd /d "%~dp0"
echo Ukiyo - local preview
echo Checking the Java tools...
where java >nul 2>&1
if errorlevel 1 goto nojava
where javac >nul 2>&1
if errorlevel 1 goto nojava
java -version
javac -version
echo Building the application. The first build needs an internet connection.
call .\mvnw.cmd -q package
if errorlevel 1 goto failed
if not defined UKIYO_PORT set "UKIYO_PORT=8080"
if not defined UKIYO_DB_PORT set "UKIYO_DB_PORT=3306"
echo Local MySQL port: %UKIYO_DB_PORT%
echo Once the server has started, open http://127.0.0.1:%UKIYO_PORT%/
echo Press Ctrl+C to stop the server.
powershell.exe -NoProfile -Command "$env:UKIYO_DB_USER = Read-Host 'Local MySQL user'; if ([string]::IsNullOrWhiteSpace($env:UKIYO_DB_USER)) {exit 1}; $secret = Read-Host -Prompt 'MySQL password' -AsSecureString; $env:UKIYO_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password; java -jar .\target\ukiyo-0.1.0.jar; exit $LASTEXITCODE"
if errorlevel 1 goto failed
exit /b 0
:nojava
echo Install or select JDK 26. Check PATH and JAVA_HOME.
:failed
echo Could not start Ukiyo. See README.md for help.
pause
exit /b 1
