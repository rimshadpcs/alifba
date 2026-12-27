from things import *
HW,H,N=1920,1080,4; W=HW*N; ids=['trees','vines','herbs','field']; R=random.Random(23)
C={ # sky, low sky, far, far2, mid, near, path
'trees':('#C4E5F5','#E6F4F3','#C2DFB2','#A9D29A','#8FC57F','#B0D988','#EFE0B4'),
'vines':('#C9E7F4','#E9F5EF','#C6E0AE','#AFD396','#96C77C','#B5DB8A','#EFE0B4'),
'herbs':('#CBE4F5','#EAF3F4','#C3DEBB','#AAD0A4','#90C28C','#ABD68C','#EDDDB2'),
'field':('#FBE3B8','#FDF1D8','#E6D79A','#DCC57C','#E3BE62','#CFD584','#F0DFB0')}
def grad(i,k):
    s=''
    for j,h in enumerate(ids):
        for e in (.2,.8): s+=f'<stop offset="{(j+e)/N:.4f}" stop-color="{C[h][k]}"/>'
    return f'<linearGradient id="{i}" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="{W}" y2="0">{s}</linearGradient>'
S=['<defs>'+''.join(grad('g%d'%k,k) for k in range(7))+'</defs>']; add=S.append
def hab(x): return ids[min(N-1,max(0,int(x//HW)))]
def ridge(fn,c,o=1): return pa(f'M-60 {H} '+' '.join(f'L{x} {fn(x):.1f}' for x in range(-60,W+61,30))+f' L{W+60} {H} Z',c,o)
far=lambda x: 470-26*math.sin(x/310+1.4)-13*math.sin(x/160+.7)
far2=lambda x: 520-20*math.sin(x/240+.3)-10*math.sin(x/120+1.9)
mid=lambda x: 556-14*math.sin(x/270+2)-7*math.sin(x/130+.4)
near=lambda x: 588-7*math.sin(x/220+.6)-4*math.sin(x/99+.9)
trail=lambda x: 872+22*math.sin(x/330+2.2)+9*math.sin(x/170)
def band(fn,a,b,c,o=1):
    up=[(x,fn(x)-a) for x in range(-60,W+61,40)]; dn=[(x,fn(x)+b) for x in range(W+60,-61,-40)]
    return pa('M'+' L'.join(f'{x} {y:.1f}' for x,y in up+dn)+' Z',c,o)
def shade(w): return el(0,0,w*.5,w*.05,'#3A4A2A',0,.13)
G=lambda x,d=0: near(x)+d
# ---- extra things for this garden
def crate(w,fruit,hi,leaf=True):
    s=''.join(ci((-.36+.18*i)*w+(j%2)*w*.09,-w*(.44+.1*j),w*.1,fruit)+ci((-.36+.18*i)*w+(j%2)*w*.09+w*.03,-w*(.47+.1*j),w*.03,hi) for j in (1,0) for i in range(5-(j%2)))
    if leaf: s+=leafp(w*.16,w*.05,'#5FA85E',40,-w*.1,-w*.6)+leafp(w*.16,w*.05,'#7ABF6B',-50,w*.2,-w*.56)
    s+=rr(-w*.5,-w*.42,w,w*.42,6,'#94643F')+''.join(rr(-w*.5,-w*(.42-.145*k),w,w*.12,5,'#D0A06A') for k in range(3))+rr(-w*.5,-w*.42,w*.09,w*.42,4,'#B98253')+rr(w*.41,-w*.42,w*.09,w*.42,4,'#B98253')
    return s
def ladder(h): return ''.join(ln(f'M{f(x*h)} 0 L{f(x*h*.55)} {f(-h)}','#B98253',h*.045) for x in (-.16,.16))+''.join(ln(f'M{f(-(.16-.072*k)*h)} {f(-k*h)} H{f((.16-.072*k)*h)}','#D0A06A',h*.04) for k in (.14,.32,.5,.68,.86))
def barrow(w): return ln(f'M{f(w*.28)} {f(-w*.34)} L{f(w*.72)} {f(-w*.46)}','#8A5E3C',w*.045)+ln(f'M{f(w*.2)} {f(-w*.2)} L{f(w*.3)} {f(-w*.02)}','#8A5E3C',w*.045)+''.join(el(x*w,y*w,w*.15,w*.12,c) for x,y,c in ((-.2,-.56,'#6FB65A'),(.04,-.6,'#5CA24C'),(.2,-.55,'#7ABF6B')))+''.join(ci(x*w,y*w,w*.045,c) for x,y,c in ((-.24,-.62,'#F08A9B'),(-.08,-.66,'#F2C65A'),(.08,-.68,'#FFFFFF'),(.24,-.6,'#F08A9B')))+pa(f'M{f(-w*.46)} {f(-w*.54)} H{f(w*.4)} L{f(w*.26)} {f(-w*.18)} H{f(-w*.26)} Z','#5E9FDB')+pa(f'M{f(-w*.46)} {f(-w*.54)} H{f(-w*.22)} L{f(-w*.12)} {f(-w*.18)} H{f(-w*.26)} Z','#4A85C0')+rr(-w*.49,-w*.57,w*.92,w*.06,5,'#8FC0EC')+ci(-w*.32,-w*.13,w*.14,'#4B5264')+ci(-w*.32,-w*.13,w*.06,'#C9D3DD')
def pergola(w,h,grapes=True):
    s=''.join(rr(x*w-7,-h,14,h,4,'#B98253')+rr(x*w-7,-h,6,h,3,'#9C6B40') for x in (-.46,-.155,.155,.46))+rr(-w*.53,-h*1.05,w*1.06,15,6,'#C99565')+rr(-w*.53,-h*.88,w*1.06,10,5,'#B98253')
    n=int(w/26)
    for i in range(n):
        x=-w*.5+w*i/(n-1); s+=el(x,-h*1.02+(-10 if i%2 else 4),24,20,('#8CC07A','#9CCB88')[i%2])
    for i in range(n-1):
        x=-w*.5+w*(i+.5)/(n-1)
        if i%3==1: s+=el(x,-h*.93,18,15,'#7DB56C')
        if grapes and i%3==0: s+=''.join(ci(x+dx,-h*.86+dy,7,'#A78CC9') for dx,dy in ((-12,0),(0,0),(12,0),(-6,11),(6,11),(0,22)))
    return s
def trellis(w,h): return ''.join(rr(-w/2+i*w/4-4,-h,8,h,3,'#C99565') for i in range(5))+''.join(rr(-w/2-6,-h*k,w+12,7,3,'#B98253') for k in (.92,.6,.28))+''.join(el(-w/2+w*a,-h*b,17,14,('#8CC07A','#A6D292')[int(a*20)%2]) for a,b in ((.05,.8),(.15,.95),(.28,.72),(.35,.92),(.5,.82),(.55,.55),(.68,.95),(.75,.7),(.9,.86),(.98,.62),(.2,.45),(.85,.42)))+''.join(ci(-w/2+w*a,-h*b,6,'#F2C65A') for a,b in ((.22,.84),(.62,.75),(.92,.72)))
def shed(w): return rr(-w*.42,-w*.52,w*.84,w*.52,4,'#9CC3B8')+rr(-w*.42,-w*.52,w*.16,w*.52,4,'#7FAA9E')+''.join(ln(f'M{f(x*w)} {f(-w*.5)} V-3','#7FAA9E',3) for x in (-.14,-.02,.1,.22,.34))+pa(f'M{f(-w*.52)} {f(-w*.48)} L0 {f(-w*.86)} L{f(w*.52)} {f(-w*.48)} Z','#D98A5A')+pa(f'M{f(-w*.52)} {f(-w*.48)} L0 {f(-w*.86)} L{f(-w*.16)} {f(-w*.48)} Z','#BD7145')+rr(-w*.1,-w*.38,w*.2,w*.38,4,'#FFF1D6')+rr(-w*.08,-w*.36,w*.16,w*.36,3,'#A06C42')+ci(w*.05,-w*.18,w*.014,'#F2C65A')+rr(w*.18,-w*.36,w*.16,w*.15,4,'#FFF1D6')+rr(w*.195,-w*.345,w*.13,w*.12,3,'#BFE3F6')+rr(w*.17,-w*.21,w*.18,w*.05,4,'#C77A4A')+''.join(ci(w*(.19+.035*i),-w*.225,w*.02,('#F08A9B','#FFF1D6','#F2C65A')[i%3]) for i in range(5))
def lav(h): return ''.join(g(ln(f'M0 0 V{f(-h*.5)}','#7FA377',h*.05)+''.join(el(0,-h*(.5+.09*k),h*(.075-.008*k),h*.055,('#9A7FD0','#B79CE8')[k%2]) for k in range(6)),0,0,1,a) for a in (-26,-13,0,13,26))+''.join(leafp(h*.42,h*.05,'#93B68A',a) for a in (-48,-30,30,48))
def bed(w,plants,h=46): # a wooden raised bed, with plants
    s=rr(-w/2+8,-h-10,w-16,20,8,'#7A5236')+plants
    return s+rr(-w/2,-h,w,h,7,'#C99565')+rr(-w/2,-h*.48,w,5,2,'#A9764C')+rr(-w/2,-h,16,h,5,'#A9764C')+rr(w/2-16,-h,16,h,5,'#B98253')
def pots(k=1): return g(''.join(g(s,x,0) for x,s in ((-62,herb(70,58)),(0,herb(78,64,'#F08A9B')),(64,herb(66,54)))),0,0,k)
def carrot(w): return ''.join(leafp(w*L,w*.12,c,a,0,-w*.28) for a,L,c in ((-34,.6,'#5CA24C'),(34,.6,'#5CA24C'),(-14,.78,'#74BB5E'),(16,.76,'#74BB5E'),(0,.84,'#8BCB7E')))+el(0,-w*.24,w*.17,w*.16,'#F0913F')+el(w*.04,-w*.28,w*.07,w*.05,'#F7B06C')
def wheat(h,c='#E7B84E',d='#CF9A35',l='#F4D27C'): return ln(f'M0 0 Q{f(h*.03)} {f(-h*.4)} 0 {f(-h*.7)}','#D9B254',h*.03)+leafp(h*.4,h*.05,'#C9BB5E',28,0,-h*.12)+''.join(leafp(h*.15,h*.045,(d if s<0 else c),s*26,0,-h*(.62+.075*k)) for k in range(4) for s in (-1,1))+leafp(h*.16,h*.045,l,0,0,-h*.9)
def poppy(h,c='#E5625A',d='#C94B45'): return ln(f'M0 0 Q{f(h*.05)} {f(-h*.4)} 0 {f(-h*.72)}','#6E9A4A',h*.05)+leafp(h*.36,h*.06,'#7FB05A',40,0,-h*.1)+el(-h*.13,-h*.78,h*.16,h*.15,d)+el(h*.13,-h*.78,h*.16,h*.15,c)+el(0,-h*.72,h*.17,h*.12,c)+ci(0,-h*.79,h*.055,'#4B3A32')
def butterfly(k,c,d): return g(el(-13,-9,13,11,c,30)+el(13,-9,13,11,c,-30)+el(-9,9,9,8,d,-20)+el(9,9,9,8,d,20)+ci(-13,-10,4,'#FFFFFF',.8)+ci(13,-10,4,'#FFFFFF',.8)+rr(-2.5,-13,5,28,2.5,'#5A4433'),0,0,k)
# ==== sky
add(rr(-60,0,W+120,H,0,'url(#g0)'))
add(ridge(lambda x: 350-26*math.sin(x/420+1.5)-14*math.sin(x/190),'url(#g1)'))
add(ci(5760+1430,235,146,'#FFF1C4',.7)+ci(5760+1430,235,100,'#FFE08A'))
for x,y,k in ((330,190,1.05),(1010,130,.8),(1660,215,1.1),(2280,150,.9),(2960,205,1.15),(3560,140,.8),(4180,205,1.1),(4820,150,.85),(5420,215,1),(6060,170,.95),(6620,235,.75)): add(cloud(x,y,k,o=.95 if x<5800 else .8))
# ==== far
add(ridge(far,'url(#g2)'))
for x in range(20,W,84):
    if R.random()<.6:
        x+=R.uniform(-22,22); h=hab(x)
        add(g(tree(R.uniform(56,88),'pale',trunk='#B9A88C') if h!='field' or R.random()<.5 else pine(R.uniform(70,96),('#B9BE86','#C8CB96')),x,far(x)+9))
add(ridge(far2,'url(#g3)'))
def lines(x0,x1,n,a,b):   # planted rows running over the hill behind
    s=''
    for i in range(n):
        y=lambda x: far2(x)+7+i*11
        xs=list(range(x0+i*10,x1-i*8,30)); s+=ln('M'+' L'.join(f'{x} {f(y(x))}' for x in xs),(a,b)[i%2],7)
    return s
add(lines(150,700,3,'#96C584','#C0DFAE')+lines(1150,1700,3,'#96C584','#C0DFAE')+lines(2050,2560,3,'#D8E39A','#9FC985')+lines(3050,3560,3,'#9FC985','#D8E39A')+lines(4050,4500,3,'#C9B3E2','#A9CF9C')+lines(5000,5480,3,'#C9B3E2','#A9CF9C'))
for x in range(60,5760,150):
    x+=R.uniform(-30,30)
    if hab(x)!='vines' or R.random()<.5: add(g(tree(R.uniform(92,126),'sage'),x,far2(x)+12))
for x in (5860,6010,7560,7640): add(g(tree(110,'sage'),x,far2(x)+12))
add(ridge(mid,'url(#g4)'))
# golden wheat all along the back of the field
for row,(y0,h,cs) in enumerate(((-26,60,('#EBCB78','#DDB65E','#F2D994')),(0,74,('#E3BB5C','#D0A046','#F0CF80')))):
    for x in range(5700,W+40,17):
        t=min(1,max(0,(x-5640)/190)); x2=x+R.uniform(-4,4)
        if R.random()<t: add(g(wheat(h*R.uniform(.9,1.1),*cs),x2,mid(x)+46+y0,1,R.uniform(-6,6)))
# ==== middle, between the plants' places
M=[]
def put(x,y,s): M.append((y,g(s,x,y)))
# orchard: rows of soft trees behind, a stone wall, a ladder and crates
for x,h in ((40,190),(205,160),(395,176),(520,150),(700,170),(880,150),(1050,172),(1215,156),(1395,176),(1560,154),(1740,172),(1885,184)): put(x,G(x,-4),shade(h*.4)+tree(h,'sage',('#E9A79F' if x%2 else '#EBC78E')))
for i,x in enumerate(range(-20,1860,58)): put(x,G(x,10),''.join(rr(dx,-dy-26,w,24,9,c) for dx,dy,w,c in ((-30,0,56,('#D6CDBB','#CBC1AD')[i%2]),(-14,24,56,('#C4B9A4','#D9D0BF')[i%2]))))
put(452,G(452,46),shade(100)+ladder(150)); put(1470,G(1470,60),shade(110)+crate(100,'#E5625A','#F59A8E')); put(1135,G(1135,56),shade(110)+barrow(120)); put(787,G(787,58),shade(110)+crate(100,'#F0A64A','#F9CB8A'))
put(1880,G(1880,46),shade(90)+hive(96)); put(60,G(60,48),shade(90)+hive(96))
# vines and vegetables: a long pergola, trellises and a glasshouse
V=1920
def glasshouse(w):
    h=w*.5; s=rr(-w/2,-h,w,h,4,'#DDF0F5')+pa(f'M{f(-w*.54)} {f(-h)} L{f(-w*.3)} {f(-h*1.55)} H{f(w*.3)} L{f(w*.54)} {f(-h)} Z','#C9E6F0')+''.join(el(-w*.4+i*w*.115,-h*.2-(i%2)*14,w*.075,h*.26,('#9CCB88','#8CC07A')[i%2]) for i in range(8))+''.join(ci(-w*.36+i*w*.12,-h*.3,6,'#E5796F') for i in range(7))
    return s+rr(-w/2,-h*.14,w,h*.14,3,'#E9D6B4')+''.join(rr(-w/2+i*w/6-3,-h,6,h,2,'#FFFFFF') for i in range(7))+ln(f'M{f(-w*.54)} {f(-h)} L{f(-w*.3)} {f(-h*1.55)} H{f(w*.3)} L{f(w*.54)} {f(-h)} Z M{f(-w*.14)} {f(-h*1.55)} L{f(-w*.2)} {f(-h)} M{f(w*.14)} {f(-h*1.55)} L{f(w*.2)} {f(-h)}','#FFFFFF',6)+rr(-w*.09,-h*.82,w*.18,h*.82,3,'#FFFFFF')+rr(-w*.075,-h*.78,w*.15,h*.74,2,'#C9E6F0')
put(V+675,G(V+675,18),shade(330)+glasshouse(300)); put(V+80,G(V+80,14),pergola(270,190)); put(V+1245,G(V+1245,16),shade(300)+pergola(340,200)); put(V+1840,G(V+1840,14),pergola(230,185))
put(V+700,G(V+700,64),shade(110)+crate(100,'#8FBF5E','#BCE0A0')); put(V+1200,G(V+1200,64),shade(120)+barrow(124)); put(V+1770,G(V+1770,60),shade(100)+crate(96,'#A78CC9','#CDB9E6')); 
# herbs: a potting shed, lavender rows, raised beds of herbs, beehives
E=3840
put(E+1459,G(E+1459,16),shade(200)+shed(186)); put(E+365,G(E+365,40),shade(120)+hive(104))
for x,h,c in ((40,170,'sage'),(215,150,'sage'),(420,165,'sage'),(600,176,'sage'),(1110,170,'sage'),(1300,150,'sage'),(1640,160,'sage'),(1870,185,'blossom')): put(E+x,G(E+x,0),shade(h*.45)+tree(h,c))
for x in range(E+10,E+1900,30):
    if abs(x-E-1459)>95 and abs(x-E-365)>60: put(x,G(x,16+(x//30%2)*8),lav(44).replace('#9A7FD0','#B9A6DF').replace('#B79CE8','#CDBDEB').replace('#7FA377','#9DBE92').replace('#93B68A','#ABCB9F'))
# the field: barn, windmill and hay
F_=5760
put(F_+330,G(F_+330,20),shade(290)+g(silo(66,215),178)+barn(262)); put(F_+1500,G(F_+1500,18),shade(150)+windmill(330)); put(F_+650,G(F_+650,40),shade(120)+hayroll(120)); put(F_+1230,G(F_+1230,34),shade(110)+hayroll(104)); put(F_+1330,G(F_+1330,46),shade(130)+hayroll(128))
put(F_+80,G(F_+80,8),shade(100)+tree(215,'green','#E5584E')); put(F_+1790,G(F_+1790,8),shade(110)+tree(235,'lime')); put(F_+30,G(F_+30,42),fence(3)); put(F_+1650,G(F_+1650,46),fence(5))
M.sort(key=lambda t:t[0]); add(ridge(near,'url(#g5)'))
for y,s in M: add(s)
# ==== the walking path
add(band(trail,34,34,'#8A7A4A',.14)+band(trail,34,26,'url(#g6)'))
for x in range(30,W,150): x+=R.uniform(-50,50); add(el(x,trail(x)+R.uniform(-16,12),R.uniform(12,24),R.uniform(5,8),'#B99F6A',0,.35))
# ==== the front
Q=[]
def fr(x,y,s): Q.append((y,g(s,x,y)))
# a stone water channel along the front of the orchard and vegetables
def channel(x0,x1,y): 
    s=rr(x0,y-24,x1-x0,52,20,'#BDB19A')+rr(x0,y-28,x1-x0,48,20,'#D9D0BF')+rr(x0+14,y-19,x1-x0-28,30,15,'#7DBDE8')+rr(x0+20,y-12,x1-x0-40,20,10,'#98CFF1')
    s+=''.join(ln(f'M{x} {y-28} V{y-19} M{x+36} {y+11} V{y+20}','#BDB19A',4) for x in range(int(x0)+50,int(x1)-40,74))+''.join(ln(f'M{x} {y-3} h44','#FFFFFF',5,.7) for x in range(int(x0)+60,int(x1)-80,170))
    return s
Q.append((985,channel(330,1590,985)))
for x,c,hi in ((180,'#E5625A','#F59A8E'),(1760,'#F0A64A','#F9CB8A')): fr(x,1040,shade(160)+crate(150,c,hi))
def garden_rows(x,w,c,k): fr(x,1046,rows(w,112,c,k))
garden_rows(V+300,430,cabbage,6); garden_rows(V+900,430,carrot,6); garden_rows(V+1500,430,pumpkin,6)
fr(V+615,1040,g(pa('M-30 -52 H30 L24 0 H-24 Z','#C9D3DD')+pa('M-30 -52 H-12 L-10 0 H-24 Z','#AAB7C4')+el(0,-52,30,8,'#8FCBF0')+'<path d="M-30 -52 Q0 -104 30 -52" fill="none" stroke="#8794A3" stroke-width="5"/>',0,0,1.15))
fr(V+1205,1040,shade(110)+crate(104,'#F0913F','#F7B06C'))
def herbbed(x,fn,n,w=330): fr(x,1048,shade(w)+bed(w,''.join(g(fn(i),-w/2+34+i*(w-68)/(n-1),-44) for i in range(n))))
herbbed(E+240,lambda i:lav(78),8); herbbed(E+700,lambda i:tuft(74,*(('#6DB05C','#57994A'),('#8BCB7E','#6DB05C'))[i%2]),7); herbbed(E+1160,lambda i:flower(74,('#FFFFFF','#F2C65A')[i%2]),8); herbbed(E+1620,lambda i:leafp(66,18,'#8FB98A',-24)+leafp(66,18,'#A7CB9E',20)+leafp(74,18,'#7FA97A',0),8)
for x,y,k,c,d in ((E+470,930,1.1,'#F2A65A','#F9CB8A'),(E+1390,820,1,'#8FC0EC','#BFE0F7'),(E+930,800,.9,'#F2A9BB','#F9C7D2'),(1000,800,.95,'#F2C65A','#F9DF9C'),(V+1060,800,1,'#B79CE8','#D6C6F2')): fr(x,y,butterfly(k,c,d))
for x in range(F_+90,W,23):
    if 700<x-F_<1240: continue
    fr(x+R.uniform(-6,6),1064+R.uniform(0,30),wheat(R.uniform(112,136)))
for x in list(range(F_+60,F_+700,74))+list(range(F_+1250,W-20,74)): fr(x+R.uniform(-14,14),1072,poppy(R.uniform(84,100)))
fr(F_+860,1036,shade(150)+hayroll(150)); fr(F_+1060,1040,shade(170)+crate(150,'#E7B84E','#F4D27C',False))
P_=['#F08A9B','#FFFFFF','#F2C65A','#B79CE8']
for i in range(135):
    x=R.uniform(10,W-20); u=R.random(); h=hab(x); y=R.uniform(752,816) if u<.6 else R.uniform(925,940) if u<.75 else R.uniform(1050,1072)
    if u>=.75 and (h in('vines','field') or (h=='herbs' and any(abs(x-E-c)<185 for c in (240,700,1160,1620)))): continue
    if h=='herbs' and 748<y<942 and u>=.6: continue
    r=R.random()
    if h=='field': fr(x,y,tuft(R.uniform(34,48),'#B9BE62','#A3A850') if r<.75 else poppy(52))
    elif r<.36: fr(x,y,''.join(g(flower(R.uniform(34,48),R.choice(P_)),dx,dy) for dx,dy in ((-18,0),(12,5))))
    else: fr(x,y,tuft(R.uniform(34,50),'#74BB5E','#5CA24C'))
Q.sort(key=lambda t:t[0])
for y,s in Q: add(s)
body=''.join(S)
for i,h in enumerate(ids): open(f'new/scenes/{h}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{i*HW} 0 {HW} {H}" width="{HW}" height="{H}">{body}</svg>')
print(len(body)//1024,'KB')
