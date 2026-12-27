from land import *
import night
S={}
def scene(fn): S[fn.__name__]=fn; return fn
MUD=('#E9CE9F','#CDAA74','#F8E6C2'); MUD2=('#DDBB88','#C09A64','#F0D9AE'); PALE=('#F3E2C0','#DBC296','#FFF4DA')
def ziggurat(w): # a stepped mud-brick tower
    s=sh(w*.56); h=0
    for i,(a,b) in enumerate(((1,.24),(.76,.22),(.52,.2),(.3,.18))): s+=pa(f'M{f(-w*a/2)} {f(-h)} L{f(-w*a/2+w*.02)} {f(-h-w*b)} H{f(w*a/2-w*.02)} L{f(w*a/2)} {f(-h)} Z','#DDB886')+pa(f'M{f(-w*a/2)} {f(-h)} L{f(-w*a/2+w*.02)} {f(-h-w*b)} H{f(-w*a/2+w*a*.24)} V{f(-h)} Z','#C39C66')+rr(-w*a/2+w*.005,-h-w*b-5,w*a-w*.01,9,3,'#F2DCB0'); h+=w*b
    s+=pa(f'M{f(-w*.07)} 0 L{f(-w*.045)} {f(-w*.66)} H{f(w*.045)} L{f(w*.07)} 0 Z','#EFD5A6')+''.join(ln(f'M{f(-w*.062+i*w*.002)} {f(-i*w*.05-6)} H{f(w*.062-i*w*.002)}','#C39C66',2.6) for i in range(13))
    return s+pa(arch(-w*.035,-h+w*.05,w*.07,w*.1),'#7A5230')
@scene
def city(): # the sky is kept clear: his star, moon and sun are found in it
    b=sky('#F0A98F','#FAD3A8','#FFF0CF')+TS(halo(960,560,620,'#FFE7B0',.7))+cl(-300,220,.9,'#FFE9D8','#F6CDB4')+cl(140,300,.6,'#FFE9D8','#F6CDB4')+cl(1790,300,.7,'#FFE9D8','#F6CDB4')
    b+=mts([(-420,700,170),(300,900,150),(1500,900,180)],'#EDC29D','#E2B28C','#F5D3B2')+curve(520,[(9,150,1),(5,70,2)],'#E7BE90')
    b+=stand([(540,g(house(w,h,('#EFCB9C','#DDB483','#F8DFB8')),x,540)) for x,w,h in ((-520,110,70),(-400,90,100),(-240,120,64),(70,100,80),(330,90,70),(820,120,96),(930,90,66),(1040,110,110),(1160,90,74),(1470,110,90),(1590,90,64),(1820,120,90))])
    fr=ground('#EBD3A6','#DFC38F','#D3B37B','#C3A069',20)
    L=[at(560,578,ziggurat(330)),at(870,580,house(150,118,MUD,win=3)),at(1010,572,house(110,160,PALE,dome=True)),at(1130,570,house(150,104,MUD2,win=3)),at(1420,566,house(140,150,MUD,win=3)),at(1540,572,house(110,90,PALE)),at(-330,574,house(160,130,MUD,win=3)),at(-470,572,house(110,170,PALE,dome=True)),at(-190,576,house(120,90,MUD2))]
    for x,y,h in ((370,586,190),(1270,566,200),(780,584,140),(1850,560,190),(90,566,170),(-60,572,150)): L.append(at(x,y,palm(h)))
    L+=[at(430,592,sh(28)+T.pot(38,44)),at(1212,574,sh(24)+T.pot(34,38)),at(720,590,bush(80,'dry'))]
    return b,fr+stand(L)+tufts(21,'#A3A866','#8B9150',18)+stones(22,T.SAND,16)+corner(T.agave(230),bush(250,'dry'))
