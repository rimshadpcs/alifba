# Muslim discoverers: the 11 buildings, 600 x 700 each, standing on the picture's bottom edge with the door at the bottom middle.
# The apps draw each one's life at fixed spots, named in the comments. Light from the top right: the left is a step darker.
from kit import *
from things import *
from people import astrolabe,flask,books,shape
import night
CREAM=('#F8E8C8','#E3CBA0','#FFF5E0'); SANDY=('#E9C892','#CDA66C','#F6DDB0'); WHITE=('#FBF8F1','#DAD8D2','#FFFFFF'); ROSE=('#F2C6A8','#D7A282','#FADFCB')
BLUE=('#5B93DB','#3F72B8','#8DB8EE'); TEAL=('#4FA8A0','#378781','#83CBC3'); GREEN=('#4E9E6B','#377D50','#7EC394'); TERRA=('#D9775A','#B95A3F','#EC9C82'); GOLD=('#EFBC52','#CE922F','#FBDD96'); PURP=('#9C82CF','#7C62B0','#BFABE6')
WOOD=('#A56B3D','#7F4E29','#C48A58')
def wall(x,y,w,h,c,shade=.17,cap=True,joints=True,seed=1): # a wall with its left side darker, a few stones, and a cornice
    R=random.Random(seed); s=rr(x,y,w,h,3,c[0])+rr(x,y,w*shade,h,3,c[1])
    if joints:
        for _ in range(int(w*h/9000)): a,b=x+w*(shade+.04)+R.random()*w*(.9-shade-.08),y+26+R.random()*(h-60); s+=rr(a,b,R.uniform(20,34),10,4,c[1],.4)
    if cap: s+=rr(x-9,y-8,w+18,17,5,c[2])+rr(x-9,y-8,(w+18)*shade,17,5,c[0])+rr(x-5,y+9,w+10,5,2,c[1],.7)
    return s
def merlons(x,y,w,n,c): # stepped merlons standing on y
    q=w/n; return ''.join(pa(f'M{f(x+i*q+q*.1)} {y} V{y-13} H{f(x+i*q+q*.27)} V{y-24} H{f(x+i*q+q*.73)} V{y-13} H{f(x+i*q+q*.9)} V{y} Z',c[0] if i/n>.15 else c[1])+rr(x+i*q+q*.27,y-24,q*.46,5,1,c[2]) for i in range(n))
def win(x,y,w,h,fr=CREAM,lit=False,sill=True,bars=True): # an arched window; x is its middle, y its foot
    g_=('#FFD97F','#F2B955','#FFF0BE') if lit else ('#8CC7E8','#6AAAD2','#C9E8F7')
    s=pa(arch(x-w/2-7,y-h-7,w+14,h+7),fr[1])+pa(arch(x-w/2-4,y-h-7,w+11,h+7),fr[2])+clip(arch(x-w/2,y-h,w,h),rr(x-w/2,y-h,w,h,0,g_[0])+rr(x-w/2,y-h,w*.26,h,0,g_[1])+pa(f'M{x+w*.2} {y-h} h{w*.2} l{-w*.6} {h} h{-w*.2} Z',g_[2],.65))
    if bars: s+=rr(x-1.8,y-h,3.6,h,0,fr[2])+rr(x-w/2,y-h*.48,w,3.6,0,fr[2])
    return s+(rr(x-w/2-11,y-2,w+22,8,3,fr[2])+rr(x-w/2-11,y+4,w+22,4,2,fr[1]) if sill else '')
def lattice(x,y,w,h,c=WOOD): return pa(arch(x-w/2-6,y-h-6,w+12,h+6),c[1])+clip(arch(x-w/2,y-h,w,h),rr(x-w/2,y-h,w,h,0,'#FFE3A0')+''.join(ln(f'M{x-w/2+i*11-h} {y-h} l{h} {h} M{x-w/2+i*11} {y-h} l{-h} {h}',c[0],3.2) for i in range(int((w+h)/11)+2)))+rr(x-w/2-10,y-2,w+20,8,3,c[2])
def door(x,w,h,c=WOOD,fr=CREAM,y=700,ring=None): # an arched double door
    s=pa(arch(x-w/2-15,y-h-15,w+30,h+15),fr[1])+pa(arch(x-w/2-10,y-h-15,w+25,h+15),fr[2])
    if ring: s+=''.join(g(rr(-5,-w/2-13,10,11,2,ring),x,y-h+w/2,1,a) for a in range(-80,81,20))
    s+=clip(arch(x-w/2,y-h,w,h),rr(x-w/2,y-h,w,h,0,c[0])+rr(x-w/2,y-h,w*.5,h,0,c[1],.55)+''.join(rr(x+q*w*.25-w*.16,yy,w*.32,h*.24,5,c[1],.55)+rr(x+q*w*.25-w*.16,yy+4,w*.32,h*.24,5,c[2] if q>0 else c[0],.6) for q in (-1,1) for yy in (y-h*.62,y-h*.31))+rr(x-2,y-h,4,h,0,c[1]))
    return s+ci(x-10,y-h*.36,4.5,'#F2C14B')+ci(x+10,y-h*.36,4.5,'#F2C14B')+rr(x-w/2-22,y-9,w+44,9,3,'#D9C6A0')
