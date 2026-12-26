#!/usr/bin/env sh
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
APP_BASE_NAME="gradlew"
eval "exec gradle --project-dir \"$DIR/../..\" \"$@\""
