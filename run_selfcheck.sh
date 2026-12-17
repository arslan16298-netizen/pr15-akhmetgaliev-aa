#!/usr/bin/env bash
# Компиляция всех .java в каталог out и запуск SelfCheck (без Maven и внешних библиотек).
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -Dstdout.encoding=UTF-8 -cp out ru.edu.pr12.SelfCheck "$@"
