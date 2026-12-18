#!/usr/bin/env bash
# Maven Central 이 가끔 플러그인·의존성 요청에 실패해 빌드가 멈춘다. 그 오류일 때만 다시 실행한다.
# -U 는 로컬 저장소에 남은 "찾지 못함" 기록을 무시하고 다시 받게 한다.
set -uo pipefail

log=$(mktemp)
trap 'rm -f "$log"' EXIT
pattern='Could not (find|resolve|transfer) (artifact|metadata|dependencies)|Failed to read artifact descriptor|could not be resolved|Unresolveable build extension'

update=()
for delay in 15 30 60 0; do
  ./mvnw "${update[@]}" "$@" 2>&1 | tee "$log"
  status=${PIPESTATUS[0]}
  if [ "$status" -eq 0 ] || ! grep -qE "$pattern" "$log" || [ "$delay" -eq 0 ]; then
    exit "$status"
  fi
  echo "Maven could not download a dependency; retrying in ${delay}s" >&2
  sleep "$delay"
  update=(-U)
done
