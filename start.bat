@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
title 静阅 · 图书馆座位预约系统

echo.
echo  ============================================
echo    静阅 · 图书馆座位预约系统
echo    访问地址：http://localhost:8080
echo  ============================================
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo [错误] 未检测到 Java，请先安装 JDK 8 或更高版本。
    echo        下载地址：https://adoptium.net/
    echo.
    pause
    exit /b 1
)

java -version 2>&1 | findstr /i "1.7" >nul
if not errorlevel 1 (
    echo [错误] 当前 Java 版本过低，请安装 JDK 8 或更高版本。
    echo.
    pause
    exit /b 1
)

if exist "target\library-seat.jar" (
    echo [启动] 使用已打包的 jar 启动...
    echo.
    java -Dfile.encoding=UTF-8 -jar "target\library-seat.jar"
) else (
    echo [构建] 未找到 target\library-seat.jar，使用 Maven 启动。
    echo        首次运行会下载依赖，请耐心等待...
    echo.
    if exist "mvnw.cmd" (
        call mvnw.cmd -DskipTests spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
    ) else (
        call mvn -DskipTests spring-boot:run -Dspring-boot.run.jvmArguments="-Dfile.encoding=UTF-8"
    )
)

echo.
echo 服务已停止。按任意键关闭窗口。
pause >nul
