#!/bin/bash
echo "=== Gesture Game Launcher (Linux/macOS) ==="

OPENCV_VERSION=480
LIB_DIR="$(dirname "$0")/lib"

# Check Maven
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven not found. Install via: sudo apt install maven  OR  brew install maven"
    exit 1
fi

# Check OpenCV native lib
if [ ! -f "$LIB_DIR/native/libopencv_java${OPENCV_VERSION}.so" ] && \
   [ ! -f "$LIB_DIR/native/libopencv_java${OPENCV_VERSION}.dylib" ]; then
    echo "WARNING: OpenCV native lib not found in lib/native/"
    echo "Game will run in SIMULATED gesture mode."
    echo "Download OpenCV 4.8.0 from https://opencv.org/releases/"
fi

echo "Building and running..."
mvn -q javafx:run -Djava.library.path="$LIB_DIR/native"
