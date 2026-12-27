# Muslim discoverers: the mini games' pieces. The apps stretch, stack and turn them: the spots that matter are named.
from buildings import *
from gates import lin,rad,fstar
BRASS=('#E3AC4B','#B98028','#F7D58A'); GLASS='#DDF1FA'
def D(s): return f'<defs>{s}</defs>'
def pinhole_box(): # its left side stands behind the apps' slider; the upside-down palm shows right of the middle
    s=rr(60,484,70,24,6,WOOD[1])+rr(470,484,70,24,6,WOOD[1])+rr(8,10,590,480,20,WOOD[0])+rr(8,10,40,480,16,WOOD[1])+rr(30,10,560,14,7,WOOD[2])
    s+=''.join(ln(f'M{x} {y} h{w}',WOOD[1],4,.6) for x,y,w in ((70,32,120),(330,34,160),(110,474,150),(400,472,120)))
    s+=D(rad('scr','#8D86C9',.6,.36))+rr(42,48,522,404,10,'#28233F')+clip(rect(42,48,522,404),rr(42,48,522,404,0,'#2F2A4A')+pa('M42 48 H564 L524 84 H42 Z','#211C36')+pa('M42 452 H564 L524 416 H42 Z','#443D66')+pa('M564 48 V452 L524 416 V84 Z','#3A345A')+ci(400,250,230,'url(#scr)'))
    for x,y,sx,sy in ((14,16,1,1),(592,16,-1,1),(14,484,1,-1),(592,484,-1,-1)): s+=f'<g transform="translate({x} {y}) scale({sx} {sy})">'+pa('M0 8 Q0 0 8 0 H64 Q60 18 44 20 H20 V44 Q18 60 0 64 Z',GOLD[0] if sx<0 else GOLD[1])+ci(13,13,4.5,GOLD[2])+'</g>'
    return s
def palm_tree(): return el(256,484,170,22,'#E6CF99')+el(256,480,150,15,'#F3E2B6')+g(palm(158,1.0),250,482,2.12)+g(tuft(58),190,484)+g(tuft(50),322,486)+g(bush(78,'green','#F28A9B'),338,490)
def elephant_(): # the platform on its back carries the tank, near the middle of the picture
    s=g(elephant(),104,-31,.98)
    s+=rr(196,96,180,62,8,TERRA[0])+rr(196,96,36,62,8,TERRA[1])+band(196,106,180,36,TEAL)+rr(180,146,212,18,7,GOLD[0])+rr(180,146,40,18,7,GOLD[1])
    return s+''.join(rr(x,40,14,64,4,GOLD[1] if x<240 else GOLD[0]) for x in (196,362))+rr(206,58,160,42,6,CREAM[0])+rr(206,58,28,42,6,CREAM[1])+''.join(star8(x,79,10,TEAL[0]) for x in (256,292,328))+rr(172,20,228,26,9,GOLD[2])+rr(172,20,44,26,9,GOLD[0])
def water_tank():
    s=rr(20,30,360,262,18,BRASS[0])+rr(20,30,64,262,18,BRASS[1])+rr(8,10,384,34,12,BRASS[2])+rr(8,10,66,34,12,BRASS[0])+rr(30,274,340,18,8,BRASS[1])
    i=rect(52,62,296,196); s+=rr(42,52,316,216,16,BRASS[1])+clip('M64 62 H336 Q348 62 348 74 V246 Q348 258 336 258 H64 Q52 258 52 246 V74 Q52 62 64 62 Z',rr(52,62,296,196,0,'#EAF6FB')+pa('M52 122 q18 -12 37 0 t37 0 t37 0 t37 0 t37 0 t37 0 t37 0 t37 0 V258 H52 Z','#5FB4E3')+pa('M52 140 q18 -10 37 0 t37 0 V258 H52 Z','#3F93C8')+''.join(ci(x,y,r,'#C6E8F8',.9) for x,y,r in ((190,206,9),(214,176,6),(286,220,11),(306,182,7),(250,232,6)))+pa('M292 62 h26 l-90 196 h-26 Z','#FFFFFF',.32))
    return s+''.join(ci(x,y,6,BRASS[2]) for x,y in ((34,60),(34,262),(366,60),(366,262)))+rr(186,0,28,26,6,'#C9824A')+rr(178,16,44,12,5,'#E0A36C')