def fin(x,y,k=1,c=GOLD): return g(rr(-2,-30,4,30,2,c[1])+ci(0,-6,8,c[0])+ci(2,-8,3,c[2])+ci(0,-20,5,c[0])+pa('M-3 -28 L0 -44 L3 -28 Z',c[0]),x,y,k)
def dome(x,y,r,c,k=1,ribs=True): # an onion dome standing on y
    h=r*1.18*k; d=f'M{f(x-r)} {y} C{f(x-r*1.16)} {f(y-h*.5)} {f(x-r*.62)} {f(y-h*.86)} {x} {f(y-h*1.14)} C{f(x+r*.62)} {f(y-h*.86)} {f(x+r*1.16)} {f(y-h*.5)} {f(x+r)} {y} Z'
    s=shape(d,c[0],pa(f'M{x-r*1.3} {y} V{y-h*1.3} H{x} C{x-r*.52} {y-h*.8} {x-r*.66} {y-h*.4} {x-r*.5} {y} Z',c[1])+pa(f'M{x+r*.34} {y-h*.82} C{x+r*.72} {y-h*.62} {x+r*.84} {y-h*.36} {x+r*.78} {y-h*.1} C{x+r*.66} {y-h*.36} {x+r*.52} {y-h*.6} {x+r*.34} {y-h*.82} Z',c[2],.9))
    return s+rr(x-r*1.08,y-3,r*2.16,11,4,GOLD[0])+rr(x-r*1.08,y-3,r*.6,11,4,GOLD[1])+fin(x,y-h*1.1,max(.5,min(1,r/64)))
def band(x,y,w,h,c,star='#FFFFFF',n=None): # a course of tiles
    n=n or int(w/(h*1.1)); q=w/n; return rr(x,y,w,h,2,c[0])+rr(x,y,w*.17,h,2,c[1])+''.join(star8(x+q*(i+.5),y+h/2,h*.34,star)+ci(x+q*(i+.5),y+h/2,h*.12,c[0]) for i in range(n))+rr(x,y-3,w,4,1,GOLD[0])+rr(x,y+h-1,w,4,1,GOLD[0])
def lantern(x,y,k=1): return g(ln('M0 -16 V0','#7A5A44',3)+pa('M-9 0 H9 L12 22 Q0 28 -12 22 Z','#FFE09A')+pa('M-9 0 H-3 L-4 25 L-12 22 Z','#EBC069')+pa('M-13 1 L0 -9 L13 1 Z','#A9743A')+rr(-10,22,20,5,2,'#A9743A'),x,y,k)
def ground(w=560,c='#7FAF63'): return ''
def pot2(x,k=1,fl='#F28A9B'): return g(herb(40,34,fl),x,700,k)
def cy(x,h):
    return g(pa(f'M0 {f(-h)} C{f(h*.15)} {f(-h*.66)} {f(h*.18)} {f(-h*.3)} {f(h*.11)} {f(-h*.08)} H{f(-h*.11)} C{f(-h*.18)} {f(-h*.3)} {f(-h*.15)} {f(-h*.66)} 0 {f(-h)} Z','#5FA36A')+pa(f'M0 {f(-h)} C{f(-h*.15)} {f(-h*.66)} {f(-h*.18)} {f(-h*.3)} {f(-h*.11)} {f(-h*.08)} H{f(-h*.02)} C{f(-h*.09)} {f(-h*.4)} {f(-h*.05)} {f(-h*.7)} 0 {f(-h)} Z','#4A8A58')+rr(-6,-h*.09,12,h*.09,2,'#8A5E3C'),x,700)
def light(): # the beam starts at the middle of the lens: (300, 175)
    s=wall(96,470,150,230,ROSE,seed=2)+merlons(96,462,150,4,ROSE)+win(168,600,46,76,ROSE)
    s+=wall(354,510,150,190,ROSE,.06,seed=3)+merlons(354,502,150,4,ROSE)+win(436,620,46,70,ROSE)
    t='M214 700 L232 268 H368 L386 700 Z'; s+=shape(t,CREAM[0],pa('M200 720 V260 H256 L244 720 Z',CREAM[1])+''.join(rr(a,b,28,10,4,CREAM[1],.45) for a,b in ((300,420),(330,300),(270,520),(340,560),(262,330),(318,470)))+band(200,372,200,34,BLUE))
    s+=win(300,498,42,66,CREAM)
    # the lens house, open to both sides
    s+=rr(214,250,172,24,7,CREAM[2])+rr(214,250,34,24,7,CREAM[0])+rr(222,272,156,6,2,CREAM[1])+rr(228,104,144,150,10,CREAM[0])+rr(228,104,26,150,10,CREAM[1])+rr(218,92,164,20,7,CREAM[2])+rr(218,92,34,20,7,CREAM[0])
    s+=ci(300,178,68,GOLD[1])+ci(301,176,65,GOLD[0])+ci(300,175,52,'#BFE6F5')+clip('M248 175 A52 52 0 1 0 352 175 A52 52 0 1 0 248 175 Z',pa('M240 120 H276 C262 160 266 200 290 236 H240 Z','#8CC7E8')+pa('M316 118 L342 118 L292 236 L266 236 Z','#FFFFFF',.6))+f'<circle cx="300" cy="175" r="30" fill="none" stroke="#FFFFFF" stroke-width="4" stroke-opacity=".75"/>'+ci(300,175,11,'#FFF3B8')
    s+=dome(300,92,46,BLUE,.86)
    return s+door(300,74,124,BLUE,CREAM)+pot2(124,1)+pot2(476,1,'#FFD66B')+lantern(236,592,.9)+lantern(364,592,.9)
