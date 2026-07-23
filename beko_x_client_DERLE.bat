@echo off
setlocal enabledelayedexpansion
title beko_x_client - MC Mod Forge Derleyici
cd /d "%~dp0"

echo.
echo  =================================================
echo    MC Mod Forge - Otomatik .jar Derleyici
echo    Mod    : beko_x_client
echo    Java   : 21+ gerekli
echo    Gradle : Wrapper (otomatik indirilir)
echo  =================================================
echo.
echo  Java ve Gradle yoksa otomatik olarak indirilir.
echo  Internet baglantisi ilk derleme icin zorunludur.
echo.
echo  [1/4] Java kontrol ediliyor...

set "LOCAL_JDK_DIR=%~dp0.jdk"
set "JAVA_READY=0"

REM ── Adim 1: Java versiyon tespiti ────────────────────────────────────────────
REM Temp .ps1 dosyasina yaz — satir satir >> ile yaziyoruz, boylece CMD
REM blok parseri parantezleri yanlis yorumlamiyor.
set "PS_CHECK=%TEMP%\modforge_java_check_%RANDOM%.ps1"
echo $javaCmd = Get-Command java -ErrorAction SilentlyContinue > "%PS_CHECK%"
echo if (-not $javaCmd) { exit 1 } >> "%PS_CHECK%"
echo $verLine = ^(^& java -version 2^>^&1 ^| Select-Object -First 1 ^| Out-String^) >> "%PS_CHECK%"
echo $m = [regex]::Match($verLine, '"(\d+)(?:\.(\d+))?') >> "%PS_CHECK%"
echo if (-not $m.Success) { exit 1 } >> "%PS_CHECK%"
echo $major = [int]$m.Groups[1].Value >> "%PS_CHECK%"
echo if ($major -eq 1) { $major = [int]$m.Groups[2].Value } >> "%PS_CHECK%"
echo if ($major -ge 21) { Write-Host "[TAMAM] Sistem Java $major bulundu."; exit 0 } else { Write-Host "[BILGI] Sistem Java $major, gerekli: 21+"; exit 2 } >> "%PS_CHECK%"
powershell -NoProfile -ExecutionPolicy Bypass -File "%PS_CHECK%"
set "PS_EXIT=%ERRORLEVEL%"
del "%PS_CHECK%" 2>nul

if "%PS_EXIT%"=="0" (
    set "JAVA_READY=1"
    goto :check_local_jdk_skip
)

REM ── Adim 2: Daha once indirilmis yerel JDK var mi? ──────────────────────────
:check_local_jdk
if exist "%LOCAL_JDK_DIR%\bin\java.exe" (
    echo  [TAMAM] Yerel JDK bulundu: .jdk klasoru
    set "JAVA_HOME=%LOCAL_JDK_DIR%"
    set "PATH=%LOCAL_JDK_DIR%\bin;%PATH%"
    set "JAVA_READY=1"
    goto :check_local_jdk_skip
)

REM ── Adim 3: Eclipse Temurin JDK 21 indir (kurulum gerekmez) ──
echo  [BILGI] Java 21 bulunamadi. Eclipse Temurin indiriliyor...
echo          (Bu islem internet hiziniza gore 1-5 dakika surebilir)
echo.