def float_bowl():
    s=ln('M150 34 V6','#A5642F',7)+ci(150,9,9,GOLD[0])
    d='M14 48 H286 C284 118 224 152 150 152 C76 152 16 118 14 48 Z'; s+=shape(d,BRASS[0],pa('M0 40 H76 C80 104 110 140 150 160 H0 Z',BRASS[1])+pa('M236 60 C232 104 206 128 180 138 C222 130 256 104 262 60 Z',BRASS[2])+''.join(star8(x,y,13,TEAL[0]) for x,y in ((96,92),(150,100),(204,92))))
    return s+el(150,48,140,22,BRASS[2])+el(150,49,122,15,BRASS[1])+el(154,52,108,10,'#5FB4E3')+ci(150,138,6,'#7A4E1E')
def tower_():
    s=rr(38,394,224,26,8,GOLD[0])+rr(38,394,46,26,8,GOLD[1])+rr(58,118,184,280,8,TERRA[0])+rr(58,118,36,280,8,TERRA[1])+''.join(rr(x,112,18,288,5,GOLD[0] if x>150 else GOLD[1]) for x in (48,234))
    s+=band(66,330,168,42,TEAL)+clockface(152,232,62)+rr(38,102,224,22,8,GOLD[2])+rr(38,102,46,22,8,GOLD[0])
    s+=shape('M50 104 C52 58 104 34 150 20 C196 34 248 58 250 104 Z',TEAL[0],pa('M40 110 V10 H140 C100 44 86 76 86 110 Z',TEAL[1])+pa('M186 38 C222 54 238 74 240 96 C218 72 200 56 186 38 Z',TEAL[2]))
    return s+rr(120,4,60,20,7,GOLD[0])+rr(120,4,18,20,7,GOLD[1])
def clock_bird(): return rr(82,200,92,18,8,GOLD[0])+rr(82,200,24,18,8,GOLD[1])+g(bird(1.62),131,203)
def hill_(): # a little wooden launching stand on top holds the glider at about x 342
    s='' ; p='M0 520 V300 C70 210 150 96 270 66 C330 54 400 56 450 84 C560 146 620 330 700 520 Z'
    s+=''.join(ln(f'M{a} 80 L{b} 14',WOOD[1] if a<300 else WOOD[0],13) for a,b in ((286,310),(398,374)))+ln('M300 48 H384',WOOD[1],9)+rr(274,6,136,14,6,WOOD[2])
    s+=shape(p,'#8CC46E',pa('M-10 530 V200 C80 120 180 60 280 50 C190 130 130 300 130 530 Z','#6FA956')+pa('M330 60 C360 160 300 220 340 300 C380 380 300 440 330 530 H450 C410 450 470 380 420 290 C380 220 420 150 380 60 Z','#E9D3A0')+pa('M330 60 C360 160 300 220 340 300 C380 380 300 440 330 530 H356 C330 440 402 380 362 296 C328 220 386 160 352 60 Z','#D6BA80')+''.join(el(x,y,r,r*.17,'#A9D88A',0,.8) for x,y,r in ((520,300,46),(560,420,60),(230,200,44),(220,400,60),(480,190,36))))
    return s+g(bush(110,'green','#FFFFFF'),94,470)+g(bush(84,'lime'),560,500)+''.join(g(tuft(40),x,y) for x,y in ((190,300),(500,390),(250,480),(600,470),(470,140)))+''.join(g(flower(52,c),x,y) for x,y,c in ((170,400,'#FFFFFF'),(260,330,'#F28A9B'),(490,300,'#FFD66B'),(540,360,'#F28A9B'),(60,360,'#FFD66B'),(500,480,'#FFFFFF')))
def glider_body():
    p='M18 82 C34 58 90 48 170 48 H300 C350 48 390 62 414 82 C390 102 350 116 300 116 H170 C90 116 34 106 18 82 Z'
    s=shape(p,WOOD[0],rr(0,84,420,40,0,WOOD[1])+pa('M60 54 C150 44 300 46 360 58 C300 56 150 56 60 64 Z',WOOD[2])+''.join(rr(x,40,16,90,0,'#FFF3DA')+rr(x,84,16,40,0,'#E4D3AC') for x in (112,284))+pa('M352 40 H420 V120 H352 C362 96 362 66 352 40 Z',TERRA[0])+pa('M356 84 H420 V120 H352 Z',TERRA[1]))
    return s+rr(180,58,84,24,12,TEAL[0])+rr(180,58,24,24,12,TEAL[1])+''.join(star8(x,70,7,'#FFFFFF') for x in (208,234))+ci(32,82,9,GOLD[0])
