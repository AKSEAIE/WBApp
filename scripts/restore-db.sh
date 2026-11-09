#!/usr/bin/env bash
#
# Restores a dump produced by backup-db.sh.
#
# The point of this file is that it gets run before it is needed. A backup nobody has
# restored is a hypothesis, not a backup - most backup systems that fail, fail at restore,
# and you find out on the worst day rather than a quiet one.
#
#   ./scripts/restore-db.sh                               # newest backup in the bucket
#   ./scripts/restore-db.sh marsa-20261109T031500Z.sql.gz # a specific one
#   ./scripts/restore-db.sh --list                        # what is available

set -euo pipefail

cd "$(dirname "$0")/.."
set -a; . ./.env; set +a

: "${POSTGRES_DB:?}" "${POSTGRES_USER:?}" "${R2_ENDPOINT:?}" "${R2_BACKUP_BUCKET:?}"
: "${R2_ACCESS_KEY_ID:?}" "${R2_SECRET_KEY:?}"

r2() {
    AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
    AWS_SECRET_ACCESS_KEY="${R2_SECRET_KEY}" \
    AWS_DEFAULT_REGION=auto \
    aws "$@" --endpoint-url "${R2_ENDPOINT}"
}

if [ "${1:-}" = "--list" ]; then
    r2 s3 ls "s3://${R2_BACKUP_BUCKET}/"
    exit 0
fi

ARCHIVE="${1:-}"
if [ -z "${ARCHIVE}" ]; then
    ARCHIVE="$(r2 s3 ls "s3://${R2_BACKUP_BUCKET}/" | awk '{print $4}' \
        | grep -E '^marsa-.*\.sql\.gz$' | sort | tail -1)"
    [ -n "${ARCHIVE}" ] || { echo "no backups found in ${R2_BACKUP_BUCKET}" >&2; exit 1; }
fi

cat >&2 <<WARNING

  About to restore ${ARCHIVE} into database '${POSTGRES_DB}'.

  The dump is --clean --if-exists, so it DROPS existing objects before recreating them.
  Everything currently in that database will be gone.

WARNING

read -r -p "Type the database name to confirm: " confirmation
if [ "${confirmation}" != "${POSTGRES_DB}" ]; then
    echo "aborted" >&2
    exit 1
fi

WORKDIR="$(mktemp -d)"
trap 'rm -rf "$WORKDIR"' EXIT

echo "downloading ${ARCHIVE}"
r2 s3 cp "s3://${R2_BACKUP_BUCKET}/${ARCHIVE}" "${WORKDIR}/${ARCHIVE}"

echo "stopping the app so nothing writes mid-restore"
docker compose stop app

echo "restoring"
gunzip -c "${WORKDIR}/${ARCHIVE}" \
    | docker compose exec -T db psql \
        --username="${POSTGRES_USER}" \
        --dbname="${POSTGRES_DB}" \
        -v ON_ERROR_STOP=1

echo "starting the app"
docker compose start app

echo "restored ${ARCHIVE}"
