#!/bin/bash
# Sourced from .travis.yml before_install; exports persist across Travis phases.
set -e
if [ "$SEAL_JDK" = "7" ]; then
  ZULU=zulu7.56.0.11-ca-jdk7.0.352-linux_x64
  mkdir -p /tmp/zulu-jdk
  curl -fsSL "https://cdn.azul.com/zulu/bin/${ZULU}.tar.gz" | tar -xz --strip-components=1 -C /tmp/zulu-jdk
  # Zulu 7's bundled cacerts lacks current roots; reuse the base JDK 8 trust store.
  BASE_CACERTS=$(find -L "$JAVA_HOME" -name cacerts -type f | head -1)
  cp "$BASE_CACERTS" /tmp/zulu-jdk/jre/lib/security/cacerts
  export JAVA_HOME=/tmp/zulu-jdk
  export PATH="$JAVA_HOME/bin:$PATH"
  export MAVEN_OPTS="-Dhttps.protocols=TLSv1.2 -XX:MaxPermSize=512m"
fi
# The image's Maven 3.9.x requires Java 8+; use Maven 3.8.8 on every leg.
curl -fsSL https://archive.apache.org/dist/maven/maven-3/3.8.8/binaries/apache-maven-3.8.8-bin.tar.gz | tar -xz -C /tmp
export M2_HOME=/tmp/apache-maven-3.8.8
export PATH="$M2_HOME/bin:$PATH"
java -version
mvn -version
set +e
