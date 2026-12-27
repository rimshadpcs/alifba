from land import *
import night
S={}
def scene(fn): S[fn.__name__]=fn; return fn
GREY=('#9AA4B0','#B4BDC8','#D0D7DF')
@scene
def ridge():
    b=sky('#9FCDE4','#E3EBDD','#FFEFD0')+sun(1650,190)+cl(360,170,.85)+cl(1090,150,.6)
    b+=mts([(-380,900,250),(420,900,210),(1500,1050,290)],'#D8C6A6','#C8B390','#E6D8BE',620,seed=14)
    b+=curve(430,[(34,300,.9),(9,110,2)],'#D6C49A')+''.join(curve(456+i*22,[(32-i*4,300,.9),(9-i,110,2)],c) for i,c in enumerate(('#C6B585','#D9C99F','#C1B07E','#D3C295')))
    b+=stand([(470,g(house(w,h,('#F3E4C6','#DCC79E','#FFF6E0'),dome=d),x,y)) for x,y,w,h,d in ((760,468,70,54,0),(830,462,60,70,1),(900,470,76,50,0),(965,476,58,62,0))])+''.join(g(T.tree(h,'olive'),x,y) for x,y,h in ((700,470,60),(1030,482,66),(1200,476,56),(300,470,64),(240,474,54)))
    fr=ground('#DCCBA6','#CFBC91','#C0AB7D','#AD9668',80); c=('#A39480','#BDAE98','#D8CCB9')
    L=[at(470,590,house(170,124,('#EFDDB8','#D3BC8C','#FBF0D6'),win=3,door='#3F7F9A')),at(610,590,house(110,160,('#F5E7CB','#DECBA3','#FFF8E6'),dome=True,door='#3F7F9A')),at(1200,568,tree(230,'olive')),at(1340,562,tree(180,'warm')),at(790,592,tree(170,'olive')),at(350,594,cypress(200)),at(70,562,cypress(230)),at(130,566,cypress(180)),at(1850,558,tree(220,'olive')),at(1470,562,sh(70)+T.rock(140,c)),at(960,584,sh(60)+T.rock(110,c)),at(700,594,sh(30)+T.pot(38,44)),at(-450,570,tree(220,'olive')),at(-260,578,house(150,110,('#EFDDB8','#D3BC8C','#FBF0D6'),win=3)),at(-90,570,cypress(200))]
    return b,fr+stand(L)+tufts(81,'#A3AE66','#8B9650',24)+stones(82,c,20,4)+blooms(83,['#FFFFFF','#F2C265'],10)+corner(bush(290,'olive'),T.rock(310,c))
@scene
def starfield():
    b=sky('#3E3F7E','#7B78B8','#E3B9C8')+stars(130,84,450,big=12)+TS(g(stars(18,184,170,big=2),0,-190))+moon(1650,190,54)
    q=random.Random(9)
    for x,y,r in ((560,150,20),(760,230,15),(960,310,22),(1160,220,17),(1340,150,20),(300,240,15)): b+=TS(halo(x,y,r*3.4,'#FFE9A6',.5)+g(fstar(r,'#F2B938','#FFE07A'),x,y,1,q.uniform(-10,10)))
    b+=mts([(-400,900,230),(500,1000,220),(1560,1000,270)],'#9A95C6','#8783B5','#AEA9D4',620,seed=15)+mist(410,120,'#E3BFD0',.6)+curve(480,[(24,260,.8),(8,100,2)],'#8B88BC')+treeline(484,'#7E7BAF',85,40,10,20)
    fr=ground('#8F92BE','#8084B2','#7276A4','#636793',86); c=('#61648F','#777AA6','#9497BF')
    L=[at(450,590,tree(240,'dusk').replace('#9A6B43','#6A5F88')),at(1230,566,tree(230,'dusk').replace('#9A6B43','#6A5F88')),at(1370,562,tree(170,'dusk').replace('#9A6B43','#6A5F88')),at(80,562,tree(210,'dusk').replace('#9A6B43','#6A5F88')),at(1850,558,tree(220,'dusk').replace('#9A6B43','#6A5F88')),at(700,590,sh(70)+T.rock(150,c)),at(800,592,sh(30)+T.rock(66,c)),at(1050,578,bush(120,'dusk')),at(560,594,bush(90,'dusk')),at(1490,562,sh(50)+T.rock(110,c)),at(-430,570,tree(220,'dusk').replace('#9A6B43','#6A5F88')),at(-200,576,sh(70)+T.rock(140,c))]
    return b,fr+stand(L)+tufts(87,'#6F9A9A','#5B8486',24)+stones(88,c,16)+blooms(89,['#F4E9FF','#FFE9B8'],18)+corner(T.rock(300,c),bush(280,'dusk'))
