# FlowNote

FlowNote is a lightweight desktop note and task manager built with Java Swing. It combines tasks, notes, analytics, and focus tools in a single offline app.

## Features
- Task management with priorities, due dates, categories, and completion tracking
- Kanban board, calendar view, and analytics dashboard
- Rich-text notes with tabs, autosave, and basic formatting
- Pomodoro timer with daily focus counts
- Themes and trash recovery

## Requirements
- Java 17 or newer (uses modern Java language features)

## Quick start
```bash
cd /path/to/NoteAppJava
javac -d out $(find src -name "*.java")
java -cp out app.FlowNoteApp
```

For Windows and VS Code instructions, see `docs/INSTALLATION.md`.

## Project structure
- `src/app` - application entry point
- `src/ui` - Swing frames and panels
- `src/service` - managers for tasks, notes, stats, settings
- `src/storage` - file persistence
- `src/model` - data models
- `src/util` - utilities and theme system
- `data/` - generated local storage files

## Data and privacy
All data is stored locally in `data/` as serialized `.dat` files. Passwords are hashed with SHA-256. This app is for local/offline use.

## Documentation
- `docs/INSTALLATION.md`
- `docs/USAGE.md`
- `docs/FEATURES.md`
- `docs/ARCHITECTURE.md`
- `docs/TROUBLESHOOTING.md`
