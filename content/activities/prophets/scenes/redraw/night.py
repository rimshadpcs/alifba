# Draws the 22 Night sky pictures as SVGs in new/svg/ (sizes in SIZE). No people; animals have faces, objects never.
from kit import *
from gates import lin,rad,glow,spark,fstar
SIZE={}
def W(n,s,w,h): SIZE[n]=(w,h); write(n,s,w,h)
def D(s): return f'<defs>{s}</defs>'
def blur(i,b): return f'<filter id="{i}" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="{b}"/></filter>'
def fg(i,s,o=1): return f'<g filter="url(#{i})" opacity="{o}">{s}</g>'
def cres(x,y,r,c): return pa(f'M{f(x+r*.35)} {f(y-r*.94)} A{f(r)} {f(r)} 0 1 0 {f(x+r*.94)} {f(y+r*.35)} A{f(r*.8)} {f(r*.8)} 0 1 1 {f(x+r*.35)} {f(y-r*.94)} Z',c)

# ---- camels: facing right, feet at 0,0, about 150 high, -62 to 122 across
CA=('#E0AE74','#C48E56','#F2CB98','#A87443')
def chead(x,y): # its head, the end of the neck at x,y
    a,b,l,d=CA
    return el(x-1,y-15,5,9,b,-28)+el(x+13,y-4,21,14,a,6)+el(x+28,y+1,13,10.5,l,6)+ci(x+12,y-8,3.6,'#3A2A22')+ci(x+13.2,y-9.3,1.2,'#FFFFFF')+el(x+35,y-3,1.7,2.3,d,20)+ln(f'M{x+23} {y+6} Q{x+30} {y+9} {x+36} {y+4}',d,2)
def cloth(c,d,t='#FFE3A6'): # a saddle cloth over the hump, with rolled bundles
    return pa('M-40 -101 Q-34 -138 -4 -138 Q26 -138 32 -101 L29 -72 Q-4 -62 -37 -72 Z',c)+pa('M-40 -101 Q-34 -138 -4 -138 Q-22 -128 -22 -100 L-20 -69 L-37 -72 Z',d)+ln('M-37 -76 Q-4 -66 29 -76',t,5)+''.join(ci(x,y,3.4,t) for x,y in ((-26,-90),(-9,-87),(8,-88),(22,-92)))
def camel(c='#D9604F',d='#B7473C',roll='#5B9BB0',rolld='#467E92'):
    a,b,l,dk=CA; s=''
    for x,x2 in ((-30,-34),(38,42)): s+=ln(f'M{x} -62 L{x2} -34 L{x2-1} -6',b,14)+rr(x2-10,-9,20,9,4.5,dk)
    s+=ln('M-56 -82 Q-70 -70 -66 -50',b,5)+el(-66,-46,5,8,dk)
    s+=ln('M40 -80 C74 -66 74 -98 78 -126',b,27)+ln('M40 -84 C72 -72 72 -100 79 -128',a,23)
    s+=el(-2,-78,60,31,b)+el(0,-82,60,29,a)+el(-4,-104,31,28,a)
    for x,x2 in ((-46,-48),(24,27)): s+=ln(f'M{x} -66 L{x2} -36 L{x2} -6',a,16)+rr(x2-11,-10,22,10,5,dk)
    s+=cloth(c,d)+rr(-31,-150,54,20,10,roll)+rr(-31,-142,54,12,6,rolld)+ln('M-16 -149 V-132 M8 -149 V-132','#FFE3A6',4)
    return s+chead(79,-134)
def camel_down(): # resting, its feet folded under it; the ground at 0
    a,b,l,dk=CA
    return ln('M42 -30 C74 -18 72 -50 78 -78',b,27)+ln('M42 -33 C72 -24 71 -52 79 -80',a,23)+el(-2,-28,62,28,b)+el(0,-32,61,27,a)+el(-6,-54,31,27,a)+el(30,-8,30,9,l)+el(-34,-8,28,9,l)+pa('M-37 -58 Q-30 -84 -6 -84 Q18 -84 25 -58 L22 -34 Q-6 -25 -33 -34 Z','#7A6BC4')+pa('M-37 -58 Q-30 -84 -6 -84 Q-22 -74 -21 -56 L-19 -30 L-33 -34 Z','#6153A8')+ln('M-33 -38 Q-6 -29 22 -38','#FFE3A6',5)+chead(79,-86)

