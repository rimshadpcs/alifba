from land import *
import night
S={}
def scene(fn): S[fn.__name__]=fn; return fn
GREY=('#9AA4B0','#B4BDC8','#D0D7DF')
@scene
def spring(): # soft country, one tent; the spring itself bursts out in the game
    b=sky('#A6D8EC','#DDF0EA','#FFF6DA')+sun(1650,190)+cl(360,180,.85)+cl(1060,150,.6)+cl(-250,200,.8)
    b+=mts([(-300,900,200),(560,900,230),(1500,1000,240)],'#C3DCC3','#B2CEB4','#D6E8D2')+curve(452,[(24,260,.6),(9,100,2)],'#CBE3AC')+treeline(454,'#B5D398',50,30,12,24,700,1920)+curve(500,[(20,210,2.6),(8,90,.2)],'#BEDC9B')
    fr=ground('#C9E3A2','#B5D58C','#A1C677','#8DB565',51)
    L=[at(500,586,tree(280,'green')),at(1140,572,tentb(270,'#B98A5E','#9A6E46','#F3E3C6')),at(940,580,sh(50)+T.rock(100,GREY)),at(1010,584,sh(30)+T.rock(56,GREY)),at(1400,562,tree(210,'lime')),at(1290,568,sh(36)+T.pot(38,44)),at(80,562,tree(210,'lime')),at(1850,558,tree(230,'green')),at(350,592,bush(100,'lime')),at(660,590,bush(90,'green')),at(1500,562,bush(110,'green')),at(-460,568,tree(230,'green')),at(-200,574,tree(180,'lime')),at(-330,580,bush(110,'green'))]
    return b,fr+stand(L)+tufts(52,'#7DB45E','#69A14C',30)+stones(53,GREY,12)+blooms(54,['#FFFFFF','#FFFFFF','#F9D76B'],30)+clumps(55,['#FFFFFF','#F9E3A0'],6)+corner(bush(300,'lime','#FFFFFF'),bush(270,'green'))
@scene
def madyan(): # market day: stalls, houses, goods; no people
    b=sky('#9AD0E8','#E0EDE4','#FFEFD0')+sun(1650,190)+cl(420,180,.75)+cl(1100,150,.6)
    b+=mts([(-380,800,190),(500,900,180),(1500,900,210)],'#E3CDAE','#D5BC9A','#EEDDC3')
    b+=stand([(548,g(house(w,h,('#EFDCBB','#DDC59C','#F9ECD2'),dome=d),x,548)) for x,w,h,d in ((-480,130,90,0),(-300,100,120,1),(60,110,110,0),(420,120,130,1),(560,100,90,0),(760,130,110,0),(900,90,140,0),(1030,120,96,1),(1180,110,120,0),(1330,130,90,0),(1480,100,130,1),(1800,130,110,0))])
    fr=ground('#EBD5B2','#DFC59C','#D3B586','#C4A26F',56)
    def rug(w,a,c): return pa(f'M{f(-w*.5)} 0 L{f(-w*.44)} -26 H{f(w*.44)} L{f(w*.5)} 0 Z',a)+pa(f'M{f(-w*.42)} -5 L{f(-w*.38)} -21 H{f(w*.38)} L{f(w*.42)} -5 Z',c)
    L=[at(480,590,stall(200,'#D2584A',('#F2A33A','#E8573F','#8FBF4E','#F2C445'))),at(740,592,stall(190,'#2F9E96',('#B5533C','#E0B040','#7A4F9A'))),at(1010,582,stall(196,'#E2A32F',('#6FA849','#E8573F','#F2A33A','#C97AA0'))),at(1270,568,stall(190,'#4F7FC4',('#D98A4A','#F2C445','#B5533C')))]
    L+=[box('date_basket',615,602,.16),box('spice_sack',872,596,.16),box('date_basket',1142,582,.15),box('spice_sack',355,600,.17),(603,g(rug(120,'#B5533C','#F2D9A8'),870,606) if 0 else ''),at(1400,564,sh(60)+g(T.pot(40,48),-22,0)+g(T.pot(32,36,'#C98F5A','#AC7440','#E0B07C'),20,4)),at(90,564,palm(200)),at(1500,562,palm(180)),at(1850,560,palm(200)),at(-120,572,palm(170)),at(-420,580,stall(190,'#D2584A',('#F2A33A','#8FBF4E','#F2C445'))),at(-240,580,sh(50)+T.pot(44,52))]
    return b,fr+stand(L)+tufts(57,'#B0AA62','#98924E',14)+stones(58,T.SAND,14)+corner(sh(120)+g(T.pot(130,150),30,0)+g(T.pot(100,110,'#C98F5A','#AC7440','#E0B07C'),130,6),T.agave(230))
