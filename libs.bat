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

echo   Dang tai thu vien khai bao trong lib\build.gradle. Lan dau cho them vai phut de tai Gradle.
"%JDK%java" -Dorg.gradle.daemon.idletimeout=120000 -jar tools\gradle\wrapper\gradle-wrapper.jar -p lib -q libs
if errorlevel 1 (
  echo.
  echo   Chua tai duoc. Doc dong "What went wrong" o tren: thuong la sai ten, sai phien ban hoac mat mang.
  set "FAILED=1"
)
echo.
pause
if defined FAILED exit /b 1
