#!/usr/bin/env bash
# Régénère toutes les images de docs/uml/img à partir de docs/uml/src.
# Besoin : python3, @mermaid-js/mermaid-cli (mmdc), librsvg (rsvg-convert).
set -e
cd "$(dirname "$0")"
mkdir -p img

# 1. Cas d'utilisation (SVG dessiné par un script Python)
python3 src/01-cas-utilisation.py img/01-cas-utilisation.svg
rsvg-convert -z 1.5 img/01-cas-utilisation.svg -o img/01-cas-utilisation.png

# 2. Diagrammes Mermaid
for f in src/*.mmd; do
  b=$(basename "$f" .mmd)
  mmdc -i "$f" -o "img/$b.svg" -b white >/dev/null
  if grep -q "critical §" "$f"; then
    # Fragments ref : on transforme le SVG, puis on en tire le PNG
    python3 src/refs.py "img/$b.svg"
    rsvg-convert -z 2 -b white "img/$b.svg" -o "img/$b.png"
  else
    mmdc -i "$f" -o "img/$b.png" -b white -s 2 >/dev/null
  fi
  echo "ok  $b"
done
