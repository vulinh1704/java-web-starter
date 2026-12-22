#!/bin/sh
# Chạy trên macOS và Linux: sh run.sh
cd "$(dirname "$0")" || exit 1
javac -encoding UTF-8 -d out/boot -cp "lib/*" -sourcepath src/main/java src/main/java/com/codegym/shop/Main.java || exit 1
exec java -Dshop.compile=true -cp "out/boot:lib/*" com.codegym.shop.Main
