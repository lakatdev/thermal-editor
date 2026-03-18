#!/bin/bash
set -e
mkdir -p out
find src -name "*.java" > /tmp/printer_sources.txt
javac -cp "lib/*" -d out --release 17 @/tmp/printer_sources.txt
rm /tmp/printer_sources.txt
echo "Build finished."
