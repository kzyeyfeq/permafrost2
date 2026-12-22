@echo off
chcp 65001 >nul
cd /d "%~dp0"

rem Если рядом лежит папка jdk17 (портативный JDK 17), используем её, системная Java не трогается.
if exist "%~dp0jdk17\bin\javac.exe" (
    set "JAVA_HOME=%~dp0jdk17"
    set "PATH=%~dp0jdk17\bin;%PATH%"
    echo Using portable JDK: %~dp0jdk17
) else (
    for /d %%D in ("%~dp0jdk17\*") do if exist "%%D\bin\javac.exe" (
        set "JAVA_HOME=%%D"
        set "PATH=%%D\bin;%PATH%"
        echo Using portable JDK: %%D
    )
)

echo Java, which will be used:
java -version
echo.
echo Building Permafrost (needs JDK 17)...
call gradlew.bat build
if errorlevel 1 (
    echo.
    echo ===== BUILD FAILED. Send the red text above to the author. =====
    pause
    exit /b 1
)
echo.
echo ===== SUCCESS. The mod jar is here: %~dp0build\libs\permafrost-1.19.2-0.7.0.jar =====
explorer "%~dp0build\libs"
pause
