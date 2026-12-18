@echo off
rem ============================================================
rem  TravelEase - local run helper
rem  Starts the Spring Boot app on http://localhost:8080
rem  Needs: MySQL running with the TravelEaseDB database loaded.
rem ============================================================
setlocal
cd /d "%~dp0"

if "%DB_PASSWORD%"=="" set /p DB_PASSWORD=Enter MySQL password: 

set "JAVA_HOME=C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\jbr"
set "MAVEN_HOME=C:\Users\Umar\.config\opencode\tools\apache-maven-3.9.16"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"

echo.
echo Starting TravelEase on http://localhost:8080 ...
echo (Press Ctrl+C to stop)
echo.
call mvn -B "-Djava.version=21" spring-boot:run