def wing(right=False): # the spar runs from the high outer tip to the root at 458,152, which meets the body's top edge
    P=lambda t:(24+434*t,26+126*t); s=''
    def fe(t,L,W,a,c,cd): x,y=P(t); W=min(W,(x-3)*1.5); a=min(a,math.degrees(math.asin(max(0,min(1,(x-3-W*.5)/L))))); return f'<g transform="translate({f(x)} {f(y)}) rotate({a})">'+pa(f'M{-W*.42} 0 C{-W*.62} {L*.4} {-W*.6} {L*.8} 0 {L} C{W*.6} {L*.8} {W*.62} {L*.4} {W*.42} 0 Z',c)+pa(f'M{-W*.42} 0 C{-W*.62} {L*.4} {-W*.6} {L*.8} 0 {L} Z',cd)+'</g>'
    n=11
    for i in range(n-1,-1,-1):
        t=.02+i*.088; x,y=P(t); a=34-i*2.6; L=min(150,(196-y)/math.cos(math.radians(a))); L=max(20,min(L,92+i*14)*(1-t)**.62); s+=fe(t,L,50,a,'#FFF3DA' if i%2 else '#FBE3B4','#E6D0A2' if i%2 else '#E2BE80')
    for i in range(12,-1,-1):
        t=.02+i*.074; x,y=P(t); s+=fe(t,max(16,min(62,(190-y)*.55)*(1-t)**.5),40,24-i,TEAL[0] if i%2 else TEAL[2],TEAL[1] if i%2 else TEAL[0])
    s+=ln('M24 26 L458 152',WOOD[0],22)+ln('M24 22 L458 148',WOOD[2],7)+''.join(ln(f'M{f(P(t)[0]+3)} {f(P(t)[1]-11)} L{f(P(t)[0]-3)} {f(P(t)[1]+11)}','#FFF3DA',6) for t in (.24,.5,.76))+ci(24,26,14,GOLD[0])+ci(458,152,16,GOLD[1])+ci(459,151,12,GOLD[0])
    return f'<g transform="translate(480 0) scale(-1 1)">{s}</g>' if right else s
def tail(): # the knob at the right goes on the body's back end
    s=''
    for a,L,c,d in ((-56,120,TEAL[0],TEAL[1]),(56,120,TEAL[0],TEAL[1]),(-37,142,'#FFF3DA','#E6D0A2'),(37,142,'#FFF3DA','#E6D0A2'),(-18,158,TEAL[2],TEAL[0]),(18,158,TEAL[2],TEAL[0]),(0,172,'#FFF3DA','#E6D0A2')):
        s+=f'<g transform="translate(196 110) rotate({a})">'+pa(f'M0 -8 C{-L*.4} -30 {-L*.86} -30 {-L} 0 C{-L*.86} 30 {-L*.4} 30 0 8 Z',c)+pa(f'M0 8 C{-L*.4} 30 {-L*.86} 30 {-L} 0 L0 0 Z',d)+'</g>'
    return s+ci(196,110,21,WOOD[1])+ci(197,109,17,WOOD[0])+ci(197,109,8,GOLD[0])
def library_frame(): # the books land in two rows on the shelves (feet at 253 and 442); the bricks fill the wall below
    s=rr(0,860,800,40,8,'#CDB083')+rr(0,860,800,12,6,'#FBEBCB')+rr(14,60,772,806,6,CREAM[0])+rr(14,60,70,806,6,CREAM[1])
    s+=rr(34,74,732,378,10,WOOD[1])+rr(46,84,708,360,6,'#F3DDB2')+rr(46,84,708,26,0,'#DDBF8A')+rr(46,84,60,360,0,'#E4C692')+''.join(rr(46,y,708,18,4,WOOD[0])+rr(46,y+11,708,8,3,WOOD[1])+rr(46,y+19,708,14,0,'#DDBF8A',.8 if y<400 else 0) for y in (253,442))
    s+=''.join(rr(x,84,14,360,3,WOOD[0]) for x in (266,520))
    s+=rr(30,470,740,392,4,'#EAD9B8')+clip(rect(30,470,740,392),''.join(rr(30+i*106-(j%2)*53+4,470+j*49+4,98,41,6,('#F4E6CA','#E3CFA8','#EFDFBE')[(i*2+j)%3]) for j in range(8) for i in range(9))+rr(30,470,64,392,0,'#B99A66',.22))
    s+=rr(0,34,800,34,8,GREEN[0])+rr(0,34,120,34,8,GREEN[1])+band(20,66,760,14,GOLD,'#FFFFFF',1).replace('<path','<path opacity="0"')
    return s+''.join(pa(f'M{x-28} 36 V22 Q{x} -10 {x+28} 22 V36 Z',GREEN[0] if x>120 else GREEN[1])+ci(x,24,5,GOLD[2]) for x in range(44,800,79))
