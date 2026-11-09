#!/usr/bin/env bash
#
# Nightly database dump, shipped off the box to R2.
#
# Self-hosting Postgres means the database is no longer somebody else's problem, and for a
# marketplace it is not a component - it is the entire asset. A dump that stays on the same
# disk as the database protects against nothing that actually happens: disk failure, a bad
# migration, the provider losing the rack. So this goes off-host, and R2 egress is free.
#
# Install on the host:
#   crontab -e
#   15 3 * * * /opt/marsa/scripts/backup-db.sh >> /var/log/marsa-backup.log 2>&1
#
# Restoring is scripts/restore-db.sh. Run it at least once before you need it.

set -euo pipefail

cd "$(dirname "$0")/.."
set -a; . ./.env; set +a

: "${POSTGRES_DB:?}" "${POSTGRES_USER:?}" "${R2_ENDPOINT:?}" "${R2_BACKUP_BUCKET:?}"
: "${R2_ACCESS_KEY_ID:?}" "${R2_SECRET_KEY:?}"

STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
ARCHIVE="marsa-${STAMP}.sql.gz"
WORKDIR="$(mktemp -d)"
trap 'rm -rf "$WORKDIR"' EXIT

echo "[$(date -u +%FT%TZ)] dumping ${POSTGRES_DB}"

# --clean --if-exists so the dump can be restored over a database that already has objects
# in it, which is the situation you are actually in when restoring.
docker compose exec -T db pg_dump \
    --username="${POSTGRES_USER}" \
    --dbname="${POSTGRES_DB}" \
    --clean --if-exists --no-owner --no-privileges \
    | gzip -9 > "${WORKDIR}/${ARCHIVE}"

SIZE="$(stat -c %s "${WORKDIR}/${ARCHIVE}")"
# A dump of an empty or failed database still gzips to a few hundred bytes, and uploading
# that over a good backup is worse than failing loudly.
if [ "${SIZE}" -lt 1024 ]; then
    echo "dump is only ${SIZE} bytes - refusing to upload, check the database" >&2
    exit 1
fi

echo "[$(date -u +%FT%TZ)] uploading ${ARCHIVE} (${SIZE} bytes)"

AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
AWS_SECRET_ACCESS_KEY="${R2_SECRET_KEY}" \
AWS_DEFAULT_REGION=auto \
aws s3 cp "${WORKDIR}/${ARCHIVE}" "s3://${R2_BACKUP_BUCKET}/${ARCHIVE}" \
    --endpoint-url "${R2_ENDPOINT}"

echo "[$(date -u +%FT%TZ)] uploaded ${ARCHIVE}"

# Retention is enforced here rather than by a bucket lifecycle rule so that it is visible in
# the repo and fails loudly if it stops working.
CUTOFF="$(date -u -d "${BACKUP_RETENTION_DAYS:-14} days ago" +%Y%m%d)"
AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
AWS_SECRET_ACCESS_KEY="${R2_SECRET_KEY}" \
AWS_DEFAULT_REGION=auto \
aws s3 ls "s3://${R2_BACKUP_BUCKET}/" --endpoint-url "${R2_ENDPOINT}" \
    | awk '{print $4}' | grep -E '^marsa-[0-9]{8}T[0-9]{6}Z\.sql\.gz$' \
    | while read -r object; do
        object_date="${object#marsa-}"
        object_date="${object_date%%T*}"
        if [ "${object_date}" -lt "${CUTOFF}" ]; then
            echo "pruning ${object}"
            AWS_ACCESS_KEY_ID="${R2_ACCESS_KEY_ID}" \
            AWS_SECRET_ACCESS_KEY="${R2_SECRET_KEY}" \
            AWS_DEFAULT_REGION=auto \
            aws s3 rm "s3://${R2_BACKUP_BUCKET}/${object}" --endpoint-url "${R2_ENDPOINT}"
        fi
    done

echo "[$(date -u +%FT%TZ)] done"