@scene
def coast():
    b=sky('#84CBEE','#CFECF5','#FFF5D8')+sun(1650,180)+cl(300,170,.9)+cl(1050,140,.7)+cl(-300,190,.8)
    b+=mts([(1500,760,110),(1800,500,80),(-420,600,100)],'#B4D3DC','#A3C5D0','#C8E0E6',440)
    fr=grad(X0,424,X1-X0,240,[(0,'#5AAFDD',1),(.55,'#4A9CD4',1),(1,'#6FBFE2',1)])+''.join(ln(f'M{x} {y} q18 -9 36 0 t36 0','#D9F0FA',4,.8) for x,y in ((-500,460),(-260,490),(-60,456),(160,500),(640,452),(820,500),(1010,470),(1240,498),(1420,458),(1740,492),(1000,530),(720,540),(1180,540)))
    fr+=g(g(P.sboat(),-256,-430),500,500,.36)
    # the beach curves up at both sides and leaves a bay in the middle, where the whale comes in
    B=lambda dy,q:f'M{X0} {534+dy} Q-300 {516+dy} 0 {530+dy} Q240 {540+dy} 420 {592+dy} Q700 {652+dy} 960 {640+dy} Q1220 {620+dy} 1420 {560+dy} Q1600 {516+dy} {X1} {520+dy} V{H} H{X0} Z'
    fr+=pa(B(-16,0),'#A9DDEE',.9)+pa(B(-6,0),'#FFFFFF',.95)+pa(B(4,0),'#F0E2B8')+curve(720,[(13,300,1),(6,130,2)],'#EAD8A8')+curve(830,[(18,340,3),(8,150,1)],'#E2CC96')+curve(950,[(20,280,2),(8,120,0)],'#D6BC82')
    L=[]
    for x,y,h in ((90,566,220),(190,572,160),(1770,562,170),(1850,560,230),(1500,574,200),(-480,570,210),(-120,570,190)): L.append(at(x,y,palm(h)))
    L+=[at(1580,572,bush(120,'green')),at(20,570,bush(110,'lime')),at(-300,574,bush(120,'green'))]
    shell=lambda:sea.scallop(44,'#F6B8A6','#E3937E'); q=random.Random(3)
    sh_=spots(90,9,lambda q,k:g(sea.scallop(44*k,*q.choice((('#F6B8A6','#E3937E'),('#FFF1DC','#E6CFA8'),('#F4CFE0','#D9A3BF')))),0,0,1,q.uniform(-20,20)))+spots(91,5,lambda q,k:g(sea.star(24*k,'#F08A5B','#F7B08A',q.uniform(0,70)),0,-12*k))
    return b,fr+stand(L)+tufts(92,'#8DB35E','#769C4A',14,0)+stones(93,T.SAND,12,0)+sh_+corner(T.rock(290,T.SAND),g(T.agave(230),0,0))
