#!/usr/bin/env bash
set -e

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$DIR"

echo "🎨 [SummaryLog] Rendering Compose UI screenshots headlessly via Roborazzi..."
./gradlew recordRoborazziDebug

echo ""
echo "✨ Render complete! Generated screenshots in $DIR/screenshots/:"
ls -lh screenshots/*.png 2>/dev/null || echo "No images found in screenshots/"

if [ "$1" == "--open" ]; then
    echo "Opening previews with desktop image viewer..."
    SCREENS=(
        screenshots/root_screen_light.png
        screenshots/chats_screen_light.png
        screenshots/insights_screen_light.png
        screenshots/track_apps_screen_light.png
        screenshots/root_screen_dark.png
        screenshots/chats_screen_dark.png
        screenshots/insights_screen_dark.png
        screenshots/track_apps_screen_dark.png
    )
    if command -v loupe >/dev/null 2>&1; then
        loupe "${SCREENS[@]}" &
    elif command -v eog >/dev/null 2>&1; then
        eog "${SCREENS[@]}" &
    elif command -v feh >/dev/null 2>&1; then
        feh "${SCREENS[@]}" &
    elif command -v xdg-open >/dev/null 2>&1; then
        xdg-open screenshots/root_screen_light.png &
    fi
fi