def bird(k=1,flip=False): # the clock's little bird, a carved and painted one with its beak open; its feet at 0,0
    b,d,l='#4E9BD8','#377BB6','#BFE0F5'
    return g(pa('M-44 -26 L-78 -40 L-74 -12 Z',d)+el(-6,-32,44,30,b)+el(6,-22,28,17,l)+pa('M-34 -42 C-10 -56 14 -42 14 -26 C-6 -14 -28 -20 -34 -42 Z',d)+ci(30,-58,24,b)+pa('M22 -80 Q26 -98 38 -98 Q32 -88 34 -80 Z',d)+pa('M50 -66 L76 -70 L54 -58 Z','#F2A73B')+pa('M52 -56 L72 -48 L48 -49 Z','#D98A26')+ci(36,-62,5,INK_)+ci(37.6,-63.8,1.8,'#FFFFFF')+el(27,-50,6,4,'#F28A9B',0,.7)+ln('M-10 -4 V0 M10 -4 V0','#E89A35',5),0,0,k,0,flip)
INK_='#33231B'
def elephant(deck=True): # facing right, standing on 454 of its own grid; no mouth, as in the zoo
    c,d,l='#A6B0BF','#8791A2','#C2CAD5'; n='#EDEFF3'
    def lg(x,k): return pa(f'M{x-30} 330 L{x-27} 440 Q{x-28} 454 {x-14} 454 H{x+20} Q{x+32} 454 {x+30} 440 L{x+30} 330 Z',k)+''.join(el(x+dx,449,8,7,n) for dx in (-6,8,21))
    B='M66 306 C62 220 124 176 214 176 C250 174 280 182 300 176 C314 140 352 126 390 134 C430 144 450 180 446 220 C444 250 452 280 456 306 C460 338 470 350 484 346 C494 342 502 354 494 366 C474 390 436 386 426 346 C420 318 414 296 396 284 C380 300 366 312 352 330 C330 366 280 372 220 370 C140 372 72 366 66 306 Z'
    s=ln('M76 268 Q44 292 48 342',d,10)+el(48,350,8,16,'#5D6678')+lg(160,d)+lg(330,d)
    s+=pa(B,c)+clip(B,pa('M40 320 Q180 370 330 326 Q380 300 392 270 L400 300 V400 H40 Z',d,.45)+pa('M110 206 Q180 176 270 190 Q190 200 130 236 Z',l)+pa('M352 144 Q390 130 420 156 Q390 150 352 144 Z',l))
    s+=''.join(ln(q,d,5) for q in ('M440 262 Q430 270 418 270','M450 296 Q438 304 424 304','M456 326 Q446 336 432 336'))+lg(116,c)+lg(284,c)
    s+=pa('M396 264 Q414 294 440 290 Q446 288 444 282 Q422 276 414 254 Z','#FFFFFF')
    if deck: # a red cloth with a gold edge over its back
        q='M112 196 Q180 164 258 178 L268 300 Q190 326 102 300 Z'; s+=shape(q,TERRA[0],pa('M90 160 H150 L142 330 H90 Z',TERRA[1])+ln('M100 286 Q190 312 270 286',GOLD[0],11)+''.join(star8(x,y,12,GOLD[0]) for x,y in ((146,232),(190,226),(234,230),(168,264),(212,264))))+''.join(ci(x,y,6,GOLD[0]) for x,y in ((108,306),(136,312),(164,316),(192,317),(220,315),(248,309)))
    s+=pa('M352 160 C318 136 256 148 250 212 C246 272 290 308 326 296 C354 286 366 240 362 200 Z',d)+pa('M346 172 C318 154 270 164 266 214 C264 262 296 290 322 280 C344 270 352 232 350 202 Z','#F2B8C6')
    return s+ci(396,196,11,INK_)+ci(400,191,4,'#FFFFFF')+ci(392,201,2,'#FFFFFF',.8)+el(388,232,15,9,'#F28A9B',0,.45)
