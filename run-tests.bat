@echo off
rem Lab 3 - compile and run tests with assertions enabled
javac -d out src\*.java test\*.java
if errorlevel 1 (
    echo COMPILATION FAILED
    exit /b 1
)
java -ea -cp out LabTestRunner
