#!/bin/bash

echo "Запуск примера CrptApi..."
echo "=========================="

# Компилируем и запускаем пример
mvn exec:java -Dexec.mainClass="com.crpt.Example" -Dexec.classpathScope=compile

echo ""
echo "Пример завершен."
