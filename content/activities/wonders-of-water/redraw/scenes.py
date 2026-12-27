# Wonders of water: the six places, 3840 x 1080. The waterline is at 45% (y 486) in every one and each repeats
# seamlessly: long shapes repeat a whole number of times and anything near an edge is drawn on both sides.
from sea import *
import sys
W,H=3840,1080; WL=486; T=2*math.pi
def grad(i,stops): return f'<linearGradient id="{i}" x1="0" y1="0" x2="0" y2="1">'+''.join(f'<stop offset="{o}" stop-color="{c}"/>' for o,c in stops)+'</linearGradient>'
def wrap(s,x,y,k=1,rot=0,r=420,flip=False): return ''.join(g(s,x+d,y,k,rot,flip) for d in (0,W,-W) if -r<x+d<W+r)
def curve(y,parts,bottom,c,o=1): # parts: (height, how many times across, start)
    pts=[f'{x} {f(y-sum(a*math.sin(T*n*x/W+p) for a,n,p in parts))}' for x in range(0,W+1,16)]
    return pa(f'M0 {bottom} L'+' L'.join(pts)+f' L{W} {bottom} Z',c,o)
def cy(y,parts,x): return y-sum(a*math.sin(T*n*x/W+p) for a,n,p in parts)
def puff(x,y,k,c,l,o=1): # a soft cloud in two tones, flat at the foot
    s=pa('M-150 30 Q-176 30 -176 4 Q-174 -26 -138 -26 Q-126 -66 -84 -60 Q-58 -108 -2 -100 Q52 -110 72 -58 Q118 -66 130 -24 Q172 -26 174 6 Q174 30 150 30 Z',l)+pa('M-150 30 Q-176 30 -176 4 Q-174 -26 -138 -26 Q-126 -66 -84 -60 Q-104 -20 -60 -14 Q-20 -6 10 -18 Q60 -4 100 6 Q140 0 174 6 Q174 30 150 30 Z',c)
    return f'<g opacity="{o}">{wrap(s,x,y,k,0,400)}</g>'
def rays(o,seed): # light falling through the water, from the top right
    q=random.Random(seed); s=''
    for i in range(9):
        x=i*W/9+q.uniform(-60,60); w=q.uniform(50,130); d=q.uniform(260,420); h=q.uniform(300,430)
        s+=''.join(f'<path d="M{f(x+e)} {WL} h{f(w)} l{f(-d+w*.4)} {f(h)} h{f(-w*1.7)} Z" fill="url(#ray)" opacity="{o}"/>' for e in (0,W,-W) if -500<x+e<W+500)
    return s
def bubbles(seed,n,c='#FFFFFF',o=.5):
    q=random.Random(seed); s=''
    for i in range(n):
        x=(i+.5)*W/n+q.uniform(-90,90); y=q.uniform(640,860)
        for j in range(q.choice((2,3,4))): r=q.uniform(5,13); s+=f'<g opacity="{o}">'+wrap(ci(0,0,r,c,.35)+ci(r*.3,-r*.35,r*.28,c),x+q.uniform(-16,16),y-j*36,1,0,60)+'</g>'
    return s
def surface(back,sea,foam,crest,fo=.8,big=1):
    s=curve(WL-9*big,((8*big,20,.9),(4*big,9,0)),WL+40,back)+curve(WL,((6*big,24,0),(3*big,10,1.2)),H,'url(#sea)')
    s+=curve(WL+13,((6*big,24,0),(3*big,10,1.2)),WL+60,crest,.35)+f'<rect x="0" y="{WL+40}" width="{W}" height="30" fill="url(#sea2)"/>' if False else s
    q=random.Random(4)
    for i in range(24):
        x=(i+.18)*W/24; y=cy(WL,((6*big,24,0),(3*big,10,1.2)),x+20)
        s+=wrap(ln('M0 0 Q16 -7 34 0 T66 2',foam,6),x,y+4,1,0,90) if fo==1 else f'<g opacity="{fo}">'+wrap(ln('M0 0 Q16 -7 34 0 T66 2',foam,6),x,y+4,1,0,90)+'</g>'
        if i%2: s+=f'<g opacity="{fo*.45}">'+wrap(ln(f'M0 0 h{q.randint(50,120)}',foam,5),x+q.randint(20,90),WL+q.randint(26,60),1,0,140)+'</g>'
    return s
