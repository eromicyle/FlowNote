# Installation and running

## Prerequisites
- Java Development Kit (JDK) 17+
- On Windows, make sure `java` and `javac` are on your PATH

## macOS / Linux
```bash
cd /path/to/NoteAppJava
javac -d out $(find src -name "*.java")
java -cp out app.FlowNoteApp
```

## Windows (PowerShell)
```powershell
cd C:\path\to\NoteAppJava
mkdir out
javac -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out app.FlowNoteApp
```

## Windows (CMD)
```bat
cd C:\path\to\NoteAppJava
mkdir out
setlocal EnableDelayedExpansion
set "FILES="
for /r src %%f in (*.java) do set "FILES=!FILES! %%f"
javac -d out %FILES%
java -cp out app.FlowNoteApp
```

## Run in VS Code
1. Install the **Extension Pack for Java**.
2. Open the `NoteAppJava` folder.
3. Open `src/app/FlowNoteApp.java`.
4. Click **Run** above `main()`.

## Optional: double-click on Windows
Create a file named `run.bat` next to `src`:
```bat
@echo off
setlocal EnableDelayedExpansion
cd /d %~dp0
if not exist out mkdir out
set "FILES="
for /r src %%f in (*.java) do set "FILES=!FILES! %%f"
javac -d out %FILES%
java -cp out app.FlowNoteApp
pause
```
Double-click `run.bat` to compile and launch.
