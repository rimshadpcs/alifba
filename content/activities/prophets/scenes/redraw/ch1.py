from land import *
S={}
def scene(fn): S[fn.__name__]=fn; return fn
GR=('#A9DB86','#8FCB6F','#7CBC5E','#69AB50')
@scene
def garden():
    b=sky('#8FD3F2','#CDEDF5','#FFF6DA')+sun()+cl(330,190,.9)+cl(1010,150,.7)+cl(-250,210,.8)
    b+=mts([(-350,620,230),(620,760,270),(1240,620,220)],'#B9DFD0','#A6D3C4','#CBEAD9')
    b+=curve(452,[(26,190,.6),(12,83,2)],'#B5DFA6')+treeline(452,'#A2D397',4,46,16,36)+curve(500,[(20,230,2.4),(10,90,1)],'#A5D88F')
    fr=ground(*GR,1)
    # a stream falls from the hill into the pool
    fall=pa('M640 404 Q700 380 764 404 L786 556 H616 Z','#8FA79A')+pa('M640 404 Q700 380 764 404 L770 446 Q704 424 632 446 Z','#A5D88F')+pa('M676 408 Q702 398 728 408 L738 566 H664 Z','#A9DCF2')+ln('M690 414 L684 560 M706 408 V560 M720 416 L724 556','#FFFFFF',5,.75)
    L=[(556,fall),(572,el(702,574,196,26,'#E9D9AC')+el(702,574,182,21,'#6FB9E6')+el(712,578,150,13,'#97D2F3')+el(702,564,60,8,'#FFFFFF',0,.8)+g(T.lily(44,1),800,578)+g(T.lily(34),604,576)+g(T.reeds(64),542,578)+g(T.reeds(52),872,576,1,0,True))]
    for x,y,h,c,fz in ((-480,566,230,'green','#E8573F'),(-240,572,200,'lime',None),(-90,560,170,'green','#F6A83C'),(110,556,240,'green','#E8573F'),(430,560,190,'lime','#F6C445'),(1010,562,250,'green','#F6A83C'),(1240,558,200,'blossom',None),(1430,562,230,'lime','#E8573F'),(1850,558,230,'green','#F6A83C')): L.append(at(x,y,tree(h,c,fz)))
    for x,y,w,c,d in ((250,570,110,'green','#F2A9BB'),(1130,570,120,'lime','#FFFFFF'),(1570,562,130,'green','#F2A9BB'),(-360,570,120,'lime','#FFFFFF')): L.append(at(x,y,bush(w,c,d)))
    fr+=stand(L)+tufts(2,'#5CA648','#4A9240')+stones(3,('#9AA4B0','#B4BDC8','#D0D7DF'),9)+clumps(4,['#F28FB1','#FFFFFF','#F6C445'],9)+blooms(5,['#F28FB1','#FFFFFF','#FFD66B'],20)
    return b,fr+corner(bush(300,'green','#F2A9BB'),bush(280,'lime','#FFFFFF'))
@scene
def heights():
    b=sky('#4F4C8C','#8D82BE','#F1C3C4')+stars(70,3)+TS(g(stars(12,103,170),0,-190))+moon(1660,190)
    b+=mts([(-380,760,330),(360,820,340),(1640,760,280)],'#A9A4D0','#9891C2','#C0B9DE',620,'#E9E4F6',5)
    b+=mist(380,180,'#E9CBD6',.7)+cl(80,452,1.5,'#F3DCE4','#DDC2D6',.9)+cl(1240,462,1.6,'#F3DCE4','#DDC2D6',.9)+cl(-420,470,1.4,'#F3DCE4','#DDC2D6',.9)
    b+=mts([(1130,1050,390)],'#7D78AE','#6A659C','#9A94C6',640,'#FFFFFF',9)+TS(halo(1160,168,150,'#FFE9A6',.8)+g(fstar(34,'#F2B938','#FFE07A'),1160,168))
    b+=cl(860,530,1.7,'#F6E4EA','#DFC9DC')+cl(1330,540,1.5,'#F6E4EA','#DFC9DC')
    f_=ground('#A9AFC6','#989FBA','#878EAC','#767D9D',4,540); c=('#6D7494','#8890AE','#A8AFC8'); L=[]
    pc=('#4C6F7E','#638896')
    for x,y,h in ((-520,560,190),(-430,570,150),(-160,560,180),(60,556,200),(150,566,150),(430,566,170),(1190,560,150),(1420,556,210),(1510,566,160),(1840,560,200)): L.append(at(x,y,pine(h,pc)))
    for x,y,w in ((-300,574,150),(330,580,120),(1330,574,170),(1730,566,140)): L.append(at(x,y,sh(w*.5)+T.rock(w,c)))
    f_+=stand(L)+tufts(5,'#6F9080','#5C7C70',24)+stones(6,c,20,4)+blooms(8,['#E9DDF6','#C9B6EA'],14,2)
    return b,f_+corner(T.rock(300,c),T.rock(340,c))
