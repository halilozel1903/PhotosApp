#!/usr/bin/env bash
# CI has no Flickr key, so this checks the parts of the app that work without photos.
source "$(dirname "$0")/lib.sh"

launch
shot missing-key "Add FLICKR_API_KEY to local.properties and build the app again."
tap "Favorites"
shot favorites "No favorite photos yet"
adb shell input keyevent KEYCODE_BACK
sleep 2
tap "More options"
tap "About the App"
shot about "Version 1.1"