@scene
def dusk():
    b=sky('#1E2A5C','#3F4687','#8C73A6')+stars(110,23,480,big=8)+TS(g(stars(16,123,170,big=1),0,-190))+moon(1640,190,60)+cl(420,250,.9,'#5E5E9A','#4E5089',.7)+cl(1180,190,.7,'#5E5E9A','#4E5089',.7)
    b+=mts([(1080,760,240),(1560,900,310),(-500,600,150)],'#4F5590','#454A82','#6268A4')+curve(505,[(12,190,1),(6,80,2)],'#474C82')
    N1=('#6F6A9C','#57538A','#8984B2'); N2=('#7D74A2','#625A8D','#968DB8'); lit='#FFD072'
    b+=stand([(545,g(house(w,h,('#5F5C93','#514E84','#706DA3'),lit),x,546)) for x,w,h in ((-450,100,90),(-200,110,70),(70,90,100),(420,110,86),(560,90,120),(850,100,70))])
    fr=ground('#5E5C8E','#535283','#494977','#3F406B',24); L=[]
    for x,y,w,h,c,d in ((-520,574,130,120,N2,0),(-370,578,150,96,N1,0),(-120,574,130,150,N2,1),(60,562,130,110,N1,0),(420,586,150,130,N2,0),(570,588,120,90,N1,1),(700,586,130,160,N2,0),(840,580,120,96,N1,0)): L+=[(y-1,halo(x,y-h*.3,w*.95,'#FFC75E',.32)),at(x,y,house(w,h,c,lit,dome=bool(d)))]
    c=('#3C4070','#4E5284','#686CA0')
    L+=[at(340,586,palm(170)),at(950,574,palm(150)),at(-240,574,palm(180))]
    L=[(y,s.replace('#4F9A57','#36587A').replace('#6BB566','#467090').replace('#3F8449','#2E4A6C').replace('#A97B4C','#5B5078').replace('#8C6238','#4A4168').replace('#B4582E','#5B5078') if 'B4582E' in s else s) for y,s in L]
    L+=[at(1150,566,sh(60)+T.rock(130,c)),at(1290,560,tree(170,'night',None).replace('#9A6B43','#4F476E')),at(1450,564,sh(90)+T.rock(210,c)),at(1560,572,sh(50)+T.rock(100,c)),at(1840,562,tree(200,'night').replace('#9A6B43','#4F476E')),at(1760,566,bush(110,'night'))]
    return b,fr+stand(L)+tufts(25,'#4F7C8A','#406A7C',20)+stones(26,c,16)+corner(bush(270,'night'),T.rock(300,c))
@scene
def makkah(): # the empty valley: the Kaaba is what the child builds
    b=sky('#93CDEB','#D3EBF0','#FFF2D4')+sun(1640,190)+cl(420,170,.7)+cl(1080,220,.55)
    b+=mts([(-420,800,300),(380,900,290),(1130,820,330),(1720,700,260)],'#D9C3A3','#CBB291','#E8D6B9',620,seed=6)+mts([(-120,640,190),(760,620,170),(1450,640,200)],'#C6AB87','#B5986F','#DAC29D',620,seed=8)
    fr=ground('#EBD6A8','#E0C791','#D5B87D','#C8A86B',28); c=('#A08F78','#BBAA91','#D6C8B0')
    L=[at(1160,570,sh(70)+T.well(130)),at(520,584,tentb(210)),at(700,590,sh(40)+T.pot(40,46)),at(420,590,tree(150,'dry')),at(1380,564,tree(180,'dry')),at(90,564,sh(100)+T.rock(210,c)),at(-60,572,sh(60)+T.rock(120,c)),at(930,584,sh(50)+T.rock(96,c)),at(1850,560,sh(110)+T.rock(240,c)),at(1755,568,sh(50)+T.rock(100,c)),at(-320,574,tentb(170)),at(-480,570,tree(170,'dry')),at(1270,566,bush(80,'dry')),at(-200,576,bush(80,'dry'))]
    return b,fr+stand(L)+tufts(29,'#A3A866','#8B9150',16)+stones(30,c,24,5)+corner(T.rock(320,c),T.rock(300,c))
@scene
def pasture():
    b=sky('#8FD0F0','#CDEBF4','#FFF7DC')+sun(1650,190)+cl(330,190,.9)+cl(1000,140,.8)+cl(-280,180,.9)
    b+=mts([(-300,900,190),(700,1000,210),(1600,900,200)],'#BBDCC6','#AACFB9','#CFE9D3')+curve(440,[(26,210,.2),(10,90,1)],'#B9DF9E')+treeline(446,'#A5D090',31,34,12,26,X0,600)+curve(488,[(24,250,2),(10,110,.4)],'#ABD78C')
    b+=stand([(480,g(sheep(.09,i%2==1),x,y)) for i,(x,y) in enumerate(((1010,470),(1080,462),(1150,474),(1230,466),(-180,476)))])
    fr=ground('#B7DF8D','#A0D077','#8CC265','#79B156',32)
    L=[at(520,584,tentb(290,'#D8A35C','#B98242','#FFF1D3')),at(330,594,sh(50)+T.fence(1,1)) if 0 else at(715,592,sh(40)+T.pot(42,48)),at(350,590,tree(190,'green'))]
    for x,y,k,q in ((860,590,.2,0),(985,582,.24,1),(1130,574,.21,0),(1780,566,.2,1),(-360,582,.22,0),(-200,584,.2,1)): L.append(at(x,y,sh(190*k)+sheep(k,bool(q))))
    for x,y,h,c_ in ((1280,562,250,'green'),(1430,558,190,'lime'),(1860,558,220,'green'),(70,560,220,'lime'),(-500,566,230,'green'),(-60,564,180,'green')): L.append(at(x,y,tree(h,c_)))
    L+=[at(1540,564,bush(120,'lime')),at(160,566,bush(100,'green'))]
    return b,fr+stand(L)+tufts(33,'#6FB554','#5CA246',28)+stones(34,('#9AA4B0','#B4BDC8','#D0D7DF'),8)+clumps(35,['#F6C445','#FFFFFF'],8)+blooms(36,['#F6C445','#FFFFFF'],24)+corner(bush(290,'lime','#FFFFFF'),bush(280,'green','#F6C445'))
