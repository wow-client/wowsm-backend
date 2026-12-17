#!/bin/sh
APP_HOME=$(dirname "$(readlink -f "$0")")
JAVA_EXE=${JAVA_HOME:+$JAVA_HOME/bin/}java
exec "$JAVA_EXE" -cp "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