# ---- the camp and the ship
def tentn(w,c,d,e): # a lit tent; its foot in the middle at 0,0
    h=w*.62
    s=ln(f'M0 {f(-h)} V{f(-h*1.15)}','#8A6A52',w*.024)+pa(f'M2 {f(-h*1.16)} L{f(w*.13)} {f(-h*1.09)} L2 {f(-h*1.02)} Z','#F2C75C')
    s+=pa(f'M0 {f(-h)} Q{f(w*.16)} {f(-h*.4)} {f(w*.5)} 0 H{f(-w*.5)} Q{f(-w*.16)} {f(-h*.4)} 0 {f(-h)} Z',c)
    s+=pa(f'M0 {f(-h)} Q{f(-w*.16)} {f(-h*.4)} {f(-w*.5)} 0 H{f(-w*.3)} Q{f(-w*.1)} {f(-h*.44)} 0 {f(-h)} Z',d)
    s+=pa(f'M0 {f(-h)} Q{f(w*.09)} {f(-h*.44)} {f(w*.26)} 0 H{f(w*.36)} Q{f(w*.12)} {f(-h*.42)} 0 {f(-h)} Z',e)
    return s+pa(f'M0 {f(-h*.72)} Q{f(w*.04)} {f(-h*.3)} {f(w*.15)} 0 H{f(-w*.15)} Q{f(-w*.04)} {f(-h*.3)} 0 {f(-h*.72)} Z','#FFD98A')+pa(f'M0 {f(-h*.72)} Q{f(-w*.04)} {f(-h*.3)} {f(-w*.15)} 0 H{f(-w*.05)} Q{f(-w*.01)} {f(-h*.3)} 0 {f(-h*.72)} Z','#F0B55E')
def fire(k=1): return g(ln('M-22 -3 L20 -10 M22 -3 L-20 -10','#7A4E36',9)+pa('M-19 -10 C-24 -32 -8 -36 -6 -56 C8 -48 10 -38 11 -30 C15 -34 15 -38 15 -41 C24 -28 24 -16 17 -10 Z','#FF8B3D')+pa('M-9 -10 C-12 -22 -3 -26 -1 -38 C8 -30 13 -20 8 -10 Z','#FFD45E'),0,0,k)
def camp(glowid,y=-24,R=116): return glow(glowid,-8,y,R)+g(tentn(118,'#4FA3A0','#3A8583','#F7D9A8'),12,-20,.9)+g(tentn(146,'#D9705E','#B65248','#F7D9A8'),-82,-6)+g(camel_down(),66,2,.7)+g(fire(),-10,8,.72)
def ship(): # a dhow; the water line at 0,0, about 220 wide
    s=ln('M-6 -30 V-206','#8A5B3C',8)+ln('M-86 -92 L64 -220','#A06C48',7)
    s+=pa('M-82 -88 L62 -212 C92 -150 92 -100 76 -54 C20 -40 -40 -52 -82 -88 Z','#FBF3E2')+pa('M-82 -88 L62 -212 C70 -194 76 -178 80 -162 L-46 -66 C-60 -72 -72 -79 -82 -88 Z','#E9DCC4')
    s+=pa('M86 -128 C88 -108 86 -88 81 -70 L-8 -48 C-20 -50 -30 -54 -40 -60 Z','#E8785F')
    s+=pa('M-112 -44 Q-104 -2 -66 8 H62 Q100 -4 122 -58 Q80 -34 0 -32 Q-70 -32 -112 -44 Z','#A9683F')+pa('M-108 -30 Q-98 0 -66 8 H62 Q86 0 104 -26 Q60 -8 0 -8 Q-70 -10 -108 -30 Z','#87502F')
    s+=ln('M-110 -41 Q-60 -27 0 -27 Q80 -28 119 -54','#F2C75C',6)
    return s+ln('M-94 -40 V-74','#8A5B3C',5)+rr(-104,-96,20,24,6,'#F2C75C')+rr(-99,-91,10,14,4,'#FFF6D0')