def brick(): return rr(4,6,192,88,14,TERRA[0])+rr(4,60,192,34,14,TERRA[1])+rr(4,50,192,26,0,TERRA[0])+rr(18,14,164,12,6,TERRA[2])+''.join(el(x,y,r,r*.6,TERRA[1],0,.7) for x,y,r in ((46,46,7),(128,40,5),(158,56,7),(88,60,5)))
def book(): return rr(8,6,104,168,10,BLUE[1])+rr(100,14,10,152,3,'#FFF3DA')+rr(8,6,96,168,10,BLUE[0])+rr(8,6,24,168,10,BLUE[1])+rr(8,30,24,8,0,GOLD[0])+rr(8,142,24,8,0,GOLD[0])+f'<rect x="42" y="20" width="52" height="140" rx="6" fill="none" stroke="{GOLD[0]}" stroke-width="4"/>'+star8(68,90,22,GOLD[0])+ci(68,90,8,BLUE[0])
def balance_scale(): # the apps draw the beam just above the top edge, and a tray over the foot
    s=pa('M284 26 H316 L324 440 H276 Z',BRASS[0])+pa('M284 26 H295 L291 440 H276 Z',BRASS[1])+rr(278,0,44,30,10,BRASS[2])+rr(278,0,14,30,7,BRASS[0])
    s+=''.join(shape(f'M{300-rx} {y} A{rx} {ry} 0 1 1 {300+rx} {y} A{rx} {ry} 0 1 1 {300-rx} {y} Z',BRASS[0],rr(300-rx,y-ry,rx*.62,ry*2,0,BRASS[1])+el(300+rx*.4,y-ry*.35,rx*.3,ry*.25,BRASS[2])) for y,rx,ry in ((70,34,15),(236,40,24),(396,46,18)))
    s+=pa('M262 410 H338 C346 470 400 490 430 520 H170 C200 490 254 470 262 410 Z',BRASS[0])+pa('M262 410 H284 C280 474 236 492 216 520 H170 C200 490 254 470 262 410 Z',BRASS[1])+pa('M316 424 C326 466 360 488 390 506 C346 492 318 470 316 424 Z',BRASS[2])
    return s+rr(140,516,320,34,12,WOOD[2])+rr(140,516,64,34,12,WOOD[0])+rr(116,546,368,46,14,WOOD[0])+rr(116,546,74,46,14,WOOD[1])+''.join(star8(x,533,10,GOLD[2]) for x in (240,300,360))
def flask_muddy(): # an alembic: its beak points right, to where the tube begins (about 342,39); bubbles rise between y 156 and 442
    B='M164 118 H236 V196 C310 214 356 278 356 350 C356 446 288 506 200 506 C112 506 44 446 44 350 C44 278 90 214 164 196 Z'
    s=pa('M150 124 C128 74 150 14 204 12 C262 10 330 28 398 40 V66 C340 62 288 66 262 78 C254 96 250 110 250 124 Z','#C3E2F0')+pa('M150 124 C128 74 150 14 204 12 C176 34 168 80 180 124 Z','#9CC9DF')+pa('M214 26 C270 24 330 38 392 48 C330 44 270 40 226 44 Z','#FFFFFF',.8)
    s+=pa(B,'#C3E2F0')+clip(B,pa('M30 300 Q80 284 130 300 T230 300 T330 300 T400 300 V520 H30 Z','#A87B4C')+pa('M30 300 Q80 284 130 300 C110 380 130 470 180 520 H30 Z','#8A6038')+''.join(el(x,y,r,r*.55,'#7A5230',0,.75) for x,y,r in ((150,470,20),(230,484,26),(290,450,16),(110,430,12),(200,446,10)))+''.join(ci(x,y,r,'#C79A66') for x,y,r in ((170,360,9),(250,340,7),(280,390,10),(214,404,6)))+pa('M300 236 C344 280 346 370 316 424 C326 360 322 290 284 244 Z','#FFFFFF',.55))
    return s+rr(146,112,108,24,9,BRASS[0])+rr(146,112,32,24,9,BRASS[1])
