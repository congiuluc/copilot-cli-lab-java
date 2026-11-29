#!/usr/bin/env bash
# Scarica con Maven i jar del progetto RAD hb-feedback-j7 in java7-rad/lib (classpath di .classpath).
# Uso: ./scripts/j7/scarica-librerie.sh   (dalla root del repository; serve la rete verso Maven Central o il mirror)
set -eu
radice="$(cd "$(dirname "$0")/../.." && pwd)"
command -v mvn >/dev/null 2>&1 || { echo "Maven (mvn) non trovato nel PATH."; exit 1; }
cd "$radice"
mvn -q -f java7-rad/pom.xml dependency:copy-dependencies -DoutputDirectory=lib -DincludeScope=test
echo "Jar copiati in java7-rad/lib:"
ls -1 java7-rad/lib/*.jar
echo "In RAD: tasto destro sul progetto hb-feedback-j7 > Refresh (F5)."
