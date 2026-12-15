@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out -sourcepath src src/com/hostel/gui/HostelSplitApp.java
if errorlevel 1 (
  echo.
  echo Compilation failed. Please check the error messages above.
  pause
  exit /b 1
)
if not exist out\com\hostel\gui mkdir out\com\hostel\gui
copy /Y src\com\hostel\gui\rabbit_carrot_background.png out\com\hostel\gui\rabbit_carrot_background.png >nul
copy /Y src\com\hostel\gui\report_left_art.png out\com\hostel\gui\report_left_art.png >nul
java -cp out com.hostel.gui.HostelSplitApp
pause