def clockface(x,y,r):
    return ci(x,y,r*1.2,GOLD[1])+ci(x+1.5,y-1.5,r*1.14,GOLD[0])+ci(x,y,r*.94,'#FFF9EA')+''.join(ci(x+math.cos(a)*r*.74,y+math.sin(a)*r*.74,r*(.085 if i%3 else .13),'#7A5230') for i,a in enumerate([k*math.pi/6 for k in range(12)]))+ln(f'M{x} {y} V{f(y-r*.52)} M{x} {y} L{f(x+r*.38)} {f(y+r*.14)}','#4B3327',r*.11)+ci(x,y,r*.1,'#C9574A')
def clock_tower(): # the note rises from the bird at the top: (300, 35)
    s=g(elephant(),120,269,.95)
    # the howdah and the tower on its back
    s+=rr(206,430,196,18,7,GOLD[0])+rr(206,430,40,18,7,GOLD[1])+rr(222,192,164,242,6,TERRA[0])+rr(222,192,30,242,6,TERRA[1])
    s+=band(222,378,164,32,TEAL)+''.join(rr(x,186,14,248,4,GOLD[0] if x>300 else GOLD[1]) for x in (216,378))
    s+=clockface(304,284,54)+rr(206,178,196,18,6,GOLD[2])+rr(206,178,36,18,6,GOLD[0])
    s+=pa(arch(250,112,108,68,44),TERRA[1])+pa(arch(262,124,84,56,38),'#5A2E24')+rr(242,104,124,14,6,GOLD[0])
    s+=shape('M236 106 C240 82 270 70 304 62 C338 70 368 82 372 106 Z',TEAL[0],pa('M230 110 V50 H290 C270 76 262 90 262 110 Z',TEAL[1])+pa('M322 70 C344 78 356 88 360 100 C346 90 334 82 322 70 Z',TEAL[2]))
    return s+ln('M304 64 V56',GOLD[1],6)+g(bird(.52),300,58)+ci(304,152,12,GOLD[0])+ci(307,149,4,GOLD[2])
def launch(): # the glider circles over its top
    s=shape('M0 700 C40 600 150 548 300 546 C450 548 560 600 600 700 Z','#8CC46E',pa('M0 700 C40 600 150 548 240 546 C160 580 120 640 120 700 Z','#6FA956')+''.join(el(x,y,40,7,'#A9D88A',0,.8) for x,y in ((400,600),(470,660),(250,640),(340,680))))
    s+=''.join(g(tuft(26),x,y) for x,y in ((90,668),(520,664),(180,610),(440,612)))+g(flower(34,'#FFFFFF'),140,650)+g(flower(30,'#F28A9B'),486,640)+g(flower(30,'#FFD66B'),410,672)
    s+=ln('M208 566 L252 236 M392 566 L348 236',WOOD[0],17)+ln('M204 566 L248 236',WOOD[1],6)
    s+=''.join(ln(f'M{a} {b} L{c} {d}',WOOD[1],9) for a,b,c,d in ((216,510,374,430),(384,510,226,430),(228,420,362,340),(372,420,238,340),(240,330,352,262),(360,330,248,262)))+''.join(rr(x,y,w,12,4,WOOD[2])+rr(x,y+8,w,5,2,WOOD[1]) for x,y,w in ((206,424,188),(220,334,160)))
    s+=''.join(ln(f'M{x} {y} L{x2} {y2}','#F3E1B8',5) for x,y,x2,y2 in ((276,560,284,248),(324,560,316,248)))+''.join(ln(f'M{f(276+(560-y)*.026)} {y} H{f(324-(560-y)*.026)}','#F3E1B8',5) for y in range(262,556,24))
    # the platform with its canopy, and the ramp to run along
    s+=rr(196,222,300,20,6,WOOD[2])+rr(196,236,300,8,4,WOOD[1])+pa('M486 224 L566 190 L572 204 L492 244 Z',WOOD[0])+''.join(rr(x,176,8,50,3,WOOD[0]) for x in (202,392))+rr(196,170,60,8,4,WOOD[2])
    s+=''.join(rr(x,124,9,100,3,WOOD[1]) for x in (224,366))+shape('M206 134 L298 76 L392 134 Q298 150 206 134 Z','#FFF3DA',''.join(pa(f'M298 60 L{x} 160 H{x+30} Z',TERRA[0]) for x in (202,262,322,378))+pa('M190 150 L298 60 L240 160 Z','#7A3A2E',.16))+ln('M298 78 V44',WOOD[1],6)+pa('M301 46 Q324 40 340 50 Q324 56 340 66 Q320 66 301 64 Z',BLUE[0])
    s+=g(books(56),252,222)+g(''.join(leafp(38,9,c,a) for a,c in ((-22,'#FFFFFF'),(4,'#D7E6F5'),(26,'#FFFFFF'))),330,222)
    return s+door(300,62,92,WOOD,CREAM,y=694)+rr(262,692,76,8,3,'#D9C6A0')
