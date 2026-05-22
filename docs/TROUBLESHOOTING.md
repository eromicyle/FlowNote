# Troubleshooting

## App does not start
- Ensure JDK 17+ is installed and `java -version` works in your terminal.
- Rebuild the app: `javac -d out $(find src -name "*.java")`.

## Notes do not save formatted text
- The app will fall back to saving plain text if formatted export fails.
- Reopen the note; formatting may be lost, but content is preserved.

## UI colors look wrong after changing theme
- Open **Settings**, reselect the theme, and click **Save Settings**.
- Restart the app if the UI was open during a theme switch.

## Data looks corrupted or the app crashes on load
- Close the app and back up the `data/` folder.
- Delete the corrupted file and restart. New files will be recreated.

## Reset the app to a clean state
- Close the app.
- Delete the `data/` folder.
- Relaunch and sign up again.
