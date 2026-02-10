#!/bin/bash
set -e

BASE_URL="http://localhost:8080/api"
PASS=0
FAIL=0

check() {
    local description="$1"
    local expected_code="$2"
    local actual_code="$3"
    if [ "$actual_code" == "$expected_code" ]; then
        echo "  PASS: $description (HTTP $actual_code)"
        PASS=$((PASS + 1))
    else
        echo "  FAIL: $description (expected $expected_code, got $actual_code)"
        FAIL=$((FAIL + 1))
    fi
}

echo "============================================"
echo " Acceptance Tests - Library API"
echo "============================================"

# Wait for the application to be ready
echo ""
echo "Waiting for application to start..."
for i in $(seq 1 60); do
    if curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/authors" 2>/dev/null | grep -q "200"; then
        echo "Application is ready!"
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "ERROR: Application did not start within 120 seconds"
        exit 1
    fi
    echo "  Waiting... ($i/60)"
    sleep 2
done

echo ""
echo "--- Authors Endpoints ---"

# GET /api/authors
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/authors")
check "GET /api/authors" "200" "$code"

# GET /api/authors/1
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/authors/1")
check "GET /api/authors/1" "200" "$code"

# POST /api/authors
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
    -H "Content-Type: application/json" \
    -d '{"name":"Acceptance Test Author","nationality":"Testland","birthYear":2000}' \
    "$BASE_URL/authors")
check "POST /api/authors" "201" "$code"

# GET /api/authors/9999 (not found)
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/authors/9999")
check "GET /api/authors/9999 (not found)" "404" "$code"

echo ""
echo "--- Books Endpoints ---"

# GET /api/books
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/books")
check "GET /api/books" "200" "$code"

# GET /api/books/1
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/books/1")
check "GET /api/books/1" "200" "$code"

# POST /api/books
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
    -H "Content-Type: application/json" \
    -d '{"title":"Acceptance Test Book","isbn":"999-ACC-TEST","publishedYear":2025,"author":{"id":1}}' \
    "$BASE_URL/books")
check "POST /api/books" "201" "$code"

echo ""
echo "--- Loans Endpoints ---"

# GET /api/loans
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/loans")
check "GET /api/loans" "200" "$code"

# GET /api/loans/1
code=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/loans/1")
check "GET /api/loans/1" "200" "$code"

# POST /api/loans
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST \
    -H "Content-Type: application/json" \
    -d '{"borrowerName":"Acceptance Tester","borrowerEmail":"acc@test.com","book":{"id":1},"loanDate":"2025-03-01"}' \
    "$BASE_URL/loans")
check "POST /api/loans" "201" "$code"

echo ""
echo "============================================"
echo " Results: $PASS passed, $FAIL failed"
echo "============================================"

if [ "$FAIL" -gt 0 ]; then
    exit 1
fi

echo "All acceptance tests passed!"