BEDP=((20,3,.6),(10,7,1.4)); BED=962
def bedy(x): return cy(BED,BEDP,x)
def floor(c,l,d,farc=None,far2=None):
    s=''
    if farc: s+=curve(BED-104,((44,4,2.2),(20,9,.4)),H,farc)
    if far2: s+=curve(BED-46,((34,5,.2),(14,11,1.1)),H,far2)
    s+=curve(BED,BEDP,H,c)
    q=random.Random(9)
    for i in range(26): s+=wrap(ln(f'M0 0 q26 {q.choice((-10,-8,9))} 52 0 t52 0',(l,d)[i%2],6,.75),i*W/26+q.uniform(-30,30),BED+q.uniform(42,100),1,0,120)
    return s
def on(thing,x,dy=8,k=1,rot=0,flip=False): return wrap(thing,x,bedy(x%W)+dy,k,rot,420,flip)
def write_scene(n,sky,sea,ray,s):
    d=f'<defs>{grad("sky",sky)}{grad("sea",sea)}<linearGradient id="ray" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{ray}" stop-opacity=".5"/><stop offset="1" stop-color="{ray}" stop-opacity="0"/></linearGradient></defs>'
    write(n,d+f'<rect width="{W}" height="{WL+30}" fill="url(#sky)"/>'+s,W,H,'new/scenes')
def shore():
    s=''
    for x,y,k in ((330,150,1.05),(1010,96,.72),(1640,176,1.2),(2380,110,.85),(3040,170,1.0),(3600,90,.7)): s+=puff(x,y,k,'#DDEFF8','#FFFFFF',.95)
    s+=curve(400,((46,2,.4),(18,5,1)),WL+20,'#C9E3D2')+curve(428,((34,3,2.4),(14,8,.2)),WL+20,'#B3D8AE')
    P=((22,4,.3),(9,9,1.3)); s2=curve(446,P,WL+20,'#A0CF92')
    q=random.Random(2)
    for i,x in enumerate(range(90,W,146)):
        x+=q.uniform(-40,40); y=cy(446,P,x)+7
        t=[lambda:tree(q.uniform(84,112),'pale'),lambda:bush(66,'pale'),lambda:tree(q.uniform(70,96),'sage'),lambda:palm(76,.44,'#B79A74','#9F835F',('#8DBF8B','#A4CE9C','#7FB180'))][i%4]()
        s+=wrap(t,x,y,1,0,160)
    s+=s2
    for x,w,r in ((610,74,'#E2A788'),(694,60,'#8FB8D2'),(2210,66,'#8FB8D2'),(2296,78,'#E2A788'),(2380,58,'#E6BE7C')): s+=wrap(hut(w,'#FFF7E8','#EFE0C4',r),x,cy(446,P,x)+12)
    s+=curve(468,((6,10,.5),(4,17,0)),WL+20,'#F0DFB4')+curve(478,((4,14,1.5),),WL+20,'#E4CD98')
    for i,x in enumerate(range(150,W,320)): s+=wrap([tuft(26,'#9ECB80','#86B96C'),pebbles(34,('#CDBB97','#DCCDAE','#EBE0C8')),g(reeds(50),0,0,.8)][i%3],x,476)
    s+=surface('#A9DDE2','',"#FFFFFF",'#BDEAF0')+rays(.75,1)
    s+=f'{wrap(shoal(1.0,"#D5F3F4",.35,7,2),900,690)}{wrap(shoal(.8,"#D5F3F4",.3,6,5,True),2700,640)}'
    s+=floor('#EBD6A4','#F6E8C4','#DBC188','#74C3CC','#9CD0C2')
    q=random.Random(7)
    for i,x in enumerate(range(60,W,240)):
        x+=q.uniform(-40,40); s+=on(grass(q.uniform(90,150),'#6DBB8A','#549F78'),x)
        if i%2==0: s+=on(grass(q.uniform(60,90),'#8ACB97','#6DBB8A'),x+62,14)
    for x,t in ((420,scallop(56,'#F7B9A4','#E89A84')),(1180,star(30,'#F0925E','#FFD9A8',12)),(1500,pebbles(90)),(2060,scallop(48,'#F6E3C6','#DDBE92')),(2480,star(26,'#E77D86','#FFD0CB',-10)),(2900,pebbles(76)),(3420,scallop(60,'#C9B4EA','#A98FD6')),(780,pebbles(70)),(3700,star(28,'#F2B94A','#FFE7B0',20))): s+=on(t,x,46)
    write_scene('shore',[(0,'#BFE4F8'),(1,'#F3F9EA')],[(0,'#86D3DD'),(.55,'#5DB9CC'),(1,'#44A3BE')],'#E9FBFA',s+bubbles(3,9))