def roof(x,y,w,h,c,n=9): # a sloping roof of green tiles, its foot at y
    p=f'M{x-12} {y} L{x+w*.14} {y-h} H{x+w*.86} L{x+w+12} {y} Z'
    return shape(p,c[0],pa(f'M{x-20} {y+4} V{y-h-4} H{x+w*.3} L{x+w*.16} {y+4} Z',c[1])+''.join(ln(f'M{f(x+w*(.14+.72*i/n))} {y-h} L{f(x-12+(w+24)*i/n)} {y}',c[1],4,.75) for i in range(1,n)))+''.join(el(x-12+(w+24)*(i+.5)/(n+2),y+1,(w+24)/(n+2)/2,7,c[0] if i>1 else c[1]) for i in range(n+2))+rr(x+w*.12,y-h-5,w*.76,9,4,c[2])
def qarawiyyin(): # the students walk out of the door at the bottom middle
    s=wall(420,196,116,504,WHITE,.2,seed=5)+band(420,330,116,32,GREEN)+rr(452,236,52,72,4,GREEN[1])+win(478,302,30,54,WHITE,sill=False)+win(478,452,30,52,WHITE)+merlons(420,188,116,5,WHITE)
    s+=wall(446,104,64,64,WHITE,.2,joints=False)+win(478,164,20,36,WHITE,sill=False,bars=False)+pa('M436 98 L478 48 L520 98 Z',GREEN[0])+pa('M436 98 L478 48 L462 98 Z',GREEN[1])+fin(478,52,.75)
    s+=wall(52,452,372,248,CREAM,.1,seed=6)+roof(52,452,372,62,GREEN,12)
    s+=wall(206,368,188,332,WHITE,.12,seed=7,cap=False)+band(206,404,188,34,TEAL)+roof(206,372,188,74,GREEN,8)+fin(300,296,.8)
    s+=win(112,612,52,86,CREAM)+''.join(ci(x,482,7,TEAL[0]) for x in (92,132,172))+win(172,612,34,86,CREAM,bars=False)
    # the great horseshoe door
    s+=''.join(g(rr(-8,-84,16,24,3,GREEN[0] if i%2 else '#FFF6E0'),300,570,1,a) for i,a in enumerate(range(-105,106,15)))
    s+=ci(300,570,62,'#C99A5A')+rr(248,570,104,130,0,'#C99A5A')+clip('M252 700 V604 A56 56 0 1 1 348 604 V700 Z',rr(240,500,120,200,0,GREEN[0])+rr(240,500,60,200,0,GREEN[1])+''.join(star8(x,y,13,GOLD[0]) for x in (276,324) for y in (566,606,646,686))+rr(297,500,6,200,0,'#2C6340'))+ci(290,626,5,GOLD[0])+ci(310,626,5,GOLD[0])
    return s+rr(228,691,144,9,3,'#D9C6A0')+pot2(228,.8,'#FFFFFF')+pot2(376,.8,'#FFFFFF')+cy(34,150)+cy(560,120)
def caravanserai(): # the camel arrives at the gate
    s=wall(46,404,508,296,SANDY,.08,seed=8)+merlons(46,396,508,14,SANDY)
    s+=''.join(win(x,540,36,58,SANDY)+lattice(x,652,40,62) for x in (161,439))+band(118,434,102,24,TERRA,'#FFF3DA')+band(380,434,102,24,TERRA,'#FFF3DA')
    for x in (24,482): s+=wall(x,336,94,364,SANDY,.22,seed=9+x)+merlons(x,328,94,4,SANDY)+win(x+47,444,28,50,SANDY)+win(x+47,582,28,50,SANDY)+rr(x,494,94,12,3,TERRA[0])+rr(x,494,20,12,3,TERRA[1])
    # the gatehouse with its tall arch
    s+=wall(204,268,192,432,SANDY,.12,seed=12)+merlons(204,260,192,6,SANDY)+band(204,296,192,36,TEAL)+rr(222,350,156,350,5,SANDY[2])+rr(222,350,20,350,5,SANDY[0])
    s+=pa('M238 700 V462 C238 410 268 388 300 366 C332 388 362 410 362 462 V700 Z',TERRA[1])+pa('M250 700 V468 C250 424 274 402 300 382 C326 402 350 424 350 468 V700 Z','#6E4630')
    s+=clip('M250 700 V468 C250 424 274 402 300 382 C326 402 350 424 350 468 V700 Z',rr(272,520,100,190,0,'#F6D79B')+pa('M272 700 V560 C272 536 286 524 304 512 C322 524 336 536 336 560 V700 Z','#BFE0F0')+g(palm(96,.7),306,690)+rr(272,676,90,30,0,'#E6C98E')+rr(250,380,24,330,0,WOOD[0])+rr(250,470,24,5,0,GOLD[0])+rr(250,560,24,5,0,GOLD[0])+rr(250,650,24,5,0,GOLD[0]))
    s+=lantern(300,424,1.15)+''.join(ln(f'M{x} 262 V212',WOOD[1],6)+pa(f'M{x+3} 214 Q{x+24} 206 {x+42} 216 Q{x+30} 224 {x+42} 234 Q{x+22} 234 {x+3} 238 Z',c) for x,c in ((226,TERRA[0]),(366,TEAL[0])))
    return s+rr(226,691,148,9,3,'#D9C6A0')+g(jar(38,48,TERRA[0],TERRA[1],TERRA[2],False),404,700)+g(jar(30,36,TEAL[0],TEAL[1],TEAL[2],False),432,700)+g(hayroll(64),176,700)
