@echo off
chcp 65001 > nul
echo ============================================================
echo   Компиляция и сборка проекта Custom Sorting System
echo ============================================================

if not exist "target\classes" mkdir target\classes

echo Компиляция Java исходников...
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d target\classes @sources.txt
if errorlevel 1 (
    echo [ОШИБКА] Ошибка при компиляции исходных файлов!
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo [УСПЕХ] Компиляция успешно завершена!
echo Запуск приложения...
echo ============================================================
java -cp target\classes -Dfile.encoding=UTF-8 com.sorting.Main
pause
