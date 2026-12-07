@echo off
setlocal EnableExtensions DisableDelayedExpansion
pushd "%~dp0" || (
    echo Error al abrir la carpeta del proyecto: "%~dp0"
    pause
    exit /b 1
)

set "paso=buscar un JDK 17 o superior"
set "javaExe="
if defined JAVA_HOME call :probarJdk "%JAVA_HOME%\bin\"
if not defined javaExe (
    for /f "delims=" %%J in ('where.exe javac.exe 2^>nul') do if not defined javaExe call :probarJdk "%%~dpJ"
)
if not defined javaExe (
    for %%R in ("%ProgramW6432%" "%ProgramFiles%" "%ProgramFiles(x86)%") do if not "%%~R"=="" (
        for /d %%J in ("%%~R\Java\jdk*" "%%~R\Eclipse Adoptium\jdk*" "%%~R\Microsoft\jdk*" "%%~R\Amazon Corretto\jdk*") do (
            if not defined javaExe call :probarJdk "%%~fJ\bin\"
        )
    )
)
if not defined javaExe (
    echo Instala un JDK 17 o superior y configura JAVA_HOME con la carpeta del JDK,
    echo o agrega su carpeta bin al PATH. Luego vuelve a abrir Abrir-Interfaz.cmd.
    goto error
)

set "paso=compilar el proyecto"
echo Compilando TransformerDS...
"%javaExe%" Compilar.java || goto error

if exist "resultados\modelo.tds" (
    echo Usando el modelo existente en resultados\modelo.tds.
) else (
    set "paso=entrenar el modelo"
    echo Primer arranque: preparando el modelo. Espera a que se abra la ventana.
    "%javaExe%" -jar transformer-ds.jar entrenar --ds alumno --semilla 42 || goto error
)

set "paso=abrir la interfaz"
"%javaExe%" -cp transformer-ds.jar utp.transformerds.app.Ventana %* || goto error
popd
exit /b 0

:error
echo.
echo Error al %paso%.
pause
popd
exit /b 1

:probarJdk
if not exist "%~1java.exe" exit /b 1
if not exist "%~1javac.exe" exit /b 1
"%~1java.exe" -version >nul 2>&1 || exit /b 1
"%~1javac.exe" --release 17 -version >nul 2>&1 || exit /b 1
set "javaExe=%~1java.exe"
exit /b 0