@scene
def egypt(): # no river or sea here: the steps draw them
    b=sky('#8FCFEA','#DFF0E6','#FFEFC4')+sun(1650,190)+cl(300,170,.7)+cl(1120,150,.55)
    b+=''.join(night.dunes(x,590,w,h,'#F0DAA2','#F8E9BF') for x,w,h in ((-420,900,110),(300,800,100),(1500,1000,130)))
    b+=pyramid(620,440,250,'#D9B878','#EFD59C',580)+pyramid(900,330,180,'#D9B878','#EFD59C',580)+pyramid(400,240,130,'#DDBE82','#F1DAA6',580)
    b+=''.join(night.dunes(x,600,w,h,'#EBD093','#F5E2B0') for x,w,h in ((560,700,60),(1050,700,70),(-60,600,60)))
    fr=ground('#F0DCA4','#E8CE8C','#DEBF77','#CFAC61',59); L=[box('palace',1240,576,.5)]
    for x,y,h in ((1060,574,190),(1430,562,200),(1510,566,150),(90,564,220),(180,570,150),(1850,560,220),(400,590,160),(-450,568,210),(-360,574,150),(-90,572,190)): L.append(at(x,y,palm(h)))
    L+=[at(530,592,g(T.reeds(90),-14,0)+g(T.reeds(70),30,2)),at(590,592,bush(80,'green')),at(960,582,sh(44)+T.pot(42,50)),at(-240,580,T.reeds(90)),at(1130,574,bush(70,'green')),at(1350,570,bush(80,'green'))]
    return b,fr+stand(L)+tufts(60,'#B3B062','#9A974C',16)+stones(61,T.SAND,18)+corner(g(T.reeds(190),20,0)+g(T.reeds(150),90,0)+bush(200,'green'),g(palmk(170,1.25),-10,0) if 0 else T.agave(250))
@scene
def tur():
    b=sky('#C3A7B6','#EBD0C0','#FFEAD0')+TS(halo(960,330,560,'#FFF1D6',.85))+cl(330,190,.9,'#FBEDE4','#E5CFC8')+cl(1600,170,1,'#FBEDE4','#E5CFC8')
    b+=mts([(-420,900,250),(260,800,220),(1640,900,260)],'#CDB3A2','#BEA290','#DEC9B9',620,seed=2)+mts([(960,1250,385)],'#9C8475','#866F62','#B9A08F',640,seed=12)+mist(470,120,'#F6DFCB',.7)
    fr=ground('#CDB89C','#BFA789','#B09677','#9C8265',62); c=('#7F7468','#9A8E80','#B9AD9E'); L=[]
    for x,y,w,q in ((470,588,200,0),(640,590,150,1),(1130,572,170,1),(1300,564,210,0),(1440,564,130,1),(-300,576,200,0),(-460,574,150,1)): L.append(at(x,y,tentb(w,*(('#B08763','#8F6A49','#EBD8BC') if q else ('#A9604A','#884A38','#EBD8BC')))))
    L+=[at(100,564,sh(100)+T.rock(200,c)),at(1850,560,sh(110)+T.rock(230,c)),at(860,586,sh(50)+T.rock(100,c)),at(960,582,tree(140,'dry')),at(360,594,tree(150,'dry')),at(-110,572,sh(80)+T.rock(160,c)),at(755,590,sh(30)+T.pot(36,42))]
    return b,fr+stand(L)+tufts(63,'#92945C','#7A7D49',18)+stones(64,c,24,5)+corner(T.rock(330,c),T.rock(300,c))
@scene
def steppe():
    b=sky('#A9CBE0','#E9E6CF','#FFEBBF')+sun(1640,230,'#FFCE58','#FFE38C')+cl(380,180,.9,'#FFFBEF','#EDE3CC')+cl(1050,150,.7,'#FFFBEF','#EDE3CC')+birds(760,250,.8,'#8A8570')
    b+=mts([(-350,900,170),(700,1100,190),(1700,900,180)],'#D2CDA4','#C3BD91','#E0DCBB')+curve(462,[(26,280,1.6),(8,110,0)],'#CFC98F')+curve(506,[(22,220,3.2),(8,90,1)],'#C4BE80')
    b+=stand([(506,g(house(w,h,('#EADDB4','#D2C391','#F6EDCF')),x,500)) for x,w,h in ((560,70,48),(630,54,60),(690,66,44))])+g(T.tree(74,'dry'),750,500)+g(T.tree(60,'dry'),510,502)
    fr=ground('#D8D19C','#C9C184','#B9B071','#A59C5E',65); q=random.Random(5)
    c=('#A39A7C','#BDB596','#D6CFB4'); P2=['#B57FCB','#CDA2DE','#9A68B4']
    L=[at(430,590,tree(250,'dry')),at(1220,568,tree(230,'dry')),at(1370,564,tree(160,'dry')),at(900,584,house(160,116,('#EADDB4','#CDBD8A','#F8F0D6'),win=2,door='#7A5AA0')),at(1020,580,T.fence(1,60)),at(70,562,tree(200,'dry')),at(1850,558,tree(220,'dry')),at(-430,570,tree(230,'dry')),at(-200,576,sh(60)+T.rock(120,c)),at(700,592,sh(50)+T.rock(96,c))]
    for x,y in ((560,592),(620,596),(780,590),(1110,574),(1480,560),(1540,564),(160,572),(-320,580),(-90,574)): L.append((y+1,''.join(g(T.flower(q.uniform(34,50),q.choice(P2)),x+dx,y+dy) for dx,dy in ((-30,0),(-12,-5),(8,2),(28,-3)))))
    return b,fr+stand(L)+tufts(66,'#9EA056','#868945',30)+stones(67,c,14)+clumps(68,P2,11)+blooms(69,P2,24)+corner(bush(300,'dry','#B57FCB'),bush(270,'dry','#CDA2DE'))
