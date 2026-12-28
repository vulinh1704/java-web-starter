#!/bin/sh
# Chạy trên macOS, Linux và Git Bash: sh run.sh
cd "$(dirname "$0")" || exit 1
case "$(uname)" in MINGW*|MSYS*|CYGWIN*) S=";" ;; *) S=":" ;; esac
# lib/build.gradle vừa đổi thì tải thư viện trước khi chạy.
if ! cmp -s lib/build.gradle tools/gradle/installed.txt; then
  sh libs.sh run || echo "  Chưa tải được, xem lỗi ở trên. Dự án vẫn chạy với các thư viện đã có."
fi
javac -encoding UTF-8 -d out/boot -cp "lib/*" -sourcepath "src/main/java${S}tools/java" src/main/java/com/codegym/shop/Main.java || exit 1
exec java -Dshop.compile=true -cp "out/boot${S}lib/*" com.codegym.shop.Main