def cliffs():
    s=''
    for x,y,k in ((180,120,.8),(860,92,.6),(1500,132,1.0),(2300,84,.7),(2960,128,.95),(3560,88,.62)): s+=puff(x,y,k,'#E4EEF1','#FFFFFF',.9)
    for x,w,h,sd in ((260,420,190,1),(980,520,240,2),(1720,380,170,3),(2360,560,250,4),(3080,400,186,5),(3660,430,210,6)): s+=wrap(stack(w,h,'#EFE8DC','#E6DDCF','#DACFBE',False,sd),x,WL+8,1,0,420)
    for x,w,h,sd in ((40,380,196,11),(620,440,230,12),(1330,360,160,13),(2010,460,214,14),(2740,380,176,15),(3390,440,236,16)): s+=wrap(stack(w,h,'#E6D6BC','#D8C5A7','#C6B08F',True,sd),x,WL+8,1,0,420)
    for x,y,k in ((520,128,.62),(596,160,.44),(1880,120,.6),(3180,110,.66),(3110,146,.42)): s+=wrap(gull(100),x,y,k)
    s+=curve(470,((5,9,.4),(3,16,1)),WL+20,'#EDDDB8')+curve(479,((4,13,1),),WL+20,'#DFCA9C')
    for i,x in enumerate(range(120,W,300)): s+=wrap([rock(66,('#B3A088','#CBB89D','#DCCDB5')),tuft(26,'#A6C98A','#8DB574'),pebbles(44,('#C2AE8E','#D3C2A5','#E3D6BE'))][i%3],x,482)
    s+=surface('#9CCFD9','','#FFFFFF','#B5E0E8')+rays(.6,2)+wrap(shoal(.9,'#CBEBF0',.3,7,3),1500,660)+wrap(shoal(1,'#CBEBF0',.28,7,8,True),3200,700)
    s+=floor('#DCC79A','#EAD9B4','#C7AE7C','#5BA7BC','#7DB5B8')
    q=random.Random(17); C=('#8093A0','#9BADB8','#B4C3CB')
    for i,(x,w) in enumerate(((180,190),(330,120),(900,230),(1090,130),(1700,170),(2250,240),(2440,140),(2950,180),(3480,220),(3650,130))):
        s+=on(kelp(q.uniform(200,290),'#5AA873','#438C61',1 if i%2 else -1),x-w*.42,10)+on(kelp(q.uniform(150,210),'#6DB982','#529C6C',-1 if i%2 else 1),x+w*.34,10)+on(rock(w,C),x,24)
    for x,t in ((620,star(28,'#EE8C62','#FFD9A8',8)),(1400,scallop(54,'#F6E3C6','#DDBE92')),(2020,pebbles(84)),(2700,star(26,'#C98BD6','#EFD3F4',-14)),(3220,scallop(50,'#F7B9A4','#E89A84')),(1990,grass(80,'#6DB982','#529C6C')),(1260,grass(100,'#6DB982','#529C6C')),(3080,grass(90,'#6DB982','#529C6C'))): s+=on(t,x,44 if 'rotate' in t[:60] or True else 0)
    write_scene('cliffs',[(0,'#C6E4F2'),(1,'#FBF3E2')],[(0,'#74BECF'),(.55,'#4A9FB8'),(1,'#33839F')],'#E2F6F8',s+bubbles(5,9))
