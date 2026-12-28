#!/bin/sh
# Tải thư viện khai báo trong lib/build.gradle. Chạy trên macOS và Linux: sh libs.sh
cd "$(dirname "$0")" || exit 1
echo "  Đang tải thư viện khai báo trong lib/build.gradle. Lần đầu chờ thêm vài phút để tải Gradle."
RUN=""
[ "$1" = "run" ] && RUN="-Prun"
exec java -Dorg.gradle.daemon.idletimeout=120000 -jar tools/gradle/wrapper/gradle-wrapper.jar -p lib -q libs $RUN
