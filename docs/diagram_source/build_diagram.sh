#!/bin/bash
# Regenerates docs/NPO_Class_Diagram_Final.pdf from pages.py (needs python3 and Google Chrome).
set -e
cd "$(dirname "$0")"
CHROME="${CHROME:-/Applications/Google Chrome.app/Contents/MacOS/Google Chrome}"
python3 pages.py diagram.html
"$CHROME" --headless=new --disable-gpu --no-pdf-header-footer --print-to-pdf=../NPO_Class_Diagram_Final.pdf "file://$PWD/diagram.html"
rm -f diagram.html