def opensea():
    s=''
    for x,y,k in ((260,196,1.15),(820,96,.75),(1330,210,.9),(1960,150,1.2),(2620,220,.85),(3120,122,.95),(3640,210,.9)): s+=puff(x,y,k,'#D6EAF7','#FFFFFF',.95)
    s+=curve(452,((26,3,.4),(12,7,2)),WL+20,'#C5DDEC')+curve(470,((14,4,2.1),(7,9,.6)),WL+20,'#AFCDE1')
    for x,k in ((700,1),(2560,.8)): s+=wrap(pa('M-130 0 Q-96 -26 -52 -30 Q-10 -46 40 -32 Q96 -26 134 0 Z','#E8D8AE')+g(palm(70,.42,'#A08866','#8A7150',('#78B08A','#8FC19B','#69A07C')),-14,-34)+g(palm(54,.36,'#A08866','#8A7150',('#78B08A','#8FC19B','#69A07C')),34,-32)+g(bush(50,'sage'),-58,-24),x,WL+2,k)
    for x,y,k in ((1060,150,.7),(1140,186,.5),(1240,140,.42),(2860,170,.62),(2930,140,.44)): s+=wrap(gull(110),x,y,k)
    s+=surface('#7FC0E4','','#FFFFFF','#A7D8F2',.85,1.25)+rays(.7,3)
    s+=''.join(wrap(shoal(k,'#BFE2F5',o,n,sd,fl),x,y) for x,y,k,o,n,sd,fl in ((480,700,1.1,.26,8,1,False),(1700,640,.85,.22,7,4,True),(2500,760,1.2,.26,8,6,False),(3400,680,.9,.2,6,9,True)))
    s+=floor('#A9B79E','#C1CBAF','#8FA289','#2F7DB0','#4E93B0')
    q=random.Random(27)
    for i,x in enumerate((130,560,1040,1480,1900,2340,2800,3230,3620)):
        s+=on([kelp(q.uniform(170,230),'#4E9A86','#3B8174',1),grass(120,'#5CA88C','#458F7B'),kelp(q.uniform(150,200),'#4E9A86','#3B8174',-1)][i%3],x)+on([rock(150,('#5F7F95','#7896AA','#93AEBF')),pebbles(90,('#7F9784','#96AA96','#B4C3AC')),rock(110,('#5F7F95','#7896AA','#93AEBF'))][i%3],x+80,28)
    for x,t in ((820,star(28,'#E98A6B','#FFD9B8',10)),(2100,scallop(54,'#EBD9C4','#CBB295')),(3040,star(26,'#D6A24E','#F5DDA6',-12))): s+=on(t,x,48)
    write_scene('open-sea',[(0,'#A6D8F5'),(1,'#EEF8FC')],[(0,'#58B0DC'),(.5,'#3B8FC4'),(1,'#2A71A4')],'#DDF3FD',s+bubbles(6,8))
