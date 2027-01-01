@echo off
cd /d "%~dp0"
set VER=10.1.59
set TOMCAT=%CD%\tomcat
set CATALINA_HOME=%TOMCAT%
set CATALINA_BASE=%TOMCAT%
set APP=%TOMCAT%\webapps\clinic
set JAR=mysql-connector-j-8.4.0.jar

if not exist "src\main\java\clinic" goto wrongfolder

if exist "%TOMCAT%\lib\servlet-api.jar" goto havetomcat
echo Downloading Tomcat...
curl.exe -f -L -o tomcat.zip https://archive.apache.org/dist/tomcat/tomcat-10/v%VER%/bin/apache-tomcat-%VER%.zip
if errorlevel 1 goto failed
tar.exe -xf tomcat.zip
if errorlevel 1 goto failed
ren apache-tomcat-%VER% tomcat
del tomcat.zip
:havetomcat

if not exist "%JAR%" curl.exe -f -L -o "%JAR%" https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/%JAR%
if not exist "%JAR%" goto failed

xcopy /e /i /y /q src\main\webapp "%APP%" >nul
if not exist "%APP%\WEB-INF\classes" mkdir "%APP%\WEB-INF\classes"
if not exist "%APP%\WEB-INF\lib" mkdir "%APP%\WEB-INF\lib"
copy /y "%JAR%" "%APP%\WEB-INF\lib\" >nul
javac --release 17 -d "%APP%\WEB-INF\classes" -cp "%TOMCAT%\lib\servlet-api.jar" src\main\java\clinic\*.java
if errorlevel 1 goto failed

if not defined JAVA_HOME for /f "tokens=2 delims==" %%a in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /c:"java.home"') do for /f "tokens=*" %%b in ("%%a") do set "JAVA_HOME=%%b"

echo BUILD SUCCESS. Starting Tomcat...
call "%TOMCAT%\bin\startup.bat"
timeout /t 8 >nul
start http://localhost:8080/clinic/
goto end

:wrongfolder
echo Put build.bat inside the clinic folder, next to pom.xml.
goto end
:failed
echo BUILD FAILED. Send a screenshot of this window.
:end
