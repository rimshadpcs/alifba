from kit import *
WALL='#F6E7CF'; TOP='#C98F5A'; EDGE='#A9703F'
T=('#FBF3E2','#F1E2C6','#C9DCD6','#EAD8B8')
def bunch(k=1): # herbs drying, tied, hanging from 0,0
    return ln('M0 0 V30','#A87846',4)+''.join(leafp(74,13,('#7FAF6C','#94C27E','#6C9A5E')[i%3],180+a,a*.1,38) for i,a in enumerate((-30,-15,0,15,30)))+rr(-12,26,24,16,6,'#E3B25A')
def garlic(): return ln('M0 0 V84','#C9A56A',5)+''.join(pa(f'M{x} {y-19} Q{x+3} {y-12} {x+15} {y-4} Q{x+19} {y+13} {x} {y+15} Q{x-19} {y+13} {x-15} {y-4} Q{x-3} {y-12} {x} {y-19} Z','#C46A8C')+pa(f'M{x} {y-19} Q{x-3} {y-12} {x-15} {y-4} Q{x-19} {y+13} {x} {y+15} Q{x-10} {y} {x} {y-19} Z','#A44E70') for x,y in ((-13,36),(13,46),(-13,68),(13,78),(0,102)))
def rail(x0,x1,y): return rr(x0,y,x1-x0,12,6,'#8E5C33')+ci(x0,y+6,11,'#8E5C33')+ci(x1,y+6,11,'#8E5C33')
def loaf(k=1): return el(0,-34,96,40,'#C98A45')+el(6,-40,86,33,'#E2AC66')+''.join(ln(f'M{x} -58 q12 14 6 32','#F4D9A6',8) for x in (-40,-4,32))
def counter():
    s=rr(0,0,1920,1080,0,WALL)
    s+=''.join(star8(x,y,13,'#EFD9B6',.8) for j,y in enumerate((60,150,240,330)) for x in range(60+(j%2)*70,1920,140))
    s+=rr(0,400,1920,14,0,'#D9B27C')+tiles(0,414,20,2,98,*T)
    # left: a shelf
    s+=g(shelf(470),400,300)+g(jar(74,92,'#E98B45','#D27431','#8E5C33'),236,300)+g(jar(74,92,'#F2BE4A','#DDA32E','#8E5C33'),328,300)+g(bowls(3,112),438,300)+g(herb(66,54,k=.8),566,300)
    # middle: a rail with pans, high up and small, so nothing sits behind the pot
    s+=rail(790,1190,112)+g(pan(38,'#D98A5E','#B4633A','#9A5030'),860,118)+g(ladle(84),950,118)+g(garlic(),1030,120)+g(bunch(),1120,120)
    # right: a window over the counter
    s+=win(1420,130,270,356,view(1420,130,270,356)+g(palm(130,.62),1610,420))+g(herb(66,50,'#F2A0B0'),1470,484)+g(herb(60,46),1640,484)
    # the counter
    s+=wood(620,1080,TOP,EDGE,'#D9A26C',5,4)+rr(0,610,1920,18,0,'#E0B07C')+rr(0,626,1920,10,0,EDGE,.55)
    s+=el(1800,700,84,15,SH,0,.2)+g(crock(),1800,704,.95)
    return s