def reef():
    s=''
    for x,y,k in ((420,150,1.0),(1240,100,.75),(2060,166,1.1),(2820,96,.7),(3480,150,.95)): s+=puff(x,y,k,'#DAEEF8','#FFFFFF',.95)
    s+=curve(466,((16,3,.9),(8,8,.1)),WL+20,'#C4E4EC')
    for x,k in ((1640,.8),(3100,1)): s+=wrap(pa('M-130 0 Q-96 -26 -52 -30 Q-10 -46 40 -32 Q96 -26 134 0 Z','#F3E4BC')+g(palm(76,.44,'#B0946C','#977B55',('#79BD8C','#93CE9F','#69AC7D')),0,-36)+g(bush(56,'pale'),52,-24),x,WL+2,k)
    s+=surface('#93DEE4','','#FFFFFF','#B7F0F1')+rays(.8,5)
    s+=''.join(wrap(shoal(k,'#CFF6F5',o,n,sd,fl),x,y) for x,y,k,o,n,sd,fl in ((300,660,.9,.32,7,1,False),(2160,690,1.0,.3,8,4,True),(3330,640,.8,.28,6,6,False)))
    # the far reef, only in tints of the water
    s+=curve(BED-104,((44,4,2.2),(20,9,.4)),H,'#4DB4C6')
    q=random.Random(31); a,b='#4DB4C6','#5FC0CE'
    for i,x in enumerate(range(80,W,210)):
        x+=q.uniform(-40,40); y=cy(BED-104,((44,4,2.2),(20,9,.4)),x)+8
        s+=wrap([branch(110,a,a),fan(100,a,b),tubes(90,a,a,b),kelp(150,a,a)][i%4],x,y)
    s+=curve(BED-46,((34,5,.2),(14,11,1.1)),H,'#8ED0C6')+floor('#F5E3B8','#FFF3D6','#E5CD98')
    # clumps of coral with open sand between them, so the shells and the fish stay easy to see
    K,KD=('#F58F86','#DE6F6A'),0
    pal=dict(pink=('#F7A3AE','#E47F90','#FFD3D8'),coral=('#F58D74','#DE6E57','#FFC9B5'),gold=('#F6C35C','#DDA23E','#FFE7AE'),lilac=('#BE9BE6','#9F7BCF','#E3D0F8'),orange=('#F5A256','#DD8238','#FFD6A6'),mint=('#7CCFAE','#5AB392','#B9EBD5'),rose=('#E8728A','#CB5571','#FBC0CB'))
    R4=('#7F9CB0','#9BB5C5','#B8CDD8')
    clumps=[(180,[('branch','coral',150,-86),('fan','lilac',150,84),('brain','gold',110,0),('grass','',70,130)]),(650,[('tubes','rose',130,-64),('table','mint',190,56),('anem','pink',90,-4)]),(1130,[('fan','orange',160,-70),('brain','lilac',120,58),('branch','pink',120,6),('grass','',80,-130)]),(1590,[('kelp','',230,-90),('table','gold',200,40),('tubes','coral',104,-46),('anem','mint',80,110)]),
            (1950,[('branch','lilac',160,70),('brain','rose',126,-54),('fan','gold',120,0),('grass','',76,-124)]),(2590,[('tubes','gold',130,60),('fan','pink',156,-70),('anem','lilac',92,0),('kelp','',200,-150)]),(3230,[('table','coral',200,-50),('branch','orange',140,70),('brain','mint',104,14),('grass','',80,140)])]
    fn=dict(branch=lambda h,p:branch(h,p[0],p[2]),fan=lambda h,p:fan(h,p[0],p[1]),brain=lambda h,p:brain(h,p[0],p[1]),tubes=lambda h,p:tubes(h,p[0],p[1],p[1]),table=lambda h,p:table(h,p[0],p[1]),anem=lambda h,p:anem(h,p[0],p[2]),grass=lambda h,p:grass(h,'#6CC293','#51A67C'),kelp=lambda h,p:kelp(h,'#6CC293','#51A67C'))
    for x,L in clumps:
        for i,(n,c,h,dx) in enumerate(L): s+=on(fn[n](h,pal.get(c)),x+dx,10+i*9)
        s+=on(rock(120,R4),x-34,52)+on(rock(76,R4),x+48,56)
    for x,t in ((420,star(30,'#F2874F','#FFDDAA',14)),(890,scallop(50,'#C9B4EA','#A98FD6')),(1370,pebbles(80)),(1770,star(26,'#E77D96','#FFD0DB',-12)),(2330,scallop(54,'#F7B9A4','#E89A84')),(2850,pebbles(76)),(3500,star(28,'#F2B94A','#FFE7B0',8))): s+=on(t,x,52)
    write_scene('reef',[(0,'#B2E1F9'),(1,'#F2FAFC')],[(0,'#67D0DC'),(.5,'#3FB6CD'),(1,'#2E9DBE')],'#F0FFFD',s+bubbles(8,11))