@scene
def homestead():
    b=sky('#9BD0E6','#D9EDE6','#FFF3D0')+sun(1650,200)+cl(420,170,.8)+cl(1120,210,.65)+cl(-300,190,.8)
    b+=mts([(-350,800,180),(600,1000,200),(1500,900,190)],'#C6D3AE','#B7C69E','#D7E1C1')
    b+=curve(440,[(20,230,1.2),(8,90,1)],'#C9D592')
    q=random.Random(4) # ploughed terraces on the hill
    b+=''.join(curve(468+i*20,[(20-i*3,230,1.2),(8-i,90,1)],c) for i,c in enumerate(('#B6C67C','#CBD48C','#B0C176','#C3CE86')))+treeline(446,'#A9BA76',37,30,11,22,500,1400)
    fr=ground('#CFD894','#BFCA80','#AFBB6E','#9DAA5E',38)
    def patch(w): return sh(w*.52,.08)+pa(f'M{f(-w*.5)} 0 L{f(-w*.42)} -40 H{f(w*.42)} L{f(w*.5)} 0 Z','#B08A5A')+''.join(ln(f'M{f(-w*.45+j*.02*w)} {-7-j*13} H{f(w*.45-j*.02*w)}','#8FB254',6)+''.join(ci(-w*.42+i*w*.093,-12-j*13,7-j,'#6FA049') for i in range(10)) for j in range(3))
    L=[at(560,584,patch(300)),at(820,584,sh(70)+T.well(130)),at(1080,574,tentb(230,'#B5694C','#955039','#F6E3C0')),at(1240,570,sh(38)+T.pot(40,46)),at(370,588,tree(200,'olive')),at(960,582,bush(90,'olive')),at(1360,562,tree(220,'olive')),at(1480,560,tree(170,'warm')),at(1850,558,tree(210,'olive')),at(80,562,tree(210,'warm')),at(170,566,bush(90,'olive')),at(-470,570,tree(220,'olive')),at(-290,578,patch(240)),at(-90,570,tree(180,'olive')),at(1530,566,T.fence(1,40) if 0 else bush(90,'olive'))]
    return b,fr+stand(L)+tufts(39,'#8BA653','#769144',28)+stones(40,('#A39A7C','#BDB596','#D6CFB4'),14)+blooms(41,['#FFFFFF','#F6C445'],12)+corner(bush(300,'olive'),bush(280,'warm'))
@scene
def nile():
    b=sky('#93CFEA','#DCEEE4','#FFEFC2')+sun(1640,190)+cl(380,180,.75)+cl(1080,150,.6)
    b+=''.join(night.dunes(x,560,w,h,'#F0D9A2','#F8E8BE') for x,w,h in ((-350,800,110),(520,900,120),(1450,950,130)))
    b+=treeline(476,'#9CC07E',42,70,10,20)+stand([(480,g(palmk(h,h/150),x,484)) for x,h in ((-480,80),(-420,66),(40,84),(100,70),(620,76),(680,90),(740,70),(1240,86),(1300,72),(1800,84))])
    b+=grad(X0,480,X1-X0,70,[(0,'#8CCBE8',1),(1,'#5FA9D8',1)])+''.join(ln(f'M{x} {y} q18 -7 36 0 t36 0','#D5EEF8',4,.85) for x,y in ((-400,502),(-120,516),(180,500),(420,516),(700,500),(960,514),(1200,502),(1480,516),(1720,502)))
    b+=stand([(514,g(P.sboat() if 0 else '',0,0))])+g(g(C_['small_boat'],-256,-440),930,520,.16)
    fr=curve(546,[(6,240,1)],'#8DBB6A')+ground('#EACB72','#E0BB5C','#D3A94B','#C2963D',43,556)
    L=[]
    def field(x,y,n,h): return [(y+j*13,''.join(g(wheat(h*(.9+j*.08)),x+i*30+(j%2)*15,y+j*13) for i in range(n))) for j in range(3)]
    L+=field(330,570,14,60)+field(1240,552,12,56)+field(-520,560,13,58)
    c=('#E3BD83','#C89C5E','#F5DCAC')
    for x,y,w,h in ((830,586,130,92),(970,582,150,112),(1110,576,130,92)): L.append(at(x,y,house(w,h,c,dome=True,win=0,door='#7A4F2C')))
    for x,y,h in ((770,592,210),(1200,570,190),(1850,560,220),(1760,566,160),(90,562,210),(-20,566,160)): L.append(at(x,y,palm(h)))
    near=stand([(y,g(wheat(h),x,y)) for x,y,h in ((60,900,120),(110,930,130),(20,960,140),(160,968,130),(90,1000,150),(1870,900,120),(1810,940,130),(1900,960,140),(1760,985,130),(1850,1010,150))])
    return b,fr+stand(L)+tufts(44,'#B7A24A','#9E8A38',18)+stones(45,T.SAND,12)+near
C_={**P.C,**O.C}