def kitchen():
    s=rr(0,0,1920,1080,0,WALL)
    s+=''.join(star8(x,y,13,'#EFD9B6',.8) for j,y in enumerate((60,150,240,330,420)) for x in range(60+(j%2)*70,1920,140))
    s+=rr(0,532,1920,14,0,'#D9B27C')+tiles(0,546,20,2,98,*T)
    s+=win(735,120,450,520,view(735,120,450,520,.76)+g(palm(240,1),1060,590)+g(palm(170,.75),840,560))
    s+=g(herb(84,64,'#F2A0B0'),790,638)+g(herb(76,58),1130,638)+g(bowls(2,120),1010,638)
    for cx,left in ((390,1),(1530,0)):
        s+=rail(cx-210,cx+210,130)
        s+=(g(pan(46,'#D98A5E','#B4633A','#9A5030'),cx-140,136)+g(pan(36,'#E3A06E','#C07A4C','#A8643C'),cx-30,136)+g(ladle(96),cx+60,136)+g(spat(84),cx+140,136)) if left else (g(bunch(),cx-150,138)+g(garlic(),cx-60,138)+g(pan(40,'#9FB3CC','#7C93B0','#6A809C'),cx+40,136)+g(bunch(),cx+150,138))
        s+=g(shelf(500),cx,410)
        if left: s+=g(jar(80,98,'#E98B45','#D27431','#8E5C33'),cx-185,410)+g(jar(80,98,'#F2BE4A','#DDA32E','#8E5C33'),cx-85,410)+g(bowls(3,120),cx+32,410)+g(herb(70,54,k=.82),cx+172,410)
        else: s+=g(jar(80,98,'#8E4A2A','#74381C','#C99A5A'),cx-185,410)+g(jar(80,98,'#A8BE62','#8DA349','#8E5C33'),cx-85,410)+g(jar(80,98,'#F3E8D2','#DDCDAE','#5B86DB'),cx+15,410)+g(bowls(2,134),cx+155,410)
    s+=wood(760,1080,TOP,EDGE,'#D9A26C',9,3)+rr(0,748,1920,20,0,'#E0B07C')+rr(0,766,1920,10,0,EDGE,.55)
    s+=el(210,846,96,16,SH,0,.2)+g(crock(),210,850,1.15)
    # a board with bread, a cloth
    s+=el(500,868,170,15,SH,0,.18)+rr(340,838,320,26,12,'#E2B47A')+rr(340,854,320,12,6,'#B98545')+g(loaf(),500,842)
    # a jug and cup, a fruit bowl
    s+=el(1520,858,170,16,SH,0,.18)
    J='M-76 -170 Q-40 -150 52 -160 Q46 -130 56 -100 Q78 -56 58 -14 Q52 0 34 0 H-34 Q-52 0 -58 -14 Q-78 -56 -54 -108 Q-52 -136 -76 -170 Z'
    s+=g(ln('M52 -128 Q104 -126 98 -78 Q92 -44 62 -38','#EBDCC0',18)+pa(J,'#FFF7E6')+clip(J,pa('M-90 -180 H-44 Q-20 -120 -34 -70 Q-36 -30 -14 6 H-90 Z','#EBDCC0')+ln('M-90 -84 Q0 -60 90 -84','#7FA6EE',13)+ln('M-90 -64 Q0 -40 90 -64','#7FA6EE',5))+el(-6,-158,46,6,'#D9C6A2'),1420,858)
    fr=ci(-58,-86,34,'#E98B45')+ci(56,-86,34,'#E98B45')+ci(0,-100,38,'#D9584E')+ci(-26,-72,32,'#F2BE4A')+ci(30,-72,32,'#9CC26A')
    fr+=''.join(ci(x,y,8,'#FFFFFF',.4) for x,y in ((-48,-98),(68,-98),(14,-114)))
    fr+=pa('M-106 -66 H106 Q92 0 38 0 H-38 Q-92 0 -106 -66 Z','#D98A5E')+pa('M-106 -66 H-54 Q-46 -14 -20 0 H-38 Q-92 0 -106 -66 Z','#BF6F45')+rr(-112,-74,224,18,9,'#E9A77F')
    s+=g(fr,1640,858)
    return s
def flora(x,y,k=1): return g(''.join(el(0,-9,5.5,8.5,'#EFC3BE',a).replace('rotate('+f(a)+' 0 -9)',f'rotate({f(a)} 0 0)') if a else el(0,-9,5.5,8.5,'#EFC3BE') for a in (0,72,144,216,288))+ci(0,0,4.5,'#F2D28A'),x,y,k)
def even(a,b,n):
    ts=[i*2*math.pi/4000 for i in range(4001)]; L=[0]
    for u,v in zip(ts,ts[1:]): L.append(L[-1]+math.hypot(a*(math.cos(v)-math.cos(u)),b*(math.sin(v)-math.sin(u))))
    out=[]; k=0
    for i in range(n):
        while L[k]<L[-1]*i/n: k+=1
        out.append(ts[k])
    return out
