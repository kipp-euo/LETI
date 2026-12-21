#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p bin logs
find src -name '*.java' >bin/sources
javac -encoding UTF-8 -cp 'lib/*' -d bin @bin/sources
cp src/log4j.properties bin/
case "${1:-INFO}" in
  test)
    javac -encoding UTF-8 -cp 'bin:lib/*' -d bin test/Scenario.java
    for level in INFO DEBUG; do
      file=logs/$level.log
      : > "$file"
      java -Djava.awt.headless=true -Dlevel=$level -Djournal="$file" -cp 'bin:lib/*' Scenario
      grep -q ' WARN ' "$file" && grep -q ' INFO ' "$file" || exit 1
    done
    ! grep -q ' DEBUG ' logs/INFO.log || exit 1
    grep -q 'BUILDING -> DONE' logs/DEBUG.log
    echo 'INFO и DEBUG проверены' ;;
  doc) javadoc -quiet -encoding UTF-8 -private -classpath 'lib/*' -sourcepath src -subpackages edu.java.lab10 -d doc -Xdoclint:all,-missing ;;
  INFO|DEBUG) java -Dlevel="${1:-INFO}" -cp 'bin:lib/*' edu.java.lab10.PostWorker ;;
  *) exit 2 ;;
esac
