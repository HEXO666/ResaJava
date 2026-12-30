"""Transforme les blocs Mermaid `critical §Nom` en fragments UML `ref`.

Mermaid ne connaît pas le fragment `ref`. Dans les sources .mmd, on l'écrit :

    critical §Authentification
        Note over A,B: ¤voir sd Authentification
    end

Ce script modifie le SVG produit par mmdc :
- l'étiquette « critical » devient « ref » ;
- « [§Authentification] » devient « Authentification », en gras, sans crochets ;
- la note qui commence par « ¤ » perd son fond jaune et son cadre.

Usage : python3 refs.py fichier.svg
"""
import re, sys

path = sys.argv[1]
s = open(path, encoding="utf-8").read()

# 1. Étiquette du cadre, trait plein
s = re.sub(r'(class="labelText"[^>]*>)critical(</text>)', r'\1ref\2', s)

# 1 bis. Fond blanc opaque : le fragment ref cache les lignes de vie qu'il couvre.
#   Le cadre est dessiné après sa note : on place le fond juste avant la note « ¤ »
#   qui lui correspond (n-ième cadre ref = n-ième note « ¤ »).
frames = list(re.finditer(r'<g data-et="control-structure"[^>]*>(?:(?!</g>).)*?>ref</text>.*?</g>', s, re.S))
boxes = []
for f in frames:
    xs, ys = [], []
    for l in re.finditer(r'<line x1="([\d.]+)" y1="([\d.]+)" x2="([\d.]+)" y2="([\d.]+)" class="loopLine"', f.group(0)):
        xs += [float(l.group(1)), float(l.group(3))]; ys += [float(l.group(2)), float(l.group(4))]
    boxes.append((min(xs), min(ys), max(xs) - min(xs), max(ys) - min(ys)))
notes = [m.start() for m in re.finditer(r'<g[^>]*>\s*<rect[^>]*class="note"[^>]*/>\s*<text[^>]*class="noteText"[^>]*>\s*(?:<tspan[^>]*>)?¤', s)]
for pos, (x, y, w, h) in sorted(zip(notes, boxes), reverse=True):
    s = s[:pos] + f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#ffffff" stroke="none"/>' + s[pos:]
s = re.sub(r'(<g data-et="control-structure"[^>]*>(?:(?!</g>).)*?>ref</text>.*?</g>)',
           lambda m: m.group(1).replace('class="loopLine"', 'class="loopLine" style="stroke-dasharray: none; stroke: #555;"'), s, flags=re.S)

# 2. Nom de l'interaction : sans crochets, en gras
s = re.sub(r'(<text[^>]*class="loopText"[^>]*style=")([^"]*)("[^>]*>\s*<tspan[^>]*>)\[§([^\]]*)\]',
           r'\1\2 font-weight: bold;\3\4', s)

# 3. Notes « ¤ » : texte simple, sans fond ni cadre
def plain_note(m):
    rect, between, text = m.group(1), m.group(2), m.group(3)
    rect = re.sub(r'class="note"', 'class="note" style="fill: none; stroke: none;"', rect)
    return rect + between + text.replace("¤", "", 1)
s = re.sub(r'(<rect[^>]*class="note"[^>]*/>)(\s*)(<text[^>]*class="noteText"[^>]*>\s*(?:<tspan[^>]*>)?¤)',
           plain_note, s)

open(path, "w", encoding="utf-8").write(s)