def deep():
    s=''
    for x,y,k,o in ((140,150,1.25,.95),(660,120,1.0,.95),(1180,158,1.3,.95),(1760,122,1.05,.95),(2300,156,1.28,.95),(2860,120,1.02,.95),(3400,154,1.25,.95)): s+=puff(x,y,k,'#66789A','#7F90AE',o)
    for x,y,k in ((400,262,.8),(1480,276,.86),(2580,266,.84),(3120,284,.66),(900,292,.6),(2060,290,.62),(3700,280,.7)): s+=puff(x,y,k,'#8193B0','#9AAAC3',.85)
    # waves above waves, as in the verse
    q=random.Random(3)
    s+=curve(436,((20,11,.4),(8,23,1)),WL+30,'#6F89AA')+curve(456,((22,14,2),(8,31,0)),WL+30,'#55739A')
    for i in range(14): x=i*W/14+110; s+=wrap(ln('M0 0 Q20 -12 44 -2 T84 4','#DCE8F3',6,.55),x,cy(456,((22,14,2),(8,31,0)),x+30)+5)
    s+=curve(474,((20,17,.9),(7,37,.5)),WL+30,'#3F5F88')
    s+=surface('#3A5A84','','#DCE8F3','#5E82AC',.55,1.7)
    # what the lantern finds: a dark sea floor with softly glowing things
    s+=curve(BED-150,((52,4,2.2),(22,9,.4)),H,'#1F4066')+curve(BED-70,((36,5,.2),(14,11,1.1)),H,'#254A6E')+curve(BED,BEDP,H,'#3B5D7C')
    for i in range(22): s+=wrap(ln('M0 0 q26 -9 52 0 t52 0',('#4E7290','#2F4F6D')[i%2],6,.8),i*W/22+20,BED+q.uniform(46,96))
    L=[('fan','#5FB7C9','#418FA6'),('tubes','#9A84D8','#7863B8','#C6B5F5'),('branch','#E08FB4','#FFD0E2'),('kelp','#3F8F8C','#2F7478'),('branch','#6FC7D8','#D2F6FA'),('anem','#E8A55E','#FFDC9C')]
    for i,x in enumerate(range(100,W,290)):
        t=L[i%6]; h=q.uniform(110,160); s+=on(dict(fan=fan,tubes=tubes,branch=branch,kelp=kelp,anem=anem)[t[0]](h*(1.4 if t[0]=='kelp' else .75 if t[0]=='anem' else 1),*t[1:]),x)+on(rock(q.uniform(100,170),('#34536F','#466884','#5C7F9A')),x+110,26)
    for i in range(30):
        x,y=q.uniform(0,W),q.uniform(620,930); r=q.uniform(3,6); s+=wrap(ci(0,0,r*2.6,'#8FE6E8',.18)+ci(0,0,r,'#C5FAF5',.9),x,y,1,0,40)
    for x,t in ((520,star(28,'#E9A15C','#FFDFA6',10)),(1700,star(26,'#C98BD6','#F0D6F5',-8)),(2600,scallop(54,'#8FB9D6','#6A96B8')),(3500,star(26,'#E77D96','#FFD0DB',14))): s+=on(t,x,50)
    write_scene('deep',[(0,'#56678A'),(1,'#A9B7CC')],[(0,'#335A88'),(.35,'#234670'),(1,'#16304F')],'#8FB4DA',s)
