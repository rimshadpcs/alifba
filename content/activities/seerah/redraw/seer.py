# The Seerah river's 7 lands, in the same three layers as the trail's (land.py). The horizon is higher (y 324), and the
# river the apps draw runs across at y 400..464, 78 to either side with its bank: nothing important lies under it.
from land import *
import land
HZ=324
def way(x): return 1080*(.4+.03*math.sin((x/1920-.14)/.72*2*math.pi))
def far_(x): return way(x)-84      # where a thing on the far bank stands
def gnd(c0,c1,c2,c3,seed,top=HZ-6):
    q=random.Random(seed); s=curve(top,[(4,260,q.random()*6),(3,110,q.random()*6)],c0)
    return s+curve(590,[(13,300,q.random()*6),(6,130,q.random()*6)],c1)+curve(735,[(18,340,q.random()*6),(8,150,q.random()*6)],c2)+curve(900,[(20,280,q.random()*6),(8,120,q.random()*6)],c3)
NOT=[]
def spots(seed,n,fn,y0=575,y1=1050,gap=None,far=0):
    q=random.Random(seed); L=[]; tries=0
    while len(L)<n and tries<5000:
        tries+=1; x=q.uniform(X0+20,X1-20); isf=len(L)<far; y=q.uniform(332,380) if isf else q.uniform(y0,y1)
        if (y>way(x)-86 if isf else y<way(x)+118) or any(a<x<b and c<y<d for a,b,c,d in NOT) or any(abs(x-a)<(gap or 80) and abs(y-b)<36 for a,b,_ in L): continue
        k=.34 if isf else .5+(y-560)/480*.7; L.append((x,y,fn(q,k)))
    return stand([(y,g(s,x,y)) for x,y,s in L])
land.spots=spots
def F(x,s,dy=0,w=0,fl=False): return at(x,far_(x)+dy,s,1,fl,w)     # on the far bank
def shr(y0,L): return ''.join(ci(x,y0+dy,r,c) for x,dy,r,c in L)
def corner(l=None,r=None): return sh_c(56)*bool(l)+(g(l,56,1090,1.25) if l else '')+sh_c(1866)*bool(r)+(g(r,1866,1090,1.25) if r else '')
def sh_c(x): return el(x,1090,220,20,'#3A2A1C',0,.13)
S={}
def scene(fn): S[fn.__name__]=fn; return fn
MK=('#F2DEB8','#DABD8C','#FFF2D6'); MK2=('#E9CFA2','#CFAE78','#F9E6C2'); MK3=('#F7E9CF','#E0C89F','#FFF8E8')
ROCK=('#94897C','#AFA393','#CBC0B0')
def town(L,lit=None,pal=(MK,MK2,MK3),door='#2F8F8A'): # small houses heaped up a slope, the far ones first
    return stand([(y,g(house(w,h,pal[i%3],lit=lit,win=2+(w>60),door=door),x,y)) for i,(x,y,w,h) in enumerate(L)])
TOWN=[(610,300,58,40),(680,292,50,46),(745,296,64,38),(815,290,48,50),(880,296,60,40),(945,302,54,44),
 (560,326,70,52),(640,328,60,64),(712,330,78,50),(790,328,58,70),(862,330,80,54),(940,328,62,62),(1012,326,72,46)]