# ---- the town, lights on or off: one drawing, two sets of colours
def town(on):
    A,B,C,Dk,R=('#5A62AE','#4A5199','#6C74C2','#3B4283','#8088D2') if on else ('#434A8A','#383E78','#4E5698','#2D3266','#5C64A8')
    win='#FFD77F' if on else '#262B58'; warm='#FFEFC0' if on else '#2C3264'; G=('#2F6B74','#3C808A') if on else ('#28505F','#30606E')
    glows=[];o=''
    def w(x,y,ww=16,h=26):
        glows.append(ci(x,y-h/2,h*.95,'#FFC75E',.5)); return pa(arch(x-ww/2,y-h,ww,h),win)+(pa(arch(x-ww/2+3,y-h+4,ww*.4,h-4),warm) if on else '')
    def door(x,y,ww=22,h=36): glows.append(ci(x,y-h/2,h*.8,'#FFC75E',.35)); return pa(arch(x-ww/2,y-h,ww,h),win if on else '#262B58')+rr(x-1.2,y-h+6,2.4,h-6,1,Dk)
    def house(x,wd,h,c,d,cols,rows,dome=0,dr=False):
        s=rr(x,324-h,wd,h+6,5,c)+pa(rect(x,324-h+4,wd*.16,h),d)+rr(x-4,324-h-4,wd+8,11,4,R)
        s+=''.join(rr(x+2+i*(wd-14)/3,324-h-12,10,12,3,R) for i in range(4)) if not dome else ''
        if dome: s=pa(f'M{f(x+wd/2-dome)} {324-h} C{f(x+wd/2-dome*1.1)} {f(324-h-dome*.85)} {f(x+wd/2-dome*.35)} {f(324-h-dome)} {f(x+wd/2)} {f(324-h-dome*1.3)} C{f(x+wd/2+dome*.35)} {f(324-h-dome)} {f(x+wd/2+dome*1.1)} {f(324-h-dome*.85)} {f(x+wd/2+dome)} {324-h} Z',C)+pa(f'M{f(x+wd/2-dome)} {324-h} C{f(x+wd/2-dome*1.1)} {f(324-h-dome*.85)} {f(x+wd/2-dome*.35)} {f(324-h-dome)} {f(x+wd/2)} {f(324-h-dome*1.3)} C{f(x+wd/2-dome*.35)} {f(324-h-dome*.8)} {f(x+wd/2-dome*.55)} {f(324-h-dome*.5)} {f(x+wd/2-dome*.5)} {324-h} Z',A)+s
        for r in range(rows):
            for wx in (cols if type(cols) is tuple else [x+wd*.12+(wd*.84)*(k+.5)/cols for k in range(cols)]): s+=w(wx,324-h+(38 if type(cols) is tuple else 48)+r*46)
        return s+(door(x+wd*.54,324) if dr else '')
    back=house(66,96,158,B,Dk,(92,118),1)+house(228,88,186,B,Dk,(262,292),1)+house(640,92,190,B,Dk,(674,706),1,30)+house(806,92,152,B,Dk,(872,),1)
    P=(('#6B5A72','#54465E') if on else ('#4A4258','#3B344A'))
    palms=g(palm(150,.62,P[0],P[1],(G[0],G[1],G[0])),212,324)+g(palm(132,.56,P[0],P[1],(G[0],G[1],G[0])),786,324)
    # the mosque: a big dome, a hall and a tall minaret
    m=pa('M404 176 C392 104 446 96 486 58 C526 96 580 104 568 176 Z',C)+pa('M404 176 C392 104 446 96 486 58 C462 96 436 120 440 176 Z',A)+ln('M486 60 V44',R,5)+cres(486,33,11,'#FFD77F' if on else R)
    m+=rr(388,172,196,158,6,A)+pa(rect(388,176,28,154),B)+rr(380,166,212,14,6,R)+pa(arch(452,212,68,112),B)+door(486,324,48,92)+''.join(w(x,276,20,42) for x in (424,548))+''.join(w(x,204,11,17) for x in (424,455,517,548))
    m+=rr(596,96,34,234,4,C)+pa(rect(596,98,10,230),A)+rr(588,88,50,12,5,R)+rr(600,56,26,34,3,C)+pa('M597 58 C595 38 607 34 613 18 C619 34 631 38 629 58 Z',R)+rr(588,176,50,9,4,R)+w(615,84,10,18)+w(615,146,11,22)+w(615,232,11,22)
    front=house(18,118,98,A,B,3,1)+house(142,106,124,A,B,2,1,34,True)+house(262,122,104,A,B,3,1,0)+house(640,120,112,A,B,(662,690,718),1)+house(738,112,132,A,B,2,1,36,True)+house(852,104,96,A,B,3,1)
    bush=''.join(el(x,326,r,r*.62,G[i%2]) for i,(x,r) in enumerate(((24,22),(50,26),(134,20),(258,24),(378,26),(402,18),(590,22),(640,24),(730,20),(846,24),(938,28),(954,16))))
    body=back+palms+m+front+bush
    return D(blur('tb',9))+(fg('tb',''.join(glows),.5) if 0 else '')+back+palms+m+front+(fg('tb',''.join(glows),.55) if on else '')+bush

# ---- skies and land
def stars(w,h,n,seed,lo=1,hi=2.4,big=0,y0=0,fade=None):
    r=random.Random(seed); s=''
    for i in range(n):
        x,y=r.uniform(4,w-4),y0+r.random()**1.15*(h-y0); o=r.uniform(.35,.9)
        s+=ci(x,y,r.uniform(lo,hi),r.choice(('#FFFFFF','#DCE4FF','#FFF0CF')),round(o,2))
    for i in range(big): s+=spark(r.uniform(20,w-20),y0+r.random()*(h-y0)*.85,r.uniform(7,12),r.choice(('#FFFFFF','#FFF3D2','#D6E2FF')),.85)
    return s
def ridge(W_,H,y,parts,c,x0=0,x1=None,step=24,sink=0):
    x1=W_ if x1 is None else x1
    return pa(f'M{x0} {H} L'+' L'.join(f'{f(x)} {f(y-sum(a*math.sin(x/n+p) for a,n,p in parts)+(max(0,(x-(x1-900))/900)**2*sink))}' for x in range(int(x0),int(x1)+step,step))+f' V{H} Z',c)
