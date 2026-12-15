@echo off
setlocal
cd /d "%~dp0"
for /d %%J in ("%USERPROFILE%\.jdks\*-21*") do if exist "%%~J\bin\javac.exe" set "JAVA_HOME=%%~J"
call mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.address=127.0.0.1"

