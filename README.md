# FPS Shooter Practice

`FPS Shooter Practice` is a small JavaFX aim trainer with a login flow, a menu for choosing game modes, and a simple 3D target room. Players enter a corridor-style practice range, aim with the mouse, and click targets as they spawn.

## What It Does

- Presents a login screen backed by MySQL.
- Lets players create new accounts from inside the app.
- Offers `Easy`, `Medium`, `Hard`, and `Custom Mode` game setups.
- Supports optional moving targets.
- Includes adjustable horizontal and vertical mouse sensitivity.
- Renders gameplay in a 3D JavaFX `SubScene`.
- Shows a HUD with score, hit/miss feedback, a crosshair, and an end screen.

## Requirements

- Java 17 or newer recommended
- JavaFX SDK installed locally
- MySQL running locally or on a reachable host
- The bundled MySQL connector JAR at `lib/mysql-connector-j-8.1.0.jar`

## Project Layout

```text
src/
  App.java              JavaFX entry point
  PaneOrganizer.java    Wires the login and menu scenes together
  Login.java            Database login/account creation service
  LoginController.java  Login and account creation UI
  MenuController.java   Main menu, settings, and custom mode UI
  Game.java             Core gameplay loop and input handling
  GameScene.java        3D room, camera, and lighting
  GameHUD.java          Score, feedback, crosshair, and end screen
  UIStyles.java         Shared JavaFX styling helpers
  Constants.java        Shared scene and gameplay constants
  db.properties         Database settings file
lib/
  mysql-connector-j-8.1.0.jar
```

## Gameplay

- `Easy`, `Medium`, and `Hard` change target size, spawn rate, and target lifetime.
- `Custom Mode` lets you enter your own target size, spawn rate, and duration values.
- `Enable moving targets` adds horizontal motion to spawned targets.
- Each hit gives `+100` points.
- Each target that expires before being hit gives `-100` points.
- A round ends after 10 targets have been spawned and cleared.

## Controls

- Move the mouse to look around.
- Left click to shoot a target.
- Press `Esc` to leave the current round and return to the menu.

## Database Setup

Create a database and `users` table before running the app:

```sql
CREATE DATABASE login_schema;
USE login_schema;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(64) NOT NULL
);
```

The app stores SHA-256 password hashes, so `password` should remain a 64-character text column.

## Configuration

Create `src/db.properties` with your own database credentials:

```properties
db.url=jdbc:mysql://localhost:3306/login_schema
db.user=your_username
db.password=your_password
```

`src/db.properties` is gitignored

## Build And Run

Replace `/path/to/javafx/lib` with the local path to your JavaFX SDK `lib` directory.

Compile:

```bash
mkdir -p out
javac --module-path /path/to/javafx/lib \
  --add-modules javafx.controls,javafx.graphics,javafx.base \
  -cp lib/mysql-connector-j-8.1.0.jar \
  src/*.java \
  -d out
```

Copy the database config into the runtime classpath root:

```bash
cp src/db.properties out/db.properties
```

Run:

```bash
java --module-path /path/to/javafx/lib \
  --add-modules javafx.controls,javafx.graphics,javafx.base \
  -cp out:lib/mysql-connector-j-8.1.0.jar \
  App
```

## Notes

- The game uses JavaFX 3D primitives and a hidden cursor plus mouse recentering for look controls.
- The `db.properties` file is loaded as a resource, so it must be available on the runtime classpath.
- Running from an IDE may be easier than command-line setup if JavaFX is already configured there.

## Troubleshooting

- If login always fails, verify that MySQL is running and that `src/db.properties` contains the correct connection values.
- If the app starts but authentication errors appear immediately, confirm the `users` table exists in `login_schema`.
- If Java reports missing JavaFX classes, double-check the `--module-path` value and installed JavaFX SDK.
- If `db.properties` cannot be found when running from compiled classes, make sure you copied it into `out/`.
