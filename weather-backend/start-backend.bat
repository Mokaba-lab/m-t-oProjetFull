@echo off
echo Démarrage du backend Spring Boot...
echo.

REM Vérifier si Maven est installé
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven n'est pas installé ou pas dans le PATH
    echo Veuillez installer Maven depuis https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

REM Vérifier si Java est installé
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Java n'est pas installé ou pas dans le PATH
    echo Veuillez installer Java 17+ depuis https://adoptium.net/
    pause
    exit /b 1
)

echo Compilation et démarrage du backend...
echo Le backend sera accessible sur http://localhost:8080
echo Console H2: http://localhost:8080/h2-console
echo.

REM Compiler et démarrer l'application
mvn clean spring-boot:run
