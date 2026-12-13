#!/usr/bin/env bash
# ------------------------------------------------------------
# PulseLink REST API smoke test.
# Run while the app is up (docker compose up --build):
#   ./scripts/api-test.sh
# Optional overrides:
#   BASE=http://localhost:8080 ADMIN_USER=admin ADMIN_PASS=PulseLink@Admin1 \
#   DONOR_USER=aarav DONOR_PASS=Donor@12345 ./scripts/api-test.sh
# Creates test donor 9001 and deletes it again at the end.
# ------------------------------------------------------------
set -u

BASE="${BASE:-http://localhost:8080}"
ADMIN_USER="${ADMIN_USER:-admin}"
ADMIN_PASS="${ADMIN_PASS:-PulseLink@Admin1}"
DONOR_USER="${DONOR_USER:-aarav}"
DONOR_PASS="${DONOR_PASS:-Donor@12345}"

PASS=0
FAIL=0

# check <description> <expected status> <curl args...>
check() {
  local name="$1" expected="$2"
  shift 2
  local body status
  body=$(mktemp)
  status=$(curl -s -o "$body" -w '%{http_code}' "$@")
  if [ "$status" = "$expected" ]; then
    PASS=$((PASS + 1))
    printf 'PASS  %-58s %s\n' "$name" "$status"
  else
    FAIL=$((FAIL + 1))
    printf 'FAIL  %-58s got %s, expected %s\n' "$name" "$status" "$expected"
    head -c 400 "$body"; echo
  fi
  LAST_BODY=$(cat "$body")
  rm -f "$body"
}

JSON=(-H 'Content-Type: application/json')
ADMIN=(-u "$ADMIN_USER:$ADMIN_PASS")
DONOR=(-u "$DONOR_USER:$DONOR_PASS")

echo "Testing $BASE"
echo

# ---- Public search (Member 4) ----
check "search by group + location (O+, gokulam)" 200 "$BASE/api/donors/search?bloodGroup=O%2B&location=gokulam"
echo "$LAST_BODY" | grep -q '"phone"' && { echo "FAIL  phone number leaked in public search"; FAIL=$((FAIL + 1)); } || { echo "PASS  public search hides phone numbers"; PASS=$((PASS + 1)); }
check "search by group only (AB+)" 200 "$BASE/api/donors/search?bloodGroup=AB%2B"
check "search with invalid group -> 400" 400 "$BASE/api/donors/search?bloodGroup=XY"
check "search without bloodGroup -> 400" 400 "$BASE/api/donors/search"

# ---- Registration (Member 3) ----
NEW='{"id":9001,"name":"API Test Donor","age":30,"bloodGroup":"B-","location":"Testpura","phone":"9999990001","consentToContact":true}'
check "register donor 9001 -> 201" 201 "${JSON[@]}" -X POST -d "$NEW" "$BASE/api/donors"
check "duplicate donor ID -> 409" 409 "${JSON[@]}" -X POST -d "$NEW" "$BASE/api/donors"
DUP_PHONE='{"id":9002,"name":"Dup Phone","age":30,"bloodGroup":"B-","location":"Testpura","phone":"9999990001","consentToContact":true}'
check "duplicate phone -> 409" 409 "${JSON[@]}" -X POST -d "$DUP_PHONE" "$BASE/api/donors"
BAD='{"id":-1,"name":"","age":12,"bloodGroup":"Q","location":"","phone":"12","consentToContact":true}'
check "invalid fields -> 400" 400 "${JSON[@]}" -X POST -d "$BAD" "$BASE/api/donors"
NOCONSENT='{"id":9003,"name":"No Consent","age":30,"bloodGroup":"B-","location":"Testpura","phone":"9999990003"}'
check "registration without consent -> 400" 400 "${JSON[@]}" -X POST -d "$NOCONSENT" "$BASE/api/donors"
check "new donor found by search (B-, TESTPURA)" 200 "$BASE/api/donors/search?bloodGroup=B-&location=TESTPURA"
echo "$LAST_BODY" | grep -q '"id":9001' && { echo "PASS  donor 9001 appears in search"; PASS=$((PASS + 1)); } || { echo "FAIL  donor 9001 not in search"; FAIL=$((FAIL + 1)); }

# ---- Authorization ----
check "list donors anonymously -> 401" 401 "$BASE/api/donors"
check "list donors as admin -> 200" 200 "${ADMIN[@]}" "$BASE/api/donors"
check "list donors as admin, sorted + filter q=api" 200 "${ADMIN[@]}" "$BASE/api/donors?q=api"
check "wrong password -> 401" 401 -u "$ADMIN_USER:wrong-password" "$BASE/api/donors"
check "get donor 9001 as admin -> 200" 200 "${ADMIN[@]}" "$BASE/api/donors/9001"
check "get missing donor -> 404" 404 "${ADMIN[@]}" "$BASE/api/donors/424242"
check "donor reads own record (101) -> 200" 200 "${DONOR[@]}" "$BASE/api/donors/101"
check "donor reads someone else (9001) -> 403" 403 "${DONOR[@]}" "$BASE/api/donors/9001"
check "donor deletes a record -> 403" 403 "${DONOR[@]}" -X DELETE "$BASE/api/donors/9001"

# ---- Update + availability (Member 5) ----
UPD='{"name":"API Test Donor Edited","age":31,"bloodGroup":"B-","location":"Testpura","phone":"9999990001"}'
check "admin updates donor 9001 -> 200" 200 "${ADMIN[@]}" "${JSON[@]}" -X PUT -d "$UPD" "$BASE/api/donors/9001"
BADUPD='{"name":"X","age":70,"bloodGroup":"B-","location":"Testpura","phone":"9999990001"}'
check "update with age 70 -> 400" 400 "${ADMIN[@]}" "${JSON[@]}" -X PUT -d "$BADUPD" "$BASE/api/donors/9001"
check "mark 9001 unavailable -> 200" 200 "${ADMIN[@]}" "${JSON[@]}" -X PATCH -d '{"available":false}' "$BASE/api/donors/9001/availability"
check "search after unavailable" 200 "$BASE/api/donors/search?bloodGroup=B-&location=Testpura"
echo "$LAST_BODY" | grep -q '"id":9001' && { echo "FAIL  unavailable donor still in search"; FAIL=$((FAIL + 1)); } || { echo "PASS  unavailable donor hidden from search"; PASS=$((PASS + 1)); }
check "availability with bad body -> 400" 400 "${ADMIN[@]}" "${JSON[@]}" -X PATCH -d '{"available":"maybe"}' "$BASE/api/donors/9001/availability"
check "donor changes own availability -> 200" 200 "${DONOR[@]}" "${JSON[@]}" -X PATCH -d '{"available":true}' "$BASE/api/donors/101/availability"

# ---- Delete (Member 5) ----
check "admin deletes donor 9001 -> 204" 204 "${ADMIN[@]}" -X DELETE "$BASE/api/donors/9001"
check "deleted donor -> 404" 404 "${ADMIN[@]}" "$BASE/api/donors/9001"

echo
echo "Passed: $PASS   Failed: $FAIL"
[ "$FAIL" -eq 0 ]
