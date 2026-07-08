@echo off
setlocal
REM Popunjava bazu njt_prijemni pocetnim podacima (seed.sql iz istog foldera).
REM Preduslov: MySQL server radi na localhost:3306 i mysql klijent je na PATH-u.
REM Kredencijali se mogu pregaziti env promenljivama MYSQL_USER / MYSQL_PASS.

REM podrazumevano: root bez lozinke (XAMPP default); lozinka kroz MYSQL_PWD
REM da ne bude vidljiva u listi procesa
if "%MYSQL_USER%"=="" set MYSQL_USER=root
if not "%MYSQL_PASS%"=="" set MYSQL_PWD=%MYSQL_PASS%

REM mysql sa PATH-a ako postoji, inace XAMPP lokacija
set MYSQL_EXE=mysql
where mysql >nul 2>nul
if errorlevel 1 (
    if exist "C:\xampp\mysql\bin\mysql.exe" (
        set "MYSQL_EXE=C:\xampp\mysql\bin\mysql.exe"
    ) else (
        echo GRESKA: mysql klijent nije pronadjen ni na PATH-u ni u C:\xampp\mysql\bin.
        exit /b 1
    )
)

"%MYSQL_EXE%" -h localhost -P 3306 -u %MYSQL_USER% --default-character-set=utf8mb4 < "%~dp0seed.sql"
if errorlevel 1 (
    echo.
    echo GRESKA: popunjavanje baze nije uspelo. Proveri da li MySQL radi i da li su kredencijali ispravni.
    exit /b 1
)

echo.
echo Baza njt_prijemni je uspesno popunjena (korisnici, cenovnik, termini, prijave).
endlocal
