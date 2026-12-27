from base import *
import things
from art0 import ART,N
C={}; X={}; S0=('#C99E63','#DDB67C','#EFD09E')
def shadow(w=220,y=474,x=256): return el(x,y,w,15,'#000000',0,.13)
def hole(x,y,rx,ry): return el(x,y,rx+13,ry+11,'#8F6A3C')+el(x,y,rx,ry,'#4E3119')
# the ants' door is where the app walks them to: 0.5 across, 0.64 down
def nest():
    s=el(256,470,250,18,'#000000',0,.12)+shape('M12 470 C60 440 96 330 160 236 C196 180 226 150 262 152 C306 154 330 196 356 246 C402 336 444 440 500 470 Z','#D0A060',pa('M0 480 C60 440 96 330 160 236 C190 190 214 162 240 154 C200 250 190 360 214 480 Z','#B58345')+pa('M262 152 C306 154 330 196 356 246 C330 230 300 214 270 160 Z','#E8C58C')+''.join(el(x,y,r,r*.6,c) for x,y,r,c in ((130,396,12,'#93682F'),(170,330,9,'#93682F'),(352,330,12,'#B58345'),(400,414,14,'#B58345'),(330,430,10,'#E8C58C'),(300,250,8,'#B58345'),(212,252,8,'#93682F'),(424,452,8,'#E8C58C'))))
    s+=hole(256,328,52,46)+el(256,376,66,13,'#E8C58C')
    return s+g(things.tuft(54),66,474)+g(things.tuft(46),450,474)+''.join(el(x,y,9,6,'#F2D9A8',a) for x,y,a in ((300,392,20),(214,398,-20),(330,398,0)))
C['ant_nest']=nest()
# a palace on the Nile: sloping towers and a gate, with plain bands of colour; no figures and no writing
def palace():
    s=shadow(246); GO=('#C48F2E','#F2C75C')
    s+=rr(150,220,212,252,0,'#D9AE72')+rr(140,206,232,30,6,'#EFD09E')+rr(140,206,70,30,6,'#C99E63')
    for q in (-1,1):
        x=256+q*158; F=f'M{x-86} 472 L{x-66} 110 H{x+66} L{x+86} 472 Z'
        s+=ln(f'M{x-q*4} 110 V26','#8F5F36',9)+pa(f'M{x-q*4} 24 Q{x+24} 14 {x+52-q*4} 32 Q{x+26} 40 {x-q*4} 62 Z',('#C9574A','#2F9E96')[q>0])
        s+=shape(F,'#E5C084',pa(f'M{x-90} 480 L{x-68} 100 H{x-26} L{x-34} 480 Z','#C99E63')+rr(x-100,160,200,16,0,'#2F9E96')+rr(x-100,176,200,10,0,GO[1])+rr(x-100,186,200,14,0,'#C9574A')+rr(x-100,424,200,14,0,'#2F9E96'))
        s+=pa(f'M{x-82} 78 H{x+82} Q{x+70} 96 {x+70} 116 H{x-70} Q{x-70} 96 {x-82} 78 Z','#F3DCB2')+pa(f'M{x-82} 78 H{x-34} Q{x-30} 98 {x-30} 116 H{x-70} Q{x-70} 96 {x-82} 78 Z','#D6AF74')
        s+=''.join(rr(x+a-10,y,20,48,6,'#7A4526')+rr(x+a-4,y+4,10,40,4,'#5E3317') for a,y in ((0,232),(0,318)))
    s+=''.join(rr(182+i*26,214,16,12,3,('#C9574A','#2F9E96')[i%2]) for i in range(6))
    s+=rr(204,274,104,198,6,'#B4633A')+rr(214,288,84,184,4,'#6E3F22')+rr(256,288,42,184,4,'#7E4A2A')+ln('M256 288 V472','#4E2A14',6)+ci(244,384,6,GO[1])+ci(268,384,6,GO[1])+rr(192,262,128,20,6,'#F3DCB2')+pa('M190 472 H322 L340 486 H172 Z','#EFD09E')
    return s
