#!/usr/bin/env bash
set -euo pipefail

BASE="http://localhost:8080/api"
PROJECT_ID="5e8cfaf3-0dfc-4f0d-8967-7416a0158d1b"
ATTACHMENT_SOURCE="/Users/chenylnti/codefile/liwensuo/strain_manager/测试附件-0514.txt"
ATTACHMENT_DOWNLOAD="/private/tmp/strain-manager-attachment-download.txt"
IMPORT_FILE="/Users/chenylnti/codefile/liwensuo/strain_manager/JSON导入测试-0514.json"

login_response=$(curl -sS -X POST "$BASE/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}')
token=$(printf "%s" "$login_response" | jq -r ".data.accessToken")

stage_response=$(curl -sS -X PUT "$BASE/projects/$PROJECT_ID/stages/1" \
  -H "Authorization: Bearer $token" \
  -H "Content-Type: application/json" \
  -d '{"method":"后端重启后复测：jsonb payload 保存成功","description":"阶段记录保存复测","preservationId":"SM-TEST-0514","preservationDate":"2026-05-14","payload":{"source":"api-retest","passed":true,"count":1}}')
printf "stage_code=%s\n" "$(printf "%s" "$stage_response" | jq -r ".code")"
printf "stage_payload_source=%s\n" "$(printf "%s" "$stage_response" | jq -r ".data.payload.source")"

attachment_response=$(curl -sS -X POST "$BASE/projects/$PROJECT_ID/stages/1/attachments" \
  -H "Authorization: Bearer $token" \
  -F "file=@$ATTACHMENT_SOURCE;type=text/plain")
attachment_id=$(printf "%s" "$attachment_response" | jq -r ".data.id")
printf "attachment_code=%s\n" "$(printf "%s" "$attachment_response" | jq -r ".code")"
printf "attachment_name=%s\n" "$(printf "%s" "$attachment_response" | jq -r ".data.originalName")"

curl -sS -L "$BASE/attachments/$attachment_id/download" \
  -H "Authorization: Bearer $token" \
  -o "$ATTACHMENT_DOWNLOAD"
cmp -s "$ATTACHMENT_SOURCE" "$ATTACHMENT_DOWNLOAD"
printf "attachment_download=matched\n"

import_response=$(curl -sS -X POST "$BASE/data/import" \
  -H "Authorization: Bearer $token" \
  -H "Content-Type: application/json" \
  --data-binary "@$IMPORT_FILE")
printf "import_code=%s\n" "$(printf "%s" "$import_response" | jq -r ".code")"
printf "import_summary=%s/%s/%s\n" \
  "$(printf "%s" "$import_response" | jq -r ".data.projectsCreated")" \
  "$(printf "%s" "$import_response" | jq -r ".data.projectsUpdated")" \
  "$(printf "%s" "$import_response" | jq -r ".data.stageRecordsUpserted")"
