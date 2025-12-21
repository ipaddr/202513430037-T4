#!/bin/bash
# Simple build script for Lost & Found

echo "Building Lost & Found App..."
echo ""

cd "D:\SEMESTER 5\Lost&Found\Lost&Found"

# Try to clean
echo "Cleaning..."
call gradlew clean

# Try to build
echo "Building..."
call gradlew build -x test

echo ""
echo "Build complete!"