def sunset():
    s='<radialGradient id="glow"><stop offset="0" stop-color="#FFF0C4" stop-opacity=".95"/><stop offset="1" stop-color="#FFE0A6" stop-opacity="0"/></radialGradient>'
    s+=f'<circle cx="{W/2}" cy="{WL-34}" r="520" fill="url(#glow)"/>'+ci(W/2,WL-34,150,'#FFE08E')+ci(W/2,WL-34,122,'#FFEDB4')
    for x,y,k,o in ((260,130,1.1,.95),(840,226,.85,.9),(1360,112,.9,.95),(2360,206,1.0,.9),(2900,104,.95,.95),(3480,214,1.05,.95)): s+=puff(x,y,k,'#F4A79A','#FFD3B4',o)
    for x,y in ((640,300),(1130,330),(2700,318),(3180,300)): s+=wrap(rr(-150,-8,300,16,8,'#FFC7A0',.75)+rr(-70,14,230,12,6,'#FFD9B0',.75),x,y)
    s+=''.join(wrap(gull(100,'#9A6E93','#9A6E93'),x,y,k) for x,y,k in ((1560,250,.6),(1630,284,.42),(1490,290,.36),(2230,300,.5)))
    s+=curve(458,((24,3,3.4),(10,7,2.4)),WL+20,'#E9A7A0')
    P=((16,3,1.2),(8,8,2.3)); 
    s2=curve(474,P,WL+20,'#C98799')
    for i,x in enumerate((160,240,420,980,1060,2900,3010,3380,3460,3700)): s+=wrap(palm(84 if i%2 else 66,.46,'#B0728A','#B0728A',('#B0728A','#B97C92','#A96A84')) if i%3 else bush(80,'pale').replace('#A9CFA6','#B0728A').replace('#B8DAB3','#B97C92').replace('#C8E4C2','#C48A9C'),x,cy(474,P,x)+8)
    s+=s2+surface('#B08CC0','','#FFE9C8','#A8A2DA',.8)
    for i,(y,w) in enumerate(((WL+16,300),(WL+42,210),(WL+68,270),(WL+96,170),(WL+124,220),(WL+154,120),(WL+186,150),(WL+220,80))): s+=rr(W/2-w/2+(-14 if i%2 else 12),y,w,11,5.5,'#FFDFA0',round(.85-.09*i,2))
    s+=rays(.35,6)+''.join(wrap(shoal(k,'#C9C4F2',o,n,sd,fl),x,y) for x,y,k,o,n,sd,fl in ((760,700,1.0,.22,7,1,False),(3000,680,.9,.2,7,4,True)))
    s+=floor('#A98BB0','#C0A3C2','#8E7199','#5F63AC','#7A70AE'); q=random.Random(41)
    for i,x in enumerate(range(140,W,330)):
        s+=on([kelp(q.uniform(170,220),'#6A7FB4','#5568A0'),grass(110,'#7D8CC0','#6476AE'),branch(110,'#D98BA6','#F6C6D2'),grass(130,'#6A7FB4','#5568A0'),fan(110,'#B58AD0','#966CB6')][i%5],x)+on([rock(130,('#6D6A9C','#837FB0','#9C97C4')),pebbles(84,('#8A749C','#A18BB0','#BBA6C6'))][i%2],x+96,28)
    for x,t in ((540,star(28,'#F0A070','#FFDDB4',10)),(1560,scallop(54,'#F2C4B4','#D79C94')),(2500,star(26,'#E98A9C','#FFD3D6',-12)),(3280,scallop(48,'#D3BEEC','#AE96D2'))): s+=on(t,x,48)
    write_scene('sunset',[(0,'#F6A98C'),(.55,'#FBCB9C'),(1,'#FFEBC4')],[(0,'#8D8FD0'),(.5,'#666CB6'),(1,'#4A5099')],'#FFE9D0',s+bubbles(10,7,'#FFFFFF',.4))
for fnn in (shore,cliffs,opensea,reef,deep,sunset): fnn()
