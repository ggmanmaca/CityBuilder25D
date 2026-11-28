@echo off
echo Compiling CityBuilder 2.5D for Windows...
if not exist build mkdir build
if not exist dist mkdir dist
javac -encoding UTF-8 -d build ..\src\com\citybuilder\*.java
jar cfe dist\CityBuilder25D.jar com.citybuilder.Main -C build .
jpackage --type app-image --input dist --name CityBuilder25D --main-jar CityBuilder25D.jar --main-class com.citybuilder.Main --dest release
echo Done! Your EXE is inside windows-exe\release\CityBuilder25D\CityBuilder25D.exe
pause