def wisdom(): # a library, its windows warm: the apps glow behind it
    s=wall(56,410,488,290,CREAM,.09,seed=13)
    s+=band(56,428,488,30,BLUE)
    for x in (112,176,424,488): s+=win(x,560,42,78,CREAM,True)+win(x,668,42,74,CREAM,True)
    s+=''.join(g(books(30),x,666,.95) for x in (112,176,424,488))
    s+=''.join(dome(x,404,54,BLUE,.95) for x in (128,472))
    s+=wall(214,330,172,370,WHITE,.13,seed=14)+''.join(rr(x,350,16,350,5,CREAM[2] if x>300 else CREAM[1])+rr(x-5,340,26,16,4,GOLD[0]) for x in (218,366))
    s+=wall(238,274,124,56,CREAM,.2,joints=False)+''.join(win(x,322,16,32,CREAM,True,False,False) for x in (268,300,332))+dome(300,270,78,BLUE,1.0)
    # an open book over the door
    s+=ci(300,418,42,GOLD[1])+ci(301,416,40,GOLD[0])+ci(300,417,33,BLUE[1])+pa('M300 408 C288 398 276 398 268 402 V430 C276 426 288 426 300 436 C312 426 324 426 332 430 V402 C324 398 312 398 300 408 Z','#FFFFFF')+ln('M300 408 V436','#B9CBE6',3)
    return s+door(300,88,150,BLUE,CREAM)+cy(28,140)+cy(572,140)+pot2(226,.8)+pot2(374,.8)
def lab(): # the steam comes from the chimney: (390, 56)
    m=('#C9D6E2','#A3B4C6','#E6EEF5')
    s=wall(350,110,80,300,TERRA,.24,cap=False)+''.join(rr(a,b,24,9,3,TERRA[1],.7) for a,b in ((378,150),(398,186),(376,216),(400,252)))+rr(342,88,96,26,6,TERRA[2])+rr(342,88,24,26,6,TERRA[0])+rr(356,58,68,34,5,TERRA[0])+rr(356,58,17,34,5,TERRA[1])+rr(350,50,80,14,6,'#5A3A30')
    s+=wall(70,334,460,366,m,.1,seed=16)+band(70,350,460,28,PURP)
    # flasks on the roof
    s+=rr(88,316,220,12,4,WOOD[0])+g(flask(128),146,318)+g(flask(98,('#F28A9B','#D9687C')),220,318)+g(flask(78,('#FFC95E','#E3A233')),280,318)
    # a big round window with copper pipes and a coil
    s+=ci(300,470,60,GOLD[1])+ci(301,468,58,GOLD[0])+ci(300,469,47,'#8CC7E8')+clip('M253 469 A47 47 0 1 0 347 469 A47 47 0 1 0 253 469 Z',rr(253,420,24,100,0,'#6AAAD2')+pa('M320 416 h16 l-46 110 h-16 Z','#C9E8F7',.7)+g(flask(66,('#8CC98B','#66AB6B')),300,512))+ln('M300 422 V516 M253 469 H347',GOLD[0],5)
    s+=win(136,500,50,82,m)+win(136,646,50,82,m)+win(464,500,50,82,m)+win(464,646,50,82,m)
    s+=ln('M510 334 V300 Q510 282 492 282 H436','#C9824A',14)+ln('M506 334 V302 Q506 286 492 286','#A5642F',4)+''.join(rr(a,b,w,h,3,'#E0A36C') for a,b,w,h in ((500,318,20,12),(438,272,12,20)))
    return s+door(300,80,118,PURP,m)+g(jar(44,58,TEAL[0],TEAL[1],TEAL[2],False),214,700)+g(jar(36,44,GOLD[0],GOLD[1],GOLD[2],False),392,700)+pot2(52,.8,'#B99CE4')
