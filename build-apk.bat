@echo off
REM Build APK Script for matgrit (Windows)
REM Usage: build-apk.bat [debug|release] [install]

set BUILD_TYPE=%1
if "%BUILD_TYPE%"=="" set BUILD_TYPE=debug
set INSTALL_FLAG=%2

echo Building %BUILD_TYPE% APK for matgrit...

REM Clean previous builds
echo Cleaning previous builds...
call gradlew clean

REM Build the APK
echo Building %BUILD_TYPE% APK...
if "%BUILD_TYPE%"=="release" (
    call gradlew assembleRelease
    set APK_PATH=app\build\outputs\apk\release\app-release.apk
) else (
    call gradlew assembleDebug
    set APK_PATH=app\build\outputs\apk\debug\app-debug.apk
)

REM Check if APK was created
if exist "%APK_PATH%" (
    echo ✅ APK built successfully: %APK_PATH%
    
    REM Install if requested
    if "%INSTALL_FLAG%"=="install" (
        echo 📲 Installing APK on connected device...
        adb install -r "%APK_PATH%"
        if %errorlevel%==0 (
            echo ✅ Installation successful!
        ) else (
            echo ❌ Installation failed. Make sure device is connected with USB debugging enabled.
        )
    )
    
    REM Copy to project root with timestamp
    for /f "tokens=2 delims==" %%a in ('wmic OS Get localdatetime /value') do set "dt=%%a"
    set "TIMESTAMP=%dt:~0,8%_%dt:~8,6%"
    if "%BUILD_TYPE%"=="release" (
        copy "%APK_PATH%" ".\matgrit_release_%TIMESTAMP%.apk"
        echo 📋 APK copied to: .\matgrit_release_%TIMESTAMP%.apk
    ) else (
        copy "%APK_PATH%" ".\matgrit_debug_%TIMESTAMP%.apk"
        echo 📋 APK copied to: .\matgrit_debug_%TIMESTAMP%.apk
    )
    
) else (
    echo ❌ APK build failed!
    exit /b 1
)

echo Done!