@scene
def valley(): # Makkah: a sandy valley between rocky hills, flat-roofed houses and a few palms
    b=sky('#98CFEC','#DDF0F2','#FFF0CC',.36)+sun(1660,170)+cl(330,170,.75)+cl(1240,140,.5)+cl(-330,170,.7)
    b+=mts([(-420,820,170),(250,760,190),(1010,900,120),(1480,820,200),(1900,640,180)],'#CDB596','#B99F7F','#E0CCAF',352,seed=21)
    b+=curve(300,[(10,210,.6),(5,90,1)],'#DEC79C')
    fr=gnd('#EBD5A4','#E6CC96','#DDBF85','#D2B075',22)
    L=[F(400,sh(70)+T.rock(150,ROCK)),F(470,sh(36)+T.rock(70,ROCK),4),F(1150,palm(104)),F(1212,palm(128),4),F(1090,bush(64,'olive'),6),F(505,palm(130),2),F(1440,house(104,78,MK,win=3)),F(1530,house(74,100,MK3)),F(1835,sh(80)+T.rock(180,ROCK)),F(1760,sh(30)+T.rock(66,ROCK),6),F(90,sh(80)+T.rock(170,ROCK)),F(20,palm(150),4),F(1370,palm(128),0),F(-120,house(90,70,MK2)),F(-200,house(70,92,MK),2)]
    return b,fr+curve(HZ+2,[(3,200,1)],'#EBD5A4',0)+town(TOWN)+stand(L)+tufts(23,'#A3AE66','#8B9650',22)+stones(24,ROCK,15,3)+blooms(25,['#FFFFFF','#F6C86A'],8,2)+corner(bush(280,'olive'),T.rock(290,ROCK))
@scene
def night(): # the same valley at night
    b=sky('#1F2A5C','#3F4C8C','#8C86B8',.4)+stars(150,31,300,big=0)+TS(''.join(spark(x,y,r,'#FFF3D0',.95) for x,y,r in ((420,150,15),(760,130,11),(1130,170,14),(1390,120,12),(120,190,12),(-240,150,14))))+moon(1650,170,52)
    b+=mts([(-420,820,170),(250,760,190),(1010,900,120),(1480,820,200),(1900,640,180)],'#5B5F96','#4D5187','#6D71A8',352,seed=21)+curve(300,[(10,210,.6),(5,90,1)],'#62659A')
    fr=gnd('#6E6C98','#66648F','#5B5984','#504E78',22)
    N=(('#8583AF','#6C6A97','#9A98C2'),('#7A78A4','#62608C','#908EB8'),('#8F8DB8','#7573A0','#A5A3CB')); R=('#4A4A75','#5C5C8A','#7776A5'); lit='#FFD98A'
    np=lambda h:palm(h).replace('#4F9A57','#3A6B7E').replace('#6BB566','#4C7F90').replace('#3F8449','#2F5A70').replace('#A97B4C','#5E5680').replace('#8C6238','#4C466E')
    L=[F(400,sh(70)+T.rock(150,R)),F(470,sh(36)+T.rock(70,R),4),F(1150,np(104)),F(1212,np(128),4),F(1090,bush(64,'night'),6),F(505,np(130),2),F(1440,house(104,78,N[0],lit=lit,win=3)),F(1530,house(74,100,N[2],lit=lit)),F(1835,sh(80)+T.rock(180,R)),F(1760,sh(30)+T.rock(66,R),6),F(90,sh(80)+T.rock(170,R)),F(20,np(150),4),F(1370,np(128)),F(-120,house(90,70,N[1],lit=lit)),F(-200,house(70,92,N[0],lit=lit),2)]
    return b,fr+town(TOWN,lit,N)+stand(L)+tufts(23,'#5F7F92','#4D6C80',22)+stones(24,R,15,3)+blooms(25,['#E6E4FF','#FFE9B8'],8,2)+corner(bush(280,'night'),T.rock(290,R))