def dunes(x,y,w,h,c,l): # one dune: its sunny side to the right, a curved crest
    return pa(f'M{f(x-w*.62)} {f(y)} C{f(x-w*.3)} {f(y-h*.1)} {f(x-w*.16)} {f(y-h)} {f(x)} {f(y-h)} C{f(x+w*.2)} {f(y-h)} {f(x+w*.36)} {f(y-h*.12)} {f(x+w*.66)} {f(y)} V{f(y+34)} H{f(x-w*.62)} Z',c)+pa(f'M{f(x)} {f(y-h)} C{f(x+w*.2)} {f(y-h)} {f(x+w*.36)} {f(y-h*.12)} {f(x+w*.66)} {f(y)} V{f(y+34)} H{f(x+w*.3)} C{f(x+w*.02)} {f(y-h*.16)} {f(x+w*.2)} {f(y-h*.52)} {f(x)} {f(y-h)} Z',l)
def panorama():
    WW,H=5760,1080
    s=D(lin('sk',((0,'#0B1238',1),(.3,'#172157',1),(.55,'#2A377C',1),(.72,'#4C5AA4',1),(1,'#4C5AA4',1)))+rad('hz','#8E8FD6',.55,.2)+rad('fr','#FFB25C',.6,.2)+blur('b1',80)+blur('b2',5)+lin('se',((0,'#4C63AE',1),(1,'#22306F',1))))
    s+=rr(0,0,WW,H,0,'url(#sk)')
    s+=fg('b1',''.join(el(x,y,rx,ry,c,-9) for x,y,rx,ry,c in ((500,330,1100,70,'#5B55B4'),(2000,230,1100,80,'#4A52B0'),(3500,340,1100,70,'#6256B2'),(5000,240,1100,76,'#4656B4'))),.32)
    s+=stars(WW,730,430,5,1,2.5,26,8)
    s+=''.join(f'<ellipse cx="{x}" cy="790" rx="900" ry="170" fill="url(#hz)"/>' for x in (700,2880,5000))
    # far mountains, then the desert on the left
    s+=ridge(WW,H,742,((26,210,.4),(14,83,1.2),(7,37,.2)),'#424E96',0,4180,24,70)
    s+=ridge(WW,H,770,((20,300,2.1),(10,120,.5)),'#38427F',0,4180,24,40)
    for x,y,w,h,c,l in ((240,850,1100,110,'#4F4A8C','#625CA2'),(1180,860,1200,130,'#4F4A8C','#625CA2'),(1960,870,900,80,'#4F4A8C','#625CA2')): s+=dunes(x,y,w,h,c,l)
    s+=ridge(WW,H,846,((16,330,.3),(6,140,1)),'#5D5596',0,2400)
    # the middle: soft night meadows, empty where the town stands (x 2394 to 3366)
    s+=ridge(WW,H,820,((14,420,1.7),(5,160,.5)),'#355F7E',2060,4300) if 0 else pa('M1840 1080 C1960 900 2160 806 2460 800 C2800 792 3300 796 3600 802 C3900 808 4100 860 4300 1080 Z','#355F7E')
    s+=pa('M1960 1080 C2040 930 2200 842 2420 838 H3420 C3700 846 3900 880 4180 990 L4260 1080 Z','#2F5674')
    s+=dunes(1500,1000,1500,120,'#6E629F','#8375B0')+dunes(420,1010,1300,110,'#6E629F','#8375B0')
    s+=ridge(WW,H,980,((18,360,2.6),(7,130,.7)),'#7F70A8',0,2300)
    s+=pa('M1700 1080 C1980 960 2300 900 2880 900 C3500 900 3900 950 4300 1080 Z','#3A6884')
    s+=pa('M2790 1080 C2830 1000 2850 940 2866 862 H2894 C2914 940 2960 1000 3040 1080 Z','#8E86B8')+pa('M2790 1080 C2830 1000 2850 940 2866 862 H2874 C2868 940 2862 1000 2850 1080 Z','#7B73A8')
    T=('#2E6B78','#3F8490','#275A68')
    for x,y,h,k in ((2130,900,190,.86),(2210,914,150,.72),(3560,896,200,.9),(3650,912,160,.74)): s+=el(x+6,y+2,46*k,8,'#28496A',0,.6)+g(palm(h,k,'#7A6684','#5E4E6C',T),x,y)
    for x,y,w in ((2300,940,70),(2480,980,90),(3300,970,84),(3480,1010,110),(3760,960,76),(2620,1030,70),(3140,1034,80)): s+=el(x,y,w*.5,w*.3,T[2])+el(x+w*.2,y-w*.1,w*.34,w*.24,T[0])+el(x-w*.12,y-w*.16,w*.26,w*.2,T[1])
    # the sea on the right, with a sandy shore
    sea='M4030 1080 C4120 960 4060 880 4190 778 H5760 V1080 Z'
    s+=pa('M3820 1080 C3960 960 3920 880 4100 800 Q4150 780 4260 778 V1080 Z','#8E7FAE')+pa('M3940 1080 C4060 960 4000 880 4140 790 L4300 778 V1080 Z','#A494BC')
    s+=pa(sea,'url(#se)')+rr(4186,776,1574,4,2,'#8FA2E0',.7)
    s+=pa('M5330 778 Q5400 742 5480 750 Q5530 720 5600 744 Q5680 752 5760 736 V778 Z','#3C4890')
    r=random.Random(4)
    for i in range(64):
        y=790+(i/64)**1.3*270; x=r.uniform(4250+(y-780)*.1,5740); L=16+(y-780)*.26*r.uniform(.6,1.3)
        s+=ln(f'M{f(x-L)} {f(y)} H{f(min(x+L,5750))}','#8FA6E6',2+(y-780)*.011,round(r.uniform(.25,.6),2))
    s+=el(4953,886,150,16,'#1C2A66',0,.45)+g(ship(),4953,884,1.05)+glow('fr',4860,796,60,.9)+''.join(ln(f'M{4856-w} {y} H{4856+w}','#FFCF7D',4,.6) for y,w in ((904,16),(918,24),(934,12)))
    # the camp in the desert
    s+=el(620,964,330,22,'#5E5390',0,.55)+g(camp('fr'),610,958,1.5)
    for x,y,h,k in ((300,962,210,.95),(228,976,160,.76),(985,968,180,.82)): s+=el(x+6,y+2,46*k,8,'#5E5390',0,.6)+g(palm(h,k,'#8A6F86','#6B5570',T),x,y)
    for x,y in ((1280,1010),(1720,980),(150,1030)): s+=g(''.join(leafp(a,7,c,t) for a,c,t in ((34,T[2],-40),(36,T[2],38),(46,T[1],-14),(44,T[0],14))),x,y)
    W('night-panorama',s,WW,H)
