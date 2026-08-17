#!/usr/bin/env bash

set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
results_dir="$repo_root/test-results/full-test-sweep"

fail() {
  echo "FAIL: $*" >&2
  exit 1
}

assert_file() {
  local path="$1"
  [[ -f "$path" ]] || fail "expected file $path"
}

assert_contains() {
  local needle="$1"
  local path="$2"
  rg -F --quiet "$needle" "$path" || fail "expected '$needle' in $path"
}

rm -rf "$results_dir"

output_file="$(mktemp)"
trap 'rm -f "$output_file"' EXIT

(
  cd "$repo_root"
  ./scripts/full-test-sweep.sh --dry-run
) >"$output_file" 2>&1

latest_summary="$results_dir/latest-summary.json"
assert_file "$latest_summary"
assert_contains '"overall":"passed"' "$latest_summary"
assert_contains '"name":"compose-config"' "$latest_summary"
assert_contains '"name":"compose-startup"' "$latest_summary"
assert_contains 'compose-config: passed' "$output_file"
assert_contains 'compose-startup: passed' "$output_file"

run_dir="$(find "$results_dir/runs" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
[[ -n "$run_dir" ]] || fail "expected one run directory under $results_dir/runs"

assert_file "$run_dir/suites/compose-config/summary.json"
assert_file "$run_dir/suites/compose-startup/summary.json"

echo "PASS: full-test-sweep dry-run skeleton"