def burner(): # the apps draw the flame, its foot at about 150,50
    s=rr(44,196,212,18,8,'#5F6877')+pa('M70 200 C62 140 84 104 118 96 H182 C216 104 238 140 230 200 Z',TERRA[0])+pa('M70 200 C62 140 84 104 118 96 H138 C112 120 104 160 110 200 Z',TERRA[1])+pa('M196 112 C216 128 222 150 220 176 C212 150 206 132 190 118 Z',TERRA[2])
    return s+rr(92,140,116,24,4,GOLD[0])+''.join(star8(x,152,8,'#FFFFFF') for x in (118,150,182))+rr(112,76,76,26,8,'#8A98A8')+rr(112,76,22,26,8,'#6B7788')+rr(134,52,32,30,6,'#5F6877')+rr(138,42,24,16,6,'#3E3B46')
def cooling_tube(): # both apps stretch it, and Android does not turn it: its middle line runs from 20% to 80% of the height
    Yc=lambda x:40+120*x/800
    def b(x0,x1,a,c,col,o=1): return pa(f'M{x0} {f(Yc(x0)+a)} L{x1} {f(Yc(x1)+a)} V{f(Yc(x1)+c)} L{x0} {f(Yc(x0)+c)} Z',col,o)
    s=b(4,796,-25,25,'#8FC3DC')+b(4,796,-20,20,'#CFEAF6')+b(4,796,-14,-6,'#FFFFFF',.95)+b(4,796,9,20,'#A9D4E8')
    return s+''.join(b(x,x+w,-30,30,BRASS[0])+b(x,x+w,10,30,BRASS[1])+b(x,x+w,-24,-16,BRASS[2]) for x,w in ((0,16),(260,12),(528,12),(784,16)))
def jar_(): # the water the apps draw fills 45..255 across and 84..386 down
    o_='M34 96 Q34 70 60 66 H240 Q266 70 266 96 V374 Q266 408 232 408 H68 Q34 408 34 374 Z'
    s=pa(o_,'#D8EEF8',.75)+f'<path d="{o_}" fill="none" stroke="#8FC3DC" stroke-width="9"/>'+pa('M34 96 Q34 70 60 66 H64 Q50 80 50 100 V380 Q50 398 62 408 Q34 404 34 374 Z','#8FC3DC',.8)+pa('M226 100 h16 v230 q-6 12 -16 12 Z','#FFFFFF',.85)
    return s+rr(46,26,208,42,12,'#B9DDED')+rr(46,26,52,42,12,'#8FC3DC')+rr(38,18,224,22,10,'#E8F6FC')+rr(38,18,56,22,10,'#B9DDED')
def meat(fresh=True): # a joint with its cut side to us; hangs from the top edge at 100,0
    c,d,l=('#E2566B','#B8405A','#F08C98') if fresh else ('#8E9560','#6B7244','#AEB47E'); fat,fd=('#FFEFE0','#F0CDB4') if fresh else ('#CDCB9C','#A9A874'); b,bd=('#FFFFFF','#E3D6BE') if fresh else ('#DAD6B0','#B7AF80')
    s=rr(88,34,24,60,8,b)+rr(88,34,9,60,4,bd)+ci(88,38,13,bd)+ci(112,38,13,b)+ln('M100 0 V40','#A5743C',6)+rr(80,46,40,9,4,'#A5743C')
    s+=shape('M100 62 C146 62 186 98 186 146 C186 192 150 216 104 216 C54 216 14 190 14 146 C14 98 54 62 100 62 Z',c,pa('M0 50 H84 C40 80 26 130 50 220 H0 Z',d))
    F='M108 84 C146 84 174 110 174 146 C174 182 144 204 108 204 C70 204 42 182 42 146 C42 110 70 84 108 84 Z'
    s+=pa(F,fat)+pa('M108 84 C70 84 42 110 42 146 C42 182 70 204 108 204 C76 196 56 176 56 146 C56 116 78 92 108 84 Z',fd)+pa('M110 97 C140 97 161 118 161 146 C161 174 138 191 110 191 C80 191 57 174 57 146 C57 118 80 97 110 97 Z',c)
    s+=pa('M57 150 C78 142 96 158 118 150 C134 144 146 150 160 158 L160 166 C146 160 134 156 120 162 C98 170 80 156 57 164 Z',fat,.95)+ln('M118 122 Q130 116 140 124 M92 178 Q104 184 118 178',fat,5,.85)+pa('M128 104 C146 112 156 126 156 142 C148 128 138 118 122 110 Z',l)
    s+=el(88,128,17,15,fat,-14)+el(88,128,12,10,b,-14)+el(88,128,5,4,bd,-14)
    return s if fresh else s+''.join(ci(x,y,k,'#59603A') for x,y,k in ((66,108,6),(140,180,7),(30,150,6),(150,130,5),(96,198,4)))