@scene
def shore():
    b=sky('#7F9DB8','#B3CAD8','#E3E9E4')+TS(halo(1560,260,360,'#FFF3D0',.7))+cl(1560,210,1.7,'#EEF3F5','#C6D5DF')+cl(1240,150,1.3,'#DCE6EC','#B4C6D3')+cl(180,170,1.6,'#DCE6EC','#B4C6D3')+cl(620,240,1.1,'#EEF3F5','#C6D5DF')+cl(-330,190,1.5,'#DCE6EC','#B4C6D3')
    b+=mts([(-420,600,130),(420,700,150)],'#A9C3CB','#9AB7C1','#BCD2D7',470)
    b+=grad(X0,436,X1-X0,200,[(0,'#7FB4D2',1),(1,'#5A9CC6',1)])+''.join(ln(f'M{x} {y} q18 -9 36 0 t36 0','#CFE6F1',4,.8) for x,y in ((-480,470),(-200,500),(60,466),(300,494),(560,462),(820,486),(1080,464),(1330,492),(1560,468),(1790,486),(930,518),(180,520)))
    f_=ground('#CFD9A8','#B7CD98','#A2BF8B','#8DAE7C',7,552)+pa('M-600 556 Q-300 536 0 552 T640 546 T1240 552 T1920 544 V566 Q1500 556 1240 570 T640 564 T0 570 T-600 572 Z','#F1E5BF')
    def logs(n): return sh(100)+''.join(rr(-92+j*20,-34-j*30,184-j*40,30,15,('#A8754A','#B98453')[(i)%2])+ci(92-j*20-15,-19-j*30,13,'#E3BE8C')+ci(92-j*20-15,-19-j*30,6,'#C99A63') for i,j in enumerate(range(n)))
    def planks(): return sh(96)+''.join(rr(-90+((i*7)%3)*6,-15-i*15,176,13,3,c) for i,c in enumerate(('#B07A4A','#C68E5B','#A06B3F','#D3A06C','#B98453')))
    def horse(): return sh(80)+ln('M-52 0 L-34 -58 L-18 0 M22 0 L38 -58 L56 0','#8A5E3C',9)+rr(-78,-72,160,15,4,'#D3A06C')+rr(-60,-86,120,14,4,'#B98453')
    def shed(): # an open workshop: poles, a cloth roof, planks leaning in it
        return sh(150)+rr(-126,-146,10,146,3,'#8A5E3C')+rr(116,-146,10,146,3,'#8A5E3C')+''.join(ln(f'M{x} -4 L{x+26} -120',c,13) for x,c in ((-70,'#C68E5B'),(-44,'#B07A4A'),(-18,'#D3A06C'),(8,'#B98453')))+rr(40,-46,64,46,4,'#94643F')+rr(36,-54,72,12,4,'#C68E5B')+pa('M-150 -138 L-118 -186 H118 L150 -138 Q112 -122 75 -138 T0 -138 T-75 -138 T-150 -138 Z','#E9D9B8')+pa('M-150 -138 L-118 -186 H-60 L-75 -138 Q-112 -122 -150 -138 Z','#CDB98F')
    L=[at(640,584,shed()),at(850,590,horse()),at(-150,574,logs(2)),at(380,592,logs(3)),at(1070,582,planks()),at(1240,574,horse()),at(1450,570,logs(2)),at(-200,574,planks()),at(-420,580,logs(3))]
    for x,y,h in ((60,556,200),(170,562,150),(1840,558,190),(1580,556,160),(-540,560,190)): L.append(at(x,y,tree(h,'mist')))
    f_+=stand(L); pud=''.join(el(x,y,w,w*.17,'#93A97F')+el(x,y,w*.93,w*.14,'#86BFDC')+el(x+w*.1,y+w*.03,w*.6,w*.07,'#B4DBEC') for x,y,w in ((330,760,150),(1500,790,180),(930,900,150),(-300,820,150),(1180,730,70)))
    return b,f_+pud+tufts(9,'#5F9B72','#4D8762')+stones(10,('#8A8378','#A69E90','#C2BAAA'),12)+corner(T.reeds(170),g(T.reeds(170),-40,0)+bush(240,'mist'))
