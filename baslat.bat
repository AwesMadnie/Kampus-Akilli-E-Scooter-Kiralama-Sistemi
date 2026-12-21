@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
cd /d "%~dp0"

echo ============================================================
echo   Kampus Akilli E-Scooter Kiralama Sistemi Baslatiliyor...
echo ============================================================
echo.

set "JAVA_EXE="

where java >nul 2>&1
if %errorlevel%==0 (
    for /f "delims=" %%i in ('where java') do (
        if not defined JAVA_EXE set "JAVA_EXE=%%i"
    )
)

if not defined JAVA_EXE (
    if defined JAVA_HOME (
        if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    for /d %%d in ("%USERPROFILE%\.p2\pool\plugins\org.eclipse.justj.*") do (
        if exist "%%~d\jre\bin\java.exe" set "JAVA_EXE=%%~d\jre\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    for /d %%d in ("C:\Program Files\Java\*") do (
        if exist "%%~d\bin\java.exe" set "JAVA_EXE=%%~d\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    for /d %%d in ("C:\Program Files\Eclipse Adoptium\*") do (
        if exist "%%~d\bin\java.exe" set "JAVA_EXE=%%~d\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    for /d %%d in ("C:\Program Files\Microsoft\*") do (
        if exist "%%~d\bin\java.exe" set "JAVA_EXE=%%~d\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    for /d %%d in ("%USERPROFILE%\.jdks\*") do (
        if exist "%%~d\bin\java.exe" set "JAVA_EXE=%%~d\bin\java.exe"
    )
)

if not defined JAVA_EXE (
    echo [HATA] Sistemde Java JDK/JRE bulunamadi!
    echo Lutfen Java 17 veya uzeri bir JDK kurun ya da JAVA_HOME tanimlayin.
    pause
    exit /b 1
)

for %%p in ("%JAVA_EXE%\..\..") do set "JAVA_HOME=%%~fp"
echo [BILGI] Kullanilan Java: "%JAVA_EXE%"

set "JAR_PATH=target\kampus-scooter-sistemi-1.0.0.jar"

if not exist "%JAR_PATH%" (
    echo [BILGI] Derlenmis JAR bulunamadi, Maven ile paketleniyor...
    set "MVN_CMD="
    where mvn >nul 2>&1
    if !errorlevel!==0 set "MVN_CMD=mvn"

    if not defined MVN_CMD (
        for /d %%m in ("%USERPROFILE%\.m2\wrapper\dists\apache-maven-*") do (
            for /d %%h in ("%%~m\*") do (
                if exist "%%~h\bin\mvn.cmd" set "MVN_CMD=%%~h\bin\mvn.cmd"
            )
        )
    )

    if not defined MVN_CMD (
        echo [HATA] JAR dosyasi ve Maven bulunamadi. Lutfen once "mvn package" calistirin.
        pause
        exit /b 1
    )

    call "!MVN_CMD!" -o package -DskipTests
    if !errorlevel! neq 0 (
        echo [HATA] Maven derleme islemi basarisiz oldu.
        pause
        exit /b 1
    )
)

echo.
echo [BILGI] Uygulama 8080 portunda baslatiliyor...
echo [BILGI] Tarayici Adresi: http://localhost:8080/login
echo [BILGI] Ornek Ogrenci   : ogrenci1 / 1234
echo [BILGI] Ornek Yonetici  : admin / 1234
echo [BILGI] Kapatmak icin Ctrl+C tuslarina basin veya pencereyi kapatin.
echo.

"%JAVA_EXE%" -jar "%JAR_PATH%"
if %errorlevel% neq 0 (
    echo.
    echo [HATA] Uygulama beklenmedik sekilde durdu (Kod: %errorlevel%).
    pause
)
