@echo off
title Connect RAT - Build System
color 0A

echo ============================================================
echo            Connect RAT - Build ^& Obfuscation System
echo ============================================================
echo.

:: Check for Maven
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERRO] Maven nao encontrado! Instale o Maven primeiro.
    pause
    exit /b 1
)

echo [1/4] Limpando build anterior...
call mvn clean -q
if %errorlevel% neq 0 (
    echo [ERRO] Falha na limpeza!
    pause
    exit /b 1
)
echo       OK

echo [2/4] Compilando projeto...
call mvn compile -q
if %errorlevel% neq 0 (
    echo [ERRO] Falha na compilacao! Verifique os erros acima.
    pause
    exit /b 1
)
echo       OK

if "%1"=="--obf" goto obfuscate
if "%1"=="-o" goto obfuscate
goto normal

:obfuscate
echo [3/4] Empacotando com shade plugin...
call mvn package -q -DskipTests
if %errorlevel% neq 0 (
    echo [ERRO] Falha no empacotamento!
    pause
    exit /b 1
)
echo       OK

echo [4/4] Ofuscando com ProGuard...
call mvn package -q -DskipTests -Pobfuscate
if %errorlevel% neq 0 (
    echo [AVISO] ProGuard falhou. JAR normal gerada em target\Connect.jar
    echo         Para resolver, verifique proguard-rules.pro
) else (
    echo       OK
    if exist "target\Connect-obf.jar" (
        echo.
        echo ============================================================
        echo  JAR ofuscada gerada: target\Connect-obf.jar
        echo ============================================================

        :: Show size comparison
        for %%A in (target\Connect.jar) do set SIZE_NORMAL=%%~zA
        for %%A in (target\Connect-obf.jar) do set SIZE_OBF=%%~zA
        echo  Normal:    %SIZE_NORMAL% bytes
        echo  Ofuscada:  %SIZE_OBF% bytes
    )
)
goto done

:normal
echo [3/4] Empacotando com shade plugin...
call mvn package -q -DskipTests
if %errorlevel% neq 0 (
    echo [ERRO] Falha no empacotamento!
    pause
    exit /b 1
)
echo       OK
echo [4/4] Ofuscacao pulada (use --obf para ofuscar)
echo.
echo ============================================================
echo  JAR gerada: target\Connect.jar
echo ============================================================
for %%A in (target\Connect.jar) do echo  Tamanho: %%~zA bytes

:done
echo.
echo  Comandos:
echo    build.bat          Compila sem ofuscacao
echo    build.bat --obf    Compila + ofusca com ProGuard
echo    build.bat -o       Mesmo que --obf
echo.
pause
