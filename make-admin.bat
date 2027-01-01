@echo off
set /p EMAIL=Type the email you registered with: 
C:\xampp\mysql\bin\mysql.exe -u root clinic -e "UPDATE users SET role='ADMIN' WHERE email='%EMAIL%'; SELECT name, email, role FROM users WHERE email='%EMAIL%';"
echo.
echo If you see ADMIN above, log out of the website and log in again.
echo If you see nothing, register that email on the website first.
pause
