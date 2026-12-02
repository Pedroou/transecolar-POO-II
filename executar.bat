@echo off
REM Compila e executa o TransEscolar (requer Java 17+)
chcp 65001 > nul
if not exist out mkdir out
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out -cp lib\h2-2.2.224.jar @fontes.txt
if errorlevel 1 goto fim
del fontes.txt
java -Dfile.encoding=UTF-8 -cp "out;lib\h2-2.2.224.jar" main.Main
:fim
