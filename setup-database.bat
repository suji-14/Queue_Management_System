@echo off
title Queue Management System - Database Setup
echo ========================================================
echo   Setting up queue_db in MySQL Server
echo ========================================================
echo.

set MYSQL_PATH="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"

if not exist %MYSQL_PATH% (
    echo [ERROR] MySQL executable not found at %MYSQL_PATH%
    echo Please verify your MySQL installation.
    pause
    exit /b 1
)

set /p DB_PASS=Enter MySQL root password (default 'root'): 
if "%DB_PASS%"=="" set DB_PASS=root

echo.
echo Executing Database/schema.sql...
%MYSQL_PATH% -u root -p%DB_PASS% < "%~dp0Database\schema.sql"

if %ERRORLEVEL% equ 0 (
    echo.
    echo ========================================================
    echo [SUCCESS] queue_db database and tables created successfully!
    echo ========================================================
) else (
    echo.
    echo [ERROR] Could not connect to MySQL. Please verify your password.
)

pause
