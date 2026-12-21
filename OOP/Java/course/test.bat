@echo off
setlocal
cd /d "%~dp0"
if not exist bin mkdir bin
if not exist bin-test mkdir bin-test
javac --release 17 -encoding UTF-8 -cp "lib/*" -d bin src\edu\java\post\*.java
if errorlevel 1 exit /b 1
jar --create --file PostWorker.jar --manifest manifest.mf -C bin edu/java/post
if errorlevel 1 exit /b 1
javac --release 17 -encoding UTF-8 -cp "PostWorker.jar;lib/*" -d bin-test test\*.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp "PostWorker.jar;bin-test;lib/*" org.junit.runner.JUnitCore edu.java.post.RegistryTest edu.java.post.ReportsTest edu.java.post.XmlStoreTest edu.java.post.PostWorkerTest
exit /b %errorlevel%