def leafmark(x,y,r): return ci(x,y,r*1.16,GOLD[0])+ci(x,y,r,'#FFFFFF')+leafp(r*1.2,r*.42,'#5FB37A',-34,x,y+r*.6)+leafp(r*1.2,r*.42,'#3F9560',34,x,y+r*.6)+leafp(r*1.36,r*.4,'#7CC893',0,x,y+r*.6)
def hospital(): # the flagpole stands on the roof's top: (300, 0)
    s=shape('M0 700 C30 640 90 612 160 604 H440 C510 612 570 640 600 700 Z','#8CC46E',pa('M0 700 C30 640 90 612 160 604 H200 C120 630 90 660 84 700 Z','#6FA956')+''.join(el(x,y,38,6,'#A9D88A',0,.8) for x,y in ((480,650),(420,686),(180,676))))
    s+=wall(66,372,468,254,WHITE,.08,seed=18)+band(66,388,468,26,TEAL)
    for x in (112,176,424,488): s+=win(x,508,40,66,WHITE)+win(x,602,40,62,WHITE)
    s+=''.join(dome(x,366,44,TEAL,.85) for x in (112,488))
    s+=wall(212,232,176,394,WHITE,.13,seed=19)+win(250,344,34,60,WHITE)+win(350,344,34,60,WHITE)+win(300,344,34,60,WHITE)
    s+=wall(244,156,112,76,WHITE,.18,joints=False)+''.join(win(x,222,18,42,WHITE,sill=False,bars=False) for x in (270,300,330))
    # its dome reaches the top edge, where the apps plant the flag
    d='M240 150 C230 92 266 52 300 14 C334 52 370 92 360 150 Z'; s+=shape(d,TEAL[0],pa('M220 160 V0 H298 C262 60 254 110 270 160 Z',TEAL[1])+pa('M318 44 C342 74 350 100 346 134 C338 100 330 72 318 44 Z',TEAL[2]))+rr(234,146,132,12,4,GOLD[0])+rr(234,146,30,12,4,GOLD[1])+rr(296,1,8,22,3,GOLD[0])
    s+=leafmark(300,424,32)
    s+=door(300,82,130,TEAL,WHITE,y=626)+pa('M246 626 H354 L372 662 H228 Z','#E9DDC6')+pa('M228 662 H372 L392 700 H208 Z','#DCCEB1')+rr(228,660,144,6,2,'#FFF6E4')
    return s+g(tree(120,'green'),60,640)+g(tree(106,'green'),548,648)+''.join(g(flower(30,c),x,y) for x,y,c in ((130,668,'#FFFFFF'),(168,650,'#F28A9B'),(436,652,'#FFD66B'),(476,672,'#F28A9B')))+g(bush(60,'green','#FFFFFF'),214,700)+g(bush(60,'green','#FFFFFF'),390,700)
def medicine(): # the apps sway four round bushes along the base, at 0.1, 0.37, 0.63 and 0.9 of the width
    s=wall(70,372,460,328,ROSE,.1,seed=21)+roof(70,374,460,84,TERRA,14)
    s+=''.join(win(x,520,44,78,ROSE)+rr(x-32,528,64,15,4,WOOD[0])+rr(x-32,528,14,15,4,WOOD[1])+''.join(leafp(26,7,c,a,x+dx,530) for dx,a,c in ((-20,-20,'#5FA55A'),(-10,10,'#7ABF6B'),(2,-8,'#5FA55A'),(12,14,'#7ABF6B'),(22,26,'#5FA55A')))+''.join(ci(x+dx,512,4.5,'#F28A9B') for dx in (-14,4,20)) for x in (110,176,424,490))
    s+=wall(222,288,156,412,CREAM,.14,seed=22,cap=False)+pa('M200 292 L300 188 L400 292 Z',TERRA[0])+pa('M200 292 L300 188 L262 292 Z',TERRA[1])+ln('M198 293 L300 187 L402 293',TERRA[2],12)
    # its sign: a mortar with herbs
    s+=ci(300,366,52,GOLD[1])+ci(301,364,50,GOLD[0])+ci(300,365,41,'#FFF9EA')+leafp(36,10,'#5FA55A',-26,292,366)+leafp(40,10,'#7ABF6B',4,300,366)+ln('M312 362 L330 330','#8A98A8',7)+pa('M272 362 H328 Q328 392 308 394 H292 Q272 392 272 362 Z',TEAL[0])+pa('M272 362 H288 Q288 386 296 394 H292 Q272 392 272 362 Z',TEAL[1])+rr(268,357,64,8,4,TEAL[2])
    s+=door(300,82,140,GREEN,CREAM)
    # raised beds with herbs either side of the path
    for x in (62,400): s+=''.join(leafp(h,8,c,a,x+dx,664) for dx,a,h,c in ((14,-14,40,'#5FA55A'),(26,8,48,'#7ABF6B'),(44,-6,38,'#4C8F4E'),(60,12,46,'#7ABF6B'),(78,-10,50,'#5FA55A'),(96,6,40,'#4C8F4E'),(112,-4,46,'#7ABF6B'),(126,16,36,'#5FA55A')))+''.join(ci(x+dx,626+q,5,c) for dx,q,c in ((26,0,'#B99CE4'),(60,3,'#FFFFFF'),(78,-3,'#B99CE4'),(112,1,'#FFD66B')))+rr(x,660,140,40,6,WOOD[0])+rr(x,660,24,40,6,WOOD[1])+rr(x,660,140,8,4,WOOD[2])
    return s+fin(300,190,.8)+cy(28,170)+cy(574,150)