@scene
def desert(): # open desert: pale dunes, a Bedouin camp, a rocky mountain far away
    b=sky('#8FD0EE','#E2F2EE','#FFEFC4',.36)+sun(1660,170)+cl(380,150,.6)+cl(1180,150,.7)+cl(-300,170,.7)
    b+=mts([(1500,760,150),(1800,560,170),(-300,700,110)],'#D9BE96','#C7A97F','#E9D4B2',350,seed=33)
    b+=''.join(night_.dunes(x,360,w,h,c,l) for x,w,h,c,l in ((-380,900,110,'#EBD3A0','#F8E8C4'),(330,1000,120,'#EBD3A0','#F8E8C4'),(1050,900,84,'#E6CB95','#F5E2B8')))
    fr=gnd('#F4E2B4','#F1DBA6','#EACF94','#E0C083',34)
    c1=('#A9683F','#8A5030','#F1DFBF'); c2=('#C08A5A','#9C6A42','#F3DFBC')
    L=[F(560,tentb(170,*c1)),F(700,tentb(120,*c2),2),F(440,palm(170)),F(500,palm(120),4),F(820,palm(110),0),F(640,bush(54,'olive'),8),F(1090,bush(60,'dry'),6),F(1180,sh(40)+T.rock(80,T.SAND),2),F(1460,tentb(110,*c2),2),F(1840,palm(190)),F(1780,palm(130),4),F(110,palm(180)),F(40,sh(50)+T.rock(110,T.SAND)),F(1560,sh(28)+T.rock(56,T.SAND),6),F(-130,tentb(110,*c1))]
    return b,fr+stand(L)+tufts(35,'#B7AE68','#9F9450',18)+stones(36,T.SAND,16,3)+corner(T.rock(270,T.SAND),T.agave(230))
import night as night_
def peak(x,y,w,h,c,d,l,e): # one big rocky mountain, its folds and a small dark cave high up
    s=pa(f'M{x-w*.56} {y+50} Q{x-w*.42} {y-h*.12} {x-w*.32} {y-h*.36} Q{x-w*.27} {y-h*.56} {x-w*.17} {y-h*.66} Q{x-w*.1} {y-h*.98} {x} {y-h} Q{x+w*.1} {y-h*.98} {x+w*.15} {y-h*.76} Q{x+w*.27} {y-h*.62} {x+w*.33} {y-h*.36} Q{x+w*.42} {y-h*.12} {x+w*.56} {y+50} Z',c)
    s+=pa(f'M{x} {y-h} Q{x+w*.1} {y-h*.98} {x+w*.15} {y-h*.76} Q{x+w*.27} {y-h*.62} {x+w*.33} {y-h*.36} Q{x+w*.42} {y-h*.12} {x+w*.56} {y+50} H{x+w*.2} L{x+w*.13} {y-h*.2} L{x+w*.19} {y-h*.42} L{x+w*.05} {y-h*.66} L{x+w*.07} {y-h*.84} Z',l)
    s+=pa(f'M{x-w*.56} {y+50} Q{x-w*.42} {y-h*.12} {x-w*.32} {y-h*.36} Q{x-w*.27} {y-h*.56} {x-w*.17} {y-h*.66} L{x-w*.21} {y-h*.4} L{x-w*.13} {y-h*.22} L{x-w*.2} {y+50} Z',d)
    s+=el(x-w*.03,y-h*.5,w*.095,h*.15,d)+pa(arch(x-w*.075,y-h*.64,w*.09,h*.23),e)+pa(f'M{x-w*.1} {y-h*.4} q{w*.07} {-h*.04} {w*.15} 0 l{w*.02} {h*.04} h{-w*.19} Z',l)
    return s
@scene
def mountain(): # early light over the mountain of the cave: rock, a few thorn trees, nothing else
    b=sky('#A9C6E8','#F3DCD2','#FFE9BE',.4)+sun(1660,200,'#FFCF6B','#FFE08F','#FFEBC0')+cl(1130,150,.6,'#FFFFFF','#F6DDD6')+cl(-300,160,.7,'#FFFFFF','#F6DDD6')
    b+=mts([(-420,820,170),(960,900,130),(1420,820,180),(1880,640,200)],'#BBA797','#A89384','#D2C0AF',352,seed=41)
    b+=peak(420,356,760,222,'#A08C7C','#8A7768','#BBA793','#43373A')+curve(312,[(8,190,.6),(4,90,1)],'#C9B696')
    fr=gnd('#DAC8A4','#D0BC95','#C3AD84','#B39C74',42)
    L=[F(620,sh(60)+T.rock(130,ROCK)),F(705,sh(30)+T.rock(60,ROCK),4),F(860,tree(84,'olive')),F(1010,sh(50)+T.rock(104,ROCK),2),F(1090,bush(60,'olive'),6),F(1430,sh(90)+T.rock(200,ROCK)),F(1540,tree(120,'dry')),F(1840,sh(100)+T.rock(210,ROCK)),F(1750,sh(30)+T.rock(64,ROCK),6),F(90,tree(120,'dry')),F(20,sh(70)+T.rock(140,ROCK),2),F(470,bush(56,'dry'),6),F(-140,sh(70)+T.rock(150,ROCK))]
    return b,fr+stand(L)+tufts(43,'#A0A565','#878C4E',20)+stones(44,ROCK,24,4)+blooms(45,['#FFFFFF','#E8B4C0'],7,0)+corner(T.rock(320,ROCK),T.rock(270,ROCK))
