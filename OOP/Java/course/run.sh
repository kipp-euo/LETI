#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p bin bin-test
javac --release 17 -encoding UTF-8 -cp 'lib/*' -d bin src/edu/java/post/*.java
jar --create --file PostWorker.jar --manifest manifest.mf -C bin edu/java/post
case "${1:-}" in
  test|pictures)
    javac --release 17 -encoding UTF-8 -cp 'PostWorker.jar:lib/*' -d bin-test test/*.java
    if [ "$1" = pictures ]; then
        java -Djava.awt.headless=true -cp 'PostWorker.jar:bin-test' edu.java.post.Checks
    else
        java -Djava.awt.headless=true -cp 'PostWorker.jar:bin-test:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar' \
          org.junit.runner.JUnitCore edu.java.post.RegistryTest edu.java.post.ReportsTest \
          edu.java.post.XmlStoreTest edu.java.post.PostWorkerTest
    fi ;;
  doc) javadoc -quiet -encoding UTF-8 -Xdoclint:all -Werror -package -classpath 'lib/*' -sourcepath src -d doc edu.java.post ;;
  *) java -jar PostWorker.jar "$@" ;;
esac
