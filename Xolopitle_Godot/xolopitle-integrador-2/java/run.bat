@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\com\xolopitle\Main.java
if %errorlevel% neq 0 exit /b %errorlevel%
java -cp out com.xolopitle.Main