@scene
def green(): # green country across the sea, and the gardens of Ta'if: round trees, orchards and pink flowers
    b=sky('#8DD0F0','#DAF1EE','#FFF4D0',.36)+sun(1660,170)+cl(340,160,.8)+cl(1150,140,.6)+cl(-300,170,.7)
    b+=mts([(-380,860,170),(380,900,150),(1500,900,190)],'#A9CDB4','#96BDA4','#C0DDC6',352,seed=51)
    b+=curve(292,[(16,230,.8),(7,95,2)],'#B9DB9A')+stand([(y,g(T.tree(h,'lime' if i%3 else 'green'),x,y)) for i,(x,y,h) in enumerate([(X0+40+i*76+(i%3)*12,304+(i%2)*14,34+(i%4)*5) for i in range(33)])])+curve(322,[(8,190,2.2),(4,90,1)],'#A9D488')
    fr=gnd('#B4DC8E','#A5D37D','#94C76C','#80B75A',52)
    L=[F(430,tree(190)),F(540,tree(140,'lime')),F(660,tree(104,'green','#F28A7E')),F(770,tree(92,'lime','#F28A7E')),F(880,tree(100,'green','#F28A7E')),F(990,tree(90,'lime','#F28A7E')),F(1110,tree(120)),F(600,bush(60,'green','#F7A6B4'),8),F(1050,bush(70,'lime','#F7A6B4'),8),F(1380,tree(150,'lime')),F(1480,tree(196)),F(1850,tree(200)),F(1770,bush(80,'lime','#F7A6B4'),6),F(80,tree(190)),F(160,bush(70,'green','#F7A6B4'),6),F(-60,tree(150,'lime')),F(-170,tree(180))]
    return b,fr+stand(L)+tufts(53,'#6DB05C','#57994A',28)+stones(54,('#A3ABB5','#BDC4CC','#D8DDE2'),8,2)+clumps(55,['#F7A6B4','#FFFFFF','#F28A9B'],9)+blooms(56,['#F7A6B4','#FFFFFF','#F9D36B'],24)+corner(bush(300,'lime','#F7A6B4'),bush(280,'green','#FFFFFF'))
