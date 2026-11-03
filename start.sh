#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

echo ""
echo "  ============================================"
echo "   静阅 · 图书馆座位预约系统"
echo "   访问地址：http://localhost:8080"
echo "  ============================================"
echo ""

if ! command -v java >/dev/null 2>&1; then
  echo "[错误] 未检测到 Java，请先安装 JDK 8 或更高版本。"
  exit 1
fi

if [ -f target/library-seat.jar ]; then
  exec java -Dfile.encoding=UTF-8 -jar target/library-seat.jar
fi

echo "[构建] 未找到 target/library-seat.jar，使用 Maven 启动..."
if [ -x ./mvnw ]; then
  exec ./mvnw -DskipTests spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
else
  exec mvn -DskipTests spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
fi