C['palace']=palace()
def rockhill():
    s=shape('M6 476 C40 420 66 330 118 270 C144 240 168 256 186 232 C214 188 230 100 274 60 C304 38 332 74 350 130 C372 196 392 206 420 262 C452 326 474 420 506 476 Z','#A79A8A',pa('M0 480 C40 420 66 330 118 270 C144 240 168 256 186 232 C214 188 230 100 274 60 C262 160 210 260 190 330 C176 380 180 430 170 480 Z','#857868')+pa('M274 60 C304 38 332 74 350 130 C360 166 372 190 390 212 C350 214 330 190 316 160 C304 130 290 100 274 60 Z','#C6BBAC')+pa('M330 480 C340 400 372 330 420 262 C452 326 474 420 506 480 Z','#95887A',.8)+ln('M246 210 L230 262 M300 238 L318 290 L310 330 M130 360 L116 404 M262 372 L252 420 M400 380 L412 420','#857868',8))
    return s+g(things.tuft(44),70,480)+g(things.bush(84),440,480)+g(things.rock(66),370,482)
C['rock_hill']=rockhill()
def green_hill(): return shape('M6 476 C60 300 140 110 258 104 C376 108 452 300 506 476 Z','#E3C088',pa('M0 480 C60 300 140 110 250 104 C170 220 140 350 150 480 Z','#CBA264')+pa('M258 104 C340 110 390 200 424 280 C360 250 296 190 258 104 Z','#F3DCB2')+ln('M210 330 q40 -22 80 0 M300 402 q40 -20 74 0','#CBA264',8))+g(things.bush(96),110,476)+g(things.tuft(50),420,478)+g(things.rock(60),350,478)
C['hill']=green_hill()
C['round_tree']=g(shadow(96,410)+N['T'],256-258*1.36,474-410*1.36,1.36)
C['pond']=g(things.pond(470,300),256,312)+g(things.reeds(170),424,262,1.1)+g(things.reeds(120),92,282,1)+g(things.lily(110,1),196,346)+g(things.lily(80),326,372)+g(things.rock(92),404,446)+g(things.rock(66),112,424)
def flock():
    zs=N['zs']; a=('#7FA8DE','#5B86C4','#DCE9FA'); b=('#F4F7FB','#C8D6E8','#FFFFFF')
    return cloud(160,410,1.45,'#FFFFFF',1)+cloud(380,452,1,'#EAF2FA',1)+g(zs.bird(*b),134,204,.88,-10)+g(zs.bird(*a),360,120,1.02,-10)+g(zs.bird(*a),322,322,1.16,-8)
C['bird_flock']=flock()
def bricks(x0,y0,x1,y1,c,seed=2,n=10):
    r=random.Random(seed); return ''.join(rr(r.uniform(x0,x1-40),y0+(y1-y0)*(i+.3)/n,r.uniform(28,44),12,5,c) for i in range(n))
def tower():
    B='M150 472 L172 132 H340 L362 472 Z'
    s=shadow(170)+shape(B,'#DDB67C',pa('M140 480 L166 120 H220 L214 480 Z','#BC8D50',.85)+bricks(226,170,340,450,'#C99B5E')+rr(130,276,250,18,0,'#B4633A')+rr(130,294,250,7,0,'#F2C75C'))
    s+=rr(148,106,216,38,9,'#EFD09E')+rr(148,106,62,38,9,'#C99E63')+''.join(rr(x,64,40,52,7,c) for x,c in ((150,'#C99E63'),(208,'#E8C58C'),(266,'#E8C58C'),(324,'#E8C58C')))
    s+=''.join(pa(arch(256-w/2-10,y-10,w+20,h+10),'#8F5F36')+pa(arch(256-w/2,y,w,h),k) for y,w,h,k in ((180,46,72,'#5E3D22'),(364,74,108,'#6E3F22')))+ln('M256 184 V252','#8F5F36',5)
    return s+g(things.rock(70),150,478)+g(things.tuft(46),372,478)
C['tower']=tower()
def pillars():
    s=shadow(246,470)+rr(20,446,472,26,8,'#C99E63')+rr(20,440,472,20,8,'#EFD09E')
    for x in (102,256,410): s+=shape(f'M{x-42} 442 L{x-36} 96 H{x+36} L{x+42} 442 Z','#E8C58C',rr(x-46,80,30,370,0,'#C99E63')+''.join(ln(f'M{x+a} 104 V440','#D3AC70',6) for a in (-4,16))+rr(x+26,80,10,370,0,'#F6E3BF'))+rr(x-50,416,100,28,8,'#D6AF74')+rr(x-12,416,62,28,8,'#F3DCB2')+pa(f'M{x-40} 102 Q{x-62} 80 {x-62} 62 H{x+62} Q{x+62} 80 {x+40} 102 Z','#D6AF74')+pa(f'M{x-6} 102 Q{x-14} 80 {x-14} 62 H{x+62} Q{x+62} 80 {x+40} 102 Z','#F3DCB2')
    return s+rr(18,28,476,38,8,'#EFD09E')+rr(18,28,130,38,8,'#C99E63')+''.join(star8(60+i*56,47,11,'#B4633A') for i in range(8))