@scene
def oasis(): # Madinah: date palms, garden plots, mud houses, the long red mountain behind
    b=sky('#93D1EE','#DFF2EC','#FFF1C8',.36)+sun(1660,170)+cl(330,150,.7)+cl(1180,140,.55)+cl(-320,170,.7)
    b+=mts([(520,900,130),(860,820,150),(1220,800,120),(-420,700,110)],'#D3A78C','#C09277','#E3BFA6',352,seed=61)+treeline(306,'#A9CC86',62,70,10,22)+curve(312,[(7,200,.6),(4,90,1)],'#C6D898')
    b+=stand([(318,g(palmk(h,h/150),x,318)) for x,h in ((-520,80),(-400,70),(-230,84),(60,74),(230,82),(560,64),(700,58),(1130,66),(1300,84),(1580,88),(1760,80))])
    fr=gnd('#E2DCA0','#D6D792','#CBCB84','#BDB56F',63)
    L=[F(410,palm(200)),F(490,palm(150),4),F(600,house(96,66,MK,win=3)),F(690,house(66,86,MK3)),F(780,palm(104)),F(860,house(80,58,MK2)),F(950,palm(110),2),F(1040,house(70,70,MK)),F(1130,palm(130)),F(1200,bush(60,'green'),6),F(540,bush(60,'green'),8),F(910,bush(54,'lime'),8),F(1400,palm(190)),F(1470,house(100,74,MK,win=3),2),F(1550,palm(150),2),F(1850,palm(210)),F(1780,palm(150),4),F(100,palm(200)),F(30,palm(150),4),F(170,bush(70,'lime'),6),F(-90,palm(170)),F(-190,house(90,66,MK2))]
    NOT[:]=[(60,360,586,736)] # garden plots on the near bank
    def plot(x,y,w,h,c,n): return g(pa(f'M{-w*.44} {-h} H{w*.44} L{w*.5} 0 H{-w*.5} Z','#A98352')+pa(f'M{-w*.44} {-h} H{w*.44} L{w*.445} {-h*.86} H{-w*.445} Z','#8E6A3E')+''.join(g(T.bush(w*.12,c),-w*.4+i*w*.8/(n-1),-h*.18) for i in range(n))+''.join(g(T.bush(w*.1,c),-w*.37+i*w*.74/(n-1),-h*.62) for i in range(n)),x,y)
    r=fr+stand(L)+plot(210,676,250,70,'green',6)+tufts(64,'#7DB45E','#69A14C',24)+stones(65,T.SAND,10,2)+blooms(66,['#FFFFFF','#F6C445'],14)+corner(T.agave(240),bush(280,'green')); NOT.clear(); return b,r
@scene
def plain(): # Arafah: a wide sandy plain, rows of white tents, the low rocky hill. Nobody on it, and nothing on top
    b=sky('#93CFEE','#E3F1EC','#FFEFC6',.36)+sun(1660,170)+cl(350,150,.65)+cl(1150,140,.6)+cl(-320,170,.7)
    b+=mts([(-420,820,130),(1500,820,150),(1880,600,130),(300,700,100)],'#D6BF9E','#C4AA87','#E6D3B6',352,seed=71)+curve(306,[(6,210,.6),(3,90,1)],'#EAD6AA')
    WT=('#FBF7EC','#DDD3BF','#C9A66B')
    b+=stand([(y,g(T.tent(w,*WT),x,y)) for i,(x,y,w) in enumerate([(X0+30+i*52,312+(i%2)*10,44+(i%3)*4) for i in range(49)]) if not 640<x<1000])
    G=('#A59A8C','#BEB4A4','#D8CFBF')
    hill=pa('M-230 0 Q-206 -44 -150 -56 Q-120 -92 -62 -96 Q-20 -122 36 -108 Q92 -104 116 -72 Q180 -58 206 -26 Q224 -14 232 0 Z',G[0])+pa('M-20 -112 Q36 -118 60 -106 Q100 -98 116 -72 Q180 -58 206 -26 Q224 -14 232 0 H70 Q96 -30 56 -52 Q20 -72 -20 -112 Z',G[1])+''.join(g(T.rock(w,G),x,y) for x,y,w in ((-150,-4,90),(-60,-30,74),(20,-6,100),(110,-30,70),(160,0,84),(-96,-52,54),(40,-60,60),(-210,2,50)))
    fr=gnd('#F0DFB4','#EBD6A6','#E2C994','#D6B982',72)
    L=[F(820,sh(250)+hill),F(560,sh(46)+T.tent(104,*WT)),F(450,sh(56)+T.tent(130,*WT),2),F(1080,sh(46)+T.tent(104,*WT)),F(1180,sh(50)+T.tent(116,*WT),2),F(1410,sh(56)+T.tent(130,*WT)),F(1530,sh(50)+T.tent(112,*WT),4),F(1850,sh(62)+T.tent(150,*WT)),F(1760,bush(56,'dry'),8),F(70,sh(62)+T.tent(150,*WT)),F(170,bush(54,'olive'),6),F(-110,sh(56)+T.tent(130,*WT)),F(1290,palm(120))]
    return b,fr+stand(L)+tufts(73,'#B0AE68','#98944F',18)+stones(74,G,18,3)+corner(bush(260,'dry'),T.rock(280,G))
