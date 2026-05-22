# Architecture

## High-level design
FlowNote is a single-process desktop application using Java Swing. Data is stored locally using Java serialization.

## Packages
- `app` - application entry point (`FlowNoteApp`)
- `ui` - Swing frames and panels
- `ui.panels` - feature panels (Dashboard, Tasks, Notes, Calendar, Kanban, Analytics, Pomodoro, Trash, Settings)
- `model` - data models (User, Task, Note, Settings, Stats)
- `service` - managers that load/save models and provide domain logic
- `storage` - file persistence utilities
- `util` - helpers (themes, hashing, date formatting, file names)

## Data flow
1. UI calls a service manager (e.g., `TaskManager`).
2. The manager updates an in-memory list.
3. `FileStorage` persists data to `data/*.dat`.

## Storage layout
Data files are created under `data/`:
- `users.dat`
- `tasks_<user>.dat`
- `notes_<user>.dat`
- `stats_<user>.dat`
- `settings_<user>.dat`
- `pomodoro_<user>.dat`
- `trash_<user>.dat`

## Theme system
Themes are defined in `ThemeManager` and applied recursively to Swing components. The notes editor also updates text attributes to keep foreground colors consistent per theme.
