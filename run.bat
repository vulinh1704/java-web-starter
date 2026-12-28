@echo off
setlocal
title Java Web Starter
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

rem lib\build.gradle vua doi thi tai thu vien truoc khi chay.
"%SystemRoot%\System32\fc.exe" /b lib\build.gradle tools\gradle\installed.txt > nul 2>&1
if errorlevel 1 (
  call "%~dp0libs.bat" run
  title Java Web Starter
)

"%JDK%javac" -encoding UTF-8 -d out\boot -cp "lib/*" -sourcepath "src/main/java;tools/java" src/main/java/com/codegym/shop/Main.java
if errorlevel 1 (
  echo.
  echo   Can JDK 17 tro len. Ban dang dung:
  "%JDK%java" -version
  pause
  exit /b 1
)
"%JDK%java" -Dshop.compile=true -cp "out/boot;lib/*" com.codegym.shop.Main
if errorlevel 1 pause