def hospital_():
    W_=WHITE; s=el(200,350,196,10,'#6FA956',0,.6)+wall(22,188,356,160,W_,.08,seed=3)+band(22,202,356,26,TEAL)
    s+=''.join(win(x,300,38,56,W_) for x in (62,110,290,338))+''.join(dome(x,182,34,TEAL,.85) for x in (62,338))+wall(134,120,132,228,W_,.13,joints=False)
    s+=dome(200,114,56,TEAL,.95)+leafmark(200,176,28)+door(200,62,96,TEAL,W_,y=348)
    return s+g(bush(58,'green','#F28A9B'),84,352)+g(bush(58,'green','#F28A9B'),316,352)
def habit(n):
    bg=(('#5663AE','#3F4A8E'),('#D6EFFA','#B9E0F2'),('#E3F3D3','#CDE7B6'),('#FFF0CE','#F8DFA6'))[n-1]; s=ci(150,150,146,bg[0])
    circ='M4 150 A146 146 0 1 1 296 150 A146 146 0 1 1 4 150 Z'
    if n==1: # a good night's sleep: the moon, a pillow and a blanket
        t=ci(150,150,146,bg[0])+night.cres(214,76,38,'#FFE08A')+''.join(star8(x,y,r,'#FFF3C4') for x,y,r in ((96,58,11),(142,36,7),(54,104,8),(150,92,7)))
        t+=rr(-10,176,60,90,12,WOOD[1])+rr(36,128,20,150,8,WOOD[0])+rr(20,206,290,60,10,'#E8ECF7')+rr(20,252,290,60,0,WOOD[0])+rr(20,252,290,12,0,WOOD[2])
        t+=f'<g transform="rotate(-10 104 176)">'+rr(56,140,104,70,28,'#FFFFFF')+rr(56,168,104,42,24,'#D5DCEE')+rr(64,146,90,46,22,'#FFFFFF')+'</g>'+pa('M132 210 C150 164 210 168 310 178 V270 H128 Z',TEAL[0])+pa('M132 210 C140 186 156 178 176 176 C158 210 156 240 160 270 H128 Z',TEAL[1])+''.join(star8(x,y,9,'#FFF3DA') for x,y in ((200,206),(246,214),(222,246),(272,248)))
        return clip(circ,t)
    if n==2: # clean hands: a tap, running water, soap and bubbles
        t=ci(150,150,146,bg[0])+rr(0,60,300,60,0,bg[1],.7)+pa('M92 150 H212 L206 158 H98 Z','#6FC0EA')
        t+=rr(196,40,34,150,8,'#A9B4C2')+rr(196,40,12,150,6,'#8490A0')+pa('M212 58 H150 C126 58 116 72 116 96 H144 C144 88 148 86 156 86 H212 Z','#C6D0DB')+rr(110,92,40,14,5,'#8490A0')+rr(186,24,54,16,8,TERRA[0])+rr(120,106,20,92,6,'#5FB4E3')+rr(132,106,6,92,3,'#CDEBFA')
        t+=pa('M30 186 H270 C266 240 222 262 150 262 C78 262 34 240 30 186 Z','#FFFFFF')+pa('M30 186 H80 C82 226 104 252 150 262 C78 262 34 240 30 186 Z','#D3DEE8')+el(150,188,122,20,'#E8EFF5')+el(150,191,104,13,'#7CC6EC')+rr(120,258,60,60,8,'#D3DEE8')
        t+=rr(214,150,58,32,12,'#F7A8BB')+rr(214,166,58,18,9,'#E4859F')+''.join(ci(x,y,r,'#FFFFFF',.95)+ci(x,y,r-3.5,'#A9DCF4')+ci(x+r*.3,y-r*.35,r*.24,'#FFFFFF') for x,y,r in ((70,150,22),(44,108,15),(92,112,14),(66,72,10),(248,120,12),(174,176,13),(98,178,12)))
        return clip(circ,t)
    if n==3: # fruit and vegetables in a basket
        t=ci(150,150,146,bg[0])+el(150,252,112,14,bg[1])
        t+=''.join(leafp(74,20,c,a,x,150) for a,x,c in ((-24,64,'#4C9A58'),(-4,78,'#6DB05C'),(18,92,'#57A05F')))
        t+=g(pa('M-20 -86 C-26 -30 -10 6 0 24 C10 6 26 -30 20 -86 Q0 -102 -20 -86 Z','#F2913D')+pa('M-20 -86 C-26 -30 -10 6 0 24 C-4 -20 -6 -60 -2 -94 Q-14 -94 -20 -86 Z','#D9762E')+''.join(leafp(44,9,c,a,0,-88) for a,c in ((-24,'#57A05F'),(20,'#57A05F'),(0,'#7ABF6B')))+ln('M4 -60 H16 M2 -34 H12','#D9762E',4),214,152,1,20)
        t+=pa('M116 84 C96 120 104 156 132 176 L150 160 C132 144 128 118 134 88 Z','#FFD75E')+pa('M134 88 C128 118 132 144 150 160 L158 150 C146 132 142 112 146 86 Z','#E9B93C')+rr(116,76,30,12,5,'#8A5E3C')
        t+=ci(174,132,38,'#E0574A')+clip('M136 132 A38 38 0 1 0 212 132 A38 38 0 1 0 136 132 Z',pa('M130 90 H164 C148 116 150 150 170 174 H130 Z','#BD4238'))+el(190,118,8,12,'#F28A7D',24)+ln('M174 98 Q174 84 182 76','#7A4E2E',6)+leafp(28,9,'#6DB05C',64,178,88)
        t+=ci(104,156,22,'#9C6BC4')+ci(130,166,20,'#7F50A8')+ci(84,172,18,'#7F50A8')
        t+=pa('M44 168 H256 L232 256 Q230 262 222 262 H78 Q70 262 68 256 Z','#D39A5A')+clip('M44 168 H256 L232 256 Q230 262 222 262 H78 Q70 262 68 256 Z',''.join(rr(40+i*26+(j%2)*13,184+j*22,20,14,5,'#B97C3F') for j in range(4) for i in range(-1,9))+pa('M40 160 H90 L104 270 H40 Z','#8A5628',.3))
        return t+rr(34,158,232,22,11,'#E8B878')+rr(34,158,60,22,11,'#C98E4E')
    # fresh air: a window open to the hills, a breeze blowing in
    t=ci(150,150,146,bg[0])+rr(64,38,172,196,10,WOOD[0])+rr(64,38,20,196,8,WOOD[1])
    t+=clip(rect(78,52,144,168),rr(78,52,144,168,0,'#9BD3F3')+ci(188,88,22,'#FFE28A')+cloud(120,92,.42)+pa('M60 190 Q110 140 160 176 T250 160 V240 H60 Z','#8CC46E')+pa('M60 206 Q130 176 250 204 V240 H60 Z','#6FA956')+g(tree(56),112,196)+g(tree(44,'lime'),186,196))
    t+=pa('M64 40 L20 62 V240 L64 230 Z',CREAM[1])+pa('M54 58 L30 70 V136 L54 130 Z M54 144 L30 150 V222 L54 216 Z','#BFE0F0')+pa('M236 40 L280 62 V240 L236 230 Z',CREAM[0])+pa('M246 58 L270 70 V136 L246 130 Z M246 144 L270 150 V222 L246 216 Z','#D5EDF8')
    t+=rr(48,226,204,18,7,WOOD[2])+rr(48,226,44,18,7,WOOD[0])+g(herb(46,34,'#F28A9B'),104,232)
    return clip(circ,t)+ln('M96 128 H196 C222 128 222 98 202 98 C190 98 186 110 194 116','#FFFFFF',9)+ln('M70 152 H232 C258 152 262 184 240 186 C226 186 224 172 234 168','#FFFFFF',9)+ln('M112 176 H190','#FFFFFF',9)
