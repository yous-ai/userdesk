@echo off
REM Builds (tests included) and starts the console app. Needs only a JDK 25+.
REM Options: --memory (nothing saved), --lang fr (French menu)
cd /d "%~dp0.."
where java >nul 2>&1 || (echo Java 25+ is required: https://adoptium.net & pause & exit /b 1)
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set JV=%%~v
for /f "delims=." %%m in ("%JV%") do set JMAJ=%%m
if %JMAJ% LSS 25 (echo Java 25+ is required ^(found %JV%^): https://adoptium.net & pause & exit /b 1)
call mvnw.cmd -q -B package || (pause & exit /b 1)
java -jar target\user-manager.jar %*
pause