@scene
def highland():
    b=sky('#84C6EC','#CDE9F4','#FDF6DE')+sun(1650,190)+cl(280,160,.8)+cl(900,140,.6)
    b+=mts([(-380,900,340),(380,1050,400),(1180,980,350),(1760,900,300)],'#A5BFCB','#8FABBA','#BFD3DB',620,True,seed=7)+mist(430,130,'#DDEFEA',.7)
    b+=curve(470,[(28,240,.4),(9,100,2)],'#A8D49C')+stand([(480,g(T.pine(h,('#6FAE8C','#84BF9C')),x,480+dy)) for x,h,dy in ((-520,70,0),(-470,90,4),(60,80,2),(110,100,6),(160,76,4),(760,84,4),(810,100,2),(1010,80,0),(1350,96,2),(1400,76,6),(1780,90,2),(1840,72,0))])+curve(506,[(20,200,2),(8,90,0)],'#9ACB8D')
    b+=birds(1130,230,1.25,'#5D7386')+birds(640,190,.8,'#7D93A4')
    fr=ground('#A9DA9C','#92CB86','#7DBA74','#69A763',70); L=[]; pc=('#3F8A6B','#57A080')
    for x,y,h in ((440,590,230),(530,586,170),(1290,564,220),(1390,562,170),(80,562,220),(1850,558,230),(-480,568,230),(-380,574,170),(-100,572,190)): L.append(at(x,y,pine(h,pc)))
    L+=[at(760,592,sh(70)+T.rock(140,GREY)),at(860,592,sh(30)+T.rock(60,GREY)),at(1090,574,bush(120,'green','#FFFFFF')),at(1490,560,bush(110,'green')),at(620,592,bush(90,'green'))]
    return b,fr+stand(L)+tufts(71,'#5DAE6A','#4A9A58',30)+stones(72,GREY,16)+blooms(73,['#FFFFFF','#BFD9F5','#FFFFFF'],28)+clumps(74,['#FFFFFF','#A9CBF0'],6)+corner(T.rock(300,GREY),bush(290,'green','#FFFFFF'))
@scene
def antvalley():
    b=sky('#F2C08D','#FBE2B4','#FFF4D8')+sun(1650,200,'#FFCB52','#FFE38C')+cl(360,190,.8,'#FFF6E6','#F6DDB8')+cl(1080,150,.6,'#FFF6E6','#F6DDB8')
    b+=mts([(-380,900,300),(1660,1100,330),(120,800,260)],'#E3BE8E','#D3AA78','#F0D3AA',620,seed=10)+curve(500,[(22,260,1),(8,100,2)],'#E2C08A')
    b+=stand([(516,g(g(P.nest(),-256,-474),x,y,k)) for x,y,k in ((620,512,.1),(700,506,.07),(1080,512,.09),(1160,506,.06))])
    fr=ground('#E9CB98','#DEBB82','#D1AB6F','#BF965A',75); L=[]
    for x,y,k in ((470,592,.34),(620,594,.22),(1000,582,.3),(1330,564,.36),(1470,564,.2),(-380,578,.34),(-230,580,.2)): L.append(box('ant_nest',x,y,k))
    for x,y,h in ((800,590,210),(890,586,150),(1180,570,190),(90,564,210),(1850,560,210),(-90,570,180)): L.append(at(x,y,palm(h)))
    L+=[at(1090,576,bush(90,'dry')),at(720,592,bush(80,'dry')),at(360,592,sh(40)+T.rock(76,T.SAND))]
    crumbs=''.join(el(x,way(x)+dy,5,3.5,'#A87B45') for x,dy in ((560,72),(584,75),(608,73),(632,76),(656,74),(680,77),(704,75)))
    return b,fr+stand(L)+tufts(76,'#A9A862','#908F4C',22)+stones(77,T.SAND,18)+corner(T.agave(250),T.rock(290,T.SAND))
