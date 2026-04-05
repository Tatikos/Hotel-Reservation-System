#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements. See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership. The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License. You may obtain a copy of the License at
#
#    https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied. See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup script, version 3.3.2
#
# Required ENV vars:
# ------------------
#   JAVA_HOME - location of a JDK home dir
#
# Optional ENV vars
# -----------------
#   MAVEN_OPTS - parameters passed to the Java VM when running Maven
#     e.g. to debug Maven itself, use
#       set MAVEN_OPTS=-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=8000
#   MAVEN_SKIP_RC - flag to disable loading of mavenrc files
# ----------------------------------------------------------------------------

if [ -z "$MAVEN_SKIP_RC" ]; then
  if [ -f /usr/local/etc/mavenrc ]; then
    . /usr/local/etc/mavenrc
  fi
  if [ -f /etc/mavenrc ]; then
    . /etc/mavenrc
  fi
  if [ -f "$HOME/.mavenrc" ]; then
    . "$HOME/.mavenrc"
  fi
fi

# OS specific support. $var _must_ be set to either true or false.
cygwin=false
darwin=false
mingw=false
case "$(uname)" in
  CYGWIN*) cygwin=true ;;
  MINGW*)  mingw=true  ;;
  Darwin*) darwin=true ;;
esac

# Attempt to set JAVA_HOME if it's not already set.
if [ -z "$JAVA_HOME" ]; then
  if $darwin; then
    [ -z "$JAVA_HOME" ] && JAVA_HOME=$(/usr/libexec/java_home 2>/dev/null)
    [ -z "$JAVA_HOME" ] && JAVA_HOME=/Library/Java/Home
  fi
  if [ -z "$JAVA_HOME" ] && [ -x /usr/bin/java ]; then
    JAVA_HOME=$(dirname $(dirname $(readlink -f /usr/bin/java)))
  fi
fi

MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$PWD}"
WRAPPERJAR=".mvn/wrapper/maven-wrapper.jar"
PROPERTIES_FILE=".mvn/wrapper/maven-wrapper.properties"

if [ -r "$MAVEN_PROJECTBASEDIR/$PROPERTIES_FILE" ]; then
  DISTRIBUTION_URL=$(grep distributionUrl "$MAVEN_PROJECTBASEDIR/$PROPERTIES_FILE" | cut -d= -f2-)
fi

# Download the Maven distribution if needed
MAVEN_DIST_DIR="$HOME/.m2/wrapper/dists"
MAVEN_DIST_NAME=$(basename "$DISTRIBUTION_URL" .zip)
MAVEN_HOME="$MAVEN_DIST_DIR/$MAVEN_DIST_NAME"

if [ ! -d "$MAVEN_HOME" ]; then
  echo "Downloading Maven from $DISTRIBUTION_URL"
  mkdir -p "$MAVEN_DIST_DIR"
  TMP_FILE="$MAVEN_DIST_DIR/$MAVEN_DIST_NAME.zip"
  if command -v curl > /dev/null 2>&1; then
    curl -fL "$DISTRIBUTION_URL" -o "$TMP_FILE"
  elif command -v wget > /dev/null 2>&1; then
    wget -q "$DISTRIBUTION_URL" -O "$TMP_FILE"
  else
    echo "ERROR: Neither curl nor wget found. Please download Maven manually."
    exit 1
  fi
  mkdir -p "$MAVEN_HOME"
  unzip -qd "$MAVEN_DIST_DIR" "$TMP_FILE"
  rm -f "$TMP_FILE"
fi

# Find mvn executable inside the dist
MAVEN_BIN=$(find "$MAVEN_HOME" -name "mvn" -type f | head -1)
if [ -z "$MAVEN_BIN" ]; then
  MAVEN_BIN=$(find "$MAVEN_DIST_DIR" -name "$MAVEN_DIST_NAME" -type d | head -1)/bin/mvn
fi

exec "$MAVEN_BIN" "$@"
