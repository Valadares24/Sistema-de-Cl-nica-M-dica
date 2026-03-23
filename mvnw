#!/bin/sh
# Maven Wrapper Script
set -e
MAVEN_WRAPPER_JAR=".mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES=".mvn/wrapper/maven-wrapper.properties"

if [ -r "$MAVEN_WRAPPER_PROPERTIES" ]; then
  DISTRIBUTION_URL=$(grep distributionUrl "$MAVEN_WRAPPER_PROPERTIES" | sed 's/.*=//')
fi

JAVA_EXEC="${JAVA_HOME:-}/bin/java"
if [ -z "${JAVA_HOME}" ]; then
  JAVA_EXEC="java"
fi

exec $JAVA_EXEC -cp ".mvn/wrapper/maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain "$@"
