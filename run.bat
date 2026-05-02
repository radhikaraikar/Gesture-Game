@echo off
echo === Gesture Game Launcher (Windows) ===

REM Set your OpenCV version here
set OPENCV_VERSION=480
set LIB_DIR=%~dp0lib

REM Check Maven
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven not found. Install from https://maven.apache.org
    pause & exit /b 1
)

REM Check OpenCV native DLL
if not exist "%LIB_DIR%\native\opencv_java%OPENCV_VERSION%.dll" (
    echo WARNING: OpenCV native DLL not found at lib\native\opencv_java%OPENCV_VERSION%.dll
    echo Game will run in SIMULATED gesture mode.
    echo Download OpenCV 4.8.0 from https://opencv.org/releases/
)

echo Building and running...
mvn -q javafx:run -Djava.library.path="%LIB_DIR%\native"

pause