C['tall_pillars']=pillars()
def homes():
    c,d,l,k='#CF8E60','#B07048','#E5AE82','#6B3A22'
    s=shadow(248,476)+shape('M8 476 C14 350 22 210 70 130 C98 84 140 96 172 66 C214 32 290 30 330 58 C372 84 420 82 446 136 C484 214 498 350 504 476 Z',c,pa('M0 480 C14 350 22 210 70 130 C90 98 112 92 134 86 C96 200 84 340 100 480 Z',d)+pa('M172 66 C214 32 290 30 330 58 C350 72 374 76 396 86 C330 100 240 96 172 66 Z',l)+ln('M452 230 Q470 290 474 350 M44 300 Q36 360 38 420',d,8))
    # a front carved into the rock
    s+=pa('M136 476 V204 H376 V476 Z',l)+pa('M136 476 V204 H168 V476 Z',d,.6)+rr(118,176,276,36,6,'#EFC29B')+rr(118,176,80,36,6,d)+pa('M140 176 L256 116 L372 176 Z','#EFC29B')+pa('M140 176 L256 116 V176 Z',c)+star8(256,156,13,k)
    s+=''.join(rr(x-13,216,26,256,4,'#EFC29B')+rr(x-13,216,10,256,4,d)+rr(x-20,212,40,16,4,'#F6D6B6')+rr(x-20,458,40,16,4,'#F6D6B6') for x in (160,352))
    s+=pa(arch(206,280,100,194),d)+pa(arch(216,294,80,180),k)+''.join(pa(arch(x-17,254,34,56),k) for x in (196,316))
    return s+g(things.bush(84),64,478)+g(things.tuft(46),440,480)
C['rock_homes']=homes()
# ---- what stands along the way between the stops
def house():
    s=shadow(200)+rr(96,170,240,304,6,'#F1DDB6')+rr(96,170,78,304,6,'#D3B682')+rr(84,150,264,34,8,'#FBEFD4')+rr(84,150,84,34,8,'#C9A66A')+rr(306,268,130,206,6,'#E5CB98')+rr(296,250,152,28,8,'#FBEFD4')
    s+=pa(arch(204,352,82,122),'#8F5F36')+pa(arch(214,364,62,110),'#2F8E88')+ln('M245 366 V474','#23736E',5)+''.join(pa(arch(x-24,y,48,70),'#8F5F36')+pa(arch(x-16,y+9,32,52),k)+ln(f'M{x} {y+8} V{y+62}','#8F5F36',5) for x,y,k in ((138,222,'#5E3D22'),(214,222,'#FFD98A'),(288,222,'#FFD98A'),(376,318,'#FFD98A')))
    return s+''.join(ln(f'M{x} 196 h20','#8F5F36',11) for x in (118,186,254,322))+g(herb(56,48,'#F28A9B'),410,470)
C['makkan_house']=house()
C['bedouin_tent']=shadow(230)+g(things.tent(470,'#A5714C','#80543A','#EBD3AE'),256,472)
C['palm_tree']=g(palm(196),250,474,1.8)+g(things.tuft(52),200,478)+g(things.tuft(44),300,478)
def boat(): return clip('M0 0 H512 V512 H0 Z',use('wonders-of-water/boat_fisherman',256,256))
def sboat():
    s=rr(248,60,16,300,7,'#8F5F36')+pa('M270 70 Q430 190 420 320 H270 Z','#FFF6E0')+pa('M270 70 Q330 200 318 320 H270 Z','#F1DDB6')+pa('M240 104 Q130 220 128 320 H240 Z','#F4C9A8')+pa('M240 104 Q206 220 210 320 H240 Z','#E0A57C')+pa('M264 52 L320 66 L264 84 Z','#C9574A')
    s+=shape('M40 336 H472 Q456 440 384 454 H130 Q62 440 40 336 Z','#B07A4A',pa('M30 330 H150 Q140 420 200 460 H30 Z','#8F5F36')+ln('M50 388 H466','#8F5F36',7))+ln('M44 340 H468','#D3A06C',18)
    return s+ln('M16 462 q30 -16 60 0 t60 0 t60 0 t60 0 t60 0 t60 0 t60 0 t60 0','#A9DDF5',11)
