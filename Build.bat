@echo off
setlocal

set "OUT_DIR=out"
set "JAR_NAME=R3D40LPRUB.jar"
set "MAIN_CLASS=com.app.load3r.MainApplicationForm"
set "AGENT_CLASS=com.app.load3r.AgentLoader"
set "MANIFEST_FILE=manifest.txt"
set "SOURCE_FILES=MainApplicationForm.java AgentLoader.java"
set "JAVAC_OPTS=--add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED --add-exports java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"

IF NOT "%JAVA_HOME%"=="" (
    set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
    set "JAR_CMD=%JAVA_HOME%\bin\jar.exe"
) ELSE (
    set "JAVAC_CMD=javac"
    set "JAR_CMD=jar"
)

IF EXIST "%OUT_DIR%" ( rd /s /q "%OUT_DIR%" )
IF EXIST "%JAR_NAME%" ( del /f /q "%JAR_NAME%" )
IF EXIST "%MANIFEST_FILE%" ( del /f /q "%MANIFEST_FILE%" )

md "%OUT_DIR%"

echo Compiling Java code...
"%JAVAC_CMD%" %JAVAC_OPTS% -d "%OUT_DIR%" %SOURCE_FILES%
if %errorlevel% neq 0 (
    echo !--- COMPILATION FAILED ---!
    goto cleanup_error
)

(
    echo Manifest-Version: 1.0
    echo Main-Class: %MAIN_CLASS%
    echo Premain-Class: %AGENT_CLASS%
) > %MANIFEST_FILE%

echo Building JAR file (%JAR_NAME%)...
"%JAR_CMD%" -cvfm "%JAR_NAME%" "%MANIFEST_FILE%" -C "%OUT_DIR%" .
if %errorlevel% neq 0 (
    echo !--- JAR CREATION FAILED ---!
    goto cleanup_error
)

echo.
echo *** SUCCESS: %JAR_NAME% created successfully. ***
echo.
goto cleanup_success

:cleanup_error
echo Cleaning up temporary files after error...
IF EXIST "%OUT_DIR%" ( rd /s /q "%OUT_DIR%" )
IF EXIST "%MANIFEST_FILE%" ( del /f /q "%MANIFEST_FILE%" )
endlocal
pause
exit /b 1

:cleanup_success
echo Cleaning up temporary files...
IF EXIST "%OUT_DIR%" ( rd /s /q "%OUT_DIR%" )
IF EXIST "%MANIFEST_FILE%" ( del /f /q "%MANIFEST_FILE%" )
endlocal
pause
exit /b 0
