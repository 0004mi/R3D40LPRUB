#!/bin/bash

set -e

OUT_DIR="out"
JAR_NAME="R3D40LPRUB.jar"
MAIN_CLASS="com.app.load3r.MainApplicationForm"
AGENT_CLASS="com.app.load3r.AgentLoader"
MANIFEST_FILE="manifest.txt"
SOURCE_FILES="MainApplicationForm.java AgentLoader.java"
JAVAC_OPTS="--add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED --add-exports java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"

if [ -n "$JAVA_HOME" ]; then
    JAVAC_CMD="$JAVA_HOME/bin/javac"
    JAR_CMD="$JAVA_HOME/bin/jar"
else
    JAVAC_CMD="javac"
    JAR_CMD="jar"
fi

rm -rf "$OUT_DIR"
rm -f "$JAR_NAME"
rm -f "$MANIFEST_FILE"

mkdir "$OUT_DIR"

echo "Compiling Java code..."
"$JAVAC_CMD" $JAVAC_OPTS -d "$OUT_DIR" $SOURCE_FILES

echo "Manifest-Version: 1.0" > "$MANIFEST_FILE"
echo "Main-Class: $MAIN_CLASS" >> "$MANIFEST_FILE"
echo "Premain-Class: $AGENT_CLASS" >> "$MANIFEST_FILE"

echo "Building JAR file ($JAR_NAME)..."
"$JAR_CMD" -cvfm "$JAR_NAME" "$MANIFEST_FILE" -C "$OUT_DIR" .

echo ""
echo "*** SUCCESS: $JAR_NAME created successfully. ***"
echo ""

echo "Cleaning up temporary files..."
rm -rf "$OUT_DIR"
rm -f "$MANIFEST_FILE"

echo "Done."
exit 0