def finale():
    WW,H=1920,1080
    s=D(lin('sk',((0,'#0B1530',1),(.4,'#0B1530',1),(1,'#0B1530',1)))+lin('pt',((0,'#C9A9B4',1),(1,'#E2BFA8',1))))+rr(0,0,WW,H,0,'url(#sk)')
    s+=rr(0,430,WW,660,0,'#6D649C')+ridge(WW,H,470,((10,240,.5),(5,90,1)),'#7A6EA4')
    for x,y,w,h in ((250,560,900,74),(1650,566,980,80),(960,560,760,40)): s+=dunes(x,y,w,h,'#7A6EA4','#8F80B0')
    s+=ridge(WW,H,560,((10,260,2),(4,110,.4)),'#8A7BAC')
    for x,y,w,h in ((1420,720,1200,108),(160,740,1100,110)): s+=dunes(x,y,w,h,'#9A87AF','#B19CBB')
    s+=ridge(WW,H,716,((14,300,.6),(5,120,2)),'#A890B0')
    for x,y,w,h in ((620,900,1500,104),(1840,920,1200,140)): s+=dunes(x,y,w,h,'#B599B0','#CBB0BC')
    s+=ridge(WW,H,900,((18,330,1.6),(6,120,.3)),'#C2A3B0')+ridge(WW,H,1010,((12,280,.2),),'#CDAEB2')
    # a pale trail winding up to where the gate stands (x 960, y 454)
    P=[(960,452,9),(1000,560,20),(800,730,42),(620,900,72),(660,1100,120)]
    def side(k): 
        q=[(x+k*w,y) for x,y,w in P]; d=''
        for i in range(1,len(q)): d+=f' C{f(q[i-1][0])} {f((q[i-1][1]+q[i][1])/2)} {f(q[i][0])} {f((q[i-1][1]+q[i][1])/2)} {f(q[i][0])} {f(q[i][1])}'
        return q,d
    q,d=side(-1); R=[(x+w,y) for x,y,w in P][::-1]; e=f' L{f(R[0][0])} {f(R[0][1])}'
    for i in range(1,len(R)): e+=f' C{f(R[i-1][0])} {f((R[i-1][1]+R[i][1])/2)} {f(R[i][0])} {f((R[i-1][1]+R[i][1])/2)} {f(R[i][0])} {f(R[i][1])}'
    s+=pa(f'M{f(q[0][0])} {f(q[0][1])}'+d+e+' Z','#E6CDC6',.62)
    T=('#3F7F86','#549A9C','#336C74')
    for x,y,h,k in ((1530,776,200,.95),(1614,796,150,.76),(120,800,190,.86)): s+=el(x+8,y+2,50*k,9,'#7F6E9C',0,.5)+g(palm(h,k,'#8F6F7C','#6F5464',T),x,y)
    for x,y,u in ((1240,900,1),(1740,980,1.3),(220,980,1.2),(1120,1010,1.1)): s+=el(x+4,y+2,34*u,6,'#9C82A0',0,.5)+g(''.join(leafp(a,7,c,t) for a,c,t in ((34,T[2],-40),(36,T[2],38),(46,T[1],-14),(44,T[0],14))),x,y,u)
    for x,y,w in ((1350,850,70),(1820,820,90),(300,890,80)): s+=g(pa(f'M{f(-w*.5)} 0 Q{f(-w*.46)} {f(-w*.4)} {f(-w*.06)} {f(-w*.46)} Q{f(w*.42)} {f(-w*.4)} {f(w*.5)} 0 Z','#8A7AA6')+pa(f'M{f(-w*.06)} {f(-w*.46)} Q{f(w*.42)} {f(-w*.4)} {f(w*.5)} 0 H{f(w*.1)} Q{f(w*.16)} {f(-w*.26)} {f(-w*.06)} {f(-w*.46)} Z','#A595BC'),x,y)
    W('finale_desert',s,WW,H)