C['small_boat']=sboat()
def dates():
    s=shadow(170,462); r=random.Random(4)
    P=[(i*52+(26 if j%2 else 0)-(26 if j else 0),j) for j in range(3) for i in range(6-j)]
    s+=''.join(el(126+x+j*18,262-j*42,33,22,('#7A3F22','#96522F','#6B341B')[(k)%3],(k*37)%50-25)+el(132+x+j*18,254-j*42,12,5,'#D08A5C',(k*37)%50-25) for k,(x,j) in enumerate(P))
    B='M72 268 H440 Q428 420 360 456 H152 Q84 420 72 268 Z'
    return s+shape(B,'#D3A060',pa('M60 260 H160 Q150 400 220 470 H60 Z','#B07F40',.8)+''.join(ln(f'M{x+(20 if j%2 else 0)} {y} h26',('#9A6A33','#EBCB98')[(i+j)%2],14) for j,y in enumerate((312,344,376,408,438)) for i,x in enumerate(range(66,440,44))))+ln('M80 276 H432','#9A6A33',30)+ln('M82 272 H430','#D3A060',18)
C['date_basket']=dates()
def spice():
    B='M96 214 C70 300 76 400 110 450 H402 C436 400 442 300 416 214 Z'
    return shadow(170,458)+pa('M120 212 Q256 60 392 212 Z','#E08A2E')+pa('M120 212 Q200 110 256 106 Q210 160 200 212 Z','#C06A1C')+el(300,160,34,12,'#F6B25E',-22)+shape(B,'#DDB67C',pa('M60 200 H180 Q150 340 200 460 H60 Z','#BC9058',.8)+ln('M390 250 Q404 320 392 390','#F0D3A3',13)+star8(270,340,40,'#B4633A'))+rr(82,196,348,44,22,'#EBCB98')+rr(82,196,110,44,22,'#C9A062')
C['spice_sack']=spice()
def sign(): return shadow(80)+rr(240,96,34,380,10,'#8F5F36')+rr(256,96,18,380,8,'#B07A4A')+pa('M96 130 H372 L448 188 L372 246 H96 Q84 246 84 234 V142 Q84 130 96 130 Z','#8F5F36')+pa('M100 130 H372 L448 188 H84 V142 Q84 130 100 130 Z','#C98F5A')+ln('M104 146 H366','#E3BE8C',9)+star8(200,188,26,'#F2C75C')+''.join(ci(x,188,9,'#FFF3D6') for x in (270,310,350))+g(things.tuft(60),200,480)+g(things.flower(70,'#EE7F97'),322,478)
C['trail_sign']=sign()
def steps(): # sandal prints on the way
    so=lambda c,k:g(pa('M0 -104 C34 -104 46 -70 42 -36 C38 -6 28 4 30 40 C32 78 20 96 0 96 C-20 96 -32 78 -30 40 C-28 4 -40 -6 -42 -36 C-44 -70 -34 -104 0 -104 Z',c),0,0,k)
    p=lambda x,y,r:g(so('#A8763C',1.1)+so('#D3A06C',.92)+ln('M0 -68 L-34 -14 M0 -68 L34 -14','#3F78D0',14)+ci(0,-68,10,'#3F78D0'),x,y,1.12,r)
    return ci(256,256,248,'#C99231')+ci(256,256,240,'#E9B949')+ci(256,256,212,'#FFFBF0')+p(224,336,90)+p(292,184,90)
C['footsteps']=steps()
def caravan(): # one loaded camel, walking to the right
    zs=N['zs']; c=zs.camel('#DDB47A','#BC9058','#EBCB98','#8F6438',True)
    return g(c+pa('M150 172 Q146 112 198 108 Q240 114 236 168 Z','#7DA7D9')+pa('M150 172 Q146 112 198 108 Q174 134 180 170 Z','#5B86BE')+pa('M222 166 Q220 104 264 104 Q304 114 300 170 Z','#D9A86A')+pa('M222 166 Q220 104 264 104 Q244 130 248 168 Z','#B98548')+rr(166,84,118,34,17,'#E9C98C')+rr(166,84,36,34,17,'#C9A062')+ln('M188 82 V120 M262 82 V120','#A8453B',7),4,20)
C['camel_caravan']=caravan()
