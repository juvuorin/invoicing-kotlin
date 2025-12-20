@echo off
echo Starting Invoicing API (Kotlin)...
echo.

REM Check if Java is installed
java -version > nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

REM Compile and run with kotlinc if available, otherwise use Gradle
where kotlinc > nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo Compiling with kotlinc...
    kotlinc -cp "lib/*" -d build src/main/kotlin/**/*.kt
    echo Running application...
    kotlin -cp "build;lib/*" com.invoicing.ApplicationKt
) else (
    echo Please install Gradle or use an IDE to build and run this project
    echo.
    echo Instructions:
    echo 1. Open this folder in IntelliJ IDEA or Android Studio
    echo 2. Wait for Gradle sync to complete
    echo 3. Run the Application.kt file
    pause
)