# ---- the lights and planets
def small():
    W('glow',D(rad('a','#FFE9A8',.95,.3))+glow('a',150,150,148)+ci(150,150,40,'#FFF3CC',.55)+spark(150,150,62,'#FFFDF2')+g(spark(0,0,26,'#FFF3CC'),150,150,1,45),300,300)
    W('star_bright',D(rad('a','#BFD3FF',.9,.28))+glow('a',80,80,79)+spark(80,80,56),160,160)
    W('star_gold',D(rad('a','#FFD978',.85,.4))+glow('a',100,100,99)+g(fstar(66,'#E3A02E','#FFCF57'),100,104)+el(84,78,7,13,'#FFF1BE',32),200,200)
    # the moon: 106 across its radius, a lighter and darker step, soft craters
    M='M150 44 A106 106 0 1 0 150.1 44 Z'
    s=D(rad('a','#DDE4FF',.6,.36))+glow('a',150,150,149)+ci(150,150,106,'#D9D8E6')+clip(M,ci(164,138,104,'#F4F1EA'))
    for x,y,r in ((112,120,25),(186,184,20),(178,102,13),(118,196,14),(218,142,10),(84,160,8),(150,150,8)): s+=ci(x,y,r,'#D5D2DE')+ci(x-r*.12,y+r*.14,r*.8,'#E3E0E6')
    W('moon',s,300,300)
    s=D(rad('a','#FFD768',.8,.4))+glow('a',160,160,159)
    for i in range(12): s+=g(pa('M-10 -92 Q0 -98 10 -92 L4 -128 Q0 -134 -4 -128 Z' if i%2==0 else 'M-9 -92 Q0 -98 9 -92 L4 -114 Q0 -119 -4 -114 Z','#FFC23D'),160,160,1,i*30)
    W('sun',s+ci(160,160,82,'#F9A92F')+clip('M160 78 A82 82 0 1 0 160.1 78 Z',ci(169,151,80,'#FFD04F'))+el(194,120,17,10,'#FFEFB4',38),320,320)
    # Earth: Africa, Arabia, Europe and Asia, with clouds
    E='M120 10 A110 110 0 1 0 120.1 10 Z'
    af='M70 84 C82 72 100 70 112 76 C122 80 134 78 142 84 C148 98 152 110 164 116 C172 116 176 120 170 130 C160 142 152 150 150 164 C146 184 134 206 122 206 C110 204 108 184 106 170 C104 158 98 150 96 142 C86 140 72 140 64 128 C58 112 60 94 70 84 Z'
    ar='M150 82 C158 78 170 80 178 88 C188 94 192 100 186 108 C178 116 170 112 164 108 C158 100 152 92 150 82 Z'
    eu='M72 66 C66 56 76 50 86 50 C88 38 98 26 112 26 C130 18 160 16 184 30 C212 48 232 80 236 110 C228 118 222 108 214 104 C212 118 206 128 200 118 C196 104 190 94 180 86 C168 76 156 74 146 70 C138 72 130 66 122 62 C116 68 112 60 104 62 C96 70 84 72 72 66 Z'
    land=lambda c: ''.join(soft2(p,c) for p in (af,ar,eu))
    s=D(rad('a','#9CD2FF',.5,.42))+glow('a',120,120,119)+g(ci(120,120,110,'#2F7FCB')+clip(E,ci(130,110,108,'#4A9DE6')+g(land('#4E9C58'),-2,4)+land('#74C06C')+el(210,196,40,30,'#74C06C',-20)+pa('M4 120 C24 116 36 132 30 154 C26 176 14 184 2 180 Z','#74C06C')+el(120,226,60,12,'#F4F8FF')+''.join(rr(x,y,w,9,4.5,'#FFFFFF',.85) for x,y,w in ((28,96,38),(18,106,34),(176,146,46),(192,156,34),(60,182,34),(118,40,40),(134,50,34)))),7,7,.94)
    W('earth',s,240,240)
    # the clock: a pale face, so the app's dark hand shows on it
    s=D(rad('a','#F2C75C',.35,.4))+ci(150,150,146,'#C98F2E')+ci(153,147,142,'#F2C75C')+ci(150,150,126,'#D3D9F4')+clip('M150 24 A126 126 0 1 0 150.1 24 Z',ci(156,144,124,'#EEF1FF'))
    for i in range(12): s+=g(rr(-4 if i%3==0 else -2.6,-116,8 if i%3==0 else 5.2,22 if i%3==0 else 13,3,'#4C5AA4' if i%3==0 else '#8C97CE'),150,150,1,i*30)
    s+=cres(103,196,20,'#8088D2')+''.join(spark(x,y,r,'#E8AE3C') for x,y,r in ((200,98,15),(98,104,9),(204,190,9)))
    W('clock_dial',s,300,300)
    # planets: 65 across their radius, so the app's name under them stays clear
    P='M120 48 A72 72 0 1 0 120.1 48 Z'
    def pl(n,base,lt,inner,halo): W('planet_'+n,D(rad('a',halo,.55,.36))+glow('a',120,120,112)+g(ci(0,0,72,base)+g(clip(P,ci(127,113,71,lt)+inner),-120,-120),120,120,.9),240,240)
    pl('venus','#E3B765','#F7DA94',ln('M44 92 Q90 74 130 92 T206 84','#FCEBC0',15)+ln('M40 128 Q84 112 124 128 T204 122','#EBC47A',13)+ln('M46 160 Q92 146 130 160 T200 154','#FCEBC0',12)+el(148,72,20,9,'#FFF7DF',18),'#FFE9B0')
    pl('mars','#B8482F','#E2704A',pa('M44 118 C66 100 92 112 104 126 C118 140 92 152 70 150 C54 148 42 138 44 118 Z','#C2532F')+pa('M126 92 C146 78 172 86 182 100 C176 114 148 112 126 92 Z','#C2532F')+''.join(ci(x,y,r,'#CB5B39') for x,y,r in ((150,150,13),(120,170,8),(98,84,8),(172,134,6)))+pa('M88 46 Q120 40 154 48 Q142 66 122 62 Q104 66 88 46 Z','#FFF1E8'),'#FF9A78')
    pl('jupiter','#CF9A6C','#F1CFA2',''.join(pa(f'M40 {y} Q120 {y+10} 200 {y} V{y+h} Q120 {y+h+10} 40 {y+h} Z',c) for y,h,c in ((62,14,'#D99F73'),(88,9,'#FBE6C6'),(104,20,'#C98458'),(134,10,'#FBE6C6'),(150,14,'#D99F73'),(174,20,'#C98458')))+el(152,134,19,12,'#D8583C')+el(154,132,12,7,'#EB7A58'),'#FFD9A8')
    ring=lambda half: clip('M0 0 H240 V120 H0 Z' if half=='back' else 'M0 120 H240 V240 H0 Z',f'<ellipse cx="120" cy="120" rx="101" ry="26" fill="none" stroke="#C9A25C" stroke-width="15"/><ellipse cx="120" cy="120" rx="102" ry="26.5" fill="none" stroke="#F2DCA0" stroke-width="7"/>')
    S='M120 66 A54 54 0 1 0 120.1 66 Z'
    W('planet_saturn',D(rad('a','#FFE6A8',.5,.36))+glow('a',120,120,118)+g(g(ring('back')+ci(120,120,54,'#D2A65A')+clip(S,ci(126,114,53,'#F2D08A')+''.join(pa(f'M60 {y} Q120 {y+9} 180 {y} V{y+h} Q120 {y+h+9} 60 {y+h} Z',c) for y,h,c in ((82,8,'#E3B96C'),(100,7,'#FBE6B4'),(140,9,'#E3B96C'),(156,8,'#D9AC5E'))))+ring('front'),-120,-120),120,120,1,-16),240,240)
    # the lens: open inside 160, where the app shows the sky close up
    o=lambda R,r: f'M200 {200-R} A{R} {R} 0 1 0 200.1 {200-R} Z M200 {200-r} A{r} {r} 0 1 1 199.9 {200-r} Z'
    e=lambda d,c,op=1: f'<path fill-rule="evenodd" d="{d}" fill="{c}" fill-opacity="{op}"/>'
    s=e(o(196,160),'#B97F2C')+clip('M0 0 H400 V400 H0 Z',e(o(193,166),'#F0BE55'))+e(o(170,159),'#8A5B2A')+ln('M88 82 A163 163 0 0 1 146 46','#FFF0C4',0)
    s+=''.join(g(ci(0,-181,6,'#B97F2C')+ci(1,-182,3.4,'#FFE6A4'),200,200,1,a) for a in range(0,360,45))
    s+=ln('M76 132 A142 142 0 0 1 128 77','#FFFFFF',11,.75)+ln('M66 158 L67 155','#FFFFFF',11,.75)
    W('telescope_lens',s,400,400)
    s=D(lin('t',((0,'#9FC0FF',0),(.55,'#BFD4FF',.5),(1,'#FFFFFF',1)),1,0)+lin('t2',((0,'#FFF3C4',0),(1,'#FFF3C4',.95)),1,0)+rad('a','#FFF0B8',.95,.4))
    s+=pa('M6 50 L446 27 A23 23 0 0 1 446 73 Z','url(#t)',.8)+pa('M170 50 L448 38 A12 12 0 0 1 448 62 Z','url(#t2)')+glow('a',448,50,49)+spark(448,50,40,'#FFFDF0')+g(spark(0,0,20,'#FFF3C4'),448,50,1,45)
    s+=''.join(spark(x,y,r,'#DCE8FF',o) for x,y,r,o in ((330,20,8,.9),(268,80,7,.75),(196,26,6,.55),(382,84,6,.85),(130,66,4,.4)))
    W('shooting_star',s,500,100)