def ringpath(R_,r): return f'M{270-R_} 270 A{R_} {R_} 0 1 1 {270+R_} 270 A{R_} {R_} 0 1 1 {270-R_} 270 Z M{270-r} 270 A{r} {r} 0 1 0 {270+r} 270 A{r} {r} 0 1 0 {270-r} 270 Z'
def astrolabe_base(): # its middle is at 300,300, where the rings turn
    s=ci(300,24,24,BRASS[1])+ci(300,24,12,'#FFFBF2')+rr(280,30,40,24,8,BRASS[1])+ci(300,300,286,BRASS[1])+ci(302,298,281,BRASS[0])
    s+=ci(300,300,268,BRASS[1])+ci(300,300,216,'#2F4A8C')+ci(306,294,208,'#3C5BA6')
    s+=f'<g fill="none" stroke="{BRASS[2]}" stroke-width="4" stroke-opacity=".75">'+''.join(f'<circle cx="300" cy="{y}" r="{r}"/>' for y,r in ((300,152),(300,96),(300,44)))+'<path d="M92 300 H508 M300 300 V508"/>'+''.join(f'<path d="M{300-q} {300+k} Q300 {300+k+q*.62} {300+q} {300+k}"/>' for q,k in ((190,40),(150,-30),(120,-84)))+'</g>'
    return s+''.join(star8(300+r*math.cos(a),300+r*math.sin(a),q,'#FFE9A8') for r,a,q in ((124,.5,8),(124,2.4,6),(70,1.5,6),(180,.9,7),(180,2.1,7),(126,3.6,6),(120,5.6,7)))
