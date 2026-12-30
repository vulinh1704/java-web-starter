@echo off
setlocal
title Java Web Starter - thu vien
chcp 65001 > nul
cd /d "%~dp0"

rem Tim JDK theo thu tu: JAVA_HOME, PATH, cac thu muc cai dat quen thuoc.
set "JDK="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK=%JAVA_HOME%\bin\"
if not defined JDK for /f "delims=" %%i in ('where javac 2^>nul') do if not defined JDK if exist "%%~dpijava.exe" set "JDK=%%~dpi"
if not defined JDK for /d %%d in ("%ProgramFiles%\Java\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Microsoft\jdk*" "%ProgramFiles%\Zulu\zulu*" "%ProgramFiles%\Amazon Corretto\jdk*" "%USERPROFILE%\.jdks\*") do if exist "%%~d\bin\javac.exe" set "JDK=%%~d\bin\"

if not defined JDK (
  echo.
  echo   Khong tim thay JDK. Hay cai JDK 21 tai https://adoptium.net roi chay lai file nay.
  echo.
  pause
  exit /b 1
)

rem run.bat goi file nay voi tham so "run": khong dung lai cho bam phim.
set "RUN="
if "%~1"=="run" set "RUN=-Prun"

echo   Dang tai thu vien khai bao trong build.gradle. Lan dau cho them vai phut de tai Gradle.
"%JDK%java" -Dorg.gradle.daemon.idletimeout=120000 -jar tools\gradle\wrapper\gradle-wrapper.jar --project-cache-dir out/.gradle -q libs %RUN%
if errorlevel 1 (
  echo.
  echo   Chua tai duoc. Doc dong "What went wrong" o tren: thuong la sai ten, sai phien ban hoac mat mang.
  if defined RUN echo   Du an van chay voi cac thu vien da co.
  set "FAILED=1"
)
echo.
if not defined RUN pause
if defined FAILED exit /b 1