def soft2(d,c): return pa(d,c)+ln(d,c,5)
def milky():
    r=random.Random(11); y=lambda x: 250+46*math.sin(x/330+.5)
    env=lambda x: math.sin(math.pi*min(max(x/1600,0),1))**.55
    b=lambda n,sp,R,cs,o,sd: ''.join((lambda x: el(x,y(x)+random.Random(sd+i).gauss(0,sp),R*env(x)*1.5,R*env(x)*.7,cs[i%len(cs)],-6,o))(110+1380*(i+.5)/n) for i in range(n))
    s=D(blur('m1',30)+blur('m2',14)+blur('m3',9))
    s+=fg('m1',b(20,14,96,('#5E63D6','#8A62D0','#4F78DC'),.55,1))+fg('m2',b(22,20,46,('#B08CF0','#F0A0D0','#8FB2FF'),.5,50))+fg('m2',b(16,7,26,('#FFE9D0','#FFFFFF'),.55,90))
    s+=fg('m3',''.join(el(x,y(x)+dy,w,9,'#2A2F78',a,.5) for x,dy,w,a in ((430,8,90,-8),(640,-4,110,4),(860,14,120,8),(1090,2,90,10),(1250,10,60,4))))
    for i in range(720):
        x=r.uniform(20,1580); q=r.gauss(0,48)*env(x)
        if abs(q)<150: s+=ci(x,y(x)+q,r.uniform(1,2.7),r.choice(('#FFFFFF','#FFFFFF','#FFE9C8','#CFDCFF')),round(r.uniform(.4,1)*max(env(x),.25),2))
    for i in range(16): x=r.uniform(170,1430); s+=spark(x,y(x)+r.gauss(0,56),r.uniform(9,17),r.choice(('#FFFFFF','#FFF0CC','#D8E4FF')),.95)
    W('milky_way',s,1600,500)