def room():
    W='#FAE6DA'; s=rr(0,0,1920,1080,0,W)
    for x in range(0,1920,160): s+=rr(x,0,80,740,0,'#F8DECF',.65)
    s+=''.join(flora(x,y,1.15) for i,x in enumerate(range(40,1920,80)) for y in range(50+(i%2)*60,640,120))
    # panelling and floor
    s+=rr(0,640,1920,160,0,'#F3E3CC')+rr(0,632,1920,18,0,'#D9B48A')+''.join(rr(x+16,672,152,100,12,'#EBD6B8') for x in range(-40,1920,184))+rr(0,784,1920,18,0,'#C99A6C')
    s+=wood(800,1080,'#D3A472','#B07F4E','#DDB284',4,4)
    # window with curtains
    x,y,w,h=250,170,360,420
    s+=win(x,y,w,h,view(x,y,w,h,.74)+g(palm(170,.8),500,540),sill='#D9B48A')
    s+=rail(150,710,112)
    for sx,fl in ((168,1),(692,-1)):
        s+=pa(f'M{sx} 122 H{sx+fl*150} Q{sx+fl*140} 330 {sx+fl*52} 420 Q{sx+fl*70} 520 {sx+fl*84} 640 H{sx-fl*8} Z','#A9CBA0')+pa(f'M{sx} 122 H{sx+fl*46} Q{sx+fl*52} 330 {sx+fl*20} 420 Q{sx+fl*24} 520 {sx+fl*28} 640 H{sx-fl*8} Z','#8FB687')+pa(f'M{sx+fl*92} 122 H{sx+fl*116} Q{sx+fl*108} 320 {sx+fl*44} 410 Q{sx+fl*86} 300 {sx+fl*92} 122 Z','#8FB687')+rr(min(sx-fl*4,sx+fl*66),408,70,22,11,'#F2BE4A')
    s+=''.join(g(herb(66,50,c),px,588) for px,c in ((300,'#F08A9B'),(430,'#F5C451'),(560,'#A58BD8')))
    # low cupboard with books under the window side
    s+=el(420,822,230,14,SH,0,.18)+rr(210,664,420,150,14,'#B07A4A')+rr(210,664,420,20,8,'#C99260')+rr(228,696,186,104,8,'#7E5230')+rr(426,696,186,104,8,'#7E5230')
    bx=236
    for wd,ht,c in ((22,82,'#5B86DB'),(26,92,'#D9705E'),(20,76,'#F2BE4A'),(24,88,'#6BA58C'),(28,80,'#A58BD8'),(22,90,'#E9A77F')): s+=rr(bx,800-ht,wd,ht,4,c)+rr(bx+4,800-ht+14,wd-8,6,3,'#FFFFFF',.55); bx+=wd+4
    # knitting: a basket of wool in the other half
    s+=ci(478,762,24,'#F08A9B')+ci(520,756,27,'#7FA6EE')+ci(562,764,23,'#F5C451')+''.join(ln(f'M{a} {b} q14 -10 26 4 M{a-4} {b+10} q16 -10 32 4','#FFFFFF',3.5,.55) for a,b in ((466,754),(506,748),(551,757)))+rr(444,768,152,32,10,'#D9AE72')+rr(444,768,152,10,5,'#EBC992')
    # a framed picture and a clock-less wall shelf
    s+=rr(800,180,250,190,14,'#B07A4A')+rr(816,196,218,158,8,'#FFF7E6')+clip(rect(832,212,186,126),rr(832,212,186,126,0,'#CDE8F6')+ci(980,244,17,'#F6C445')+pa('M832 306 Q880 250 930 296 T1018 288 V338 H832 Z','#A8CF86')+pa('M832 322 Q900 296 1018 326 V338 H832 Z','#7FB56C'))
    s+=g(shelf(260),925,470)+g(bowls(2,92),850,470)+g(herb(56,44),925,470)+g(jar(54,66,'#A58BD8','#8B70C0','#8E5C33',False),1000,470)
    # rug
    s+=el(1230,948,520,92,'#D9848A')+el(1230,944,490,82,'#F2B8B4')+el(1230,944,420,66,'#FCEBD6')+el(1230,944,330,48,'#F2B8B4')+el(1230,944,300,41,'#FCEBD6')
    s+=''.join(star8(1230+455*math.cos(a),944+74*math.sin(a),11,'#FFF7E6') for a in even(455,74,36))
    # lamp
    s+=ci(1770,300,150,'#FFE7A6',.35)+ci(1770,300,100,'#FFE7A6',.4)
    s+=el(1770,880,74,14,SH,0,.2)+rr(1763,330,14,540,7,'#A87846')+el(1770,870,62,16,'#8E5C33')+el(1770,865,62,14,'#A87846')
    s+=pa('M1712 210 H1828 L1862 350 H1678 Z','#FFE9B0')+pa('M1712 210 H1748 L1730 350 H1678 Z','#F2CF7E')+rr(1672,342,196,16,8,'#E8B96A')
    # armchair
    C,D,L='#DE7480','#C25B69','#EB939B'
    s+=el(1530,900,250,20,SH,0,.2)
    s+=rr(1352,860,30,42,8,'#8E5C33')+rr(1676,860,30,42,8,'#8E5C33')
    s+=pa('M1374 850 V470 Q1374 372 1470 372 H1590 Q1686 372 1686 470 V850 Z',D)+pa('M1396 850 V476 Q1396 388 1480 388 H1592 Q1686 388 1686 476 V850 Z',C)
    s+=''.join(ci(x,y,7,D) for x,y in ((1470,470),(1540,456),(1610,470),(1505,540),(1575,540)))
    # a crocheted throw over the back
    s+=clip('M1462 366 H1600 Q1622 366 1622 390 V560 H1440 V390 Q1440 366 1462 366 Z',rr(1430,360,200,210,0,'#FFF1D2')+''.join(rr(1430,372+i*38,200,16,0,('#F2BE4A','#8FB687','#7FA6EE')[i%3]) for i in range(5)))+''.join(ln(f'M{1450+i*20} 560 v16','#FFF1D2',7) for i in range(9))
    s+=rr(1398,690,268,100,30,L)+rr(1398,770,268,96,18,C)+rr(1398,770,268,14,7,D,.6)
    s+=f'<g transform="rotate(-10 1500 650)">'+rr(1440,596,128,110,34,'#A58BD8')+rr(1440,596,46,110,23,'#8B70C0')+star8(1512,650,26,'#F5E6B8')+'</g>'
    for ax,sd in ((1318,1),(1650,0)):
        s+=rr(ax,600,100,274,46,C)+(rr(ax,640,34,234,17,D))+rr(ax-4,590,108,76,38,L)+rr(ax,590,46,76,23,C,.7)
    # the little table: middle of its top at 1152,594
    s+=el(1152,916,110,14,SH,0,.2)
    s+=pa('M1132 620 H1172 L1166 870 H1138 Z','#A87846')+pa('M1132 620 H1148 L1150 870 H1138 Z','#8E5C33')
    s+=pa('M1144 846 Q1080 860 1064 914 H1090 Q1108 884 1152 878 Q1196 884 1214 914 H1240 Q1224 860 1160 846 Z','#8E5C33')
    s+=el(1152,612,166,42,'#8E5C33')+el(1152,598,166,42,'#C08A56')+el(1152,594,151,35,'#CF9C68')
    s+=pa('M1036 594 L1152 564 L1268 594 L1152 624 Z','#FFF7E6')+pa('M1062 594 L1152 571 L1242 594 L1152 617 Z','#F2B8B4',.55)
    # a tea cup at the back left of it, clear of the middle
    s+=g(el(0,0,30,8,'#FFFFFF')+pa('M-19 -30 H19 Q18 -2 0 -2 Q-18 -2 -19 -30 Z','#7FA6EE')+pa('M-19 -30 H-6 Q-8 -4 0 -2 Q-18 -2 -19 -30 Z','#5B86DB')+el(0,-30,19,5,'#B9682F')+ln('M19 -24 q14 0 10 12 q-3 6 -12 5','#7FA6EE',5),1046,588)
    return s
