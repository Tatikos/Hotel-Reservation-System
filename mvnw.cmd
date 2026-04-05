@ECHO OFF
SETLOCAL

@REM ============================================================
@REM  Maven Wrapper for Windows – EPL425 HRS Project
@REM  Downloads Maven 3.9.9 on first run automatically.
@REM ============================================================

SET "DISTRIBUTION_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"
SET "MAVEN_DIST_DIR=%USERPROFILE%\.m2\wrapper\dists"
SET "MAVEN_ZIP_NAME=apache-maven-3.9.9-bin.zip"
SET "MAVEN_ZIP_PATH=%MAVEN_DIST_DIR%\%MAVEN_ZIP_NAME%"
SET "MAVEN_UNZIP_DIR=%MAVEN_DIST_DIR%\apache-maven-3.9.9-bin"
SET "MAVEN_BIN=%MAVEN_UNZIP_DIR%\apache-maven-3.9.9\bin\mvn.cmd"

@REM --- Download + extract if Maven is not yet present ---
IF NOT EXIST "%MAVEN_BIN%" (
    ECHO.
    ECHO [mvnw] Maven not found. Downloading Maven 3.9.9 - please wait ...
    ECHO [mvnw] Target: %MAVEN_DIST_DIR%
    ECHO.

    IF NOT EXIST "%MAVEN_DIST_DIR%" MKDIR "%MAVEN_DIST_DIR%"

    PowerShell -NoProfile -NonInteractive -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $ProgressPreference = 'SilentlyContinue'; Invoke-WebRequest -Uri '%DISTRIBUTION_URL%' -OutFile '%MAVEN_ZIP_PATH%'"

    IF NOT EXIST "%MAVEN_ZIP_PATH%" (
        ECHO [mvnw] ERROR: Download failed. Check your internet connection.
        EXIT /B 1
    )

    ECHO [mvnw] Extracting ...
    PowerShell -NoProfile -NonInteractive -Command "Expand-Archive -Path '%MAVEN_ZIP_PATH%' -DestinationPath '%MAVEN_UNZIP_DIR%' -Force"

    DEL /F /Q "%MAVEN_ZIP_PATH%" 2>NUL

    IF NOT EXIST "%MAVEN_BIN%" (
        ECHO [mvnw] ERROR: Extraction failed. Expected: %MAVEN_BIN%
        EXIT /B 1
    )

    ECHO [mvnw] Maven 3.9.9 ready.
    ECHO.
)

@REM --- Run Maven with all arguments forwarded ---
CALL "%MAVEN_BIN%" %*
EXIT /B %ERRORLEVEL%
