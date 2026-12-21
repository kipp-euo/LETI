@echo off
cd /d "%~dp0"
java -jar PostWorker.jar %*
if errorlevel 1 pause
