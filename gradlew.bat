@echo off
setlocal
set GRADLE_VERSION=9.3.1
if "%GRADLE_USER_HOME%"=="" set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set DIST_DIR=%GRADLE_USER_HOME%\codespaces-dists\gradle-%GRADLE_VERSION%
set GRADLE_BIN=%DIST_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat
if not exist "%GRADLE_BIN%" (
  echo This project includes a Codespaces-focused Gradle launcher.
  echo On Windows, install Gradle 9.3.1 and run gradle.bat directly.
  exit /b 1
)
call "%GRADLE_BIN%" %*