@scene
def courtyard(): # a quiet court of prayer: arches, the mihrab with its lamp, two trees
    b=sky('#A3D2E8','#E3EEE8','#FFF3DC')+sun(1660,180)+cl(300,160,.8)+cl(1200,150,.6)
    b+=mts([(-300,900,190),(700,1000,200),(1600,900,190)],'#D5CBB8','#C6BBA6','#E4DCCD',560)+treeline(420,'#A9C08E',94,40,14,26)
    ST=('#EFE4D0','#D6C7AB','#FBF5E8'); fr=rr(X0,392,X1-X0,190,0,ST[0])+rr(X0,378,X1-X0,22,0,ST[2])+rr(X0,400,X1-X0,9,0,ST[1])+rr(X0,366,X1-X0,14,0,ST[1])
    for i in range(16): # the arcade, its shade cool behind the arches
        x=X0+60+i*160
        if 780<x<1130: continue
        fr+=pa(arch(x-54,424,108,150),ST[2])+pa(arch(x-44,434,88,140),'#A99E90')+pa(arch(x-44,434,88,140),'#8D8378',.35)+pa(f'M{x-44} 574 V500 L{x+44} 540 V574 Z','#C9BDAA',.8)+rr(x-80-9,430,18,146,3,ST[1])+rr(x-80-1,430,10,146,2,ST[2])+rr(x-80-14,424,28,12,3,ST[2])
    # the mihrab
    M=960; wall=fr; fr=''; fr+=rr(M-170,300,340,280,6,ST[0])+rr(M-170,300,80,280,6,ST[1])+rr(M-184,286,368,22,5,ST[2])+pa(f'M{M-120} 288 Q{M-118} 190 {M} 176 Q{M+118} 190 {M+120} 288 Z','#4FA39C')+pa(f'M{M-120} 288 Q{M-118} 190 {M} 176 Q{M-56} 206 {M-60} 288 Z','#3A8A84')+fin(M,178,1)
    fr+=pa(arch(M-108,324,216,256),'#4FA39C')+pa(arch(M-96,336,192,244),'#F2C75C')+pa(arch(M-86,346,172,234),'#2F6F86')+pa(arch(M-86,346,60,234,60),'#26607A')+halo(M,440,120,'#FFE9A6',.8)+ln(f'M{M} 346 V392','#D9A33F',4)+g(qlantern(74),M,386)
    fr+=''.join(g(star8(0,0,13,'#4FA39C'),x,330) for x in (M-140,M+140))
    fr=wall+f'<g transform="translate({M*.2:.1f} {580*.2:.1f}) scale(.8)">{fr}</g>'
    fr+=rr(X0,574,X1-X0,16,0,ST[1]); fr+=rr(X0,582,X1-X0,H-582,0,'#E2D8C6') # paving that runs away from us
    for i,(y,c) in enumerate(((640,'#DBD0BC'),(730,'#E2D8C6'),(850,'#D8CCB6'),(1000,'#DFD4C0'))): fr+=rr(X0,y,X1-X0,H-y,0,c)
    fr+=''.join(ln(f'M{f(960+(x-960)*.55)} 586 L{f(960+(x-960)*(.55+.95*(H-586)/494))} {H}','#CBBDA4',4,.7) for x in range(-1500,3600,190))+''.join(ln(f'M{X0} {y} H{X1}','#CBBDA4',4,.7) for y in (640,730,850,1000))
    def pot_tree(h,c): return sh(60)+g(T.tree(h,c),0,-50)+pa('M-46 -62 H46 L36 0 H-36 Z','#C7774C')+pa('M-46 -62 H-16 L-14 0 H-36 Z','#A95E38')+rr(-52,-74,104,18,6,'#DE9166')
    L=[at(620,606,pot_tree(230,'green')),at(1300,590,pot_tree(230,'green')),at(90,584,pot_tree(210,'lime')),at(1850,584,pot_tree(220,'lime')),at(760,610,sh(26)+g(herb(44,44,'#F2A9BB'),0,0)),at(1165,596,sh(26)+g(herb(44,44,'#F2A9BB'),0,0)),at(-440,590,pot_tree(220,'green')),at(-120,588,pot_tree(200,'lime'))]
    return b,fr+stand(L)+corner(sh(140)+g(T.pot(180,150),0,0)+g(T.bush(230,'green','#F2A9BB'),0,-130),sh(140)+g(T.pot(180,150),0,0)+g(T.bush(230,'lime','#FFFFFF'),0,-130))
@scene
def olive():
    b=sky('#97CFE8','#D8ECE4','#FFF4D6')+sun(1650,190)+cl(340,170,.85)+cl(1080,150,.65)+cl(-300,180,.8)
    b+=mts([(-320,900,200),(620,1000,210),(1560,900,220)],'#BFD2B4','#AEC4A4','#D1E0C6')+curve(450,[(26,240,.3),(9,100,2)],'#C0D297')
    b+=stand([(y,g(T.tree(h,'olive'),x,y)) for i,(x,y,h) in enumerate([(X0+50+i*88+(i%3)*14,452+(i%2)*24,58+(i%3)*8) for i in range(28)])])+curve(502,[(20,210,2.2),(8,90,1)],'#B3C887')
    fr=ground('#C2D596','#B0C680','#9FB76D','#8BA55B',95)
    # a little stream comes down between the trees, passes under the way and on
    st=lambda w,c:pa(f'M{900-w*.3} 548 C{880-w*.4} 580 {980-w*.5} 620 {900-w*.6} 680 C{800-w*.8} 760 {1130-w} 860 {980-w*1.5} 1080 L{960-w*1.7} {H} H{960+w*1.7} L{980+w*1.5} 1080 C{1190+w} 850 {900+w*.8} 760 {960+w*.6} 680 C{1040+w*.5} 620 {920+w*.4} 580 {940+w*.3} 548 Z',c)
    fr+=st(66,'#E3D7AC')+st(46,'#6FB9E6')+st(22,'#97D2F3')+''.join(ln(f'M{x} {y} h{w}','#FFFFFF',5,.7) for x,y,w in ((900,740,40),(980,820,50),(1010,910,60),(920,980,60),(930,604,26)))
    def ol(h): return sh(h*.3)+T.tree(h,'olive','#5B6B3A','#8A7256')
    L=[at(420,592,ol(240)),at(620,594,ol(200)),at(1140,572,ol(220)),at(1330,564,ol(250)),at(1490,562,ol(180)),at(80,562,ol(220)),at(1850,558,ol(230)),at(770,592,sh(50)+T.rock(96,GREY)),at(1030,582,bush(90,'olive','#FFFFFF')),at(-480,570,ol(230)),at(-290,576,ol(200)),at(-90,570,ol(210))]
    NO.append((790,1160)); fr+=stand(L)+tufts(96,'#7FA455','#6B9044',24)+stones(97,GREY,10)+clumps(98,['#FFFFFF','#FFFFFF','#F9E9B0'],10)+blooms(99,['#FFFFFF'],24)+corner(bush(300,'olive','#FFFFFF'),bush(280,'warm','#FFFFFF')); NO.clear()
    return b,fr
