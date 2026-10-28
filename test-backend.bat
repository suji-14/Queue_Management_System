@echo off
title Queue Management System - Run Tests
echo ========================================================
echo   Running Unit and Integration Tests (JUnit 5 + Mockito)
echo ========================================================

cd /d "%~dp0Backend"

set MVN_CMD="C:\Users\GURU PRASATH R S\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd"
if not exist %MVN_CMD% (
    set MVN_CMD=mvn
)

%MVN_CMD% test
pause
