@echo off
title Online Reservation System Runner
color 0B
echo =======================================================
echo     ONLINE RESERVATION SYSTEM - COMPILATION SECTION    
echo =======================================================
echo.

:: Create bin directory if it doesn't exist
if not exist bin (
    echo Creating bin/ directory...
    mkdir bin
)

echo Compiling Java source files...
javac -cp "lib/*" -d bin src/com/reservation/*.java

if %errorlevel% neq 0 (
    echo.
    color 0C
    echo =======================================================
    echo ERROR: Compilation failed! Please inspect the logs above.
    echo =======================================================
    pause
    exit /b %errorlevel%
)

echo Compilation successful! Class files stored in bin/.
echo.
echo =======================================================
echo        LAUNCHING ONLINE RESERVATION SYSTEM GUI         
echo =======================================================
echo.

:: Run the compiled Java program linking the SQLite and FlatLaf JARs
java -cp "bin;lib/*" com.reservation.MainApp

echo.
echo Application closed. Thank you for using Online Reservation System!
pause
