#!/usr/bin/env bash
# mvnw 는 Maven 배포본 다운로드를 재시도하지 않아, 한 번의 네트워크 오류로 빌드가 멈춘다.
set -euo pipefail

for delay in 10 20 40 80 160; do
  if ./mvnw -v; then
    exit 0
  fi
  echo "Maven download failed; retrying in ${delay}s"
  sleep "$delay"
done
./mvnw -v
