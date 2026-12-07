@echo off
setlocal
pushd "%~dp0" || exit /b 1

set "estado=1"
if not exist "resultados\modelo.tds" (
    echo Falta resultados\modelo.tds. Sigue los pasos de entrenamiento del README.
    goto fin
)

java Compilar.java
if errorlevel 1 goto fin
java -cp transformer-ds.jar utp.transformerds.app.Ventana %*
set "estado=%errorlevel%"

:fin
if not "%estado%"=="0" pause
popd
exit /b %estado%
