#!/bin/bash

# Build APK Script for matgrit
# Usage: ./build-apk.sh [debug|release] [install]

set -e

BUILD_TYPE=${1:-debug}
INSTALL_FLAG=${2:-}

echo "Building $BUILD_TYPE APK for matgrit..."

# Clean previous builds
echo "Cleaning previous builds..."
./gradlew clean

# Build the APK
echo "Building $BUILD_TYPE APK..."
if [ "$BUILD_TYPE" = "release" ]; then
    ./gradlew assembleRelease
    APK_PATH="app/build/outputs/apk/release/app-release.apk"
else
    ./gradlew assembleDebug
    APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
fi

# Check if APK was created
if [ -f "$APK_PATH" ]; then
    echo "✅ APK built successfully: $APK_PATH"
    
    # Get APK info
    APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
    echo "📦 APK Size: $APK_SIZE"
    
    # Install if requested
    if [ "$INSTALL_FLAG" = "install" ]; then
        echo "📲 Installing APK on connected device..."
        adb install -r "$APK_PATH" && echo "✅ Installation successful!" || echo "❌ Installation failed. Make sure device is connected with USB debugging enabled."
    fi
    
    # Copy to project root with timestamp
    TIMESTAMP=$(date +%Y%m%d_%H%M%S)
    if [ "$BUILD_TYPE" = "release" ]; then
        cp "$APK_PATH" "./matgrit_release_$TIMESTAMP.apk"
        echo "📋 APK copied to: ./matgrit_release_$TIMESTAMP.apk"
    else
        cp "$APK_PATH" "./matgrit_debug_$TIMESTAMP.apk"
        echo "📋 APK copied to: ./matgrit_debug_$TIMESTAMP.apk"
    fi
    
else
    echo "❌ APK build failed!"
    exit 1
fi

echo "Done!"