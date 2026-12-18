@echo off
chcp 65001 >nul
where java >nul 2>nul || (echo Java 17 не найдена. Установите JDK 17 (Temurin) & pause & exit /b 1)
if exist gradlew.bat (
  call gradlew.bat build
) else (
  where gradle >nul 2>nul || (echo Установите Gradle 7.6.x и добавьте в PATH & pause & exit /b 1)
  call gradle build
)
echo.
echo Готово: build\libs\xray-forge-1.19.2-1.0.0.jar
pause
