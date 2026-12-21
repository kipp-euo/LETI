@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
if not exist logs mkdir logs
javac -encoding UTF-8 -cp "lib/*" -sourcepath src -d bin src\edu\java\lab10\PostWorker.java
if errorlevel 1 goto failed
copy /y src\log4j.properties bin\ >nul
set "MODE=INFO"
if /I "%~1"=="DEBUG" set "MODE=DEBUG"
java -Dlevel=%MODE% -cp "bin;lib/*" edu.java.lab10.PostWorker
if not errorlevel 1 exit /b
:failed
pause
