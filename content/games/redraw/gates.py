# Gates of Jannah: the garden path, the nine doors (closed and open), the ninth arch, the signs, the star and the
# wudu steps. Jannah is shown only through doors, light, gardens, rivers and fruit trees; no people, no writing.
from sea import *
def lin(i,stops,x2=0,y2=1): return f'<linearGradient id="{i}" x1="0" y1="0" x2="{x2}" y2="{y2}">'+''.join(f'<stop offset="{a}" stop-color="{c}" stop-opacity="{o}"/>' for a,c,o in stops)+'</linearGradient>'
def rad(i,c,o=1,mid=None): return f'<radialGradient id="{i}"><stop offset="0" stop-color="{c}" stop-opacity="{o}"/>'+(f'<stop offset=".5" stop-color="{c}" stop-opacity="{mid}"/>' if mid is not None else '')+f'<stop offset="1" stop-color="{c}" stop-opacity="0"/></radialGradient>'
def glow(i,x,y,r,o=1): return f'<circle cx="{f(x)}" cy="{f(y)}" r="{f(r)}" fill="url(#{i})" opacity="{o}"/>'
def spark(x,y,r,c='#FFFFFF',o=1): return pa(f'M{f(x)} {f(y-r)} Q{f(x+r*.16)} {f(y-r*.16)} {f(x+r)} {f(y)} Q{f(x+r*.16)} {f(y+r*.16)} {f(x)} {f(y+r)} Q{f(x-r*.16)} {f(y+r*.16)} {f(x-r)} {f(y)} Q{f(x-r*.16)} {f(y-r*.16)} {f(x)} {f(y-r)} Z',c,o)
def heart(x,y,r,c): return pa(f'M{f(x)} {f(y+r*.95)} C{f(x-r*1.5)} {f(y+r*.05)} {f(x-r*1.15)} {f(y-r)} {f(x-r*.52)} {f(y-r*.86)} C{f(x-r*.2)} {f(y-r*.8)} {f(x-r*.05)} {f(y-r*.6)} {f(x)} {f(y-r*.42)} C{f(x+r*.05)} {f(y-r*.6)} {f(x+r*.2)} {f(y-r*.8)} {f(x+r*.52)} {f(y-r*.86)} C{f(x+r*1.15)} {f(y-r)} {f(x+r*1.5)} {f(y+r*.05)} {f(x)} {f(y+r*.95)} Z',c)
def fstar(r,c,l,k=.5): # a soft five-pointed star in two tones, middle at 0,0
    P=[(( r if i%2==0 else r*k)*math.cos(i*math.pi/5-math.pi/2),(r if i%2==0 else r*k)*math.sin(i*math.pi/5-math.pi/2)) for i in range(10)]
    d='M'+' L'.join(f'{f(x)} {f(y)}' for x,y in P)+' Z'
    return f'<path d="{d}" fill="{c}" stroke="{c}" stroke-width="{f(r*.24)}" stroke-linejoin="round"/>'+g(f'<path d="{d}" fill="{l}" stroke="{l}" stroke-width="{f(r*.24)}" stroke-linejoin="round"/>',r*.05,-r*.04,.7)
def lamp(h): return ln(f'M0 0 V{f(h*.2)}','#D9A33F',h*.03)+pa(f'M{f(-h*.2)} {f(h*.36)} Q{f(-h*.16)} {f(h*.18)} 0 {f(h*.16)} Q{f(h*.16)} {f(h*.18)} {f(h*.2)} {f(h*.36)} Z','#E8B84E')+pa(f'M{f(-h*.18)} {f(h*.36)} H{f(h*.18)} L{f(h*.13)} {f(h*.8)} H{f(-h*.13)} Z','#FFEDB0')+el(0,h*.58,h*.07,h*.12,'#FFC65C')+ln(f'M{f(-h*.06)} {f(h*.37)} L{f(-h*.045)} {f(h*.79)} M{f(h*.06)} {f(h*.37)} L{f(h*.045)} {f(h*.79)}','#D9A33F',h*.025)+rr(-h*.17,h*.78,h*.34,h*.09,h*.03,'#D9A33F')
def ftree(h,c='green',fr='#F28A5E',k=1): return tree(h,c,fr)
def kaaba(w): # its foot in the middle at 0,0
    s=pa(f'M{f(-w*.5)} {f(-w*.86)} L0 {f(-w*.98)} L{f(w*.5)} {f(-w*.86)} L0 {f(-w*.74)} Z','#4B4D58')+pa(f'M{f(-w*.5)} {f(-w*.86)} L0 {f(-w*.74)} V{f(w*.04)} L{f(-w*.5)} {f(-w*.1)} Z','#25262E')+pa(f'M{f(w*.5)} {f(-w*.86)} L0 {f(-w*.74)} V{f(w*.04)} L{f(w*.5)} {f(-w*.1)} Z','#363843')
    s+=pa(f'M{f(-w*.5)} {f(-w*.7)} L0 {f(-w*.58)} V{f(-w*.47)} L{f(-w*.5)} {f(-w*.59)} Z','#D9A33F')+pa(f'M{f(w*.5)} {f(-w*.7)} L0 {f(-w*.58)} V{f(-w*.47)} L{f(w*.5)} {f(-w*.59)} Z','#F2C75C')
    s+=pa(f'M{f(w*.17)} {f(-w*.4)} L{f(w*.35)} {f(-w*.443)} V{f(-w*.055)} L{f(w*.17)} {f(-w*.008)} Z','#F2C75C')+pa(f'M{f(w*.205)} {f(-w*.37)} L{f(w*.315)} {f(-w*.396)} V{f(-w*.085)} L{f(w*.205)} {f(-w*.056)} Z','#D9A33F')
    return s+''.join(pa(f'M{f(x*w)} {f(y*w)} l{f(w*.035)} {f(w*.045+q*w)} l{f(-w*.035)} {f(w*.045)} l{f(-w*.035)} {f(-w*.045-q*w)} Z','#F2C75C' if x<0 else '#D9A33F') for x,y,q in ((-.38,-.664,0),(-.25,-.633,0),(-.12,-.602,0),(.12,-.602,0),(.25,-.633,0),(.38,-.664,0)))
def beads(cx,cy,rx,ry,n,r,a0=0,a1=2*math.pi,c=('#3FB39A','#2C9480'),gold=11):
    s=''
    for i in range(n):
        a=a0+(a1-a0)*i/n; x,y=cx+rx*math.sin(a),cy-ry*math.cos(a); q=i%gold==0
        s+=ci(x,y,r*(1.12 if q else 1),'#D9A33F' if q else c[1])+ci(x+r*.12,y-r*.14,r*(.86 if q else .76),'#F5CB62' if q else c[0])+ci(x+r*.32,y-r*.36,r*.2,'#FFFFFF',.8)
    return s
