#!/usr/bin/env bash
set -euo pipefail
umask 077

source_jks=${1:-"$(dirname "$0")/myappkey.jks"}
[[ -f "$source_jks" ]] || { echo "JKS 파일을 찾을 수 없습니다." >&2; exit 1; }
command -v pbcopy >/dev/null || { echo "macOS의 pbcopy가 필요합니다." >&2; exit 1; }

prompt_password() {
  read -r -s -p "$1" "$2"
  printf '\n' >&2
}

prompt_password "원본 JKS 비밀번호 > " source_pass
prompt_password "원본 coin 키 비밀번호 (동일하면 Enter) > " key_pass
prompt_password "GitHub용 새 비밀번호 (6자 이상) > " upload_pass
prompt_password "새 비밀번호 확인 > " confirm
if [[ ${#upload_pass} -lt 6 || "$upload_pass" != "$confirm" ]]; then
  echo "새 비밀번호의 길이와 일치 여부를 확인하세요." >&2
  exit 1
fi

temp_dir=$(mktemp -d)
trap 'rm -f "$temp_dir/coin.jks"; rmdir "$temp_dir"' EXIT
SOURCE_PASS="$source_pass" KEY_PASS="${key_pass:-$source_pass}" UPLOAD_PASS="$upload_pass" \
  keytool -importkeystore -noprompt -srckeystore "$source_jks" -srcalias coin \
    -srcstorepass:env SOURCE_PASS -srckeypass:env KEY_PASS \
    -destkeystore "$temp_dir/coin.jks" -deststoretype JKS \
    -deststorepass:env UPLOAD_PASS -destkeypass:env UPLOAD_PASS

base64 < "$temp_dir/coin.jks" | tr -d '\r\n' | pbcopy
echo "ANDROID_KEYSTORE_BASE64 값을 클립보드에 복사했습니다."
