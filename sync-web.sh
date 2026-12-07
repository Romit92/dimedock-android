#!/bin/sh
# Pulls the web app (the dimedock repo) into app/src/main/assets before a build.
set -e
rm -rf /tmp/dimedock-web && git clone --depth 1 https://github.com/Romit92/dimedock.git /tmp/dimedock-web
mkdir -p app/src/main/assets
cp /tmp/dimedock-web/*.js /tmp/dimedock-web/*.css /tmp/dimedock-web/*.html /tmp/dimedock-web/*.png /tmp/dimedock-web/*.webmanifest app/src/main/assets/
