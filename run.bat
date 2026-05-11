@echo off
cd /d C:\Users\katys\Downloads\nexus-prime-main\nexus-prime-main
javac -cp "lib\*" -d out *.java
java -cp "out;lib\*" Main
pause