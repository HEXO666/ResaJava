import math, sys
out=[]
W,H=1450,1310
def esc(s): return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
def text(x,y,s,size=14,anchor="middle",weight="normal",style="normal"):
    out.append(f'<text x="{x}" y="{y}" font-size="{size}" text-anchor="{anchor}" font-weight="{weight}" font-style="{style}" dominant-baseline="central">{esc(s)}</text>')
UC={}
def uc(k,cx,cy,lines,inc=False,rx=100,ry=30):
    UC[k]=(cx,cy,rx,ry)
    f,s=("#fff2cc","#d6b656") if inc else ("#dae8fc","#6c8ebf")
    out.append(f'<ellipse cx="{cx}" cy="{cy}" rx="{rx}" ry="{ry}" fill="{f}" stroke="{s}" stroke-width="1.2"/>')
    n=len(lines)
    for i,l in enumerate(lines): text(cx,cy+(i-(n-1)/2)*17,l,13)
def edge_pt(k,tx,ty):
    cx,cy,rx,ry=UC[k]; dx,dy=tx-cx,ty-cy
    t=1/math.sqrt((dx/rx)**2+(dy/ry)**2); return cx+dx*t, cy+dy*t
def actor(cx,top,label,lab_dy=88):
    out.append(f'<g stroke="#222" stroke-width="2" fill="none" stroke-linecap="round"><circle cx="{cx}" cy="{top+10}" r="10" fill="#fff"/><path d="M{cx} {top+20}V{top+48}M{cx-18} {top+30}H{cx+18}M{cx} {top+48}L{cx-14} {top+70}M{cx} {top+48}L{cx+14} {top+70}"/></g>')
    text(cx,top+lab_dy,label,14,weight="bold")
def line(x1,y1,x2,y2,dash=False,arrow=False):
    d=' stroke-dasharray="6 4"' if dash else ''
    m=' marker-end="url(#open)"' if arrow else ''
    out.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="#333" stroke-width="1.2"{d}{m}/>')
def assoc(ax,ay,k):
    cx,cy,rx,ry=UC[k]; x=cx-rx if ax<cx else cx+rx
    line(ax,ay,x,cy)
def dep(p1,b,label,off,anchor="start",p2=None):
    x1,y1=p1
    x2,y2=p2 if p2 else edge_pt(b,x1,y1)
    line(x1,y1,x2,y2,dash=True,arrow=True)
    mx,my=(x1+x2)/2,(y1+y2)/2
    text(mx+off[0],my+off[1],label,12,anchor=anchor,style="italic")
def poly(d): out.append(f'<path d="{d}" fill="none" stroke="#333" stroke-width="1.2"/>')

out.append('<rect x="250" y="130" width="900" height="1155" fill="none" stroke="#333" stroke-width="1.5"/>')
text(262,152,"Système ResaLab",17,anchor="start",weight="bold")
# actors
actor(680,15,"Utilisateur",lab_dy=-0)  # label replaced below
out.pop(); text(735,25,"Utilisateur",14,anchor="start",weight="bold")
actor(135,440,"Étudiant"); actor(135,830,"Enseignant")
actor(1255,515,"Technicien matériel"); out.pop(); text(1280,570,"Technicien matériel",14,anchor="start",weight="bold")
actor(1255,995,"Administrateur"); out.pop(); text(1280,1060,"Administrateur",14,anchor="start",weight="bold")
# use cases
common=[("UC01",["Se connecter /","se déconnecter"]),("UC02",["Consulter les","disponibilités"]),("UC03",["Rechercher une","ressource"]),("UC04",["Consulter ses","réservations"]),("UC05",["Annuler une","réservation"])]
for i,(k,l) in enumerate(common): uc(k,360+i*175,215,l,rx=82,ry=32)
uc("UC10",400,410,["Demander une","réservation de salle"])
uc("UC11",400,500,["Demander un emprunt","de matériel"])
uc("UC12",400,590,["Recevoir la décision"])
uc("UCV",700,650,["Vérifier disponibilité","et règles"],inc=True)
uc("UC22",400,770,["Réserver du matériel","pour une séance"])
uc("UC20",400,880,["Réserver une salle","pour un cours / TP"])
uc("UC21",700,880,["Faire une réservation","répétée"],inc=True)
for i,(k,l) in enumerate([("UC30",["Gérer l'inventaire","du matériel"]),("UC31",["Enregistrer la remise","du matériel"]),("UC32",["Enregistrer le retour","du matériel"]),("UC33",["Déclarer une panne /","maintenance"]),("UC34",["Lister les prêts","en retard"])]):
    uc(k,1000,390+i*80,l)
for i,(k,l) in enumerate([("UC40",["Gérer les comptes","utilisateurs"]),("UC41",["Gérer les salles"]),("UC42",["Valider / refuser","une demande"]),("UC43",["Consulter","l'historique"]),("UC44",["Consulter le taux","d'occupation"]),("UC45",["Lever une","suspension"])]):
    uc(k,1000,830+i*80,l)
# generalization (shared trunks + hollow triangles)
poly("M135 430V45H646"); poly("M117 860H60V45H135")
poly("M1255 505V45H714"); poly("M1273 1025H1430V45H1255")
out.append('<polygon points="662,45 646,37 646,53" fill="#fff" stroke="#333" stroke-width="1.2"/>')
out.append('<polygon points="698,45 714,37 714,53" fill="#fff" stroke="#333" stroke-width="1.2"/>')
# associations
for k,_ in common:
    cx,cy,rx,ry=UC[k]; line(680,88,cx,cy-ry)
for k in ["UC10","UC11","UC12"]: assoc(155,470,k)
for k in ["UC22","UC20"]: assoc(155,860,k)
for k in ["UC30","UC31","UC32","UC33","UC34"]: assoc(1235,545,k)
for k in ["UC40","UC41","UC42","UC43","UC44","UC45"]: assoc(1235,1025,k)
# include / extend
dep((500,410),"UCV","«include»",(10,-12),p2=(700,620))
dep((500,500),"UCV","«include»",(12,0),p2=(600,650))
dep((500,770),"UCV","«include»",(-60,-12))
dep((400,850),"UCV","«include»",(20,8),p2=(700,680))
dep((600,880),"UC20","«extend»",(0,-14),anchor="middle",p2=(500,880))
svg=f'''<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" font-family="Arial, Helvetica, sans-serif">
<defs><marker id="open" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" orient="auto"><path d="M1 1L11 6L1 11" fill="none" stroke="#333" stroke-width="1.4"/></marker></defs>
<rect width="100%" height="100%" fill="#fff"/>
'''+"\n".join(out)+"\n</svg>\n"
open(sys.argv[1],"w",encoding="utf-8").write(svg)