def ring(R_,r,n,c,m): # drawn on a 540 grid; the ticks turn with it
    s=f'<path d="{ringpath(R_,r)}" fill="{c[1]}" fill-rule="evenodd"/><path d="{ringpath(R_-4,r+4)}" fill="{c[0]}" fill-rule="evenodd"/><circle cx="270" cy="270" r="{R_-11}" fill="none" stroke="{c[2]}" stroke-width="5"/>'
    for i in range(n): s+=f'<g transform="rotate({360*i/n} 270 270)">'+(rr(267,270-R_+16,6,(R_-r)*.5,3,c[1]) if i%m else star8(270,270-(R_+r)/2,(R_-r)*.26,c[1]))+'</g>'
    return s
def ring1(): return ring(266,216,48,BRASS,4)
def ring2(): return g(ring(264,212,36,('#F0C878','#C0882F','#FFE9B4'),3),0,0,400/540)
def bright_star(): return ci(100,102,84,'#FFE28A',.35)+g(fstar(84,'#FFD43B','#FFF0A6',.52),100,102)
C1=dict(pinhole_box=(pinhole_box,600,512),palm_tree=(palm_tree,512,512),elephant=(elephant_,600,420),water_tank=(water_tank,400,300),float_bowl=(float_bowl,300,160),tower=(tower_,300,420),clock_bird=(clock_bird,260,220),hill=(hill_,700,520),glider_body=(glider_body,420,160),glider_wing_left=(wing,480,200),glider_wing_right=(lambda:wing(True),480,200),glider_tail=(tail,220,220),library_frame=(library_frame,800,900),brick=(brick,200,100),book=(book,120,180),balance_scale=(balance_scale,600,600),flask_muddy=(flask_muddy,400,520),burner=(burner,300,220),cooling_tube=(cooling_tube,800,200),jar=(jar_,300,420),meat_fresh=(meat,200,220),meat_spoiled=(lambda:meat(False),200,220),hospital=(hospital_,400,360),habit_1=(lambda:habit(1),300,300),habit_2=(lambda:habit(2),300,300),habit_3=(lambda:habit(3),300,300),habit_4=(lambda:habit(4),300,300),astrolabe_base=(astrolabe_base,600,600),astrolabe_ring_1=(ring1,540,540),astrolabe_ring_2=(ring2,400,400),bright_star=(bright_star,200,200))
