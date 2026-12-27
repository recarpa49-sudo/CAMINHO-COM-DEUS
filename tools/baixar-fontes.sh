#!/usr/bin/env bash
# Baixa as fontes estáticas (Google Fonts, licença OFL) para res/font,
# conferindo o SHA-256 de cada arquivo. Uso: bash tools/baixar-fontes.sh
set -euo pipefail

DESTINO="$(cd "$(dirname "$0")/.." && pwd)/app/src/main/res/font"
mkdir -p "$DESTINO"
cd "$DESTINO"

baixar() {
  local arquivo="$1" url="$2" sha="$3"
  if [ -f "$arquivo" ] && echo "$sha  $arquivo" | sha256sum -c - >/dev/null 2>&1; then
    echo "ok (já existe): $arquivo"
    return
  fi
  curl -fsSL -o "$arquivo" "$url"
  echo "$sha  $arquivo" | sha256sum -c -
}

baixar inter_regular.ttf \
  "https://fonts.gstatic.com/s/inter/v21/UcCO3FwrK3iLTeHuS_nVMrMxCp50SjIw2boKoduKmMEVuLyfMZg.ttf" \
  "1b08e7fc267a5c7e1d614100f604b83e7e8a0be241f0f288faa2b3ac93a683ba"
baixar inter_medium.ttf \
  "https://fonts.gstatic.com/s/inter/v21/UcCO3FwrK3iLTeHuS_nVMrMxCp50SjIw2boKoduKmMEVuI6fMZg.ttf" \
  "8c883f63b2c4157d997319f2c8bc6995ed4357ef371940d31ca159004a4aae63"
baixar inter_semibold.ttf \
  "https://fonts.gstatic.com/s/inter/v21/UcCO3FwrK3iLTeHuS_nVMrMxCp50SjIw2boKoduKmMEVuGKYMZg.ttf" \
  "e7a1aaf7eda9f2fad4131725fa556265ec75ca7b2d756260173a040363e8d4f7"
baixar lora_regular.ttf \
  "https://fonts.gstatic.com/s/lora/v37/0QI6MX1D_JOuGQbT0gvTJPa787weuyJG.ttf" \
  "1d37d1e34c77be80f0119754ad78df9aad30d5b1c78132a4cbdac0fe567f5d4f"
baixar lora_medium.ttf \
  "https://fonts.gstatic.com/s/lora/v37/0QI6MX1D_JOuGQbT0gvTJPa787wsuyJG.ttf" \
  "9bfe70fd1d70600c523d7ef66c8a024187270f115570d82baf97df7f05e6c2aa"
baixar lora_semibold.ttf \
  "https://fonts.gstatic.com/s/lora/v37/0QI6MX1D_JOuGQbT0gvTJPa787zAvCJG.ttf" \
  "36120862013ba0d8059ee03b3f6155d6420cabbf0743ccf5542f22ef918c20a2"

echo "Fontes prontas em $DESTINO"
