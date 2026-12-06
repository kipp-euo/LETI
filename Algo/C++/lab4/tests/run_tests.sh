#!/usr/bin/env bash
# Прогон тестовых файлов через пункт 3 меню программы.
# Запуск из папки lab4 после сборки (./compile.sh собирает graph_app):
#     ./tests/run_tests.sh
# tests/t*.txt   - корректные графы с ожидаемым числом компонент (должно быть [OK]);
# tests/bad/*.txt - некорректные файлы (программа должна сообщить об ошибке).

cd "$(dirname "$0")/.." || exit 1

failed=0

for file in tests/t*.txt; do
	output=$(printf '3\n%s\n0\n0\n0\n' "$file" | ./graph_app)

	if grep -q '\[OK\]' <<<"$output" && ! grep -q '\[FAIL\]' <<<"$output"; then
		echo "[OK]   $file"
	else
		echo "[FAIL] $file"
		failed=1
	fi
done

for file in tests/bad/*.txt; do
	output=$(printf '3\n%s\n0\n' "$file" | ./graph_app)
	message=$(grep -m1 'Ошибка:' <<<"$output")

	if [ -n "$message" ]; then
		echo "[OK]   $file -> $message"
	else
		echo "[FAIL] $file: ошибка не обнаружена"
		failed=1
	fi
done

exit $failed