def observatory(): # the telescope sweeps from the slit: (300, 84)
    m=('#C6CDE8','#9FA9CF','#E4E8F7')
    s=wall(70,452,460,248,CREAM,.1,seed=24)+merlons(70,444,460,12,CREAM)+win(104,610,38,72,CREAM)+win(160,610,38,72,CREAM)+win(440,610,38,72,CREAM)+win(496,610,38,72,CREAM)
    s+=wall(196,214,208,486,CREAM,.15,seed=25)+band(196,236,208,34,('#46539A','#333E7C','#6F7CC4'),'#FFE08A')
    s+=win(250,372,38,72,CREAM)+win(350,372,38,72,CREAM)+win(300,372,38,72,CREAM)
    d='M186 204 C186 116 232 52 300 52 C368 52 414 116 414 204 Z'
    s+=shape(d,m[0],pa('M170 210 V30 H290 C240 60 226 130 236 210 Z',m[1])+pa('M330 64 C374 84 396 132 396 184 C384 134 364 96 330 64 Z',m[2])+pa('M276 40 H324 V150 Q300 166 276 150 Z','#2C3566')+rr(268,40,9,116,3,GOLD[1])+rr(323,40,9,116,3,GOLD[0])+star8(300,118,7,'#FFE08A')+ci(288,96,2.4,'#FFFFFF')+ci(311,138,2.4,'#FFFFFF')+''.join(ln(q,m[1],4,.8) for q in ('M226 96 C212 130 206 170 208 204','M376 96 C390 130 394 170 392 204')))+rr(178,200,244,16,6,GOLD[0])+rr(178,200,48,16,6,GOLD[1])
    # an armillary sphere over the door
    s+=''.join(f'<ellipse cx="300" cy="474" rx="{a}" ry="{b}" fill="none" stroke="{c}" stroke-width="7" transform="rotate({r} 300 474)"/>' for a,b,c,r in ((48,48,GOLD[1],0),(48,16,GOLD[0],-24),(16,48,GOLD[0],-24)))+ci(300,474,10,'#5B93DB')+ln('M300 522 V534',GOLD[1],8)
    return s+door(300,80,128,('#5A67B0','#434E90','#8590D2'),CREAM)+cy(36,150)+cy(564,150)+pot2(222,.8,'#B99CE4')+pot2(378,.8,'#B99CE4')
def workshop(): # the apps turn a brass astrolabe at (492, 210); its bracket and chain are here
    s=wall(76,236,344,464,ROSE,.1,seed=27)+roof(76,238,344,74,PURP,10)
    s+=win(146,390,48,86,ROSE)+win(248,390,48,86,ROSE)+win(350,390,48,86,ROSE)+band(76,424,344,28,('#3C5BAE','#2B4488','#6B87D0'),'#FFE08A')
    # the bracket: from the wall out over the street
    s+=rr(412,120,14,134,5,WOOD[0])+rr(410,134,136,13,5,WOOD[0])+rr(410,143,136,5,2,WOOD[1])+ln('M420 196 Q428 152 470 148',WOOD[1],7)+ln('M492 148 V158',GOLD[1],5)+ci(544,140,9,GOLD[0])+rr(406,112,26,14,5,WOOD[2])
    # the show window under a striped awning
    s+=wall(420,470,128,230,CREAM,.05,seed=28)
    s+=rr(98,520,140,120,8,WOOD[1])+rr(104,526,128,108,5,'#BFE0F0')+rr(104,526,26,108,5,'#93C4DE')+g(astrolabe(27),140,592)+g(astrolabe(20),194,600)+rr(100,626,136,10,3,WOOD[2])+rr(92,638,152,12,4,WOOD[0])
    s+=rr(434,530,100,104,8,WOOD[1])+rr(440,536,88,92,5,'#BFE0F0')+rr(440,536,18,92,5,'#93C4DE')+g(astrolabe(24),486,594)+rr(434,622,100,9,3,WOOD[2])+rr(426,632,116,12,4,WOOD[0])
    aw=lambda x,w,n,y: ''.join(pa(f'M{f(x+8+i*(w-16)/n)} {y-36} H{f(x+8+(i+1)*(w-16)/n)} L{f(x+(i+1)*w/n)} {y} A{f(w/n/2)} {f(w/n/2)} 0 0 1 {f(x+i*w/n)} {y} Z',(('#5B78C8','#46609F') if i%2 else ('#FFF6E4','#E4D6BA'))[1 if i==0 else 0]) for i in range(n))+rr(x+4,y-42,w-8,9,4,GOLD[0])
    s+=aw(84,168,7,506)+aw(418,132,5,516)
    return s+door(312,82,132,('#5B78C8','#435C9F','#8CA3E2'),CREAM)+pot2(118,.7)+pot2(212,.7,'#FFD66B')+pot2(486,.8,'#B99CE4')+fin(248,162,.8)
B=dict(building_light_2=light,building_clock_tower=clock_tower,building_launch=launch,building_qarawiyyin_2=qarawiyyin,building_caravanserai=caravanserai,building_wisdom=wisdom,building_lab_2=lab,building_hospital_2=hospital,building_medicine=medicine,building_observatory_2=observatory,building_astrolabe_2=workshop)