def mat(w,h,a='#2F9E96',b='#57BDB2',e='#F2C75C'): # a prayer mat seen from the front, top at 0,0
    s=''.join(ln(f'M{f(-w*.4+i*w*.1)} {f(y)} v{f(d)}','#F2DDAA',w*.03) for i in range(9) for y,d in ((-h*.005,-h*.045),(h*1.005,h*.045)))
    return s+rr(-w/2,0,w,h,w*.05,a)+rr(-w*.43,h*.05,w*.86,h*.9,w*.04,e)+rr(-w*.39,h*.075,w*.78,h*.85,w*.03,b)+pa(f'M{f(-w*.27)} {f(h*.82)} V{f(h*.44)} C{f(-w*.27)} {f(h*.3)} {f(-w*.06)} {f(h*.27)} 0 {f(h*.17)} C{f(w*.06)} {f(h*.27)} {f(w*.27)} {f(h*.3)} {f(w*.27)} {f(h*.44)} V{f(h*.82)} Z','#FFF3D6')+g(lamp(h*.34),0,h*.24)+rr(-w*.27,h*.7,w*.54,h*.12,0,a)+''.join(star8(x*w,h*.76,w*.045,e) for x in (-.18,0,.18))
# ---- the garden path, 3900 x 900 ----
DOORS=[3900*(.06+.088*k) for k in range(8)]
def curve2(W,H,y,parts,c,o=1): return pa(f'M0 {H} L'+' L'.join(f'{x} {f(y-sum(a*math.sin(2*math.pi*n*x/W+p) for a,n,p in parts))}' for x in range(0,W+1,15))+f' L{W} {H} Z',c,o)
def path():
    W,H=3900,900; q=random.Random(5)
    s='<defs>'+lin('sky',[(0,'#A9DDF3',1),(.55,'#DDF1EE',1),(1,'#FFF4D6',1)])+rad('sun','#FFF6D8',.95,.45)+lin('ray',[(0,'#FFFFFF',.55),(1,'#FFFFFF',0)])+lin('riv',[(0,'#C9EEF8',1),(1,'#7CCBE6',1)])+lin('pathg',[(0,'#FFF2CC',1),(1,'#F3DCA2',1)])+rad('pg','#FFF3C4',.9)+'</defs>'+f'<rect width="{W}" height="620" fill="url(#sky)"/>'
    for x in (406,1430,2280,3081): s+=glow('sun',x,120,560,.8)
    for x,w,d in ((300,120,-190),(760,80,-150),(1330,150,-210),(1800,90,-160),(2360,130,-200),(2880,150,-190),(3330,100,-170),(3760,120,-190)): s+=f'<path d="M{x} -10 h{w} l{d} 500 h{f(-w*1.8)} Z" fill="url(#ray)" opacity=".55"/>'
    for x,y,k,o in ((190,112,.8,.9),(640,160,.55,.8),(980,104,.75,.9),(1560,150,.6,.8),(1960,108,.8,.9),(2540,150,.62,.85),(2830,100,.7,.9),(3420,112,.8,.9),(3770,170,.5,.8)):
        s+=f'<g opacity="{o}">'+g(pa('M-150 30 Q-176 30 -176 4 Q-174 -26 -138 -26 Q-126 -66 -84 -60 Q-58 -108 -2 -100 Q52 -110 72 -58 Q118 -66 130 -24 Q172 -26 174 6 Q174 30 150 30 Z','#FFFFFF')+pa('M-150 30 Q-176 30 -176 4 Q-174 -26 -138 -26 Q-126 -66 -84 -60 Q-104 -20 -60 -14 Q-20 -6 10 -18 Q60 -4 100 6 Q140 0 174 6 Q174 30 150 30 Z','#E4F2F4'),x,y,k)+'</g>'
    for i in range(30): s+=spark(q.uniform(40,W-40),q.uniform(30,300),q.uniform(6,13),'#FFFFFF',.9)
    # far hills with waterfalls, pale so the signs over the doors stay easy to read
    s+=curve2(W,H,430,((54,2,.6),(24,5,2)),'#CFE9DC')
    for x in (1032,2205,2830,3362):
        y=430-54*math.sin(2*math.pi*2*x/W+.6)-24*math.sin(2*math.pi*5*x/W+2); s+=pa(f'M{x-20} {f(y+10)} Q{x} {f(y-4)} {x+20} {f(y+10)} L{x+34} 600 H{x-34} Z','#EAF8FB')+ln(f'M{x-6} {f(y+22)} L{x-12} 590 M{x+8} {f(y+30)} L{x+14} 590','#BFE6F1',6)
    P=((36,3,2.4),(16,7,.4)); s+=curve2(W,H,506,P,'#B9DFBE')
    for i,x in enumerate(range(50,W,118)):
        x+=q.uniform(-26,26); y=506-36*math.sin(2*math.pi*3*x/W+2.4)-16*math.sin(2*math.pi*7*x/W+.4); s+=g([tree(118,'pale'),bush(80,'pale'),tree(98,'sage'),palm(108,.52,'#C2A77F','#AA8D66',('#94C79A','#ABD6AC','#83B98C'))][i%4],x,y+10)
    # the river, winding along the back of the garden
    s+=curve2(W,H,566,((10,4,.3),),'#D9EFC2')+curve2(W,H,590,((9,4,.3),(4,9,1)),'url(#riv)')+''.join(ln(f'M{x} {f(604+(i%3)*9)} q14 -8 30 0 t30 0','#FFFFFF',4.5,.85) for i,x in enumerate(range(60,W,150)))
    s+=curve2(W,H,634,((12,4,1.3),(5,9,0)),'#A9DB92')+curve2(W,H,672,((8,5,.2),),'#97D07F')
    # fruit trees between the doors: their tops show in the gaps between the arches
    F=[('green','#F58F4E'),('lime','#EF6B6B'),('green','#F7CB4D'),('blossom','#FFF3F5')]
    for k,x in enumerate([78]+[a+171.6 for a in DOORS[:-1]]+[2826,3362,3822]):
        c,fr=F[k%4]; s+=el(x,706,96,14,'#7FBE6A',0,.7)+g(tree(390 if 0<k<8 else 340,c,fr),x,706)+(g(bush(150,'lime','#FFFFFF'),x,672)+g(bush(170,'green',('#FFD0DB','#FFF0B8')[k%2]),x,722) if 0<k<8 else '')
    for i,x in enumerate(range(20,W,92)): s+=g([bush(70,'green','#FFD0DB'),bush(58,'lime'),bush(66,'green','#FFF0B8')][i%3],x+q.uniform(-14,14),722)
    # the glowing path the doors stand on
    s+=f'<ellipse cx="{W/2}" cy="776" rx="{W*.75}" ry="96" fill="url(#pg)"/>'+rr(-60,736,W+120,80,38,'#E2C27E')+f'<rect x="-60" y="732" width="{W+120}" height="74" rx="37" fill="url(#pathg)"/>'
    for i in range(44):
        x=i*W/43; s+=el(x+q.uniform(-10,10),754+(i%3)*18,q.uniform(26,38),7.5,('#FFF9E6','#EBCF94','#FFF9E6')[i%3],0,.9)
    # the flower border along the front
    s+=curve2(W,H,836,((7,9,.5),(4,17,0)),'#86C86E')+curve2(W,H,866,((6,11,1.4),),'#74B95F')
    fl=[lambda:flower(74,'#F0788C'),lambda:tulip(70,'#F7A544','#E07F2A'),lambda:flower(66,'#B98AE6'),lambda:tulip(74,'#F28AA6','#D96685'),lambda:flower(78,'#FFFFFF','#F7C04A'),lambda:flower(68,'#6D9BE8')]
    for i,x in enumerate(range(18,W,44)):
        s+=g(tuft(q.uniform(26,40)),x+20,892-(i%3)*10)
        if i%5!=4: s+=g(fl[(i*5+i//6)%6](),x+q.uniform(-8,8),898-(i%2)*18)
    return write('garden-path',s,W,H)
# ---- the doors, 1200 x 1200; the doorway is x 370-830, y 300-1000 and is what the app cuts out ----
DW='M370 1000 V530 A230 230 0 0 1 830 530 V1000 Z'
COL=dict(salah=('#4E9FE0','#3985C8','#7DBDF0'),rayyan=('#35ADA0','#25918A','#66CBBD'),sadaqah=('#F2866F','#DB6B55','#F9AB97'),jihad=('#9579D6','#7A5DBE','#B7A0EA'),hajj=('#A8714A','#8C5A38','#C5906A'),kazimin=('#E87A95','#CF5D7B','#F5A3B6'),ayman=('#EDB53F','#D29A2A','#F9D37C'),dhikr=('#4DA35F','#3A8850','#7CC287'),quiz=('#5B74D2','#445BB8','#8A9DE8'))
G1,G2,G3='#F5CB62','#D9A33F','#FFE9AE'
def around(o): # what stands round the doorway: arch, steps and garden
    s='<defs>'+lin('bg',[(0,'#A9DDF3',1),(.7,'#EAF6EA',1),(1,'#FFF4D6',1)])+rad('gl','#FFF3C4',.95,.5)+rad('in','#FFFFFF',1,.7)+lin('sk',[(0,'#FFE9B8',1),(.6,'#FFF8E2',1),(1,'#E9F7E4',1)])+lin('wt',[(0,'#D8F3FA',1),(1,'#74C6E4',1)])+'</defs><rect width="1200" height="1200" fill="url(#bg)"/>'+glow('gl',600,560,560)
    s+=g(cloud(0,0,1.2),180,170)+g(cloud(0,0,.9),1030,120)+pa('M0 940 Q200 880 420 930 H780 Q1000 880 1200 940 V1200 H0 Z','#B9DFBE')+g(tree(330,'green','#F58F4E'),170,1010)+g(tree(300,'lime','#EF6B6B'),1040,1010)+pa('M0 1000 Q300 960 600 990 Q900 960 1200 1000 V1200 H0 Z','#97D07F')
    s+=pa('M400 1010 H800 L900 1200 H300 Z','#F3DCA2')+rr(300,996,600,34,12,'#FFF6E0')+rr(270,1026,660,34,12,'#F0DFB8')
    return s+pa('M318 1000 V530 A282 282 0 0 1 882 530 V1000 Z','#FFF6E0')+pa('M318 1000 V530 A282 282 0 0 1 600 248 V300 A230 230 0 0 0 370 530 V1000 Z','#F0DFB8')+''.join(g(flower(90,c),x,1130) for x,c in ((90,'#F0788C'),(180,'#B98AE6'),(1010,'#F7A544'),(1110,'#F0788C')))
def leaf(c,m): # the right-hand half of a door, drawn from its middle (x 600) out to its hinge; m is its ornament
    s=ln('M822 330 V990',c[1],0.1)+f'<path d="M618 {f(342)} A188 188 0 0 1 788 530 V676 H618 Z" fill="{c[1]}"/><path d="M630 {f(356)} A176 176 0 0 1 776 530 V664 H630 Z" fill="{c[2]}"/>'
    s+=clip('M630 356 A176 176 0 0 1 776 530 V664 H630 Z',m)
    s+=rr(618,742,170,218,16,c[1])+rr(630,754,146,194,10,c[2])+star8(703,851,58,c[0])+star8(703,851,38,G1)+ci(703,851,13,c[1])+''.join(pa(f'M{x} {y} l{f(30*dx)} 0 l{f(-30*dx)} {f(30*dy)} Z',c[0]) for x,y,dx,dy in ((636,760,1,1),(770,760,-1,1),(636,942,1,-1),(770,942,-1,-1)))
    s+=rr(604,692,226,34,0,G2)+rr(604,692,226,24,0,G1)+''.join(ci(x,704,6.5,G3) for x in (640,680,720,760,800))
    return s+ci(632,709,24,G2)+ci(633,707,18,G1)+f'<circle cx="632" cy="738" r="19" fill="none" stroke="{G2}" stroke-width="8"/>'
def orn(n,c): # the ornament in the arched panel of the right leaf, x 630-776, y 356-664
    b=rr(600,340,200,330,0,c[2])
    if n=='salah': return b+pa('M646 640 V540 C646 500 690 486 703 450 C716 486 760 500 760 540 V640 Z','#FFF3D6')+pa('M660 640 V548 C660 516 694 504 703 478 C712 504 746 516 746 548 V640 Z',c[0])+g(lamp(120),703,500)
    if n=='rayyan': return b+pa('M600 600 q22 -22 44 0 t44 0 t44 0 t44 0 t44 0 V670 H600 Z','#D8F3FA')+pa('M600 630 q22 -18 44 0 t44 0 t44 0 t44 0 t44 0 V670 H600 Z','#8AD3EA')+''.join(g(drop2(),x,y,k) for x,y,k in ((700,470,1.15),(656,552,.62),(748,548,.62)))
    if n=='sadaqah': return b+ln('M703 650 V500','#FFF3D6',11)+''.join(leafp(66,20,'#FFF3D6',a,703,y) for a,y in ((-58,630),(58,630),(-58,574),(58,574)))+heart(703,470,48,'#FFF3D6')+heart(703,468,30,G1)
    if n=='jihad': return b+ci(712,470,38,G1)+''.join(ln(f'M{f(712+54*math.cos(a))} {f(470+54*math.sin(a))} L{f(712+74*math.cos(a))} {f(470+74*math.sin(a))}',G1,9) for a in [i*math.pi/5 for i in range(10)])+pa('M590 670 L660 540 L694 590 L734 500 L800 640 V670 Z','#FFF3D6')+pa('M734 500 L720 580 L748 610 L736 670 H800 V640 Z','#E4D8F4')
    if n=='hajj': return b+rr(600,470,200,44,0,'#2F303A')+rr(600,480,200,24,0,G1)+''.join(pa(f'M{x} 482 l10 10 l-10 10 l-10 -10 Z','#2F303A') for x in range(622,800,27))+star8(703,416,34,G1)+star8(703,416,18,c[1])+star8(703,590,56,'#FFF3D6')+star8(703,590,36,c[0])+star8(703,590,18,G1)
    if n=='kazimin': return b+ln('M640 660 C700 610 650 540 712 500 C740 480 730 440 700 424','#FFF3D6',9)+''.join(leafp(50,17,'#FFF3D6',a,x,y) for a,x,y in ((-60,674,606),(64,676,580),(-52,682,540),(70,706,506),(-40,726,470)))+heart(700,408,28,'#FFF3D6')+heart(742,612,24,'#FFF3D6')+heart(652,476,18,'#FFF3D6')
    if n=='ayman': return b+''.join(pa(f'M600 640 L{f(600+400*math.cos(a-.07))} {f(640-400*math.sin(a-.07))} L{f(600+400*math.cos(a+.07))} {f(640-400*math.sin(a+.07))} Z','#FFF3D6',.85) for a in (.18,.5,.82,1.14,1.46))+ci(600,640,84,'#FFF3D6')+ci(600,640,60,G1)+g(fstar(26,'#FFFFFF','#FFFFFF'),716,470)
    if n=='dhikr': return b+beads(703,350,54,206,15,13,math.pi*.5,math.pi*1.5,('#FFF3D6','#E9D6A6'),7)+ln('M703 566 V600',G1,8)+pa('M688 598 H718 L726 650 H680 Z',G1)+star8(703,430,28,'#FFF3D6')
    return b+g(fstar(34,'#FFF3D6','#FFFFFF'),700,440)+g(fstar(24,G1,G3),736,540)+g(fstar(20,G1,G3),656,560)+g(fstar(26,'#FFF3D6','#FFFFFF'),704,624)
def drop2(): return pa('M0 -56 C22 -14 40 8 40 30 A40 38 0 0 1 -40 30 C-40 8 -22 -14 0 -56 Z','#FFFFFF')+pa('M0 -34 C13 -8 26 10 26 28 A26 25 0 0 1 -26 28 C-26 10 -13 -8 0 -34 Z','#5FBFE2')
def qmark(x,y,h,c): return ln(f'M{f(x-h*.24)} {f(y-h*.22)} C{f(x-h*.24)} {f(y-h*.6)} {f(x+h*.28)} {f(y-h*.6)} {f(x+h*.26)} {f(y-h*.2)} C{f(x+h*.24)} {f(y+h*.02)} {f(x)} {f(y)} {f(x)} {f(y+h*.2)}',c,h*.17)+ci(x,y+h*.45,h*.105,c)
def closed(n):
    c=COL[n]; lf=leaf(c,orn(n,c)); fill=pa(DW,c[0])+clip(DW,rr(370,290,52,720,0,c[1])+rr(778+30,290,30,720,0,c[2],.6))
    s=around(0)+fill+clip(DW,lf+f'<g transform="translate(1200 0) scale(-1 1)">{lf}</g>'+rr(594,290,12,720,0,c[1])+rr(370,972,460,28,0,c[1]))
    if n=='quiz': s+=ci(600,560,86,G2)+ci(600,556,78,G1)+ci(600,556,64,'#FFF6E0')+qmark(600,552,82,'#445BB8')
    s+=ci(600,262,62,G2)+ci(600,258,56,'#FFF6E0')+g(sym(n),555,213,.3)
    return s
def garden_in(): # light, hills and a river inside an open door
    s=rr(360,290,480,720,0,'url(#sk)')+glow('in',600,560,330)+pa('M360 760 Q470 690 600 722 Q730 690 840 760 V1010 H360 Z','#CDEBC4')+pa('M360 806 Q470 752 600 782 Q730 752 840 806 V1010 H360 Z','#A9DB92')
    return s
def river(w0=26,w1=150,y=776): return pa(f'M{600-w0} {y} C{600-w0-30} {y+70} {600+w0} {y+110} {600-w1*.6} 1010 H{600+w1*.9} C{600+w1*.7} {y+120} {600+w0+40} {y+80} {600+w0} {y} Z','url(#wt)')+''.join(ln(f'M{600+a} {y+b} q10 -7 22 0 t22 0','#FFFFFF',5,.9) for a,b in ((-16,64),(6,112),(-44,160),(34,178)))
def flowers_in(): return ''.join(g(flower(h,c),x,y) for x,y,h,c in ((398,996,92,'#F0788C'),(446,1004,72,'#FFFFFF'),(806,996,92,'#F7A544'),(760,1004,72,'#F28AA6')))+''.join(g(tuft(44),x,1002) for x in (420,480,730,786))
def opened(n):
    s=garden_in(); q=''
    if n=='salah': s+=g(tree(230,'green','#F7CB4D'),424,850)+g(tree(230,'green','#F7CB4D'),776,850)+pa('M516 1000 L560 770 H640 L684 1000 Z','#2F9E96')+pa('M532 988 L568 782 H632 L668 988 Z',G1)+pa('M542 980 L574 790 H626 L658 980 Z','#57BDB2')+pa('M556 960 L574 850 C578 826 598 822 600 804 C602 822 622 826 626 850 L644 960 Z','#FFF3D6')+pa('M553 936 H647 L650 960 H550 Z','#2F9E96')+''.join(g(lamp(150),x,y) for x,y in ((490,330),(710,330)))+g(lamp(200),600,306)
    if n=='rayyan': s+=river(30,190,770)+g(palm(330,1.5),452,900)+g(palm(280,1.3),764,884)+pa('M560 470 a84 84 0 1 0 84 -112 a68 68 0 1 1 -84 112 Z',G1)+spark(694,392,18,G1)+spark(520,350,12,G1)+el(600,962,96,20,'#D9A33F')+el(600,954,96,20,G3)+''.join(el(x,y,17,24,'#8E4A2B',r)+el(x+4,y-6,5,9,'#C27A52',r) for x,y,r in ((556,938,60),(592,944,80),(632,942,100),(574,918,70),(612,916,95),(646,926,120)))
    if n=='sadaqah': s+=g(bigtree(470),600,880)+''.join(ci(x,y,17,c)+ci(x+5,y-5,6,'#FFFFFF',.6) for x,y,c in ((452,570,'#EF6B6B'),(520,508,'#F7CB4D'),(600,470,'#EF6B6B'),(690,500,'#F58F4E'),(752,566,'#F7CB4D'),(560,580,'#F58F4E'),(650,572,'#EF6B6B'),(500,622,'#EF6B6B'),(706,622,'#F58F4E')))+g(giftbox(),600,962,.42)+g(basket(),462,972)+g(basket(),738,972)
    if n=='jihad': s+=pa('M360 850 L470 640 L520 700 L618 470 L716 676 L756 616 L840 800 V850 Z','#B7A0EA')+pa('M618 470 L600 610 L640 660 L610 740 L640 850 H840 V800 L756 616 L716 676 Z','#9579D6')+pa('M618 470 L577 566 L600 552 L616 578 L636 548 L662 562 Z','#DDEBFB')+pa('M360 850 Q600 790 840 850 V1010 H360 Z','#A9DB92')+ln('M600 1004 C520 930 700 900 610 850 C540 810 650 780 604 720 C576 684 636 650 618 600','#FFF3D6',26)+g(fstar(44,G2,G1),618,410)+glow('in',618,410,120,.6)+g(fstar(44,G2,G1),618,410)+g(tree(130,'green'),430,900)+g(tree(130,'green'),782,900)
    if n=='hajj': s+=pa('M360 830 Q600 780 840 830 V1010 H360 Z','#FFF8E8')+pa('M360 890 Q600 850 840 890 V1010 H360 Z','#F5E8C8')+el(600,880,170,28,'#E5D2A4')+g(kaaba(250),600,872)+g(palm(250,1.2),412,868)+g(palm(250,1.2),790,868)+spark(600,380,24,G1)+spark(510,440,13,G1)+spark(694,430,15,G1)
    if n=='kazimin': s+=pa('M360 850 Q600 800 840 850 V1010 H360 Z','url(#wt)')+''.join(ln(f'M{x} {y} q12 -8 26 0 t26 0','#FFFFFF',5,.9) for x,y in ((420,900),(700,890),(560,958),(740,960)))+pa('M470 862 Q600 806 730 862 Q600 890 470 862 Z','#97D07F')+ln('M600 850 C596 780 604 740 600 690','#9A6B43',30)+ln('M600 740 L556 690 M600 726 L650 676','#9A6B43',14)+heart(600,570,146,'#F2A0B4')+heart(608,556,112,'#F9BFCD')+heart(620,540,62,'#FFDDE5')+''.join(ci(x,y,8,'#FFFFFF') for x,y in ((520,520),(560,600),(640,620),(690,530),(600,480)))+g(dove(),492,930,.9)+g(dove(),708,930,.9,0,True)+heart(600,884,15,'#F0788C')
    if n=='ayman': s+=pa('M560 776 H640 L760 1010 H440 Z','#FFF3D6')+pa('M560 776 H574 L486 1010 H440 Z','#F3DCA2')+''.join(f'<path d="M600 640 L{f(600+420*math.cos(a-.06))} {f(640-420*math.sin(a-.06))} L{f(600+420*math.cos(a+.06))} {f(640-420*math.sin(a+.06))} Z" fill="#FFFFFF" fill-opacity=".6"/>' for a in [math.pi*i/9 for i in range(10)])+pa(arch(520,520,160,256),G1)+pa(arch(538,540,124,236),'#FFFFFF')+g(fstar(40,G2,G1),600,452)+g(tree(250,'blossom'),428,880)+g(tree(250,'blossom'),774,880)+''.join(g(bush(70,'green','#FFD0DB'),x,y) for x,y in ((478,930),(724,930)))
    if n=='dhikr': s+=river(20,120,790)+''.join(g(palm(h,k),x,y) for x,y,h,k in ((430,850,240,1.15),(776,846,250,1.15),(520,822,160,.8),(690,820,170,.8)))+''.join(g(palm(h,k),x,y) for x,y,h,k in ((452,960,90,.8),(756,964,70,.7)))+beads(600,296,150,210,25,13,math.pi*.5,math.pi*1.5,gold=6)+ln('M600 516 V548',G1,8)+pa('M586 546 H614 L622 598 H578 Z',G1)+ln('M592 552 L588 594 M608 552 L612 594',G2,4)
    if n=='quiz': s+=g(tree(230,'green','#F58F4E'),420,850)+g(tree(230,'lime','#EF6B6B'),780,850)+g(book(),600,930)+glow('in',600,600,190,.9)+g(fstar(64,G2,G1),600,560)+g(fstar(34,G2,G1),500,640,1,-14)+g(fstar(34,G2,G1),700,640,1,14)+spark(520,470,16,G1)+spark(690,460,18,G1)+spark(600,420,12,G1)
    c=COL[n]
    s+=flowers_in() if n not in('rayyan',) else ''
    dr=lambda:pa('M0 0 L56 30 V712 L0 700 Z',c[1])+pa('M10 40 L46 60 V330 L10 322 Z',c[2])+pa('M10 372 L46 382 V670 L10 662 Z',c[2])
    return around(1)+clip(DW,s)+g(dr(),830,300)+g(dr(),370,300,1,0,True)
def giftbox(): # 300 box, middle at 0,0
    return rr(-104,-24,208,140,14,'#EC7088')+rr(-104,-24,66,140,14,'#D4566F')+rr(-122,-66,244,56,14,'#F58FA2')+rr(-122,-66,78,56,14,'#E8748A')+rr(-20,-66,42,182,0,'#F5CB62')+rr(-20,-66,14,182,0,'#D9A33F')+pa('M0 -64 C-30 -128 -104 -132 -96 -92 C-90 -62 -40 -58 0 -64 Z','#F5CB62')+pa('M0 -64 C30 -128 104 -132 96 -92 C90 -62 40 -58 0 -64 Z','#FFDB85')+pa('M-22 -74 C-40 -104 -76 -108 -74 -92 C-72 -80 -46 -74 -22 -74 Z M22 -74 C40 -104 76 -108 74 -92 C72 -80 46 -74 22 -74 Z','#D9A33F')+rr(-19,-84,38,32,12,'#D9A33F')
def basket(): return ''.join(ci(x,y,19,c)+ci(x+5,y-6,6,'#FFFFFF',.6) for x,y,c in ((-28,-50,'#EF6B6B'),(4,-60,'#F7CB4D'),(32,-48,'#F58F4E')))+pa('M-56 -44 H56 L42 14 H-42 Z','#D9A862')+ln('M-52 -26 H52 M-47 -8 H47','#B98443',6)+rr(-62,-52,124,15,7,'#C99250')
def dove(): return pa('M-58 6 L-98 -14 L-92 12 L-104 26 L-60 26 Z','#E4EAF2')+pa('M-66 14 C-52 -22 -6 -34 22 -28 C26 -62 70 -66 76 -36 C80 -14 66 20 36 32 C2 44 -46 40 -66 14 Z','#FFFFFF')+pa('M-46 6 C-34 -26 0 -28 18 -10 C8 18 -26 24 -46 6 Z','#D8E1EC')+pa('M75 -42 L98 -34 L75 -26 Z','#F5B04A')+eye2(56,-40,8)+ci(48,-24,6,'#F9BFCD',.8)
def eye2(x,y,r): return ci(x,y,r,'#1F2A44')+ci(x+r*.3,y-r*.35,r*.34,'#FFFFFF')
def book(): return pa('M0 -60 C-50 -100 -130 -96 -170 -78 V30 C-130 12 -50 8 0 48 Z','#FFFDF4')+pa('M0 -60 C50 -100 130 -96 170 -78 V30 C130 12 50 8 0 48 Z','#F4EAD0')+pa('M-170 -60 L-186 -52 V52 C-130 34 -50 32 0 66 C50 32 130 34 186 52 V-52 L170 -60 V30 C130 12 50 8 0 48 C-50 8 -130 12 -170 30 Z','#5B74D2')+''.join(ln(f'M{-146*d} {y} Q{-80*d} {y-18} {-24*d} {y+14}','#D8C9A0',6) for d in (1,-1) for y in (-54,-28,-2))
# ---- the signs over the doors, 300 x 300 (they show very small, so each is one bold thing) ----
def sym(n):
    if n=='salah': return g(mat(166,248),150,26)
    if n=='rayyan': return pa('M196 26 A128 128 0 1 0 274 196 A104 104 0 0 1 196 26 Z','#F5CB62')+pa('M196 26 A128 128 0 1 0 274 196 A104 104 0 0 1 262 202 A112 112 0 0 1 60 120 A126 126 0 0 1 196 26 Z','#E3AE45')+g(drop2(),222,104,1.2)
    if n=='sadaqah': return g(giftbox(),150,168,1.12)
    if n=='jihad': return ''.join(ln(f'M{f(176+72*math.cos(a))} {f(100+72*math.sin(a))} L{f(176+92*math.cos(a))} {f(100+92*math.sin(a))}','#F5B945',13) for a in [math.pi+i*math.pi/6 for i in range(7)])+ci(176,100,54,'#F9CE5C')+pa('M12 270 L110 96 Q124 74 138 98 L172 158 L196 128 Q206 116 216 130 L290 270 Q292 280 280 280 H22 Q8 280 12 270 Z','#9579D6')+pa('M124 84 Q132 86 138 98 L172 158 L196 128 Q206 116 216 130 L290 270 Q292 280 280 280 H150 L166 226 L128 186 L140 140 Z','#7A5DBE')+pa('M91 129 L110 96 Q124 74 138 98 L156 130 L140 148 L124 130 L108 148 Z','#FFFFFF')
    if n=='hajj': return g(kaaba(240),150,262)
    if n=='kazimin': return heart(118,166,96,'#E87A95')+heart(126,154,66,'#F29BB0')+heart(216,104,68,'#FFFFFF')+heart(216,104,58,'#F9BFCD')+heart(222,96,34,'#FFE3EA')
    if n=='ayman': return pa('M60 284 V150 A90 90 0 0 1 240 150 V284 Z','#D9A33F')+pa('M74 284 V150 A76 76 0 0 1 226 150 V284 Z','#F5CB62')+pa('M92 284 V154 A58 58 0 0 1 208 154 V284 Z','#FFFFFF')+pa('M92 284 V236 Q150 206 208 236 V284 Z','#97D07F')+pa('M136 284 L144 222 H156 L178 284 Z','#F3DCA2')+g(fstar(25,'#D9A33F','#F5CB62'),150,166)+g(bush(76,'green','#FFD0DB'),42,288)+g(bush(76,'green','#FFD0DB'),258,288)
    if n=='dhikr': return beads(150,124,104,100,28,14.5)+ln('M150 230 V252','#D9A33F',9)+ci(150,240,14,'#F5CB62')+pa('M136 250 H164 L174 292 H126 Z','#F5CB62')+ln('M143 256 L138 288 M157 256 L162 288','#D9A33F',5)
    return ci(150,150,134,'#D9A33F')+ci(150,146,126,'#F5CB62')+ci(150,146,104,'#FFF6E0')+qmark(150,140,138,'#5B74D2')
# ---- the ninth arch, 600 x 840, its foot at y 820 ----
def finale():
    s='<defs>'+rad('fg','#FFF0B8',.95,.55)+rad('fi','#FFFFFF',1,.75)+lin('fs',[(0,'#FFE7AE',1),(.6,'#FFFBEC',1),(1,'#DFF3D6',1)])+lin('fw',[(0,'#E3F7FB',1),(1,'#7CCBE6',1)])+'</defs>'+f'<ellipse cx="300" cy="420" rx="300" ry="420" fill="url(#fg)"/>'
    O='M40 820 V322 A260 260 0 0 1 560 322 V820 Z'; I='M104 820 V322 A196 196 0 0 1 496 322 V820 Z'
    s+=pa(O,'#F5CB62')+clip(O,pa('M40 820 V322 A260 260 0 0 1 300 62 V126 A196 196 0 0 0 104 322 V820 Z','#DDA942'))
    s+=ln('M58 820 V322 A242 242 0 0 1 542 322 V820','#FFE9AE',7)+ln('M88 820 V322 A212 212 0 0 1 512 322 V820','#C98F2E',6)
    for i in range(13):
        a=math.pi*(1+i/12); 
        if i!=6: s+=star8(300+227*math.cos(a),322+227*math.sin(a),17,('#FFFFFF','#5FC2B4','#F2869C')[i%3])
    for y in range(392,600,62): s+=''.join(star8(x,y,17,('#5FC2B4','#FFFFFF','#F2869C')[(y//62)%3]) for x in (73,527))
    s+=pa(I,'url(#fs)')
    inn=f'<circle cx="300" cy="420" r="300" fill="url(#fi)"/>'+''.join(f'<path d="M300 470 L{f(300+460*math.cos(a-.05))} {f(470-460*math.sin(a-.05))} L{f(300+460*math.cos(a+.05))} {f(470-460*math.sin(a+.05))} Z" fill="#FFE9AE" fill-opacity=".6"/>' for a in [math.pi*(i+.5)/10 for i in range(10)])
    inn+=pa('M100 640 Q200 580 300 606 Q400 580 500 640 V830 H100 Z','#CDEBC4')+pa('M100 676 Q200 632 300 656 Q400 632 500 676 V830 H100 Z','#A9DB92')+pa('M284 650 C250 710 320 740 210 830 H420 C400 750 350 710 316 650 Z','url(#fw)')+''.join(ln(f'M{x} {y} q9 -7 20 0 t20 0','#FFFFFF',4.5,.9) for x,y in ((286,700),(276,746),(300,790)))+g(tree(230,'green','#F58F4E'),166,726)+g(tree(230,'blossom','#FFFFFF'),434,726)+''.join(g(flower(66,c),x,818) for x,c in ((128,'#F0788C'),(176,'#FFFFFF'),(436,'#B98AE6'),(476,'#F7A544')))+''.join(spark(x,y,r,'#F5CB62') for x,y,r in ((220,300,13),(384,280,16),(300,220,12),(180,420,10),(420,410,11)))
    s+=clip(I,inn)
    for x,y,rot in ((52,770,0),(46,700,20),(58,640,-10),(548,770,0),(554,700,-20),(542,640,10)): s+=el(x,y,28,19,'#5FA55A',rot)+el(x+8,y-12,20,14,'#7ABF6B',rot)
    for x,y,c in ((44,784,'#F0788C'),(62,724,'#FFFFFF'),(42,668,'#F0788C'),(556,784,'#F0788C'),(538,724,'#FFFFFF'),(558,668,'#F0788C')): s+=''.join(ci(x+9*math.cos(i*1.2566),y+9*math.sin(i*1.2566),7.5,c) for i in range(5))+ci(x,y,5.5,'#F7C04A')
    return s+rr(16,806,180,26,10,'#FFF6E0')+rr(404,806,180,26,10,'#FFF6E0')+ci(300,96,52,'#D9A33F')+ci(300,93,45,'#FFF6E0')+g(fstar(27,'#D9A33F','#F5CB62'),300,94)
def deed(): return spark(166,34,17,'#FFE9AE')+spark(28,60,12,'#FFE9AE')+g(fstar(74,'#E3A836','#FFD166'),100,106)+el(118,72,8,15,'#FFF3CF',36)
# ---- the wudu steps, 400 x 400, clear behind: only the part being washed, never a whole person ----
SK,SD,SL='#F2C6A0','#DEA67C','#FBDDC2'; HR,HL='#6E4A33','#8A6146'
def wd(x,y,k,rot=0): return g(pa('M0 -26 C10 -7 19 4 19 14 A19 18 0 0 1 -19 14 C-19 4 -10 -7 0 -26 Z','#58B4E4')+el(6,12,3.6,7,'#D9F1FC',-14),x,y,k,rot)
def pour(x,y0,y1,w=34): return pa(f'M{x-w/2} {y0} C{x-w/2} {(y0+y1)/2} {x-w*.7} {y1-20} {x-w*.9} {y1} H{x+w*.9} C{x+w*.7} {y1-20} {x+w/2} {(y0+y1)/2} {x+w/2} {y0} Z','#8FD0F2')+ln(f'M{x+w*.12} {y0+8} V{y1-14}','#FFFFFF',5,.85)
def tap(x,y): return rr(x-96,y-34,84,26,10,'#B9C6D4')+pa(f'M{x-40} {y-40} H{x-4} Q{x+26} {y-40} {x+26} {y-10} V{y+12} H{x-20} V{y-4} H{x-40} Z','#CDD8E3')+rr(x-26,y+6,58,14,6,'#9FB0C1')+rr(x-32,y-62,14,24,4,'#9FB0C1')+rr(x-52,y-74,54,16,8,'#E8748A')
def w_hands(): # two hands, open under the tap
    h=pa('M200 338 C150 344 96 322 76 280 C58 262 36 236 48 222 C62 210 84 236 96 246 C90 214 82 176 98 170 C114 166 122 204 128 232 C126 198 124 158 142 156 C158 156 160 196 162 230 C164 202 168 172 182 174 C196 178 194 214 194 240 L200 262 Z',SK)+pa('M200 338 C150 344 96 322 76 280 C110 306 160 312 200 300 Z',SD)+ln('M128 236 L130 252 M162 236 L162 252',SD,5)+rr(120,318,80,62,20,SK)+rr(120,350,80,30,10,'#6D9BE8')
    return pour(200,96,250,40)+g(tap(214,72),12,12,.94)+h+g(h,400,0,1,0,True)+el(200,266,54,15,'#8FD0F2')+el(200,262,38,8,'#D9F1FC')+wd(64,150,.8)+wd(336,150,.8)+wd(112,110,.6)+wd(292,108,.6)
def w_mouth(): 
    s=pa('M92 196 C122 156 172 150 200 170 C228 150 278 156 308 196 C278 258 236 280 200 280 C164 280 122 258 92 196 Z','#E8748A')+pa('M112 198 C152 186 248 186 288 198 C262 232 232 240 200 240 C168 240 138 232 112 198 Z','#8E3247')+pa('M124 198 C160 189 240 189 276 198 C262 214 236 216 200 216 C164 216 138 214 124 198 Z','#FFFFFF')+pa('M92 196 C122 156 172 150 200 170 C228 150 278 156 308 196 C270 178 236 180 200 188 C164 180 130 178 92 196 Z','#F08C9E')+el(214,260,34,7,'#F9B3C0')
    return s+wd(120,110,.95)+wd(200,84,1.25)+wd(280,110,.95)+wd(150,322,.85)+wd(204,348,1.05)+wd(256,320,.8)+wd(62,250,.7)+wd(340,250,.7)
def w_nose():
    s=pa('M150 64 C170 58 206 62 214 84 C222 130 250 176 280 214 C306 246 300 286 266 292 C250 296 238 288 226 294 C200 308 160 306 146 282 C134 262 142 180 146 130 Z',SK)+pa('M150 64 C160 60 170 60 180 62 C168 130 166 220 180 300 C164 298 152 292 146 282 C134 262 142 180 146 130 Z',SD)+el(222,274,19,11,'#B87A54',-14)+ln('M262 232 C278 240 284 256 278 270',SD,7)+el(252,206,10,22,SL,-38)
    return s+wd(306,150,1.0,20)+wd(338,206,1.2,10)+wd(322,274,.9)+wd(222,346,1.0)+wd(272,336,.75)+wd(104,120,.75)+wd(92,220,.85)
def w_face(): # no features on it
    s=el(88,206,22,34,SD)+el(312,206,22,34,SK)+el(312,208,10,19,SD)+pa('M98 170 C98 90 302 90 302 170 C304 270 264 340 200 340 C136 340 96 270 98 170 Z',SK)+pa('M98 170 C98 130 130 108 168 104 C130 170 140 290 200 340 C136 340 96 270 98 170 Z',SD,.55)+pa('M92 176 C84 88 142 50 206 52 C268 54 318 96 308 176 C300 150 284 134 262 128 C214 144 156 138 124 126 C104 138 98 154 92 176 Z',HR)+pa('M206 52 C268 54 318 96 308 176 C300 150 284 134 262 128 C254 100 236 72 206 52 Z',HL)
    return s+pa('M122 128 C160 140 220 144 262 129 C276 133 288 142 296 158 C292 176 286 186 280 172 C276 162 268 164 266 178 C262 214 246 214 244 184 C242 166 232 166 230 186 C228 250 204 250 202 190 C200 168 190 170 188 186 C184 222 168 220 166 184 C164 166 154 168 152 182 C148 206 134 204 132 178 C130 162 120 164 114 176 C108 168 110 142 122 128 Z','#8FD0F2')+ln('M140 150 Q196 162 256 148','#FFFFFF',6,.85)+wd(46,120,1.0)+wd(354,120,1.0)+wd(40,268,.9)+wd(360,268,.9)+wd(150,372,.7)+wd(252,370,.7)
def w_arms(): 
    s=pa('M44 214 C40 176 74 160 110 166 L268 184 C284 166 306 160 322 166 C332 160 350 164 352 178 C368 180 374 196 368 208 C376 222 368 238 354 240 C350 254 332 260 318 254 C300 262 284 258 270 246 L112 272 C74 278 48 250 44 214 Z',SK)+pa('M44 214 C60 240 100 246 130 240 L270 220 C296 230 330 236 368 208 C376 222 368 238 354 240 C350 254 332 260 318 254 C300 262 284 258 270 246 L112 272 C74 278 48 250 44 214 Z',SD,.75)+ln('M322 190 H348 M326 210 H356 M322 230 H344',SD,6)+el(78,206,15,11,SL)
    return pour(150,70,176,40)+pour(236,70,190,34)+s+pa('M112 172 q38 -16 76 6 l70 8 q-10 16 -40 14 q-70 2 -106 -28 Z','#8FD0F2',.9)+ln('M130 182 q30 -6 54 6','#FFFFFF',6,.85)+wd(92,110,.9)+wd(300,116,.9)+wd(112,314,1.0)+wd(178,322,1.2)+wd(246,304,.95)+wd(50,150,.6)
def w_head(): # the top of a head, from behind: hair and both ears
    s=rr(158,268,84,86,20,SK)+rr(158,268,30,86,14,SD)+el(82,216,25,37,SK)+el(80,218,12,21,SD)+el(318,216,25,37,SK)+el(320,218,12,21,SD)+pa('M92 220 C80 110 140 62 200 62 C260 62 320 110 308 220 C304 276 256 300 200 300 C144 300 96 276 92 220 Z',HR)+pa('M200 62 C260 62 320 110 308 220 C304 276 256 300 200 300 C268 250 270 130 200 62 Z',HL)
    return s+ln('M126 158 C146 106 254 106 274 158','#8FD0F2',20)+ln('M130 206 C156 160 244 160 270 206','#8FD0F2',16)+ln('M150 142 C170 118 200 112 224 116','#FFFFFF',6,.85)+wd(60,110,1.0)+wd(340,110,1.0)+wd(116,54,.8)+wd(284,54,.8)+wd(42,278,.8)+wd(358,278,.8)
def w_feet():
    s=pa('M108 90 H198 C194 150 200 190 226 214 C262 236 322 244 346 266 C362 286 350 310 324 312 H122 C92 312 84 284 92 256 C104 210 110 150 108 90 Z',SK)+pa('M108 90 H138 C134 160 124 230 134 312 H122 C92 312 84 284 92 256 C104 210 110 150 108 90 Z',SD,.8)+''.join(ci(x,y,r,SK)+ln(f'M{x-r*.9} {y-r*.7} Q{x-r*1.2} {y+r*.2} {x-r*.6} {y+r*.8}',SD,4) for x,y,r in ((352,288,16),(326,274,13),(304,264,11)))+el(150,236,13,10,SL)+rr(98,74,110,34,12,'#6D9BE8')
    return pour(262,60,226,42)+s+pa('M206 226 Q262 214 318 250 Q288 262 246 252 Q214 246 206 226 Z','#8FD0F2',.92)+ln('M232 232 q26 -2 48 12','#FFFFFF',6,.85)+wd(324,130,1.0)+wd(352,192,.85)+wd(60,190,.85)+wd(56,270,.7)+ln('M96 344 q20 -14 40 0 t40 0 t40 0 t40 0 t40 0 t40 0','#8FD0F2',12)
def w_intention(): return '<defs>'+rad('ig','#FFE9A6',.95,.5)+'</defs>'+glow('ig',200,200,196)+heart(200,206,118,'#E8748A')+heart(208,192,84,'#F29BB0')+el(256,150,14,28,'#FFE3EA',-38)+g(fstar(34,'#E3AE45','#FFE08A'),200,196)+spark(330,86,30,'#F5CB62')+spark(70,110,20,'#F5CB62')+spark(330,300,20,'#F5CB62')+spark(84,306,14,'#F5CB62')
if __name__=='__main__':
    path()
    for n in COL: write(f'gate-{n}',closed(n),1200,1200); write(f'gate-{n}-open',opened(n),1200,1200); write(f'symbols/{n}',sym(n),300,300)
    write('finale-arch',finale(),600,840); write('deed-star',deed(),200,200)
    for n,fn in dict(intention=w_intention,hands=w_hands,mouth=w_mouth,nose=w_nose,face=w_face,arms=w_arms,head=w_head,feet=w_feet).items(): write(f'wudu/{n}',fn(),400,400)