@scene
def dunes():
    b=sky('#F7B877','#FCDDA8','#FFF3D6')+sun(1640,200,'#FFCB52','#FFE38C','#FFF0B8')+cl(420,200,.8,'#FFF3DE','#F9DDB4')+cl(1080,150,.6,'#FFF3DE','#F9DDB4')
    import night
    b+=''.join(night.dunes(x,600,w,h,c,l) for x,w,h,c,l in ((-380,900,170,'#F1C183','#F8D49E'),(420,1000,200,'#F1C183','#F8D49E'),(1380,1050,210,'#F1C183','#F8D49E'),(-60,800,120,'#EBB473','#F4C98D'),(960,860,130,'#EBB473','#F4C98D'),(1850,800,120,'#EBB473','#F4C98D')))
    f_=ground('#F4CB90','#EDBD7C','#E6B06C','#DCA25E',12); L=[]
    def row(n,h,w): return rr(-w/2-16,-10,w+32,14,3,'#DDBB84')+''.join(g(pillar(h),-w/2+w*i/(n-1),-6) for i in range(n))+rr(-w/2-26,-h-h*.17,w+52,h*.12,4,'#F9E8C6')+rr(-w/2-26,-h-h*.09,w+52,h*.05,2,'#CFAE78')
    L+=[at(420,566,row(5,190,330)),at(1130,566,row(4,160,230)),at(-280,566,row(5,180,320))]
    L.append(box('tower',770,580,.52)); L.append(box('tower',955,572,.4)); L.append(box('tower',640,570,.36)); L.append(box('tower',-520,574,.46))
    L+=[at(1390,572,house(130,96,('#EBC78E','#D3A868','#F9E2B6'))),at(1490,566,house(96,130,('#F2D3A0','#DAB276','#FBE8C4'))),at(860,582,palm(130)),at(1300,574,palm(170)),at(100,566,palm(190)),at(1850,562,palm(170)),at(-90,570,palm(160))]
    far=[l for l in L if 'B4582E' not in l[1]]; L=[l for l in L if 'B4582E' in l[1]]
    f_+=f'<g opacity=".66">{stand(far)}</g>'+stand(L)+''.join(ln(f'M{x} {y} q60 -26 130 -6 t120 -4','#D99E58',6,.5) for x,y in ((120,760),(700,820),(1300,760),(1500,930),(420,940),(-420,800),(-200,930),(1000,960)))
    return b,f_+tufts(13,'#B9A050','#A08A3E',14)+stones(14,('#C48C4E','#D9A568','#EDC48E'),14)+corner(T.rock(260,('#C48C4E','#D9A568','#EDC48E')),T.rock(210,('#C48C4E','#D9A568','#EDC48E')))
@scene
def rocks():
    b=sky('#F2B49A','#FAD8C0','#FFF0DC')+sun(1650,190,'#FFC65A','#FFDf96','#FFE9C0')+cl(300,190,.7,'#FFF1E6','#F6D2BE')+cl(980,140,.6,'#FFF1E6','#F6D2BE')
    def mesa(x,w,h,c,d,l,y=600): return pa(f'M{x-w*.56} {y} L{f(x-w*.44)} {f(y-h*.5)} Q{f(x-w*.42)} {f(y-h*.96)} {f(x-w*.3)} {y-h} H{f(x+w*.3)} Q{f(x+w*.42)} {f(y-h*.94)} {f(x+w*.44)} {f(y-h*.5)} L{f(x+w*.56)} {y} Z',c)+pa(f'M{x-w*.56} {y} L{f(x-w*.44)} {f(y-h*.5)} Q{f(x-w*.42)} {f(y-h*.96)} {f(x-w*.3)} {y-h} H{f(x-w*.16)} Q{f(x-w*.26)} {f(y-h*.5)} {f(x-w*.24)} {y} Z',d)+''.join(ln(f'M{f(x-w*a)} {f(y-h*b)} Q{f(x)} {f(y-h*b-8)} {f(x+w*a)} {f(y-h*b)}',l,7,.7) for a,b in ((.36,.8),(.42,.58)))
    b+=mesa(-360,520,230,'#EBB79C','#E0A78A','#F5CDB6')+mesa(620,460,200,'#EBB79C','#E0A78A','#F5CDB6')+mesa(1200,560,250,'#EBB79C','#E0A78A','#F5CDB6')+mesa(160,420,150,'#E3A585','#D69474','#F0BEA2')+mesa(1760,520,190,'#E3A585','#D69474','#F0BEA2')
    f_=ground('#E2AC88','#D79A76','#CB8A67','#BC7A59',16); L=[]; P.homes()
    L+=[box('rock_homes',500,582,.7),box('rock_homes',680,576,.48,True),box('rock_homes',1160,570,.66,True),box('rock_homes',1330,574,.46),box('rock_homes',-300,578,.7),box('rock_homes',-480,572,.46)]
    homes=f'<g opacity=".68">{stand(L)}</g>'; L=[(500,homes)]
    c=('#A8644A','#C27E62','#DB9C7E')
    L+=[at(850,582,sh(60)+T.well(110)),at(960,570,tree(150,'dry')),at(1500,566,tree(170,'dry')),at(80,566,tree(160,'dry')),at(345,588,sh(50)+T.rock(90,c)),at(1030,582,sh(50)+T.rock(90,c)),at(1840,562,sh(100)+T.rock(200,c)),at(-90,570,sh(80)+T.rock(150,c))]
    return b,f_+stand(L)+tufts(17,'#A3A05C','#8B8848',18)+stones(18,c,20)+corner(T.rock(320,c),T.rock(340,c))
