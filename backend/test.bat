@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 --release 17 -d out src\com\playverse\*.java src\com\playverse\config\*.java src\com\playverse\web\*.java src\com\playverse\model\*.java src\com\playverse\repository\*.java src\com\playverse\service\*.java src\com\playverse\controller\*.java test\com\playverse\*.java || (pause & exit /b 1)
java -cp "out;lib/h2.jar" com.playverse.ApiTest ..
pause
