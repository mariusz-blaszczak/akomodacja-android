#!/usr/bin/env bash
# APK signing key. Values go to the clipboard; paste them into GitHub secrets:
#   tools/setup-signing.sh key        -> KEYSTORE_BASE64 (creates the key on first use)
#   tools/setup-signing.sh password   -> KEYSTORE_PASSWORD
# Back up the key directory. Without it, a new version cannot be installed over the old one.
set -euo pipefail
DIR="${KEY_DIR:-$HOME/akomodacja-android-key}"
LINK="https://github.com/mariusz-blaszczak/akomodacja-android/settings/secrets/actions/new"
umask 077

instructions() {
  echo
  echo "Open in the browser (account mariusz-blaszczak): $LINK"
  echo "  Name:   $1"
  echo "  Secret: paste the clipboard (Cmd+V)"
}

case "${1:-}" in
  key)
    if [ ! -f "$DIR/akomodacja.p12" ]; then
      mkdir -p "$DIR"
      TMP="$(mktemp -d)"
      trap 'rm -rf "$TMP"' EXIT
      openssl rand -hex 24 > "$DIR/password.txt"
      openssl req -x509 -newkey rsa:4096 -sha256 -days 10950 -nodes -subj "/CN=Akomodacja" \
        -keyout "$TMP/key.pem" -out "$TMP/cert.pem" 2>/dev/null
      openssl pkcs12 -export -name akomodacja -inkey "$TMP/key.pem" -in "$TMP/cert.pem" \
        -out "$DIR/akomodacja.p12" -passout "file:$DIR/password.txt"
      echo "Key created. Back up this directory: $DIR"
    fi
    base64 < "$DIR/akomodacja.p12" | tr -d '\n' | pbcopy
    instructions KEYSTORE_BASE64 ;;
  password)
    tr -d '\n' < "$DIR/password.txt" | pbcopy
    instructions KEYSTORE_PASSWORD ;;
  *)
    echo "Usage: $0 key | password" >&2
    exit 1 ;;
esac