# ---- the caravan, the camp, the ship, the gate
def things_():
    k=.76; s=el(178,190,168,8,'#4A3E72',0,.35)
    s+=ln('M119 90 Q122 118 136 118 M217 90 Q220 118 234 118','#8A5B3C',3)
    for i,c in enumerate((('#7A6BC4','#6153A8','#F0B24A','#CF9133'),('#3FA08F','#2F8274','#E8785F','#C65D48'),('#D9604F','#B7473C','#5B9BB0','#467E92'))): s+=g(camel(*c),60+i*98.5,190,k)
    W('caravan',s,360,200)
    W('caravan_camp',D(rad('fr','#FFB25C',.75,.3))+el(160,232,150,14,'#6E629F')+g(camp('fr',-58,83),160,234,1),320,260)
    W('ship',D(rad('fr','#FFD98A',.8,.3))+g(ship(),146,232,1)+glow('fr',52,148,44)+pa('M14 236 Q40 222 66 236 T118 236 T170 236 T222 236 T286 236 Q286 254 262 254 H38 Q14 254 14 236 Z','#4F6FC4')+ln('M44 246 H92 M126 247 H188 M214 245 H252','#A9BFF4',4),300,260)
    # the town's gate, lit from inside: its foot at the bottom edge
    A,L,Dk,T='#D9A877','#EDC498','#B98457','#F6DDB6'
    s=D(rad('g','#FFD27A',.75,.3)+lin('in',((0,'#FFE9AE',1),(1,'#FFC965',1))))+glow('g',150,196,118)
    def tower(x): return rr(x,104,64,200,4,A)+pa(rect(x,106,18,198),Dk)+rr(x-5,96,74,14,5,T)+pa(f'M{x+4} 98 C{x-4} 62 {x+22} 58 {x+32} 36 C{x+42} 58 {x+68} 62 {x+60} 98 Z','#3FA08F')+pa(f'M{x+4} 98 C{x-4} 62 {x+22} 58 {x+32} 36 C{x+24} 60 {x+14} 70 {x+18} 98 Z','#2F8274')+ci(x+32,32,6,'#F2C75C')+pa(arch(x+24,132,20,34),'#FFD77F')+pa(arch(x+24,200,20,34),'#FFD77F')+rr(x,178,64,7,3,T)
    s+=rr(66,92,168,212,4,L)+''.join(pa(arch(x,72,24,30,9),L)+pa(arch(x,72,8,30,4),A) for x in (76,107,138,169,200))+rr(66,96,168,10,3,T)
    s+=pa('M98 300 V196 C98 150 134 142 150 122 C166 142 202 150 202 196 V300 Z',Dk)+pa('M108 300 V200 C108 162 138 154 150 138 C162 154 192 162 192 200 V300 Z','url(#in)')+pa('M108 300 V282 Q150 262 192 282 V300 Z','#FFF3CF')+pa('M108 300 V282 Q124 274 140 272 L128 300 Z','#FBD98C')
    s+=star8(112,128,9,'#3FA08F')+star8(188,128,9,'#3FA08F')
    W('town_gate',s+tower(10)+tower(226),300,300)
if __name__=='__main__':
    panorama(); finale(); small(); milky(); things_()
    W('town_lights_on',town(True),972,324); W('town_lights_off',town(False),972,324)
    import json; json.dump(SIZE,open('size.json','w'))
