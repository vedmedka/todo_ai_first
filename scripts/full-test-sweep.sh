#!/usr/bin/env bash

set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
results_root="$repo_root/test-results/full-test-sweep"
run_id="$(date '+%Y%m%dT%H%M%S')"
run_dir="$results_root/runs/$run_id"
dry_run=false

if [[ "${1:-}" == "--dry-run" ]]; then
  dry_run=true
  shift
fi

if [[ $# -gt 0 ]]; then
  echo "Usage: $0 [--dry-run]" >&2
  exit 1
fi

mkdir -p "$run_dir/suites"

suite_names=()
suite_statuses=()

json_escape() {
  local value="$1"
  value="${value//\\/\\\\}"
  value="${value//\"/\\\"}"
  value="${value//$'\n'/\\n}"
  printf '%s' "$value"
}

write_suite_summary() {
  local suite="$1"
  local status="$2"
  local duration_ms="$3"
  local output_file="$4"
  local summary_path="$run_dir/suites/$suite/summary.json"
  local escaped_output

  mkdir -p "$(dirname "$summary_path")"
  escaped_output="$(json_escape "$(cat "$output_file")")"

  printf '{"name":"%s","status":"%s","duration_ms":%s,"output":"%s"}\n' \
    "$suite" "$status" "$duration_ms" "$escaped_output" >"$summary_path"
}

run_suite() {
  local suite="$1"
  shift

  local suite_dir="$run_dir/suites/$suite"
  local output_file="$suite_dir/output.log"
  local start_time end_time duration_ms status

  mkdir -p "$suite_dir"
  start_time="$(date +%s)"

  if "$@" >"$output_file" 2>&1; then
    status="passed"
  else
    status="failed"
  fi

  end_time="$(date +%s)"
  duration_ms="$(( (end_time - start_time) * 1000 ))"

  write_suite_summary "$suite" "$status" "$duration_ms" "$output_file"

  suite_names+=("$suite")
  suite_statuses+=("$status")

  echo "$suite: $status"

  if [[ "$status" != "passed" ]]; then
    return 1
  fi
}

write_latest_summary() {
  local overall="passed"
  local suites_json=""
  local index

  for status in "${suite_statuses[@]}"; do
    if [[ "$status" != "passed" ]]; then
      overall="failed"
      break
    fi
  done

  for index in "${!suite_names[@]}"; do
    local comma=""
    if [[ "$index" -gt 0 ]]; then
      comma=","
    fi
    suites_json+="${comma}{\"name\":\"${suite_names[$index]}\",\"status\":\"${suite_statuses[$index]}\"}"
  done

  mkdir -p "$results_root"
  printf '{"run_id":"%s","overall":"%s","suites":[%s]}\n' \
    "$run_id" "$overall" "$suites_json" >"$run_dir/summary.json"
  cp "$run_dir/summary.json" "$results_root/latest-summary.json"
}

cleanup() {
  if [[ "$dry_run" == false ]]; then
    docker compose down --volumes --remove-orphans >/dev/null 2>&1 || true
  fi
}

trap cleanup EXIT

compose_config_suite() {
  if [[ "$dry_run" == true ]]; then
    echo "dry run: docker compose config"
  else
    docker compose config
  fi
}

compose_startup_suite() {
  if [[ "$dry_run" == true ]]; then
    echo "dry run: docker compose up -d --build"
    echo "dry run: backend health and frontend homepage checks"
    return 0
  fi

  docker compose up -d --build
  docker compose exec -T postgres pg_isready -U "${POSTGRES_USER:-todo}" -d "${POSTGRES_DB:-todo}"
  docker compose exec -T backend wget -qO- http://127.0.0.1:8080/actuator/health
  docker compose exec -T frontend wget -qO- http://127.0.0.1:4200/
}

run_suite "compose-config" compose_config_suite
run_suite "compose-startup" compose_startup_suite
write_latest_summary

echo "Artifacts: $run_dir"
