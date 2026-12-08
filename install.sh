#!/bin/sh
mkdir -p "$HOME/.local/bin"
cp easypak easypak.jsh "$HOME/.local/bin/"
chmod +x "$HOME/.local/bin/easypak"
echo "Easypak installed! Make sure ~/.local/bin is in your PATH."
