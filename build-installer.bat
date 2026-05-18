@echo off
chcp 65001 >nul
echo.
echo ╔══════════════════════════════════════════════╗
echo ║   Збірка інсталятора Музейного каталогу     ║
echo ╚══════════════════════════════════════════════╝
echo.

:: ── Крок 1: Збираємо JAR через Maven ──
echo [1/3] Збираємо проект (Maven)...
call mvn clean package -DskipTests -q
if %errorlevel% neq 0 (
    echo ПОМИЛКА: Maven збірка провалилась!
    echo Перевір що IntelliJ не тримає файли заблокованими.
    pause
    exit /b 1
)
echo       OK - museum-catalog-1.0.0.jar створено
echo.

:: ── Крок 2: Готуємо папку для jpackage ──
echo [2/3] Підготовка файлів...
if exist installer-input rmdir /s /q installer-input
if exist installer-output rmdir /s /q installer-output
mkdir installer-input
copy target\museum-catalog-1.0.0.jar installer-input\ >nul
echo       OK
echo.

:: ── Крок 3: Створюємо інсталятор ──
echo [3/3] Створюємо .exe інсталятор (jpackage)...
echo       Це може зайняти 1-2 хвилини...
echo.

jpackage ^
  --type exe ^
  --name "MuseumCatalog" ^
  --app-version "1.0.0" ^
  --description "Каталог-Архів Закарпатського краєзнавчого музею" ^
  --vendor "Закарпатський краєзнавчий музей" ^
  --input installer-input ^
  --main-jar museum-catalog-1.0.0.jar ^
  --main-class org.springframework.boot.loader.JarLauncher ^
  --dest installer-output ^
  --win-shortcut ^
  --win-menu ^
  --win-menu-group "MuseumCatalog" ^
  --win-dir-chooser ^
  --win-shortcut-prompt

if %errorlevel% neq 0 (
    echo.
    echo ПОМИЛКА: jpackage провалився!
    echo Найчастіша причина: не встановлений WiX Toolset 3.x
    echo Завантаж з: https://github.com/wixtoolset/wix3/releases
    echo Встанови та перезапусти цей скрипт.
    pause
    exit /b 1
)

echo.
echo ╔══════════════════════════════════════════════╗
echo ║   ГОТОВО! Інсталятор створено успішно!      ║
echo ╚══════════════════════════════════════════════╝
echo.
echo Знайди файл: installer-output\MuseumCatalog-1.0.0.exe
echo.

:: Відкриваємо папку з інсталятором
explorer installer-output
pause