set "PS_DL=%TEMP%\modforge_java_dl_%RANDOM%.ps1"
echo param([string]$Dest) > "%PS_DL%"
echo try { >> "%PS_DL%"
echo   $ErrorActionPreference = 'Stop' >> "%PS_DL%"
echo   $api = 'https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse' >> "%PS_DL%"
echo   $zip = Join-Path $env:TEMP 'modforge-temurin-21.zip' >> "%PS_DL%"
echo   $extract = Join-Path $env:TEMP 'modforge-temurin-extract' >> "%PS_DL%"
echo   Write-Host '  -> Indirme basliyor: Eclipse Temurin 21...' >> "%PS_DL%"
echo   [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 >> "%PS_DL%"
echo   Invoke-WebRequest -Uri $api -OutFile $zip -UseBasicParsing -TimeoutSec 300 >> "%PS_DL%"
echo   Write-Host '  -> Arsiv aciliyor...' >> "%PS_DL%"
echo   if (Test-Path $extract) { Remove-Item $extract -Recurse -Force } >> "%PS_DL%"
echo   Expand-Archive -Path $zip -DestinationPath $extract -Force >> "%PS_DL%"
echo   $jdkDir = Get-ChildItem $extract -Directory ^| Select-Object -First 1 >> "%PS_DL%"
echo   if (Test-Path $Dest) { Remove-Item $Dest -Recurse -Force } >> "%PS_DL%"
echo   Move-Item $jdkDir.FullName $Dest >> "%PS_DL%"
echo   Remove-Item $zip -Force -ErrorAction SilentlyContinue >> "%PS_DL%"
echo   Remove-Item $extract -Recurse -Force -ErrorAction SilentlyContinue >> "%PS_DL%"
echo   Write-Host '  -> Java basariyla indirildi.' >> "%PS_DL%"
echo   exit 0 >> "%PS_DL%"
echo } catch { >> "%PS_DL%"
echo   Write-Host "  [HATA] Indirme basarisiz: $($_.Exception.Message)" >> "%PS_DL%"
echo   exit 1 >> "%PS_DL%"
echo } >> "%PS_DL%"
powershell -NoProfile -ExecutionPolicy Bypass -File "%PS_DL%" -Dest "%LOCAL_JDK_DIR%"
del "%PS_DL%" 2>nul

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  ================================================
    echo   [HATA] Java indirilemedi!
    echo.
    echo   Lutfen asagidaki adresten Java 21 kurun:
    echo   https://adoptium.net/temurin/releases/?version=21
    echo.
    echo   Kurulumdan sonra bu .bat dosyasini tekrar calistirin.
    echo  ================================================
    echo.
    pause
    exit /b 1
)

if not exist "%LOCAL_JDK_DIR%\bin\java.exe" (
    echo.
    echo  [HATA] JDK klasoru beklenen konumda degil: %LOCAL_JDK_DIR%
    echo  Lutfen manuel Java kurulumu yapin: https://adoptium.net
    pause
    exit /b 1
)

set "JAVA_HOME=%LOCAL_JDK_DIR%"
set "PATH=%LOCAL_JDK_DIR%\bin;%PATH%"
set "JAVA_READY=1"

:check_local_jdk_skip
if "%JAVA_READY%"=="0" (
    echo  [HATA] Java hazirlanamadi.
    pause
    exit /b 1
)

echo.
echo  [2/4] Gradle wrapper kontrol ediliyor...
if not exist "%~dp0gradlew.bat" (
    echo  [HATA] gradlew.bat bulunamadi. ZIP dosyasi bozuk olmayabilir mi?
    pause
    exit /b 1
)

echo  [3/4] Derleme basliyor...
echo         (Ilk calistirmada Gradle + mod loader dosyalari indirilir ~200-500MB)
echo         (Bu islem 5-15 dakika surebilir - lutfen bekleyin)
echo.

REM Gradle'i calistir — daemon kapatik, gradle.properties JVM arglarini kullanir
call "%~dp0gradlew.bat" build -x test --no-daemon --stacktrace 2>&1
set "BUILD_EXIT=%ERRORLEVEL%"

REM Eger net.minecraft gibi paketler bulunamadiysa Loom indirme hatasiydi — yenile
if %BUILD_EXIT% NEQ 0 (
    echo.
    echo  [3b/4] Ilk derleme basarisiz. Gradle bagimliliklari yenileniyor ve tekrar deneniyor...
    echo         ^(Bu genellikle Loom ilk kurulumda agdan tam indiremediginde olur^)
    echo         ^(Bu islem 2-5 dakika surebilir^)
    echo.
    call "%~dp0gradlew.bat" --refresh-dependencies build -x test --no-daemon --stacktrace 2>&1
    set "BUILD_EXIT=%ERRORLEVEL%"
)

if %BUILD_EXIT% NEQ 0 (
    echo.
    echo  ================================================
    echo   [HATA] Derleme basarisiz! (Cikis kodu: %BUILD_EXIT%)
    echo.
    echo   Yukaridaki hata mesajlarini okuyun.
    echo   Olasi sebepler:
    echo    - Internet baglantisi kesildi (Gradle dosya indirirken)
    echo    - Yeterli disk alani yok (en az 2GB bos alan gerekli)
    echo    - Antivirus Gradle'i engelledi (istisna ekleyin)
    echo.
    echo   Tekrar denemek icin bu .bat dosyasini calistirin.
    echo  ================================================
    echo.
    pause
    exit /b 1
)

echo.
echo  ================================================
echo   BASARILI! Mod derlendi.
echo.
echo   JAR dosyasi: buildlibs klasorunde
echo.
echo   Minecraft mods/ klasorune kopyalayin ve oynayin!
echo  ================================================

echo.
pause
exit /b 0