@scene
def palmgrove(): # date palms and a stream, nothing else
    b=sky('#A2D6EC','#E2F0E2','#FFF2CE')+sun(1650,190)+cl(330,180,.8)+cl(1090,150,.6)
    b+=''.join(night.dunes(x,570,w,h,'#EFDDAE','#F8ECC8') for x,w,h in ((-350,900,130),(480,1000,120),(1560,1000,140)))+treeline(500,'#B4CF92',100,56,12,26)
    b+=stand([(504,g(palmk(h,h/150),x,506)) for x,h in ((-500,110),(-380,90),(-160,100),(180,96),(330,110),(700,100),(800,84),(1130,104),(1240,90),(1560,110),(1740,92))])
    fr=ground('#D9E0A2','#D2D592','#D9CC8C','#D2BE7A',101)
    s=lambda w,c:pa(f'M{X0} {566-w*.4} Q-300 {552-w*.4} 0 {566-w*.4} T600 {572-w*.4} T1200 {558-w*.4} T{X1} {552-w*.4} V{552+w*.4} Q1500 {566+w*.4} 1200 {558+w*.4} T600 {572+w*.4} T0 {566+w*.4} T{X0} {566+w*.4} Z',c)
    fr+=s(52,'#EBDDB0')+s(34,'#6FB9E6')+s(14,'#A3D8F3')
    L=[at(960,596,palm(262,1.5)),at(560,598,palm(230)),at(420,600,palm(180)),at(1240,582,palm(230)),at(1380,578,palm(170)),at(90,584,palm(220)),at(1850,576,palm(240)),at(-450,586,palm(230)),at(-150,586,palm(210))]
    L+=[at(1060,596,bush(110,'green')),at(860,602,bush(90,'lime')),at(660,602,bush(90,'green')),at(1480,576,bush(100,'lime')),at(330,604,T.reeds(70)),at(1150,592,T.reeds(64)),at(170,584,bush(80,'lime')),at(-300,588,bush(120,'green'))]
    return b,fr+stand(L)+tufts(102,'#7DB45E','#69A14C',30)+stones(103,T.SAND,12)+blooms(104,['#FFFFFF','#F6C445'],14)+corner(T.agave(250),bush(290,'green'))
@scene
def calm(): # soft early light over green country: palms and far hills, no building and no figure
    b=sky('#A9D9EE','#E6F2E6','#FFF0C8')+TS(halo(960,470,760,'#FFF3C4',.95))
    b+=TS(''.join(pa(f'M960 480 L{f(960+1500*math.sin(math.radians(a-4)))} {f(480-1500*math.cos(math.radians(a-4)))} L{f(960+1500*math.sin(math.radians(a+4)))} {f(480-1500*math.cos(math.radians(a+4)))} Z','#FFFBE6',.17) for a in range(-66,67,22)))
    b+=TS(ci(960,470,92,'#FFE08A')+ci(960,470,72,'#FFEDB4'))+cl(330,220,.9,'#FFFFFF','#F3EBD4')+cl(1560,200,1,'#FFFFFF','#F3EBD4')+cl(-300,200,.8,'#FFFFFF','#F3EBD4')
    b+=mts([(-380,900,210),(420,900,190),(1500,900,200)],'#C9DCC0','#BACFB1','#DAE8D1',620,seed=18)+curve(452,[(26,250,.7),(9,100,2)],'#CFE2B4')+curve(500,[(20,220,2.4),(8,90,0)],'#C1DAA2')+birds(700,250,.7,'#8FA595')
    fr=ground('#CFE4AE','#BDD798','#AACA84','#96BA70',105)
    L=[]
    for x,y,h in ((420,592,240),(520,594,180),(1330,566,240),(1440,564,180),(90,562,220),(1850,558,230),(-450,570,220),(-330,576,160),(-90,570,200)): L.append(at(x,y,palm(h)))
    L+=[at(640,594,bush(100,'lime','#FFFFFF')),at(1210,570,bush(110,'green','#FFFFFF')),at(1520,562,bush(80,'lime')),at(330,596,bush(90,'green')),at(170,566,bush(80,'lime'))]
    return b,fr+stand(L)+tufts(106,'#86B968','#72A655',30)+stones(107,GREY,8)+clumps(108,['#FFFFFF','#FFFFFF','#F9E3A0'],10)+blooms(109,['#FFFFFF','#F9E3A0'],28)+corner(bush(300,'lime','#FFFFFF'),bush(290,'green','#FFFFFF'))
