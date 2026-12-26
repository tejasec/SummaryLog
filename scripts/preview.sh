#!/usr/bin/env bash
set -e

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$DIR"

echo "🎨 [SummaryLog] Rendering Compose UI screenshots headlessly via Roborazzi..."
./gradlew recordRoborazziDebug

echo ""
echo "✨ Render complete! Generated screenshots in $DIR/Screenshots/:"
ls -lh Screenshots/*.png 2>/dev/null || echo "No images found in Screenshots/"

if [ "$1" == "--open" ]; then
    echo "Opening previews with desktop image viewer..."
    SCREENS=(
        Screenshots/screenshot_home_light.png
        Screenshots/screenshot_chats_light.png
        Screenshots/screenshot_conversation_detail_light.png
        Screenshots/screenshot_insights_light.png
        Screenshots/screenshot_track_apps_light.png
        Screenshots/screenshot_home_dark.png
        Screenshots/screenshot_chats_dark.png
        Screenshots/screenshot_conversation_detail_dark.png
        Screenshots/screenshot_insights_dark.png
        Screenshots/screenshot_track_apps_dark.png
    )
    if command -v loupe >/dev/null 2>&1; then
        loupe "${SCREENS[@]}" &
    elif command -v eog >/dev/null 2>&1; then
        eog "${SCREENS[@]}" &
    elif command -v feh >/dev/null 2>&1; then
        feh "${SCREENS[@]}" &
    elif command -v xdg-open >/dev/null 2>&1; then
        xdg-open Screenshots/screenshot_home_light.png &
    fi
fi
