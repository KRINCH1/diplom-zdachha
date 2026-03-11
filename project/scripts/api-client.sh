#!/bin/bash
# Скрипт полного взаимодействия с API IT BOOK
BASE_URL="${1:-http://localhost:8080}"

echo "=== IT BOOK API Client ==="
echo "Base URL: $BASE_URL"
echo ""

echo "1. Получить все курсы"
curl -s "$BASE_URL/api/courses" | head -c 500
echo -e "\n"

echo "2. Регистрация пользователя"
REG=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123","fullName":"Test User"}')
echo "$REG" | head -c 300
echo -e "\n"

echo "3. Вход"
LOGIN=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"student@itbook.com","password":"student123"}')
echo "$LOGIN" | head -c 300
echo -e "\n"

echo "4. Одобренные статьи"
curl -s "$BASE_URL/api/articles/approved" | head -c 300
echo -e "\n"

echo "5. Курс по ID (1)"
curl -s "$BASE_URL/api/courses/1" | head -c 400
echo -e "\n"

echo "=== Готово ==="