def street():
    s=rr(0,0,1920,1080,0,'#CDE8F6')+ci(1560,150,104,'#FFF3C4',.55)+ci(1560,150,66,'#F9D66B')
    s+=cloud(250,140,1)+cloud(800,80,.8)+cloud(1240,120,.75,o=.8)
    # far town
    s+=pa('M0 560 Q300 430 640 520 T1300 500 T1920 520 V800 H0 Z','#E9DDBB')
    for x,w,h in ((20,110,250),(150,80,300),(700,90,250),(1180,100,270),(1810,100,300)): s+=rr(x,800-h-160,w,h+160,10,'#E3D0AE')
    s+=pa('M684 402 Q690 330 745 330 Q800 330 806 402 Z','#B9D3C4')+rr(740,300,10,34,5,'#B9D3C4')
    s+=rr(1216,250,44,320,6,'#E3D0AE')+rr(1206,300,64,14,6,'#D6BF98')+pa('M1214 250 Q1218 196 1238 184 Q1258 196 1262 250 Z','#B9D3C4')
    def windowbox(cx,y,shade,fl):
        q=pa(arch(cx-52,y,104,150),'#FFF7E6')+pa(arch(cx-40,y+12,80,138),shade)
        q+=clip(arch(cx-40,y+12,80,138),''.join(ln(f'M{cx-40+i*20-70} {y+150} l140 -140 M{cx-40+i*20-70} {y+10} l140 140','#FFF7E6',4,.55) for i in range(0,6)))
        q+=''.join(leafp(34,10,('#5FA55A','#7ABF6B')[i%2],-40+i*16,cx-44+i*17,y+162) for i in range(6))+''.join(ci(cx-46+i*23,y+138+(i%2)*9,10,fl)+ci(cx-46+i*23,y+138+(i%2)*9,4,'#FFE08A') for i in range(5))
        return q+rr(cx-62,y+154,124,26,8,'#B07A4A')+rr(cx-62,y+154,40,26,8,'#8E5C33')
    def house(x,w,top,c,d,l,cx,shade,fl,kind):
        q=rr(x,top,w,806-top,10,c)+rr(x,top,w*.09,806-top,10,d)
        if kind=='step': q+=''.join(pa(f'M{x-14+i*(w+28)/7+6} {top} v-34 q0 -26 {(w+28)/14-6} -34 q{(w+28)/14-6} 8 {(w+28)/14-6} 34 v34 Z',l) for i in range(7))
        if kind=='teeth': q+=''.join(pa(f'M{x-14+i*(w+28)/11+4} {top} v-20 h{(w+28)/44-2} v-18 h{(w+28)/22-4} v18 h{(w+28)/44-2} v20 Z',l) for i in range(11))
        q+=rr(x-16,top-6,w+32,34,10,l)+rr(x-16,top+16,w+32,12,6,d)
        for i in range(int(w//44)): q+=star8(x+w/2-(w//44-1)*22+i*44,top+58,11,d,.8)
        q+=windowbox(cx-(w/2-86),top+132,shade,fl)+windowbox(cx+(w/2-86),top+132,shade,fl)
        # bricks here and there
        for bx,by in ((x+w*.16,700),(x+w*.12,724),(x+w*.8,690),(x+w*.86,714),(x+w*.05,560),(x+w*.9,590)): q+=rr(bx,by,40,16,6,d,.6)
        return q
    for px,h in ((60,560),(1880,560)): s+=g(palm(h/1.5,1.5),px,806)
    s+=rr(640,300,640,506,0,'#DDB886')
    s+=house(80,570,226,'#F3D7AE','#DDB886','#E9C795',384,'#6F93C9','#F08A9B','step')
    s+=house(1270,570,236,'#F5E3C2','#DFC79A','#EBD3A6',1536,'#7A9E8E','#A58BD8','step')
    s+=house(664,592,178,'#E9BC94','#CF9C70','#DDAA7E',960,'#6F93C9','#F5C451','teeth')
    # doorways the app hangs its doors in, a lantern each side, steps under them
    for cx,d in ((384,'#DDB886'),(960,'#CF9C70'),(1536,'#DFC79A')):
        s+=pa(arch(cx-120,470,240,330),d)+pa(arch(cx-100,490,200,310),'#B98A5E' if cx!=960 else '#A87650')
        for i,(hw,y) in enumerate(((112,702),(136,736),(160,770))): s+=rr(cx-hw,y,hw*2,36,7,('#EFE3CC','#E6D8BC','#DCCBAA')[i])+rr(cx-hw,y+27,hw*2,9,4,'#C4B08C')
    # street: paving in even rows, soft
    s+=rr(0,800,1920,280,0,'#D9C6A2')+rr(0,800,1920,14,0,'#EBDCBD')+rr(0,814,1920,8,0,'#C4B08C',.6)
    R=random.Random(2)
    for j,(y,h) in enumerate(((834,48),(890,56),(954,64),(1026,72))):
        x=-60-R.uniform(0,90)
        while x<1920:
            w=R.uniform(120,190)*(1+j*.12); s+=rr(x,y,w-10,h-8,16,('#E3D3B2','#D0BB94','#DDCBA7')[R.randrange(3)]); x+=w
    # palms and pots between the houses, all standing on the paving line
    for px in (655,1265): s+=el(px,816,112,11,SH,0,.16)+g(herb(82,66,'#F08A9B' if px<900 else '#F5C451',k=.9),px-46,816)+g(herb(70,54,'#FFFFFF' if px<900 else '#A58BD8',k=.9),px+50,820)
    for px,c in ((44,'#F5C451'),(1880,'#F08A9B')): s+=el(px,816,60,10,SH,0,.16)+g(herb(96,74,c),px,816)
    return s
for n,fn in (('counter',counter),('kitchen-home',kitchen),('grandma-room',room),('street',street)): write(n,fn(),d='new/scenes')
