#!/usr/bin/env bash
# Usage: ./run.sh test   -> run all unit tests
#        ./run.sh app    -> launch the JavaFX application
set -euo pipefail
case "${1:-test}" in
  test) mvn -q clean test ;;
  app)  mvn -q javafx:run ;;
  *)    echo "Usage: $0 {test|app}"; exit 1 ;;
esac
