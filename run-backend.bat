@echo off
title Queue Management System - Backend Server
echo ========================================================
echo   Starting Queue Management System (Spring Boot + MySQL)
echo ========================================================

cd /d "%~dp0Backend"

REM Find Maven in wrapper or local IntelliJ / Program Files
set MVN_CMD="C:\Users\GURU PRASATH R S\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd"
if not exist %MVN_CMD% (
    set MVN_CMD=mvn
)

echo Using Maven: %MVN_CMD%
%MVN_CMD% spring-boot:run
pause
