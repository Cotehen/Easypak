# Easypak

A tiny, zero-dependency Flatpak search, install, and removal CLI written in Java (JShell).

## Requirements
- Linux with `flatpak` installed
- JDK 11+ (includes `jshell`)

## Installation
```bash
git clone https://github.com
cd easypak
./install.sh
```

## Usage
- `easypak` — Open the interactive menu
- `easypak <app name>` — Search Flathub and install by number (e.g., `easypak vlc`)
- `easypak remove` — List and uninstall installed Flatpaks
- `easypak -he` — Show the help menu
