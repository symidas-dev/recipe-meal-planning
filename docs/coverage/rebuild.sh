#!/usr/bin/env bash
# Rewrites docs/coverage/service-coverage.md from a fresh target/site/jacoco/jacoco.csv.
# Run ./mvnw clean verify first: the CSV only exists after the report phase.
set -euo pipefail

cd "$(dirname "$0")/../.."
CSV=target/site/jacoco/jacoco.csv
OUT=docs/coverage/service-coverage.md
PACKAGE=hr.algebra.recipemealplanning.service

[ -f "$CSV" ] || { echo "missing $CSV — run ./mvnw clean verify first" >&2; exit 1; }

{
  echo "# Service package line coverage"
  echo
  echo "Snapshot of \`$PACKAGE\` produced by \`./mvnw clean verify\` (JaCoCo 0.8.16),"
  echo "extracted from \`target/site/jacoco/jacoco.csv\`. The build fails if line coverage drops below 80 %."
  echo
  echo "Generated on $(date +%Y-%m-%d)."
  echo
  echo "| Class | Lines covered | Lines missed | Line % |"
  echo "| :--- | ---: | ---: | ---: |"
  awk -F, -v pkg="$PACKAGE" 'NR>1 && $2==pkg {printf "| %s | %d | %d | %.1f%% |\n", $3, $9, $8, 100*$9/($9+$8)}' "$CSV" | sort
  awk -F, -v pkg="$PACKAGE" 'NR>1 && $2==pkg {miss+=$8; cov+=$9} END {printf "| **Package total** | **%d** | **%d** | **%.2f%%** |\n", cov, miss, 100*cov/(cov+miss)}' "$CSV"
  echo
  echo "Regenerate with:"
  echo
  echo '```bash'
  echo './mvnw clean verify   # rewrites target/site/jacoco/jacoco.csv'
  echo 'docs/coverage/rebuild.sh'
  echo '```'
} > "$OUT"

echo "wrote $OUT"
