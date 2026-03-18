#!/bin/bash
set -e
bash build.sh
java -cp "out:lib/*" hu.keszeglab.printer.App
